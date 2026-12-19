package dev.redline.client;

import net.minecraft.client.MinecraftClient;
import net.minecraft.entity.LivingEntity;
import net.minecraft.sound.SoundEvent;
import net.minecraft.util.Identifier;

import java.util.HashMap;
import java.util.Map;

/** Custom REDLINE hit sounds generated and packaged by the build. */
public final class RedlineHitSounds {
    private static final Map<Integer, Float> LAST_HEALTH = new HashMap<>();
    private static final Map<Integer, Integer> LAST_HURT_TIME = new HashMap<>();

    private static final String[] STYLE_NAMES = {
            "Apple Pay", "UwU", "Metal Hit", "Vine Boom", "Bruh",
            "Metal Pipe", "Windows Error", "Oof", "Discord", "Alarm"
    };

    private static final SoundEvent[] SOUNDS = {
            sound("apple_pay"), sound("uwu"), sound("metal_hit"), sound("vine_boom"),
            sound("bruh"), sound("metal_pipe"), sound("windows_error"), sound("oof"),
            sound("discord"), sound("alarm")
    };

    private static SoundEvent sound(String name) {
        return SoundEvent.of(Identifier.of("redlineclient", "hit." + name));
    }

    private RedlineHitSounds() {}

    public static void register() {
        LAST_HEALTH.clear();
        LAST_HURT_TIME.clear();
    }

    public static void tick(MinecraftClient client) {
        if (client == null || client.player == null || client.world == null || !RedlineConfig.hitSounds) {
            LAST_HEALTH.clear();
            LAST_HURT_TIME.clear();
            return;
        }

        for (LivingEntity entity : client.world.getEntitiesByClass(
                LivingEntity.class, client.player.getBoundingBox().expand(16.0),
                living -> living != client.player && !living.isRemoved())) {
            int id = entity.getId();
            float health = entity.getHealth();
            Float previousHealth = LAST_HEALTH.put(id, health);
            int hurtTime = entity.hurtTime;
            Integer previousHurtTime = LAST_HURT_TIME.put(id, hurtTime);

            // Play only on a fresh hurt-time edge or a confirmed health decrease.
            boolean tookHit = previousHurtTime != null && hurtTime > 0
                    && (previousHurtTime == 0 || hurtTime > previousHurtTime);
            boolean lostHealth = previousHealth != null && health < previousHealth - 0.01F;
            if (tookHit || lostHealth) playSelected(client, false);
        }

        if (LAST_HEALTH.size() > 512) {
            LAST_HEALTH.clear();
            LAST_HURT_TIME.clear();
        }
    }

    public static void playPreview() {
        playSelected(MinecraftClient.getInstance(), true);
    }

    public static String getStyleName() {
        return getStyleName(RedlineConfig.hitSoundStyle);
    }

    public static String getStyleName(int index) {
        return STYLE_NAMES[Math.floorMod(index, STYLE_NAMES.length)];
    }

    public static int getStyleCount() {
        return STYLE_NAMES.length;
    }

    private static void playSelected(MinecraftClient client, boolean force) {
        if (client == null || client.getSoundManager() == null) return;
        int index = Math.floorMod(RedlineConfig.hitSoundStyle, SOUNDS.length);
        float volume = Math.max(0.0F, Math.min(1.0F, RedlineConfig.hitSoundVolume));
        if (volume <= 0.0F) return;
        client.getSoundManager().play(net.minecraft.client.sound.PositionedSoundInstance.master(
                SOUNDS[index], 1.0F, volume));
    }
}
