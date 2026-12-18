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

    private static final String[] STYLE_NAMES = {
            "Soft Click", "Bright Pop", "Low Tick", "Sharp Ping",
            "Digital Tap", "Glass Ping", "Arcade Blip", "Classic Hit",
            "Apple Pay", "UwU Voice", "Metal Hit"
    };

    public static String getStyleName() {
        return STYLE_NAMES[Math.floorMod(RedlineConfig.hitSoundStyle, STYLE_NAMES.length)];
    }

    // Original synthesized sounds. The payment-style chime is an original two-note effect,
    // not a recording of Apple's proprietary Apple Pay sound.
    private static void synthesize(int variation) {
        double duration = variation == 8 ? 0.48 : variation == 9 ? 0.66 : variation == 10 ? 0.42 : 0.105;
        int samples = Math.max(1, (int) (RATE * duration));
        byte[] pcm = new byte[samples * 2];
        float volume = Math.max(0.0F, Math.min(1.0F, RedlineConfig.hitSoundVolume));
        for (int i = 0; i < samples; i++) {
            double t = i / RATE;
            double envelope = Math.pow(Math.max(0.0, 1.0 - (double) i / samples),
                    variation == 10 ? 1.25 : variation == 9 ? 1.05 : 2.0);
            double sample = soundSample(variation, t, duration) * envelope;
            short value = (short) Math.max(Short.MIN_VALUE, Math.min(Short.MAX_VALUE, sample * 10500.0 * volume));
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

    private static double soundSample(int variation, double t, double duration) {
        if (variation == 8) { // Apple Pay-inspired confirmation: two clean rising notes.
            double first = Math.sin(2.0 * Math.PI * 1318.5 * t)
                    + 0.22 * Math.sin(2.0 * Math.PI * 2637.0 * t);
            double secondTime = t - 0.16;
            double second = secondTime <= 0 ? 0 : Math.sin(2.0 * Math.PI * 1760.0 * secondTime)
                    + 0.18 * Math.sin(2.0 * Math.PI * 3520.0 * secondTime);
            double firstEnv = Math.exp(-Math.max(0, t) * 10.0);
            double secondEnv = secondTime <= 0 ? 0 : Math.exp(-secondTime * 7.0);
            return first * firstEnv * 0.42 + second * secondEnv * 0.58;
        }
        if (variation == 9) { // Stylized synthetic "uwu" vocal-like formant effect.
            double syllable = t < 0.31 ? t : t - 0.31;
            double pitch = t < 0.31 ? 500.0 - 95.0 * (t / 0.31)
                    : 405.0 + 115.0 * Math.min(1.0, syllable / 0.35);
            pitch += Math.sin(2.0 * Math.PI * 5.2 * t) * 5.0;
            double formantA = t < 0.31 ? 520.0 : 760.0;
            double formantB = t < 0.31 ? 1050.0 : 1450.0;
            double voice = 0.0;
            for (int h = 1; h <= 9; h++) {
                double f = pitch * h;
                double weight = 0.10 + 0.72 * Math.exp(-Math.pow((f - formantA) / 260.0, 2.0))
                        + 0.48 * Math.exp(-Math.pow((f - formantB) / 390.0, 2.0));
                voice += Math.sin(2.0 * Math.PI * f * t) * weight / h;
            }
            return voice * 0.34;
        }
        if (variation == 10) { // Short metallic strike with inharmonic ringing partials.
            double attack = Math.exp(-t * 72.0);
            double ring = Math.sin(2.0 * Math.PI * 1680.0 * t)
                    + 0.62 * Math.sin(2.0 * Math.PI * 2735.0 * t + 0.4)
                    + 0.38 * Math.sin(2.0 * Math.PI * 4210.0 * t + 1.1);
            double scrape = Math.sin(2.0 * Math.PI * 6170.0 * t) * attack * 0.22;
            return ring * 0.34 + scrape;
        }
        double[] base = {1040, 1320, 880, 1560, 1180, 760, 1440, 980};
        double frequency = base[Math.floorMod(variation, base.length)];
        double fundamental = Math.sin(2.0 * Math.PI * frequency * t);
        double overtone = Math.sin(2.0 * Math.PI * frequency * 1.48 * t) * 0.35;
        double transientPart = Math.sin(2.0 * Math.PI * frequency * 2.1 * t) * Math.exp(-t * 95.0) * 0.18;
        return fundamental + overtone + transientPart;
    }
}
