package dev.redline.client;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.sound.PositionedSoundInstance;
import net.minecraft.entity.LivingEntity;
import net.minecraft.sound.SoundEvent;
import net.minecraft.sound.SoundEvents;

import java.util.HashMap;
import java.util.Map;

public final class RedlineHitSounds {
    private static final Map<Integer, Float> LAST_HEALTH = new HashMap<>();
    private static long lastPlayedAt;

    private static final String[] STYLE_NAMES = {
            "Apple Pay", "Звук UwU", "Удар по металлу", "Vine Boom", "Bruh",
            "Металлическая труба", "Ошибка Windows", "Oof", "Сигнал Discord", "Тревога"
    };

    private static final SoundEvent[] SOUNDS = {
            SoundEvents.BLOCK_AMETHYST_BLOCK_CHIME,
            SoundEvents.BLOCK_AMETHYST_BLOCK_CHIME,
            SoundEvents.BLOCK_ANVIL_LAND,
            SoundEvents.ENTITY_WARDEN_HEARTBEAT,
            SoundEvents.ENTITY_VILLAGER_NO,
            SoundEvents.BLOCK_ANVIL_LAND,
            SoundEvents.ENTITY_VILLAGER_NO,
            SoundEvents.ENTITY_PLAYER_HURT,
            SoundEvents.ENTITY_EXPERIENCE_ORB_PICKUP,
            SoundEvents.ENTITY_ENDER_DRAGON_GROWL
    };

    private RedlineHitSounds() {}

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
                playRandom(client, false);
            }
        }
        if (LAST_HEALTH.size() > 512) LAST_HEALTH.clear();
    }

    public static void playPreview() {
        playRandom(MinecraftClient.getInstance(), true);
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

    private static void playRandom(MinecraftClient client, boolean force) {
        if (client == null || client.getSoundManager() == null) return;
        long now = System.nanoTime();
        if (!force && now - lastPlayedAt < 110_000_000L) return;
        lastPlayedAt = now;

        int index = Math.floorMod(RedlineConfig.hitSoundStyle, SOUNDS.length);
        float volume = Math.max(0.0F, Math.min(1.0F, RedlineConfig.hitSoundVolume));
        if (volume <= 0.0F) return;
        float pitch = switch (index) {
            case 0 -> 1.35F;
            case 1 -> 1.65F;
            case 2, 5 -> 0.82F;
            case 3, 9 -> 0.65F;
            case 4, 6, 7 -> 0.9F;
            default -> 1.2F;
        };
        client.getSoundManager().play(PositionedSoundInstance.ui(SOUNDS[index], pitch, volume));
    }
}
