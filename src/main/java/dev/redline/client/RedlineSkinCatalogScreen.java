package dev.redline.client;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.gui.widget.TextFieldWidget;
import net.minecraft.text.Text;
import net.minecraft.util.Util;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Duration;
import java.util.Base64;
import java.util.Locale;
import java.util.concurrent.CompletableFuture;

public final class RedlineSkinCatalogScreen extends Screen {
    private static final String SKIN_EDITOR = "https://www.minecraft.net/msaprofile/mygames/editskin";

    private final Screen parent;
    private TextFieldWidget nickname;
    private String status = "Введи ник Minecraft Java, чтобы найти его бесплатный скин.";
    private String foundName = "";
    private Path downloadedSkin;
    private boolean busy;

    public RedlineSkinCatalogScreen(Screen parent) {
        super(Text.literal("Каталог бесплатных скинов"));
        this.parent = parent;
    }

    @Override
    protected void init() {
        int center = width / 2;
        nickname = new TextFieldWidget(textRenderer, center - 112, height / 2 - 35, 224, 22,
                Text.literal("Ник Minecraft"));
        nickname.setMaxLength(16);
        nickname.setPlaceholder(Text.literal("Например: Notch"));
        addDrawableChild(nickname);

        addDrawableChild(ButtonWidget.builder(Text.literal("Найти скин по нику"), button -> search())
                .dimensions(center - 112, height / 2 - 5, 224, 22).build());
        addDrawableChild(ButtonWidget.builder(Text.literal("Скачать PNG и загрузить в аккаунт"), button -> install())
                .dimensions(center - 112, height / 2 + 24, 224, 22).build());
        addDrawableChild(ButtonWidget.builder(Text.literal("Назад"), button -> close())
                .dimensions(center - 50, height - 32, 100, 20).build());
    }

    private void search() {
        if (busy) return;
        String name = nickname.getText().trim();
        if (!name.matches("[A-Za-z0-9_]{3,16}")) {
            status = "Ник должен содержать 3–16 символов: латиница, цифры или _.";
            return;
        }
        busy = true;
        foundName = "";
        downloadedSkin = null;
        status = "Ищу профиль " + name + "…";
        CompletableFuture.supplyAsync(() -> lookupSkin(name)).whenComplete((result, error) -> {
            if (client == null) return;
            client.execute(() -> {
                busy = false;
                if (error != null) {
                    status = "Не удалось найти скин. Проверь ник и подключение к интернету.";
                } else {
                    foundName = result.playerName;
                    downloadedSkin = result.skinPath;
                    status = "Найден скин игрока " + foundName + ". PNG сохранён — можно загрузить его в аккаунт.";
                }
            });
        });
    }

    private SkinResult lookupSkin(String name) {
        try {
            JsonObject profile = getJson("https://api.mojang.com/users/profiles/minecraft/" + name);
            if (profile == null || !profile.has("id")) throw new IOException("Minecraft profile not found");
            String uuid = profile.get("id").getAsString();
            String canonicalName = profile.has("name") ? profile.get("name").getAsString() : name;

            JsonObject session = getJson("https://sessionserver.mojang.com/session/minecraft/profile/" + uuid);
            if (session == null || !session.has("properties")) throw new IOException("No profile properties");
            String encoded = null;
            for (var property : session.getAsJsonArray("properties")) {
                JsonObject item = property.getAsJsonObject();
                if ("textures".equals(item.has("name") ? item.get("name").getAsString() : "")) {
                    encoded = item.get("value").getAsString();
                    break;
                }
            }
            if (encoded == null) throw new IOException("No skin texture");
            JsonObject textures = JsonParser.parseString(new String(Base64.getDecoder().decode(encoded),
                    java.nio.charset.StandardCharsets.UTF_8)).getAsJsonObject();
            if (!textures.has("textures") || !textures.getAsJsonObject("textures").has("SKIN")) {
                throw new IOException("Profile has no skin");
            }
            JsonObject skin = textures.getAsJsonObject("textures").getAsJsonObject("SKIN");
            if (!skin.has("url")) throw new IOException("No skin URL");
            String skinUrl = skin.get("url").getAsString();
            if (!skinUrl.startsWith("https://textures.minecraft.net/")) {
                throw new IOException("Unexpected skin texture host");
            }

            byte[] png = getBytes(skinUrl, 20_000);
            if (!isPng(png)) throw new IOException("Downloaded texture is not a PNG");
            Path directory = client.runDirectory.toPath().resolve("lunaris-skins");
            Files.createDirectories(directory);
            Path output = directory.resolve(canonicalName.toLowerCase(Locale.ROOT) + ".png");
            Files.write(output, png);
            return new SkinResult(canonicalName, output);
        } catch (Exception exception) {
            throw new RuntimeException(exception);
        }
    }

