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

    public static boolean playerTrail = false;
    public static boolean jumpCircle = false;
    public static boolean jumpEffect = false;
    public static boolean motionBlur = false;
    public static boolean targetEsp = false;
    public static boolean tracers = false;
    public static boolean damageIndicator = false;
    public static boolean killEffect = false;
    public static boolean playerChams = false;
    public static boolean cpsCounter = false;
    public static boolean aimAssist = false;
    public static boolean triggerBot = false;
    public static boolean criticals = false;
    public static boolean autoWeapon = false;
    public static boolean autoTotem = false;
    public static boolean targetSelector = false;
    public static boolean comboCounter = false;
    public static boolean hitParticles = false;
    public static boolean step = false;
    public static boolean parkour = false;
    public static boolean inventoryMove = false;
    public static boolean speed = false;
    public static boolean elytraFly = false;
    public static boolean noSlow = false;
    public static boolean safeWalk = false;
    public static boolean autoJump = false;
    public static boolean jesus = false;
    public static boolean airJump = false;
    public static float speedMultiplier = 1.15F;
    public static boolean targetHud = false;
    public static boolean arrayList = false;
    public static boolean keystrokes = false;
    public static boolean cpsDisplay = false;
    public static boolean pingDisplay = false;
    public static boolean entityCulling = true;
    public static boolean playerOptimization = true;
    public static boolean particleLimiter = false;
    public static boolean dynamicFps = false;
    public static boolean lowGraphicsProfile = false;
    public static boolean fpsMonitor = false;
    public static boolean guiSearch = false;
    public static boolean guiThemes = false;
    public static boolean guiTransparency = false;
    public static boolean guiSmoothAnimations = true;
    public static int guiStyle = 0; // 0 Glass, 1 Solid, 2 Minimal
    public static int guiOpacity = 82;
    public static int guiCornerRadius = 8;
    public static boolean guiBoldFont = false;
    public static boolean guiTextShadow = true;
    public static int guiAccentColor = 0xFFFFC928;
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
    public static int killAuraCps = 100;
    public static float handOffsetX = 0.0F;
    public static float handOffsetY = 0.0F;
    public static float handOffsetZ = 0.0F;
    public static float handScale = 1.0F;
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
            playerTrail = readBoolean(json, "playerTrail", false);
            jumpCircle = readBoolean(json, "jumpCircle", false);
            jumpEffect = readBoolean(json, "jumpEffect", false);
            motionBlur = readBoolean(json, "motionBlur", false);
            targetEsp = readBoolean(json, "targetEsp", false);
            tracers = readBoolean(json, "tracers", false);
            damageIndicator = readBoolean(json, "damageIndicator", false);
            killEffect = readBoolean(json, "killEffect", false);
            playerChams = readBoolean(json, "playerChams", false);
            cpsCounter = readBoolean(json, "cpsCounter", false);
            aimAssist = readBoolean(json, "aimAssist", false);
            triggerBot = readBoolean(json, "triggerBot", false);
            criticals = readBoolean(json, "criticals", false);
            autoWeapon = readBoolean(json, "autoWeapon", false);
            autoTotem = readBoolean(json, "autoTotem", false);
            targetSelector = readBoolean(json, "targetSelector", false);
            comboCounter = readBoolean(json, "comboCounter", false);
            hitParticles = readBoolean(json, "hitParticles", false);
            step = readBoolean(json, "step", false);
            parkour = readBoolean(json, "parkour", false);
            inventoryMove = readBoolean(json, "inventoryMove", false);
            speed = readBoolean(json, "speed", false);
            elytraFly = readBoolean(json, "elytraFly", false);
            noSlow = readBoolean(json, "noSlow", false);
            safeWalk = readBoolean(json, "safeWalk", false);
            autoJump = readBoolean(json, "autoJump", false);
            jesus = readBoolean(json, "jesus", false);
            airJump = readBoolean(json, "airJump", false);
            if (json.has("speedMultiplier")) speedMultiplier = Math.max(1.05F, Math.min(1.50F, json.get("speedMultiplier").getAsFloat()));
            targetHud = readBoolean(json, "targetHud", false);
            arrayList = readBoolean(json, "arrayList", false);
            keystrokes = readBoolean(json, "keystrokes", false);
            cpsDisplay = readBoolean(json, "cpsDisplay", false);
            pingDisplay = readBoolean(json, "pingDisplay", false);
            entityCulling = readBoolean(json, "entityCulling", true);
            playerOptimization = readBoolean(json, "playerOptimization", true);
            particleLimiter = readBoolean(json, "particleLimiter", false);
            dynamicFps = readBoolean(json, "dynamicFps", false);
            lowGraphicsProfile = readBoolean(json, "lowGraphicsProfile", false);
            fpsMonitor = readBoolean(json, "fpsMonitor", false);
            guiSearch = readBoolean(json, "guiSearch", false);
            guiThemes = readBoolean(json, "guiThemes", false);
            guiTransparency = readBoolean(json, "guiTransparency", false);
            guiSmoothAnimations = readBoolean(json, "guiSmoothAnimations", true);
            if (json.has("guiStyle")) guiStyle = Math.max(0, Math.min(2, json.get("guiStyle").getAsInt()));
            if (json.has("guiOpacity")) guiOpacity = Math.max(35, Math.min(100, json.get("guiOpacity").getAsInt()));
            if (json.has("guiCornerRadius")) guiCornerRadius = Math.max(2, Math.min(18, json.get("guiCornerRadius").getAsInt()));
            guiBoldFont = readBoolean(json, "guiBoldFont", false);
            guiTextShadow = readBoolean(json, "guiTextShadow", true);
            if (json.has("guiAccentColor")) guiAccentColor = json.get("guiAccentColor").getAsInt();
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
            killAuraCps = 100;
            if (json.has("handOffsetX")) handOffsetX = Math.max(-1.5F, Math.min(1.5F, json.get("handOffsetX").getAsFloat()));
            if (json.has("handOffsetY")) handOffsetY = Math.max(-1.5F, Math.min(1.5F, json.get("handOffsetY").getAsFloat()));
            if (json.has("handOffsetZ")) handOffsetZ = Math.max(-0.5F, Math.min(0.5F, json.get("handOffsetZ").getAsFloat()));
            if (json.has("handScale")) handScale = Math.max(0.25F, Math.min(4.0F, json.get("handScale").getAsFloat()));
            playerEsp = readBoolean(json, "playerEsp", false);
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
            if (json.has("hitSoundStyle")) hitSoundStyle = Math.floorMod(json.get("hitSoundStyle").getAsInt(), 21);
            if (json.has("pixelSize")) pixelSize = Math.max(1, Math.min(8, json.get("pixelSize").getAsInt()));
            if (json.has("guiWidthPercent")) guiWidthPercent = Math.max(25, Math.min(95, json.get("guiWidthPercent").getAsInt()));
            if (json.has("guiHeightPercent")) guiHeightPercent = Math.max(25, Math.min(95, json.get("guiHeightPercent").getAsInt()));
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
        json.addProperty("playerTrail", playerTrail);
        json.addProperty("jumpCircle", jumpCircle);
        json.addProperty("jumpEffect", jumpEffect);
        json.addProperty("motionBlur", motionBlur);
        json.addProperty("targetEsp", targetEsp);
        json.addProperty("tracers", tracers);
        json.addProperty("damageIndicator", damageIndicator);
        json.addProperty("killEffect", killEffect);
        json.addProperty("playerChams", playerChams);
        json.addProperty("cpsCounter", cpsCounter);
        json.addProperty("aimAssist", aimAssist);
        json.addProperty("triggerBot", triggerBot);
        json.addProperty("criticals", criticals);
        json.addProperty("autoWeapon", autoWeapon);
        json.addProperty("autoTotem", autoTotem);
        json.addProperty("targetSelector", targetSelector);
        json.addProperty("comboCounter", comboCounter);
        json.addProperty("hitParticles", hitParticles);
        json.addProperty("step", step);
        json.addProperty("parkour", parkour);
        json.addProperty("inventoryMove", inventoryMove);
        json.addProperty("speed", speed);
        json.addProperty("elytraFly", elytraFly);
        json.addProperty("noSlow", noSlow);
        json.addProperty("safeWalk", safeWalk);
        json.addProperty("autoJump", autoJump);
        json.addProperty("jesus", jesus);
        json.addProperty("airJump", airJump);
        json.addProperty("speedMultiplier", speedMultiplier);
        json.addProperty("targetHud", targetHud);
        json.addProperty("arrayList", arrayList);
        json.addProperty("keystrokes", keystrokes);
        json.addProperty("cpsDisplay", cpsDisplay);
        json.addProperty("pingDisplay", pingDisplay);
        json.addProperty("entityCulling", entityCulling);
        json.addProperty("playerOptimization", playerOptimization);
        json.addProperty("particleLimiter", particleLimiter);
        json.addProperty("dynamicFps", dynamicFps);
        json.addProperty("lowGraphicsProfile", lowGraphicsProfile);
        json.addProperty("fpsMonitor", fpsMonitor);
        json.addProperty("guiSearch", guiSearch);
        json.addProperty("guiThemes", guiThemes);
        json.addProperty("guiTransparency", guiTransparency);
        json.addProperty("guiSmoothAnimations", guiSmoothAnimations);
        json.addProperty("guiStyle", guiStyle);
        json.addProperty("guiOpacity", guiOpacity);
        json.addProperty("guiCornerRadius", guiCornerRadius);
        json.addProperty("guiBoldFont", guiBoldFont);
        json.addProperty("guiTextShadow", guiTextShadow);
        json.addProperty("guiAccentColor", guiAccentColor);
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
        json.addProperty("killAuraCps", 100);
        json.addProperty("handOffsetX", handOffsetX);
        json.addProperty("handOffsetY", handOffsetY);
        json.addProperty("handOffsetZ", handOffsetZ);
        json.addProperty("handScale", handScale);
        json.addProperty("playerEsp", playerEsp);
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