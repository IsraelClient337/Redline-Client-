package dev.redline.client;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.sound.PositionedSoundInstance;
import net.minecraft.entity.LivingEntity;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.sound.SoundEvent;
import net.minecraft.util.Identifier;

import java.util.HashMap;
import java.util.Map;

public final class RedlineHitSounds {
    private static final Map<Integer, Float> LAST_HEALTH = new HashMap<>();
    private static long lastPlayedAt;

    private static final String[] STYLE_NAMES = {
            "Apple Pay", "Звук UwU", "Удар по металлу", "Vine Boom", "Bruh",
            "Металлическая труба", "Ошибка Windows", "Oof", "Сигнал Discord", "Тревога"
    };

    private static final String[] SOUND_IDS = {
            "apple_pay", "uwu", "metal_hit", "vine_boom", "bruh",
            "metal_pipe", "windows_error", "oof", "discord", "alarm"
    };

    private static final SoundEvent[] SOUNDS = new SoundEvent[SOUND_IDS.length];

    private RedlineHitSounds() {}

    public static void register() {
        for (int i = 0; i < SOUND_IDS.length; i++) {
            Identifier id = Identifier.of("redlineclient", "hit." + SOUND_IDS[i]);
            SOUNDS[i] = Registry.register(Registries.SOUND_EVENT, id, SoundEvent.of(id));
        }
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
        if (volume <= 0.0F || SOUNDS[index] == null) return;
        client.getSoundManager().play(PositionedSoundInstance.master(SOUNDS[index], 1.0F, volume));
    }
}
