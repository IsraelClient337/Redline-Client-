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
        int variation = Math.floorMod(RedlineConfig.hitSoundStyle, 10);
        Thread thread = new Thread(() -> synthesize(variation), "REDLINE-Hit-Sound");
        thread.setDaemon(true);
        thread.start();
    }

    // Ten original synthesized meme-style effects. No downloaded or copyrighted recordings.
    private static final String[] STYLE_NAMES = {
            "Apple Pay", "UwU Voice", "Metal Hit", "Vine Boom", "Bruh",
            "Metal Pipe", "Windows XP Error", "Roblox Oof", "Discord Ping", "Among Us Alarm"
    };

    public static String getStyleName() {
        return STYLE_NAMES[Math.floorMod(RedlineConfig.hitSoundStyle, STYLE_NAMES.length)];
    }

    private static void synthesize(int variation) {
        double duration = switch (variation) {
            case 0 -> 0.50; case 1 -> 0.68; case 2 -> 0.44; case 3 -> 0.62;
            case 4 -> 0.72; case 5 -> 0.55; case 6 -> 0.48; case 7 -> 0.34;
            case 8 -> 0.38; default -> 0.82;
        };
        int samples = Math.max(1, (int) (RATE * duration));
        byte[] pcm = new byte[samples * 2];
        float volume = Math.max(0.0F, Math.min(1.0F, RedlineConfig.hitSoundVolume));
        for (int i = 0; i < samples; i++) {
            double t = i / RATE;
            double envelope = switch (variation) {
                case 1, 4, 9 -> Math.pow(Math.max(0.0, 1.0 - t / duration), 0.7);
                case 3 -> Math.exp(-t * 4.5);
                case 5 -> Math.exp(-t * 5.0);
                default -> Math.pow(Math.max(0.0, 1.0 - t / duration), 1.8);
            };
            double sample = soundSample(variation, t) * envelope;
            short value = (short) Math.max(Short.MIN_VALUE, Math.min(Short.MAX_VALUE, sample * 11500.0 * volume));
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

    private static double tone(double frequency, double t) {
        return Math.sin(2.0 * Math.PI * frequency * t);
    }

    private static double soundSample(int variation, double t) {
        switch (variation) {
            case 0: { // Original two-note payment confirmation chime.
                double t2 = t - 0.17;
                return tone(1320, t) * Math.exp(-t * 9) * 0.65
                        + (t2 > 0 ? tone(1760, t2) * Math.exp(-t2 * 7) * 0.85 : 0);
            }
            case 1: { // Synthesized cute "uwu"-like formant voice, not a voice recording.
                double pitch = t < 0.32 ? 505 - 115 * (t / 0.32) : 390 + 125 * Math.min(1, (t - 0.32) / 0.36);
                pitch += Math.sin(2 * Math.PI * 5.0 * t) * 5;
                double voice = 0;
                for (int h = 1; h <= 10; h++) {
                    double f = pitch * h;
                    double formants = 0.12 + 0.8 * Math.exp(-Math.pow((f - 650) / 300, 2))
                            + 0.55 * Math.exp(-Math.pow((f - 1250) / 420, 2));
                    voice += tone(f, t) * formants / h;
                }
                return voice * 0.42;
            }
            case 2: // Bright metallic strike with several inharmonic ringing partials.
                return (tone(1680, t) + 0.62 * tone(2735, t + 0.00002)
                        + 0.38 * tone(4210, t + 0.00004)) * 0.35
                        + tone(6170, t) * Math.exp(-t * 72) * 0.2;
            case 3: { // Original bass-drop impact in the spirit of Vine Boom.
                double thump = tone(58 + 28 * Math.exp(-t * 9), t);
                double sub = tone(42, t) * 0.9;
                double crack = (tone(115, t) + tone(173, t)) * Math.exp(-t * 24) * 0.55;
                return (thump + sub) * 0.72 + crack;
            }
            case 4: { // Low descending comedic "bruh"-style synth.
                double f = 185 * Math.pow(0.48, Math.min(1, t / 0.68));
                return (tone(f, t) + 0.42 * tone(f * 2.01, t)) * 0.6;
            }
            case 5: { // Sharp hollow metal-pipe clang.
                double hit = Math.exp(-t * 10);
                return hit * (tone(920, t) * 0.8 + tone(1460, t) * 0.65
                        + tone(2380, t) * 0.42 + tone(3920, t) * 0.2);
            }
            case 6: { // Short two-tone computer error alert.
                double f = t < 0.19 ? 440 : 330;
                double gate = t < 0.19 || t > 0.25 ? 1 : 0;
                return gate * (tone(f, t) + 0.35 * tone(f * 1.5, t)) * 0.6;
            }
            case 7: { // Bouncy low-pitched game-like "oof" effect.
                double f = 250 - 115 * Math.min(1, t / 0.34);
                return (tone(f, t) + 0.5 * tone(f * 1.8, t)) * 0.7;
            }
            case 8: { // Three-note friendly notification.
                double t2 = t - 0.105, t3 = t - 0.205;
                return tone(1046, t) * Math.exp(-t * 15) * 0.65
                        + (t2 > 0 ? tone(1318, t2) * Math.exp(-t2 * 15) * 0.55 : 0)
                        + (t3 > 0 ? tone(1568, t3) * Math.exp(-t3 * 13) * 0.5 : 0);
            }
            default: { // Rising emergency-alarm motif with a pulsing siren finish.
                double f = t < 0.36 ? 620 : 820;
                double pulse = 0.55 + 0.45 * Math.sin(2 * Math.PI * 8 * t);
                return (tone(f, t) + 0.55 * tone(f * 1.5, t)) * pulse * 0.65;
            }
        }
    }
}
