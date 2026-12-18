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
    public static boolean redlineOptimization = false;
    public static boolean rustEngineEnabled = false;
    public static boolean killAura = false;
    public static boolean killAuraPlayers = true;
    public static boolean killAuraMobs = false;
    public static double killAuraRange = 4.2D;
    public static boolean playerEsp = false;
    public static boolean autoSprint = false;
    public static boolean noFall = false;
    public static boolean autoRespawn = false;
    public static boolean resourcePackEnabled = true;
    public static boolean hitSounds = true;
    public static float hitSoundVolume = 0.75F;
    public static int hitSoundStyle = 0;
    public static int pixelSize = 1;
    public static int guiWidthPercent = 50;
    public static int guiHeightPercent = 50;
    public static String savedParticlesMode = "ALL";
    public static boolean savedEntityShadows = true;
    public static double savedEntityDistance = 1.0;
    public static int watermarkX = -1;
    public static int watermarkY = -1;

    private RedlineConfig() {}

    public static void load() {
        if (!Files.isRegularFile(FILE)) return;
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
            redlineOptimization = readBoolean(json, "redlineOptimization", false);
            rustEngineEnabled = readBoolean(json, "rustEngineEnabled", false);
            killAura = readBoolean(json, "killAura", false);
            killAuraPlayers = readBoolean(json, "killAuraPlayers", true);
            killAuraMobs = readBoolean(json, "killAuraMobs", false);
            if (json.has("killAuraRange")) killAuraRange = Math.max(1.0D, Math.min(6.0D, json.get("killAuraRange").getAsDouble()));
            playerEsp = readBoolean(json, "playerEsp", false);
            autoSprint = readBoolean(json, "autoSprint", false);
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
            if (json.has("savedParticlesMode") && json.get("savedParticlesMode").isJsonPrimitive())
                savedParticlesMode = json.get("savedParticlesMode").getAsString();
            savedEntityShadows = readBoolean(json, "savedEntityShadows", true);
            if (json.has("savedEntityDistance") && json.get("savedEntityDistance").isJsonPrimitive())
                savedEntityDistance = json.get("savedEntityDistance").getAsDouble();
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
        json.addProperty("rustEngineEnabled", rustEngineEnabled);
        json.addProperty("killAura", killAura);
        json.addProperty("killAuraPlayers", killAuraPlayers);
        json.addProperty("killAuraMobs", killAuraMobs);
        json.addProperty("killAuraRange", killAuraRange);
        json.addProperty("playerEsp", playerEsp);
        json.addProperty("autoSprint", autoSprint);
        json.addProperty("noFall", noFall);
        json.addProperty("autoRespawn", autoRespawn);
        json.addProperty("resourcePackEnabled", resourcePackEnabled);
        json.addProperty("hitSounds", hitSounds);
        json.addProperty("hitSoundVolume", hitSoundVolume);
        json.addProperty("hitSoundStyle", hitSoundStyle);
        json.addProperty("pixelSize", pixelSize);
        json.addProperty("guiWidthPercent", guiWidthPercent);
        json.addProperty("guiHeightPercent", guiHeightPercent);
        json.addProperty("savedParticlesMode", savedParticlesMode);
        json.addProperty("savedEntityShadows", savedEntityShadows);
        json.addProperty("savedEntityDistance", savedEntityDistance);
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