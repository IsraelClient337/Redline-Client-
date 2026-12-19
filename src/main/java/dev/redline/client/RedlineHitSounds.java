package dev.redline.client;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.sound.PositionedSoundInstance;
import net.minecraft.entity.LivingEntity;
import net.minecraft.sound.SoundEvent;
import net.minecraft.sound.SoundEvents;

import java.util.HashMap;
import java.util.Map;

/**
 * Reliable hit sounds backed by Minecraft's built-in sound registry.
 * Using vanilla SoundEvents avoids silent custom events when a generated
 * sounds.json or OGG resource is missing from a packaged client.
 */
public final class RedlineHitSounds {
    private static final Map<Integer, Float> LAST_HEALTH = new HashMap<>();
    private static long lastPlayedAt;

    private static final String[] STYLE_NAMES = {
            "Удар", "Крит", "Урон", "Наковальня", "Опыт",
            "Плинг", "Колокольчик", "Подбор предмета", "Аметист", "Размах"
    };

    // These sounds are shipped with Minecraft itself, so no external audio
    // files, resource-pack reload, or ffmpeg-generated assets are required.
    private static final SoundEvent[] SOUNDS = {
            SoundEvents.ENTITY_PLAYER_ATTACK_STRONG,
            SoundEvents.ENTITY_PLAYER_ATTACK_CRIT,
            SoundEvents.ENTITY_GENERIC_HURT,
            SoundEvents.BLOCK_ANVIL_LAND,
            SoundEvents.ENTITY_EXPERIENCE_ORB_PICKUP,
            SoundEvents.BLOCK_NOTE_BLOCK_PLING,
            SoundEvents.BLOCK_NOTE_BLOCK_BELL,
            SoundEvents.ENTITY_ITEM_PICKUP,
            SoundEvents.BLOCK_AMETHYST_BLOCK_CHIME,
            SoundEvents.ENTITY_PLAYER_ATTACK_SWEEP
    };

    private RedlineHitSounds() {}

    /** Kept as an initializer hook for compatibility with RedlineClient. */
    public static void register() {
        LAST_HEALTH.clear();
        lastPlayedAt = 0L;
    }

    public static void tick(MinecraftClient client) {
        if (client == null || client.player == null || client.world == null || !RedlineConfig.hitSounds) {
            LAST_HEALTH.clear();
            return;
        }

        for (LivingEntity entity : client.world.getEntitiesByClass(
                LivingEntity.class,
                client.player.getBoundingBox().expand(16.0),
                living -> living != client.player && !living.isRemoved())) {
            float health = entity.getHealth();
            Float previous = LAST_HEALTH.put(entity.getId(), health);
            if (previous != null && health < previous - 0.01F) {
                playSelected(client, false);
            }
        }

        if (LAST_HEALTH.size() > 512) LAST_HEALTH.clear();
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

        long now = System.nanoTime();
        if (!force && now - lastPlayedAt < 110_000_000L) return;
        lastPlayedAt = now;

        int index = Math.floorMod(RedlineConfig.hitSoundStyle, SOUNDS.length);
        float volume = Math.max(0.0F, Math.min(1.0F, RedlineConfig.hitSoundVolume));
        if (volume <= 0.0F) return;

        // master() plays through Minecraft's normal sound engine and respects
        // the user's master volume, unlike a separate Java audio device.
        SoundEvent sound = SOUNDS[index];
        float pitch = switch (index) {
            case 1 -> 1.12F;
            case 3 -> 0.88F;
            case 4, 5 -> 1.18F;
            case 8 -> 0.96F;
            default -> 1.0F;
        };
        client.getSoundManager().play(PositionedSoundInstance.master(sound, pitch, volume));
    }
}
