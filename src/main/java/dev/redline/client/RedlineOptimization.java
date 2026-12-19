package dev.redline.client;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.option.CloudRenderMode;
import net.minecraft.particle.ParticlesMode;

public final class RedlineOptimization {
    private static boolean startupApplied;

    private RedlineOptimization() {}

    public static void applyOnStartup(MinecraftClient client) {
        if (startupApplied || client == null || client.options == null) return;
        startupApplied = true;
        if (RedlineConfig.redlineOptimization || RedlineConfig.playerOptimization) {
            // Capture the user's real settings before applying either optimization.
            captureSettings(client);
            RedlineConfig.save();
            if (RedlineConfig.redlineOptimization) applyEnabled(client);
            else applyPlayerOptimization(client);
        }
    }

    public static void setParticleLimiter(MinecraftClient client, boolean enabled) {
        if (client == null || client.options == null) return;
        if (enabled && !RedlineConfig.redlineOptimization && !RedlineConfig.particleLimiter) {
            RedlineConfig.savedParticlesMode = client.options.getParticles().getValue().name();
        }
        RedlineConfig.particleLimiter = enabled;
        if (enabled || RedlineConfig.redlineOptimization) {
            client.options.getParticles().setValue(ParticlesMode.MINIMAL);
        } else {
            try {
                client.options.getParticles().setValue(ParticlesMode.valueOf(RedlineConfig.savedParticlesMode));
            } catch (IllegalArgumentException ignored) {
                client.options.getParticles().setValue(ParticlesMode.ALL);
            }
        }
        client.options.write();
        RedlineConfig.save();
    }

    public static void setEnabled(MinecraftClient client, boolean enabled) {
        if (client == null || client.options == null) return;
        if (enabled && !RedlineConfig.redlineOptimization && !RedlineConfig.playerOptimization) {
            captureSettings(client);
        }
        RedlineConfig.redlineOptimization = enabled;
        RedlineConfig.lowGraphicsProfile = enabled;
        if (enabled) applyEnabled(client);
        else restore(client);
        RedlineConfig.save();
    }

    /**
     * Reduces the vanilla entity render-distance multiplier. This includes players
     * (and other entities) because Minecraft exposes one shared entity-distance
     * setting rather than a player-only slider. It does not alter entity tracking,
     * hitboxes, or combat range.
     */
    public static void setPlayerOptimization(MinecraftClient client, boolean enabled) {
        if (client == null || client.options == null) return;
        if (enabled && !RedlineConfig.redlineOptimization && !RedlineConfig.playerOptimization) {
            captureSettings(client);
        }
        RedlineConfig.playerOptimization = enabled;
        if (RedlineConfig.redlineOptimization) {
            applyEnabled(client);
        } else if (enabled) {
            applyPlayerOptimization(client);
        } else {
            client.options.getEntityDistanceScaling().setValue(
                    Math.max(0.5, Math.min(10.0, RedlineConfig.savedEntityDistance)));
            client.options.write();
        }
        RedlineConfig.save();
    }

    private static void applyPlayerOptimization(MinecraftClient client) {
        // 0.35 lowers the cost of rendering distant player/entity models while
        // keeping nearby players visible. Vanilla applies this multiplier globally.
        client.options.getEntityDistanceScaling().setValue(0.35);
        client.options.write();
    }

    private static void captureSettings(MinecraftClient client) {
        RedlineConfig.savedParticlesMode = client.options.getParticles().getValue().name();
        RedlineConfig.savedEntityShadows = client.options.getEntityShadows().getValue();
        RedlineConfig.savedEntityDistance = client.options.getEntityDistanceScaling().getValue();
        RedlineConfig.savedViewDistance = client.options.getViewDistance().getValue();
        RedlineConfig.savedSimulationDistance = client.options.getSimulationDistance().getValue();
        RedlineConfig.savedBiomeBlendRadius = client.options.getBiomeBlendRadius().getValue();
        RedlineConfig.savedCloudRenderMode = client.options.getCloudRenderMode().getValue().name();
    }

    private static void applyEnabled(MinecraftClient client) {
        // Lowest practical vanilla client settings. Minecraft enforces a minimum
        // simulation distance of two chunks on supported versions.
        client.options.getViewDistance().setValue(2);
        client.options.getSimulationDistance().setValue(2);
        client.options.getBiomeBlendRadius().setValue(0);
        client.options.getCloudRenderMode().setValue(CloudRenderMode.OFF);
        client.options.getParticles().setValue(ParticlesMode.MINIMAL);
        client.options.getEntityShadows().setValue(false);
        client.options.getEntityDistanceScaling().setValue(RedlineConfig.playerOptimization ? 0.35 : 0.5);
        client.options.write();
    }

    private static void restore(MinecraftClient client) {
        if (RedlineConfig.particleLimiter) {
            client.options.getParticles().setValue(ParticlesMode.MINIMAL);
        } else {
            try {
                client.options.getParticles().setValue(ParticlesMode.valueOf(RedlineConfig.savedParticlesMode));
            } catch (IllegalArgumentException ignored) {
                client.options.getParticles().setValue(ParticlesMode.ALL);
            }
        }
        client.options.getEntityShadows().setValue(RedlineConfig.savedEntityShadows);
        client.options.getEntityDistanceScaling().setValue(RedlineConfig.playerOptimization
                ? 0.35 : Math.max(0.5, Math.min(10.0, RedlineConfig.savedEntityDistance)));
        client.options.getViewDistance().setValue(Math.max(2, RedlineConfig.savedViewDistance));
        client.options.getSimulationDistance().setValue(Math.max(2, RedlineConfig.savedSimulationDistance));
        client.options.getBiomeBlendRadius().setValue(Math.max(0, RedlineConfig.savedBiomeBlendRadius));
        try {
            client.options.getCloudRenderMode().setValue(CloudRenderMode.valueOf(RedlineConfig.savedCloudRenderMode));
        } catch (IllegalArgumentException ignored) {
            client.options.getCloudRenderMode().setValue(CloudRenderMode.FANCY);
        }
        client.options.write();
    }
}