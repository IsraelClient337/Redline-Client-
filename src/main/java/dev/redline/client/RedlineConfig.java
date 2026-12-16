package dev.redline.client;

import net.fabricmc.loader.api.FabricLoader;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Properties;

public final class RedlineConfig {
    private static final Path FILE = FabricLoader.getInstance().getConfigDir().resolve("redline-client.properties");
    public static boolean fps = true, coordinates = true, armor = true, projectileTrails = true;
    public static boolean particles = true, compactHud = false, menuMotion = true, lowEffects = false;

    private RedlineConfig() {}

    public static void load() {
        if (!Files.exists(FILE)) return;
        Properties p = new Properties();
        try (InputStream in = Files.newInputStream(FILE)) {
            p.load(in);
            fps = Boolean.parseBoolean(p.getProperty("fps", "true"));
            coordinates = Boolean.parseBoolean(p.getProperty("coordinates", "true"));
            armor = Boolean.parseBoolean(p.getProperty("armor", "true"));
            projectileTrails = Boolean.parseBoolean(p.getProperty("projectileTrails", "true"));
            particles = Boolean.parseBoolean(p.getProperty("particles", "true"));
            compactHud = Boolean.parseBoolean(p.getProperty("compactHud", "false"));
            menuMotion = Boolean.parseBoolean(p.getProperty("menuMotion", "true"));
            lowEffects = Boolean.parseBoolean(p.getProperty("lowEffects", "false"));
        } catch (IOException ignored) {}
    }

    public static void save() {
        Properties p = new Properties();
        p.setProperty("fps", Boolean.toString(fps));
        p.setProperty("coordinates", Boolean.toString(coordinates));
        p.setProperty("armor", Boolean.toString(armor));
        p.setProperty("projectileTrails", Boolean.toString(projectileTrails));
        p.setProperty("particles", Boolean.toString(particles));
        p.setProperty("compactHud", Boolean.toString(compactHud));
        p.setProperty("menuMotion", Boolean.toString(menuMotion));
        p.setProperty("lowEffects", Boolean.toString(lowEffects));
        try {
            Files.createDirectories(FILE.getParent());
            try (OutputStream out = Files.newOutputStream(FILE)) {
                p.store(out, "REDLINE Client settings");
            }
        } catch (IOException ignored) {}
    }
}
