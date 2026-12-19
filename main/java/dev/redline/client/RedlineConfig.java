package dev.redline.client;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import net.fabricmc.loader.api.FabricLoader;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;

public final class RedlineConfig {
    private static final Path FILE = FabricLoader.getInstance().getConfigDir().resolve("redline-client.json");
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();

    public static boolean fps = true;
    public static boolean coordinates = true;
    public static boolean armor = true;
    public static boolean pingHud = false;
    public static boolean directionHud = false;
    public static boolean speedHud = false;
    public static boolean biomeHud = false;
    public static boolean worldTimeHud = false;
    public static boolean projectileTrails = true;
    public static boolean chinaHat = false;
    public static boolean particles = true;
    public static boolean compactHud = false;
    public static boolean menuMotion = true;
    public static boolean lowEffects = false;
    public static boolean redlineOptimization = true;
    private static boolean optimizationDefaultMigrated = false;
    public static boolean killAura = false;
    public static boolean playerEsp = false;
    public static boolean xray = false;
    public static boolean fulbright = false;
    public static boolean playerHitboxes = false;
    public static boolean autoSprint = false;
    public static boolean spider = false;
    public static float spiderSpeed = 0.20F;
    public static boolean noFall = false;
    public static boolean autoRespawn = false;
    public static boolean resourcePackEnabled = true;
    public static boolean hitSounds = true;
    public static float hitSoundVolume = 0.75F;
    public static int hitSoundStyle = 0;
    public static int pixelSize = 1;
    public static int guiWidthPercent = 50;
    public static int guiHeightPercent = 70;
    public static boolean clickGuiBackground = false;
    public static int guiX = -1;
    public static int guiY = -1;
    public static String savedParticlesMode = "ALL";
    public static boolean savedEntityShadows = true;
    public static double savedEntityDistance = 1.0;
    public static int savedViewDistance = 12;
    public static int savedSimulationDistance = 8;
    public static int savedBiomeBlendRadius = 2;
    public static String savedCloudRenderMode = "FANCY";
    public static int watermarkX = -1;
    public static int watermarkY = -1;

    private RedlineConfig() {}

    public static void load() {
        if (!Files.isRegularFile(FILE)) {
            redlineOptimization = true;
            optimizationDefaultMigrated = true;
            return;
        }
        try {
            JsonObject json = JsonParser.parseString(Files.readString(FILE, StandardCharsets.UTF_8)).getAsJsonObject();
            fps = readBoolean(json, "fps", true);
            coordinates = readBoolean(json, "coordinates", true);
            armor = readBoolean(json, "armor", true);
            pingHud = readBoolean(json, "pingHud", false);
            directionHud = readBoolean(json, "directionHud", false);
            speedHud = readBoolean(json, "speedHud", false);
            biomeHud = readBoolean(json, "biomeHud", false);
            worldTimeHud = readBoolean(json, "worldTimeHud", false);
            projectileTrails = readBoolean(json, "projectileTrails", true);
            chinaHat = readBoolean(json, "chinaHat", false);
            particles = readBoolean(json, "particles", true);
            compactHud = readBoolean(json, "compactHud", false);
            menuMotion = readBoolean(json, "menuMotion", true);
            lowEffects = readBoolean(json, "lowEffects", false);
            redlineOptimization = readBoolean(json, "redlineOptimization", true);
            // Older configs stored false as the old default; migrate them to the new enabled-by-default profile once.
            if (!readBoolean(json, "optimizationDefaultMigrated", false)) redlineOptimization = true;
            optimizationDefaultMigrated = true;
            killAura = readBoolean(json, "killAura", false);
            playerEsp = false;
            xray = readBoolean(json, "xray", false);
            fulbright = readBoolean(json, "fulbright", false);
            playerHitboxes = readBoolean(json, "playerHitboxes", false);
            autoSprint = readBoolean(json, "autoSprint", false);
            spider = readBoolean(json, "spider", false);
            if (json.has("spiderSpeed")) spiderSpeed = Math.max(0.08F, Math.min(0.42F, json.get("spiderSpeed").getAsFloat()));
            noFall = readBoolean(json, "noFall", false);
            autoRespawn = readBoolean(json, "autoRespawn", false);
            resourcePackEnabled = readBoolean(json, "resourcePackEnabled", true);
            hitSounds = readBoolean(json, "hitSounds", true);
            if (json.has("hitSoundVolume") && json.get("hitSoundVolume").isJsonPrimitive())
                hitSoundVolume = Math.max(0.0F, Math.min(1.0F, json.get("hitSoundVolume").getAsFloat()));
            if (json.has("hitSoundStyle")) hitSoundStyle = Math.floorMod(json.get("hitSoundStyle").getAsInt(), 10);
            if (json.has("pixelSize")) pixelSize = Math.max(1, Math.min(8, json.get("pixelSize").getAsInt()));
            if (json.has("guiWidthPercent")) guiWidthPercent = Math.max(25, Math.min(95, json.get("guiWidthPercent").getAsInt()));
            if (json.has("guiHeightPercent")) guiHeightPercent = Math.max(25, Math.min(95, json.get("guiHeightPercent").getAsInt()));
            clickGuiBackground = readBoolean(json, "clickGuiBackground", false);
            if (json.has("guiX")) guiX = json.get("guiX").getAsInt();
            if (json.has("guiY")) guiY = json.get("guiY").getAsInt();
            if (json.has("savedParticlesMode") && json.get("savedParticlesMode").isJsonPrimitive())
                savedParticlesMode = json.get("savedParticlesMode").getAsString();
            savedEntityShadows = readBoolean(json, "savedEntityShadows", true);
            if (json.has("savedEntityDistance") && json.get("savedEntityDistance").isJsonPrimitive())
                savedEntityDistance = json.get("savedEntityDistance").getAsDouble();
            if (json.has("savedViewDistance")) savedViewDistance = Math.max(2, json.get("savedViewDistance").getAsInt());
            if (json.has("savedSimulationDistance")) savedSimulationDistance = Math.max(2, json.get("savedSimulationDistance").getAsInt());
            if (json.has("savedBiomeBlendRadius")) savedBiomeBlendRadius = Math.max(0, json.get("savedBiomeBlendRadius").getAsInt());
            if (json.has("savedCloudRenderMode") && json.get("savedCloudRenderMode").isJsonPrimitive())
                savedCloudRenderMode = json.get("savedCloudRenderMode").getAsString();
            if (json.has("watermarkX")) watermarkX = json.get("watermarkX").getAsInt();
            if (json.has("watermarkY")) watermarkY = json.get("watermarkY").getAsInt();
        } catch (Exception ignored) {
            // Keep safe defaults if the file is missing, malformed, or partially written.
        }
    }

