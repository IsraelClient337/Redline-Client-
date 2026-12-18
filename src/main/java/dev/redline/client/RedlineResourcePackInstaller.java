package dev.redline.client;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.screen.TitleScreen;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.minecraft.resource.ResourcePackManager;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.InputStream;
import java.net.HttpURLConnection;
import java.net.URI;
import java.nio.file.AtomicMoveNotSupportedException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.zip.ZipFile;

public final class RedlineResourcePackInstaller {
    private static final Logger LOGGER = LoggerFactory.getLogger("REDLINE");
    private static final String DOWNLOAD_URL =
            "https://github.com/silonazar05-arch/Redline-Client-/releases/download/redline-resource-pack/REDLINE_Resource_Pack.zip";
    private static final String FILE_NAME = "REDLINE_Resource_Pack.zip";
    private static final String PROFILE_ID = "file/" + FILE_NAME;
    private static final long MAX_PACK_SIZE = 40L * 1024L * 1024L;
    private static final AtomicBoolean STARTED = new AtomicBoolean(false);
    private static final AtomicBoolean TICK_HOOK_REGISTERED = new AtomicBoolean(false);
    private static volatile boolean activationPending;

    private RedlineResourcePackInstaller() {}

    public static void setEnabled(MinecraftClient client, boolean enabled) {
        if (!enabled) {
            client.execute(() -> deactivate(client));
            return;
        }
        if (!STARTED.compareAndSet(false, true)) return;
        registerSafeActivationTick();

        CompletableFuture.runAsync(() -> downloadIfMissing(client.getResourcePackDir()))
                .thenRun(() -> client.execute(() -> {
                    activationPending = true;
                    activateWhenSafe(client);
                }))
                .exceptionally(error -> {
                    STARTED.set(false);
                    LOGGER.warn("Could not install REDLINE Resource Pack. The client will continue without it.", error);
                    client.execute(() -> {
                        RedlineConfig.resourcePackEnabled = false;
                        RedlineConfig.save();
                    });
                    return null;
                });
    }


    private static void registerSafeActivationTick() {
        if (!TICK_HOOK_REGISTERED.compareAndSet(false, true)) return;
        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            if (activationPending) activateWhenSafe(client);
        });
    }

    // Resource reloads during a multiplayer handshake can crash or disconnect the client.
    // Apply the pack only on the title screen, never while joining or playing on a server.
    private static void activateWhenSafe(MinecraftClient client) {
        if (!activationPending || client.world != null || !(client.currentScreen instanceof TitleScreen)) return;
        activationPending = false;
        try {
            activate(client);
        } catch (RuntimeException exception) {
            activationPending = true;
            LOGGER.error("Could not activate REDLINE Resource Pack; it will be retried on the title screen.", exception);
        }
    }

    private static void downloadIfMissing(Path resourcePackDirectory) {
        try {
            Files.createDirectories(resourcePackDirectory);
            Path target = resourcePackDirectory.resolve(FILE_NAME);

            if (isValidPack(target)) {
                LOGGER.info("REDLINE Resource Pack is already present.");
                return;
            }

            Path temporary = resourcePackDirectory.resolve(FILE_NAME + ".download");
            HttpURLConnection connection = (HttpURLConnection) URI.create(DOWNLOAD_URL).toURL().openConnection();
            connection.setInstanceFollowRedirects(true);
            connection.setConnectTimeout(12000);
            connection.setReadTimeout(20000);
            connection.setRequestProperty("User-Agent", "REDLINE-Client/1.0");
            connection.setRequestProperty("Accept", "application/octet-stream");

            try {
                int status = connection.getResponseCode();
                if (status != HttpURLConnection.HTTP_OK) {
                    throw new IllegalStateException("Resource pack server returned HTTP " + status);
                }
                long length = connection.getContentLengthLong();
                if (length > MAX_PACK_SIZE) {
                    throw new IllegalStateException("Resource pack is larger than the allowed download size.");
                }
                try (InputStream input = connection.getInputStream()) {
                    Files.copy(input, temporary, StandardCopyOption.REPLACE_EXISTING);
                }
            } finally {
                connection.disconnect();
            }

            if (Files.size(temporary) > MAX_PACK_SIZE || !isValidPack(temporary)) {
                Files.deleteIfExists(temporary);
                throw new IllegalStateException("Downloaded file is not a valid REDLINE resource pack.");
            }

            try {
                Files.move(temporary, target, StandardCopyOption.REPLACE_EXISTING, StandardCopyOption.ATOMIC_MOVE);
            } catch (AtomicMoveNotSupportedException ignored) {
                Files.move(temporary, target, StandardCopyOption.REPLACE_EXISTING);
            }
            LOGGER.info("REDLINE Resource Pack downloaded to {}", target);
        } catch (Exception exception) {
            throw new RuntimeException("Resource pack download failed", exception);
        }
    }

    private static boolean isValidPack(Path path) {
        if (!Files.isRegularFile(path)) return false;
        try (ZipFile zip = new ZipFile(path.toFile())) {
            if (zip.getEntry("pack.mcmeta") == null
                    || zip.getEntry("assets/minecraft/textures/environment/moon_phases.png") == null) return false;
            for (int i = 0; i < 6; i++) {
                if (zip.getEntry("assets/minecraft/textures/gui/title/background/panorama_" + i + ".png") == null) return false;
            }
            return true;
        } catch (Exception ignored) {
            return false;
        }
    }

    private static void activate(MinecraftClient client) {
        ResourcePackManager manager = client.getResourcePackManager();
        manager.scanPacks();

        if (!manager.hasProfile(PROFILE_ID)) {
            LOGGER.warn("REDLINE Resource Pack was downloaded but Minecraft did not register it: {}", PROFILE_ID);
            return;
        }

        List<String> enabled = new ArrayList<>(client.options.resourcePacks);
        enabled.remove(PROFILE_ID);
        enabled.add(0, PROFILE_ID);
        client.options.resourcePacks.clear();
        client.options.resourcePacks.addAll(enabled);
        client.options.refreshResourcePacks(manager);
        client.options.write();
        client.reloadResources();
        LOGGER.info("REDLINE Resource Pack enabled.");
    }

    private static void deactivate(MinecraftClient client) {
        ResourcePackManager manager = client.getResourcePackManager();
        List<String> enabled = new ArrayList<>(client.options.resourcePacks);
        enabled.remove(PROFILE_ID);
        client.options.resourcePacks.clear();
        client.options.resourcePacks.addAll(enabled);
        client.options.refreshResourcePacks(manager);
        client.options.write();
        client.reloadResources();
        LOGGER.info("REDLINE Resource Pack disabled.");
    }
}
