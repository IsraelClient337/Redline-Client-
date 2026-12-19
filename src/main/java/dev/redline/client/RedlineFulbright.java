package dev.redline.client;

import net.minecraft.client.MinecraftClient;

/** Client-side fullbright toggle. Restores the exact gamma value captured on enable. */
public final class RedlineFulbright {
    private static final double FULLBRIGHT_GAMMA = 16.0D;
    private static Double previousGamma;
    private static boolean applied;

    private RedlineFulbright() {}

    public static void setEnabled(MinecraftClient client, boolean enabled) {
        if (client == null || client.options == null) return;
        if (enabled && !RedlineConfig.fulbright) {
            previousGamma = client.options.getGamma().getValue();
        }
        RedlineConfig.fulbright = enabled;
        apply(client);
        RedlineConfig.save();
    }

    public static void sync(MinecraftClient client) {
        if (client == null || client.options == null) return;
        if (RedlineConfig.fulbright && previousGamma == null) {
            previousGamma = client.options.getGamma().getValue();
        }
        apply(client);
    }

    private static void apply(MinecraftClient client) {
        if (RedlineConfig.fulbright) {
            client.options.getGamma().setValue(FULLBRIGHT_GAMMA);
            applied = true;
        } else if (applied && previousGamma != null) {
            client.options.getGamma().setValue(previousGamma);
            previousGamma = null;
            applied = false;
            client.options.write();
        }
    }
}
