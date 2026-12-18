package dev.redline.client;

import net.fabricmc.loader.api.FabricLoader;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;

public final class RedlineRustEngine {
    private static final Logger LOGGER = LoggerFactory.getLogger("SKYLINE-RUST");
    private static final String RESOURCE = "/native/android-arm64/libredline_engine.so";
    private static volatile boolean loaded;
    private static volatile boolean attempted;
    private static volatile String unavailableReason = "Rust Engine ещё не запускался";

    private RedlineRustEngine() {}

    public static synchronized boolean load() {
        if (loaded) return true;
        if (attempted) return false;
        attempted = true;

        int javaFeature = getJavaFeatureVersion();
        if (javaFeature < 21) {
            unavailableReason = "Для SKYLINE Rust Engine требуется Java 21 или новее (обнаружена Java " + javaFeature + ").";
            LOGGER.info("Rust Engine unavailable: {}", unavailableReason);
            return false;
        }

        String os = System.getProperty("os.name", "").toLowerCase();
        String arch = System.getProperty("os.arch", "").toLowerCase();
        boolean android = isAndroidRuntime();
        boolean arm64 = arch.equals("aarch64") || arch.equals("arm64");
        if (!os.contains("linux") || !arm64 || !android) {
            unavailableReason = "Нужен Android ARM64. Переключать лаунчер в отдельный Java-режим не требуется.";
            LOGGER.info("Rust Engine unavailable: {} (os={}, arch={}, vm={}, vendor={})",
                    unavailableReason, os, arch, System.getProperty("java.vm.name", ""),
                    System.getProperty("java.vm.vendor", System.getProperty("java.vendor", "")));
            return false;
        }

        try (InputStream input = RedlineRustEngine.class.getResourceAsStream(RESOURCE)) {
            if (input == null) {
                unavailableReason = "В этой сборке нет ARM64-библиотеки Rust Engine.";
                LOGGER.warn("Rust Engine unavailable: {}", unavailableReason);
                return false;
            }
            Path directory = FabricLoader.getInstance().getConfigDir().resolve("redline/native");
            Files.createDirectories(directory);
            Path library = directory.resolve("libredline_engine.so");
            Files.copy(input, library, java.nio.file.StandardCopyOption.REPLACE_EXISTING);
            System.load(library.toAbsolutePath().toString());

            nativeCompute(0x5245444C494E45L, 64);
            loaded = true;
            unavailableReason = "";
            LOGGER.info("Rust Engine loaded successfully for Android ARM64 on Java {}", javaFeature);
            return true;
        } catch (IOException | LinkageError | SecurityException exception) {
            unavailableReason = "Не удалось загрузить Rust Engine: " + exception.getClass().getSimpleName()
                    + (exception.getMessage() == null ? "" : " — " + exception.getMessage());
            LOGGER.warn("Rust Engine unavailable: {}", unavailableReason, exception);
            return false;
        }
    }

    private static int getJavaFeatureVersion() {
        String version = System.getProperty("java.specification.version", "0");
        try {
            if (version.startsWith("1.")) return Integer.parseInt(version.substring(2));
            int separator = version.indexOf('.');
            return Integer.parseInt(separator >= 0 ? version.substring(0, separator) : version);
        } catch (NumberFormatException ignored) {
            return 0;
        }
    }

    private static boolean isAndroidRuntime() {
        // ART reports its VM as "Dalvik" on some launchers and "ART" on others.
        // The Android framework class is the most reliable signal when available.
        try {
            Class.forName("android.os.Build", false, RedlineRustEngine.class.getClassLoader());
            return true;
        } catch (ClassNotFoundException | LinkageError ignored) {
            // Fall back to runtime properties for unusual/custom Android launchers.
        }

        String vm = System.getProperty("java.vm.name", "").toLowerCase();
        String vmVendor = System.getProperty("java.vm.vendor", "").toLowerCase();
        String vendor = System.getProperty("java.vendor", "").toLowerCase();
        String runtime = System.getProperty("java.runtime.name", "").toLowerCase();
        return vm.contains("dalvik") || vm.contains("art")
                || vmVendor.contains("android") || vmVendor.contains("aosp")
                || vendor.contains("android") || vendor.contains("aosp")
                || runtime.contains("android");
    }

    public static boolean isLoaded() {
        return loaded;
    }

    public static String getUnavailableReason() {
        return unavailableReason;
    }

    public static boolean setEnabled(boolean enabled) {
        if (!enabled) {
            RedlineConfig.rustEngineEnabled = false;
            RedlineConfig.save();
            return true;
        }
        if (!load()) {
            RedlineConfig.rustEngineEnabled = false;
            RedlineConfig.save();
            return false;
        }
        RedlineConfig.rustEngineEnabled = true;
        RedlineConfig.save();
        return true;
    }

    public static long runDiagnostic(int iterations) {
        if (!loaded && !load()) throw new IllegalStateException("Rust Engine is unavailable");
        return nativeCompute(0x5245444C494E45L, iterations);
    }

    private static native long nativeCompute(long seed, int iterations);
}
