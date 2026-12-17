package dev.redline.client;

import javax.sound.sampled.AudioFormat;
import javax.sound.sampled.AudioSystem;
import javax.sound.sampled.SourceDataLine;

public final class RedlineUiSound {
    private static final float RATE = 22050.0F;

    private RedlineUiSound() {}

    public static void play(boolean enabled) {
        Thread thread = new Thread(() -> synthesize(enabled), "REDLINE-UI-Sound");
        thread.setDaemon(true);
        thread.start();
    }

    private static void synthesize(boolean enabled) {
        float frequency = enabled ? 880.0F : 560.0F;
        int samples = enabled ? 1500 : 1100;
        byte[] pcm = new byte[samples * 2];
        for (int i = 0; i < samples; i++) {
            double time = i / RATE;
            double envelope = Math.min(1.0, i / 100.0) * Math.pow(1.0 - (double) i / samples, 2.2);
            double tone = Math.sin(2.0 * Math.PI * frequency * time)
                    + 0.22 * Math.sin(2.0 * Math.PI * frequency * 1.5 * time);
            short value = (short) (tone * envelope * 4200.0);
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
            // UI controls remain usable even when no system audio output is available.
        }
    }
}