    private static JsonObject getJson(String address) throws IOException {
        byte[] bytes = getBytes(address, 15_000);
        if (bytes.length == 0) return null;
        return JsonParser.parseString(new String(bytes, java.nio.charset.StandardCharsets.UTF_8))
                .getAsJsonObject();
    }

    // HttpURLConnection is supported on Android runtimes where java.net.http may be unavailable.
    private static byte[] getBytes(String address, int readTimeoutMillis) throws IOException {
        HttpURLConnection connection = (HttpURLConnection) new URL(address).openConnection();
        connection.setRequestMethod("GET");
        connection.setConnectTimeout(12_000);
        connection.setReadTimeout(readTimeoutMillis);
        connection.setInstanceFollowRedirects(true);
        connection.setRequestProperty("User-Agent", "LunarisClient/1.0");
        try {
            int code = connection.getResponseCode();
            if (code == 404 || code == 204) return new byte[0];
            if (code != HttpURLConnection.HTTP_OK) throw new IOException("HTTP " + code);
            try (var input = connection.getInputStream(); var output = new ByteArrayOutputStream()) {
                byte[] buffer = new byte[4096];
                int read;
                int total = 0;
                while ((read = input.read(buffer)) != -1) {
                    total += read;
                    if (total > 2_000_000) throw new IOException("Response is too large");
                    output.write(buffer, 0, read);
                }
                return output.toByteArray();
            }
        } finally {
            connection.disconnect();
        }
    }

    private static boolean isPng(byte[] data) {
        return data.length >= 64 && data[0] == (byte) 0x89 && data[1] == 0x50
                && data[2] == 0x4E && data[3] == 0x47 && data[4] == 0x0D
                && data[5] == 0x0A && data[6] == 0x1A && data[7] == 0x0A;
    }

    private void install() {
        if (downloadedSkin == null || !Files.isRegularFile(downloadedSkin)) {
            status = "Сначала найди скин по нику.";
            return;
        }
        try {
            Util.getOperatingSystem().open(SKIN_EDITOR);
            status = "PNG сохранён: " + downloadedSkin + ". Войди на сайте Minecraft и загрузи файл в свой профиль.";
        } catch (Exception exception) {
            status = "PNG сохранён: " + downloadedSkin + ". Открой minecraft.net/msaprofile/mygames/editskin и загрузи файл.";
        }
    }

    @Override
    public void close() {
        if (client != null) client.setScreen(parent);
    }

    @Override
    public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        renderBackground(context, mouseX, mouseY, delta);
        int center = width / 2;
        context.drawCenteredTextWithShadow(textRenderer, title, center, height / 2 - 78, 0xFFFFFFFF);
        context.drawCenteredTextWithShadow(textRenderer,
                "Бесплатный поиск по нику через официальный профиль Minecraft", center, height / 2 - 59, 0xFFB9DFFF);
        context.drawCenteredTextWithShadow(textRenderer, status, center, height / 2 + 57, 0xFFFFFFFF);
        context.drawCenteredTextWithShadow(textRenderer,
                "Для смены скина аккаунта подтверди загрузку на официальном сайте Minecraft.",
                center, height / 2 + 73, 0xFFB8B8B8);
        super.render(context, mouseX, mouseY, delta);
    }

    private record SkinResult(String playerName, Path skinPath) {}
}