    private static boolean readBoolean(JsonObject json, String key, boolean fallback) {
        return json.has(key) && json.get(key).isJsonPrimitive()
                && json.get(key).getAsJsonPrimitive().isBoolean()
                ? json.get(key).getAsBoolean() : fallback;
    }

    public static void save() {
        JsonObject json = new JsonObject();
        json.addProperty("fps", fps);
        json.addProperty("coordinates", coordinates);
        json.addProperty("armor", armor);
        json.addProperty("pingHud", pingHud);
        json.addProperty("directionHud", directionHud);
        json.addProperty("speedHud", speedHud);
        json.addProperty("biomeHud", biomeHud);
        json.addProperty("worldTimeHud", worldTimeHud);
        json.addProperty("projectileTrails", projectileTrails);
        json.addProperty("chinaHat", chinaHat);
        json.addProperty("particles", particles);
        json.addProperty("compactHud", compactHud);
        json.addProperty("menuMotion", menuMotion);
        json.addProperty("lowEffects", lowEffects);
        json.addProperty("redlineOptimization", redlineOptimization);
        json.addProperty("optimizationDefaultMigrated", optimizationDefaultMigrated);
        json.addProperty("killAura", killAura);
        json.addProperty("playerEsp", false);
        json.addProperty("xray", xray);
        json.addProperty("fulbright", fulbright);
        json.addProperty("playerHitboxes", playerHitboxes);
        json.addProperty("autoSprint", autoSprint);
        json.addProperty("spider", spider);
        json.addProperty("spiderSpeed", spiderSpeed);
        json.addProperty("noFall", noFall);
        json.addProperty("autoRespawn", autoRespawn);
        json.addProperty("resourcePackEnabled", resourcePackEnabled);
        json.addProperty("hitSounds", hitSounds);
        json.addProperty("hitSoundVolume", hitSoundVolume);
        json.addProperty("hitSoundStyle", hitSoundStyle);
        json.addProperty("pixelSize", pixelSize);
        json.addProperty("guiWidthPercent", guiWidthPercent);
        json.addProperty("guiHeightPercent", guiHeightPercent);
        json.addProperty("clickGuiBackground", clickGuiBackground);
        json.addProperty("guiX", guiX);
        json.addProperty("guiY", guiY);
        json.addProperty("savedParticlesMode", savedParticlesMode);
        json.addProperty("savedEntityShadows", savedEntityShadows);
        json.addProperty("savedEntityDistance", savedEntityDistance);
        json.addProperty("savedViewDistance", savedViewDistance);
        json.addProperty("savedSimulationDistance", savedSimulationDistance);
        json.addProperty("savedBiomeBlendRadius", savedBiomeBlendRadius);
        json.addProperty("savedCloudRenderMode", savedCloudRenderMode);
        json.addProperty("watermarkX", watermarkX);
        json.addProperty("watermarkY", watermarkY);
        try {
            Files.createDirectories(FILE.getParent());
            Files.writeString(FILE, GSON.toJson(json), StandardCharsets.UTF_8);
        } catch (IOException ignored) {
            // A config write failure must not crash the game.
        }
    }
}