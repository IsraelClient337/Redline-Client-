package dev.redline.client;

import net.minecraft.client.MinecraftClient;
import net.minecraft.entity.LivingEntity;

import javax.sound.sampled.AudioFormat;
import javax.sound.sampled.AudioSystem;
import javax.sound.sampled.SourceDataLine;
import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.ThreadLocalRandom;

public final class RedlineHitSounds {
    private static final float RATE = 24000.0F;
    private static final Map<Integer, Float> LAST_HEALTH = new HashMap<>();
    private static long lastPlayedAt;

    private RedlineHitSounds() {}

    public static void tick(MinecraftClient client) {
        if (client == null || client.player == null || client.world == null) {
            LAST_HEALTH.clear();
            return;
        }
        if (!RedlineConfig.hitSounds) {
            LAST_HEALTH.clear();
            return;
        }
        for (LivingEntity entity : client.world.getEntitiesByClass(LivingEntity.class,
                client.player.getBoundingBox().expand(16.0), living -> living != client.player && !living.isRemoved())) {
            float health = entity.getHealth();
            Float previous = LAST_HEALTH.put(entity.getId(), health);
            if (previous != null && health < previous - 0.01F) playRandom();
        }
        if (LAST_HEALTH.size() > 512) LAST_HEALTH.clear();
    }

    public static void playPreview() { playRandom(); }

    private static void playRandom() {
        long now = System.nanoTime();
        if (now - lastPlayedAt < 75_000_000L) return;
        lastPlayedAt = now;
        int variation = Math.floorMod(RedlineConfig.hitSoundStyle, 8);
        Thread thread = new Thread(() -> synthesize(variation), "REDLINE-Hit-Sound");
        thread.setDaemon(true);
        thread.start();
    }

    // Eight selectable, original hitmarker variations; no external audio files or runtime downloads.
    private static void synthesize(int variation) {
        double[] base = {1040, 1320, 880, 1560, 1180, 760, 1440, 980};
        double frequency = base[variation];
        int samples = 2300 + (variation % 3) * 250;
        byte[] pcm = new byte[samples * 2];
        for (int i = 0; i < samples; i++) {
            double t = i / RATE;
            double envelope = Math.pow(1.0 - (double) i / samples, variation % 2 == 0 ? 2.6 : 1.7);
            double fundamental = Math.sin(2.0 * Math.PI * frequency * t);
            double overtone = Math.sin(2.0 * Math.PI * frequency * (1.48 + variation * 0.025) * t) * 0.35;
            double transientPart = Math.sin(2.0 * Math.PI * (frequency * 2.1) * t) * Math.exp(-t * 95.0) * 0.18;
            short value = (short) Math.max(Short.MIN_VALUE, Math.min(Short.MAX_VALUE,
                    (fundamental + overtone + transientPart) * envelope * 6500.0 * Math.max(0.0F, Math.min(1.0F, RedlineConfig.hitSoundVolume))));
            pcm[i * 2] = (byte) (value & 0xff);
            pcm[i * 2 + 1] = (byte) ((value >>> 8) & 0xff);
        }
        try {
            AudioFormat format = new AudioFormat(RATE, 16, 1, true, false);
            try (SourceDataLine line = AudioSystem.getSourceDataLine(format)) {
                line.open(format, pcm.length);
                line.start();
                line.write(pcm, 0, pcm.length);
                line.drain();
            }
        } catch (Exception ignored) {
            // Missing audio output must never interrupt gameplay.
        }
    }
}
