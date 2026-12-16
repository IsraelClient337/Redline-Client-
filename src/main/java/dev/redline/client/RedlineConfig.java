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
    public static boolean projectileTrails = true;
    public static boolean particles = true;
    public static boolean compactHud = false;
    public static boolean menuMotion = true;
    public static boolean lowEffects = false;

    public static boolean handPositionEnabled = true;
    public static float rightX = 0.0F, rightY = 0.0F, rightZ = 0.0F, rightScale = 1.0F;
    public static float rightRotX = 0.0F, rightRotY = 0.0F, rightRotZ = 0.0F;
    public static float leftX = 0.0F, leftY = 0.0F, leftZ = 0.0F, leftScale = 1.0F;
    public static float leftRotX = 0.0F, leftRotY = 0.0F, leftRotZ = 0.0F;

    private RedlineConfig() {}

    public static void load() {
        if (!Files.isRegularFile(FILE)) return;
        try {
            JsonObject json = JsonParser.parseString(Files.readString(FILE, StandardCharsets.UTF_8)).getAsJsonObject();
            fps = readBoolean(json, "fps", true);
            coordinates = readBoolean(json, "coordinates", true);
            armor = readBoolean(json, "armor", true);
            projectileTrails = readBoolean(json, "projectileTrails", true);
            particles = readBoolean(json, "particles", true);
            compactHud = readBoolean(json, "compactHud", false);
            menuMotion = readBoolean(json, "menuMotion", true);
            lowEffects = readBoolean(json, "lowEffects", false);
            handPositionEnabled = readBoolean(json, "handPositionEnabled", true);
            rightX = readFloat(json, "rightX", 0); rightY = readFloat(json, "rightY", 0);
            rightZ = readFloat(json, "rightZ", 0); rightScale = readFloat(json, "rightScale", 1);
            rightRotX = readFloat(json, "rightRotX", 0); rightRotY = readFloat(json, "rightRotY", 0); rightRotZ = readFloat(json, "rightRotZ", 0);
            leftX = readFloat(json, "leftX", 0); leftY = readFloat(json, "leftY", 0);
            leftZ = readFloat(json, "leftZ", 0); leftScale = readFloat(json, "leftScale", 1);
            leftRotX = readFloat(json, "leftRotX", 0); leftRotY = readFloat(json, "leftRotY", 0); leftRotZ = readFloat(json, "leftRotZ", 0);
        } catch (Exception ignored) {
            // Keep safe defaults if the file is missing, malformed, or partially written.
        }
    }

    private static float readFloat(JsonObject json, String key, float fallback) {
        try { return json.has(key) ? json.get(key).getAsFloat() : fallback; }
        catch (Exception ignored) { return fallback; }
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
        json.addProperty("projectileTrails", projectileTrails);
        json.addProperty("particles", particles);
        json.addProperty("compactHud", compactHud);
        json.addProperty("menuMotion", menuMotion);
        json.addProperty("lowEffects", lowEffects);
        json.addProperty("handPositionEnabled", handPositionEnabled);
        json.addProperty("rightX", rightX); json.addProperty("rightY", rightY); json.addProperty("rightZ", rightZ); json.addProperty("rightScale", rightScale);
        json.addProperty("rightRotX", rightRotX); json.addProperty("rightRotY", rightRotY); json.addProperty("rightRotZ", rightRotZ);
        json.addProperty("leftX", leftX); json.addProperty("leftY", leftY); json.addProperty("leftZ", leftZ); json.addProperty("leftScale", leftScale);
        json.addProperty("leftRotX", leftRotX); json.addProperty("leftRotY", leftRotY); json.addProperty("leftRotZ", leftRotZ);
        try {
            Files.createDirectories(FILE.getParent());
            Files.writeString(FILE, GSON.toJson(json), StandardCharsets.UTF_8);
        } catch (IOException ignored) {
            // A config write failure must not crash the game.
        }
    }
}
