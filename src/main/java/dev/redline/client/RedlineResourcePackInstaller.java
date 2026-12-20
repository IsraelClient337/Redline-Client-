package dev.redline.client;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.screen.TitleScreen;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.minecraft.resource.ResourcePackManager;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import java.io.InputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.file.*;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.zip.ZipFile;

public final class RedlineResourcePackInstaller {
    private static final Logger LOGGER = LoggerFactory.getLogger("LUNARIS");
    private static final String DOWNLOAD_URL = "https://cdn.modrinth.com/data/dkGXlG08/versions/e8MxDLqx/%C2%A7d%C2%A7lAnime%20Background%20HD.zip";
    private static final String FILE_NAME = "Anime Background HD.zip";
    private static final String PROFILE_ID = "file/" + FILE_NAME;
    private static final long MAX_PACK_SIZE = 40L * 1024L * 1024L;
    private static final AtomicBoolean STARTED = new AtomicBoolean(false);
    private static final AtomicBoolean TICK_HOOK_REGISTERED = new AtomicBoolean(false);
    private static volatile boolean activationPending;
    private static volatile boolean deactivationPending;

    private RedlineResourcePackInstaller() {}

    public static void setEnabled(MinecraftClient client, boolean enabled) {
        if (client == null) return;
        if (!enabled) {
            activationPending = false;
            deactivationPending = true;
            registerSafeActivationTick();
            client.execute(() -> applyPendingChange(client));
            return;
        }
        deactivationPending = false;
        activationPending = true;
        registerSafeActivationTick();
        if (!STARTED.compareAndSet(false, true)) return;
        CompletableFuture.runAsync(() -> installOfficialPack(client.getResourcePackDir()))
            .whenComplete((ignored, error) -> client.execute(() -> {
                if (error != null) {
                    STARTED.set(false);
                    activationPending = false;
                    LOGGER.error("Could not install Anime Background HD from Modrinth.", error);
                    return;
                }
                activationPending = true;
                applyPendingChange(client);
            }));
    }

    private static void registerSafeActivationTick() {
        if (!TICK_HOOK_REGISTERED.compareAndSet(false, true)) return;
        ClientTickEvents.END_CLIENT_TICK.register(RedlineResourcePackInstaller::applyPendingChange);
    }

    private static void applyPendingChange(MinecraftClient client) {
        if (client == null || client.world != null || !(client.currentScreen instanceof TitleScreen)) return;
        if (deactivationPending) deactivate(client);
        else if (activationPending) activate(client);
    }

    private static void installOfficialPack(Path directory) {
        Path target = directory.resolve(FILE_NAME);
        if (Files.isRegularFile(target) && isValidPack(target)) return;
        try {
            Files.createDirectories(directory);
            Path temporary = directory.resolve(FILE_NAME + ".download");
            HttpURLConnection connection = (HttpURLConnection) new URL(DOWNLOAD_URL).openConnection();
            connection.setConnectTimeout(15000);
            connection.setReadTimeout(30000);
            connection.setRequestProperty("User-Agent", "LunarisClient/1.0");
            try {
                int status = connection.getResponseCode();
                if (status != HttpURLConnection.HTTP_OK) throw new IllegalStateException("Modrinth CDN HTTP " + status);
                if (connection.getContentLengthLong() > MAX_PACK_SIZE) throw new IllegalStateException("Pack is too large");
                try (InputStream input = connection.getInputStream()) {
                    Files.copy(input, temporary, StandardCopyOption.REPLACE_EXISTING);
                }
            } finally {
                connection.disconnect();
            }
            if (Files.size(temporary) > MAX_PACK_SIZE || !isValidPack(temporary)) {
                Files.deleteIfExists(temporary);
                throw new IllegalStateException("Downloaded resource pack is invalid");
            }
            try {
                Files.move(temporary, target, StandardCopyOption.REPLACE_EXISTING, StandardCopyOption.ATOMIC_MOVE);
            } catch (AtomicMoveNotSupportedException ignored) {
                Files.move(temporary, target, StandardCopyOption.REPLACE_EXISTING);
            }
            LOGGER.info("Anime Background HD downloaded to {}", target);
        } catch (Exception e) {
            throw new RuntimeException("Anime Background HD installation failed", e);
        }
    }

    private static boolean isValidPack(Path path) {
        if (!Files.isRegularFile(path)) return false;
        try (ZipFile zip = new ZipFile(path.toFile())) {
            return zip.getEntry("pack.mcmeta") != null
                && zip.stream().anyMatch(entry -> !entry.isDirectory()
                    && entry.getName().startsWith("assets/minecraft/textures/gui/title/background/"));
        } catch (Exception ignored) {
            return false;
        }
    }

    private static void activate(MinecraftClient client) {
        ResourcePackManager manager = client.getResourcePackManager();
        manager.scanPacks();
        if (!manager.hasProfile(PROFILE_ID)) return;
        List<String> enabled = new ArrayList<>(client.options.resourcePacks);
        enabled.remove(PROFILE_ID);
        enabled.add(0, PROFILE_ID);
        client.options.resourcePacks.clear();
        client.options.resourcePacks.addAll(enabled);
        client.options.refreshResourcePacks(manager);
        client.options.write();
        activationPending = false;
        client.reloadResources().whenComplete((unused, error) -> client.execute(() -> {
            if (error != null) {
                activationPending = true;
                LOGGER.error("Anime Background HD reload failed.", error);
            } else {
                RedlineConfig.resourcePackEnabled = true;
                RedlineConfig.save();
                LOGGER.info("Anime Background HD enabled.");
            }
            STARTED.set(false);
        }));
    }

    private static void deactivate(MinecraftClient client) {
        ResourcePackManager manager = client.getResourcePackManager();
        List<String> enabled = new ArrayList<>(client.options.resourcePacks);
        enabled.remove(PROFILE_ID);
        client.options.resourcePacks.clear();
        client.options.resourcePacks.addAll(enabled);
        client.options.refreshResourcePacks(manager);
        client.options.write();
        deactivationPending = false;
        RedlineConfig.resourcePackEnabled = false;
        RedlineConfig.save();
        client.reloadResources().whenComplete((unused, error) -> {
            if (error != null) LOGGER.error("Could not disable Anime Background HD.", error);
        });
    }
}
