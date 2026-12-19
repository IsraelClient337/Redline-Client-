package dev.redline.client;

import net.minecraft.client.MinecraftClient;

/**
 * Bridge to the bundled Motion Blur X mod.
 * Its public configuration API is called reflectively so Israel Client does
 * not need to compile against the third-party implementation classes.
 */
public final class RedlineMotionBlur {
    private RedlineMotionBlur() {}

    public static void sync(boolean enabled) {
        try {
            apply(enabled);
        } catch (ReflectiveOperationException exception) {
            RedlineConfig.motionBlur = false;
            RedlineConfig.save();
        }
    }

    public static void setEnabled(MinecraftClient client, boolean enabled) {
        try {
            apply(enabled);
            RedlineConfig.motionBlur = enabled;
            RedlineConfig.save();
        } catch (ReflectiveOperationException exception) {
            RedlineConfig.motionBlur = false;
            RedlineConfig.save();
            System.err.println("[ISRAEL CLIENT] Motion Blur X could not be toggled: " + exception.getMessage());
        }
    }

    private static void apply(boolean enabled) throws ReflectiveOperationException {
        Class<?> config = Class.forName("seyit.motionblur.config.MotionBlurConfig");
        config.getMethod("setMotionBlurAmount", int.class).invoke(null, enabled ? 50 : 0);

        Class<?> renderer = Class.forName("seyit.motionblur.MotionBlurRenderer");
        renderer.getMethod("resetHistory").invoke(null);
    }
}
