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

        CompletableFuture.runAsync(() -> downloadIfMissing(client.getResourcePackDir()))
                .whenComplete((ignored, error) -> client.execute(() -> {
                    if (error != null) {
                        STARTED.set(false);
                        LOGGER.error("Could not install REDLINE Resource Pack.", error);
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

    // Resource reloads are deferred until the title screen to avoid disconnects
    // during multiplayer login or while a world is running.
    private static void applyPendingChange(MinecraftClient client) {
        if (client == null || client.world != null || !(client.currentScreen instanceof TitleScreen)) return;
        if (deactivationPending) {
            deactivate(client);
            return;
        }
        if (activationPending) activate(client);
    }

    private static void downloadIfMissing(Path resourcePackDirectory) {
        try {
            Files.createDirectories(resourcePackDirectory);
            Path target = resourcePackDirectory.resolve(FILE_NAME);
            if (isValidPack(target)) return;
            Files.deleteIfExists(target);

            Path temporary = resourcePackDirectory.resolve(FILE_NAME + ".download");
            HttpURLConnection connection = (HttpURLConnection) URI.create(DOWNLOAD_URL).toURL().openConnection();
            connection.setInstanceFollowRedirects(true);
            connection.setConnectTimeout(15000);
            connection.setReadTimeout(30000);
            connection.setRequestProperty("User-Agent", "REDLINE-Client/1.1");
            connection.setRequestProperty("Accept", "application/octet-stream");
            try {
                int status = connection.getResponseCode();
                if (status != HttpURLConnection.HTTP_OK)
                    throw new IllegalStateException("Resource pack server returned HTTP " + status);
                if (connection.getContentLengthLong() > MAX_PACK_SIZE)
                    throw new IllegalStateException("Resource pack is too large.");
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
                if (zip.getEntry("assets/minecraft/textures/gui/title/background/panorama_" + i + ".png") == null)
                    return false;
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
            LOGGER.warn("REDLINE Resource Pack not registered yet; retrying on the next title-screen tick.");
            activationPending = true;
            return;
        }

        List<String> enabled = new ArrayList<>(client.options.resourcePacks);
        enabled.remove(PROFILE_ID);
        enabled.add(0, PROFILE_ID);
        client.options.resourcePacks.clear();
        client.options.resourcePacks.addAll(enabled);
        client.options.refreshResourcePacks(manager);
        client.options.write();
        activationPending = false;
        manager.scanPacks();
        client.reloadResources().whenComplete((unused, error) -> client.execute(() -> {
            if (error != null) {
                activationPending = true;
                LOGGER.error("REDLINE Resource Pack reload failed; retrying.", error);
            } else {
                RedlineConfig.resourcePackEnabled = true;
                RedlineConfig.save();
                LOGGER.info("REDLINE background and resource pack enabled.");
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
        client.reloadResources().whenComplete((unused, error) -> {
            if (error != null) LOGGER.error("Could not disable REDLINE Resource Pack.", error);
            else LOGGER.info("REDLINE Resource Pack disabled.");
        });
    }
}
