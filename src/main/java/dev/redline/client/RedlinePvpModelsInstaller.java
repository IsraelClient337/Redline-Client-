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

/**
 * Installs and enables the Small Held Items PvP resource pack.
 * The pack is client-side, compatible with 1.21.9–1.21.11, and licensed CC-BY-4.0.
 */
public final class RedlinePvpModelsInstaller {
    private static final Logger LOGGER = LoggerFactory.getLogger("LUNARIS");
    private static final String DOWNLOAD_URL =
            "https://cdn.modrinth.com/data/zJqtIRfZ/versions/sw3YxpZa/%21%20%C2%A73%C2%A76Small%20Held%20Items%20v2.0.zip?mr_download_reason=standalone";
    private static final String FILE_NAME = "Lunaris Small Held Items.zip";
    private static final String PROFILE_ID = "file/" + FILE_NAME;
    private static final long MAX_PACK_SIZE = 32L * 1024L * 1024L;
    private static final AtomicBoolean STARTED = new AtomicBoolean(false);
    private static final AtomicBoolean TICK_HOOK_REGISTERED = new AtomicBoolean(false);
    private static volatile boolean activationPending;

    private RedlinePvpModelsInstaller() {}

    public static void setEnabled(MinecraftClient client, boolean enabled) {
        if (client == null || !enabled) return;
        activationPending = true;
        registerSafeActivationTick();
        if (!STARTED.compareAndSet(false, true)) return;

        CompletableFuture.runAsync(() -> installPack(client.getResourcePackDir()))
                .whenComplete((ignored, error) -> client.execute(() -> {
                    if (error != null) {
                        STARTED.set(false);
                        LOGGER.error("Could not install Small Held Items PvP resource pack.", error);
                        return;
                    }
                    activationPending = true;
                    applyPendingChange(client);
                }));
    }

    private static void registerSafeActivationTick() {
        if (!TICK_HOOK_REGISTERED.compareAndSet(false, true)) return;
        ClientTickEvents.END_CLIENT_TICK.register(RedlinePvpModelsInstaller::applyPendingChange);
    }

    private static void applyPendingChange(MinecraftClient client) {
        if (!activationPending || client == null || client.world != null
                || !(client.currentScreen instanceof TitleScreen)) return;

        ResourcePackManager manager = client.getResourcePackManager();
        manager.scanPacks();
        if (!manager.hasProfile(PROFILE_ID)) return;

        List<String> enabled = new ArrayList<>(client.options.resourcePacks);
        if (enabled.contains(PROFILE_ID)) {
            activationPending = false;
            STARTED.set(false);
            return;
        }
        enabled.add(0, PROFILE_ID);
        client.options.resourcePacks.clear();
        client.options.resourcePacks.addAll(enabled);
        client.options.refreshResourcePacks(manager);
        client.options.write();

        activationPending = false;
        client.reloadResources().whenComplete((unused, error) -> client.execute(() -> {
            if (error != null) {
                activationPending = true;
                LOGGER.error("Small Held Items resource pack reload failed.", error);
            } else {
                LOGGER.info("Small Held Items PvP models enabled.");
            }
            STARTED.set(false);
        }));
    }

    private static void installPack(Path directory) {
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
                if (status != HttpURLConnection.HTTP_OK)
                    throw new IllegalStateException("Modrinth CDN HTTP " + status);
                if (connection.getContentLengthLong() > MAX_PACK_SIZE)
                    throw new IllegalStateException("PvP resource pack is too large");
                try (InputStream input = connection.getInputStream()) {
                    Files.copy(input, temporary, StandardCopyOption.REPLACE_EXISTING);
                }
            } finally {
                connection.disconnect();
            }

            if (Files.size(temporary) > MAX_PACK_SIZE || !isValidPack(temporary)) {
                Files.deleteIfExists(temporary);
                throw new IllegalStateException("Downloaded PvP resource pack is invalid");
            }
            try {
                Files.move(temporary, target, StandardCopyOption.REPLACE_EXISTING, StandardCopyOption.ATOMIC_MOVE);
            } catch (AtomicMoveNotSupportedException ignored) {
                Files.move(temporary, target, StandardCopyOption.REPLACE_EXISTING);
            }
            LOGGER.info("Small Held Items resource pack installed at {}", target);
        } catch (Exception exception) {
            throw new RuntimeException("Small Held Items installation failed", exception);
        }
    }

    private static boolean isValidPack(Path path) {
        if (!Files.isRegularFile(path)) return false;
        try (ZipFile zip = new ZipFile(path.toFile())) {
            return zip.getEntry("pack.mcmeta") != null
                    && zip.stream().anyMatch(entry -> !entry.isDirectory()
                    && entry.getName().startsWith("assets/minecraft/models/item/")
                    && entry.getName().endsWith(".json"));
        } catch (Exception ignored) {
            return false;
        }
    }
}
