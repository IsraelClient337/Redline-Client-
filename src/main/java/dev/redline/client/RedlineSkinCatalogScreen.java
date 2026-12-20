package dev.redline.client;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.gui.widget.TextFieldWidget;
import net.minecraft.text.Text;
import net.minecraft.util.Util;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Duration;
import java.util.Base64;
import java.util.Locale;
import java.util.concurrent.CompletableFuture;

public final class RedlineSkinCatalogScreen extends Screen {
    private static final String SKIN_EDITOR = "https://www.minecraft.net/msaprofile/mygames/editskin";
    private static final HttpClient HTTP = HttpClient.newBuilder()
            .connectTimeout(Duration.ofSeconds(12)).followRedirects(HttpClient.Redirect.NORMAL).build();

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
        addDrawableChild(ButtonWidget.builder(Text.literal("Скачать PNG и открыть установку"), button -> install())
                .dimensions(center - 112, height / 2 + 24, 224, 22).build());
        addDrawableChild(ButtonWidget.builder(Text.literal("Назад"), button -> close())
                .dimensions(center - 50, height - 32, 100, 20).build());
    }

    private void search() {
        String name = nickname.getText().trim();
        if (!name.matches("[A-Za-z0-9_]{3,16}")) {
            status = "Ник должен содержать 3–16 символов: латиница, цифры или _.";
            return;
        }
        busy = true;
        foundName = "";
        downloadedSkin = null;
        status = "Ищу профиль " + name + "…";
        CompletableFuture.supplyAsync(() -> lookupSkin(name)).whenComplete((result, error) ->
                client.execute(() -> {
                    busy = false;
                    if (error != null) {
                        status = "Не удалось найти скин. Проверь ник и подключение к интернету.";
                    } else {
                        foundName = result.playerName;
                        downloadedSkin = result.skinPath;
                        status = "Найден скин игрока " + foundName + ". Нажми «Скачать PNG и открыть установку».";
                    }
                }));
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
            JsonObject skin = textures.getAsJsonObject("textures").getAsJsonObject("SKIN");
            if (skin == null || !skin.has("url")) throw new IOException("No skin URL");
            String skinUrl = skin.get("url").getAsString();

            HttpRequest request = HttpRequest.newBuilder(URI.create(skinUrl))
                    .timeout(Duration.ofSeconds(20)).GET().build();
            HttpResponse<byte[]> response = HTTP.send(request, HttpResponse.BodyHandlers.ofByteArray());
            if (response.statusCode() != 200 || response.body().length < 64)
                throw new IOException("Skin download failed");
            Path directory = client.runDirectory.toPath().resolve("redline-skins");
            Files.createDirectories(directory);
            Path output = directory.resolve(canonicalName.toLowerCase(Locale.ROOT) + ".png");
            Files.write(output, response.body());
            return new SkinResult(canonicalName, output);
        } catch (Exception exception) {
            throw new RuntimeException(exception);
        }
    }

    private static JsonObject getJson(String url) throws IOException, InterruptedException {
        HttpRequest request = HttpRequest.newBuilder(URI.create(url))
                .timeout(Duration.ofSeconds(15)).header("User-Agent", "RedlineClient/1.0").GET().build();
        HttpResponse<String> response = HTTP.send(request, HttpResponse.BodyHandlers.ofString());
        if (response.statusCode() == 204 || response.statusCode() == 404) return null;
        if (response.statusCode() != 200) throw new IOException("Mojang API HTTP " + response.statusCode());
        return JsonParser.parseString(response.body()).getAsJsonObject();
    }

    private void install() {
        if (downloadedSkin == null || !Files.isRegularFile(downloadedSkin)) {
            status = "Сначала найди скин по нику.";
            return;
        }
        try {
            Util.getOperatingSystem().open(SKIN_EDITOR);
            status = "PNG сохранён: " + downloadedSkin + ". На сайте войди в Microsoft и загрузи этот файл.";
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
                "После скачивания подтверди установку на официальном сайте — тогда скин увидят другие.",
                center, height / 2 + 73, 0xFFB8B8B8);
        super.render(context, mouseX, mouseY, delta);
    }

    private record SkinResult(String playerName, Path skinPath) {}
}
