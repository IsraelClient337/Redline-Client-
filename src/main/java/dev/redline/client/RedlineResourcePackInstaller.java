package dev.redline.client;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.screen.TitleScreen;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.minecraft.resource.ResourcePackManager;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.InputStream;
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
    private static final Logger LOGGER = LoggerFactory.getLogger("CHINE_CLIENT");
    private static final String RESOURCE_PATH = "/assets/redline/REDLINE_Resource_Pack.zip";
    private static final String FILE_NAME = "Chine_Miku_Nakano.zip";
    private static final String PROFILE_ID = "file/" + FILE_NAME;
    private static final String LEGACY_FILE_NAME = "REDLINE_Resource_Pack.zip";
    private static final String LEGACY_PROFILE_ID = "file/" + LEGACY_FILE_NAME;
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
        CompletableFuture.runAsync(() -> installBundledPack(client.getResourcePackDir()))
                .whenComplete((ignored, error) -> client.execute(() -> {
                    if (error != null) {
                        STARTED.set(false);
                        LOGGER.error("Could not install bundled Miku Nakano resource pack.", error);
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
        if (deactivationPending) {
            deactivate(client);
            return;
        }
        if (activationPending) activate(client);
    }

    private static void installBundledPack(Path resourcePackDirectory) {
        try {
            Files.createDirectories(resourcePackDirectory);
            Path target = resourcePackDirectory.resolve(FILE_NAME);
            Path temporary = resourcePackDirectory.resolve(FILE_NAME + ".tmp");
            try (InputStream input = RedlineResourcePackInstaller.class.getResourceAsStream(RESOURCE_PATH)) {
                if (input == null) throw new IllegalStateException("Bundled Miku pack is missing from the Chine Client JAR.");
                Files.copy(input, temporary, StandardCopyOption.REPLACE_EXISTING);
            }
            if (Files.size(temporary) > MAX_PACK_SIZE || !isValidPack(temporary)) {
                Files.deleteIfExists(temporary);
                throw new IllegalStateException("Bundled Miku resource pack is invalid.");
            }
            try {
                Files.move(temporary, target, StandardCopyOption.REPLACE_EXISTING, StandardCopyOption.ATOMIC_MOVE);
            } catch (AtomicMoveNotSupportedException ignored) {
                Files.move(temporary, target, StandardCopyOption.REPLACE_EXISTING);
            }
            Files.deleteIfExists(resourcePackDirectory.resolve(LEGACY_FILE_NAME));
            LOGGER.info("Miku Nakano resource pack installed to {}", target);
        } catch (Exception exception) {
            throw new RuntimeException("Miku resource pack installation failed", exception);
        }
    }

    private static boolean isValidPack(Path path) {
        if (!Files.isRegularFile(path)) return false;
        try (ZipFile zip = new ZipFile(path.toFile())) {
            boolean hasAssets = zip.stream().anyMatch(entry -> !entry.isDirectory() && entry.getName().startsWith("assets/"));
            return zip.getEntry("pack.mcmeta") != null && hasAssets
                    && zip.getEntry("CHINE_CLIENT_ATTRIBUTION.txt") != null;
        } catch (Exception ignored) {
            return false;
        }
    }

    private static void activate(MinecraftClient client) {
        ResourcePackManager manager = client.getResourcePackManager();
        manager.scanPacks();
        if (!manager.hasProfile(PROFILE_ID)) {
            LOGGER.warn("Miku resource pack not registered yet; retrying on the next title-screen tick.");
            activationPending = true;
            return;
        }
        List<String> enabled = new ArrayList<>(client.options.resourcePacks);
        enabled.remove(PROFILE_ID);
        enabled.remove(LEGACY_PROFILE_ID);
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
                LOGGER.error("Miku resource pack reload failed; retrying.", error);
            } else {
                RedlineConfig.resourcePackEnabled = true;
                RedlineConfig.save();
                LOGGER.info("Miku Nakano + Anime Sky resource pack enabled.");
            }
            STARTED.set(false);
        }));
    }

    private static void deactivate(MinecraftClient client) {
        ResourcePackManager manager = client.getResourcePackManager();
        List<String> enabled = new ArrayList<>(client.options.resourcePacks);
        enabled.remove(PROFILE_ID);
        enabled.remove(LEGACY_PROFILE_ID);
        client.options.resourcePacks.clear();
        client.options.resourcePacks.addAll(enabled);
        client.options.refreshResourcePacks(manager);
        client.options.write();
        deactivationPending = false;
        client.reloadResources().whenComplete((unused, error) -> {
            if (error != null) LOGGER.error("Could not disable Miku resource pack.", error);
            else LOGGER.info("Miku resource pack disabled.");
        });
    }
}
