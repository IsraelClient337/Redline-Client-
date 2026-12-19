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
        if (RedlineConfig.redlineOptimization) {
            // Capture the user's real settings before applying the profile. Without this,
            // disabling an optimization enabled by default restores hard-coded defaults.
            captureSettings(client);
            RedlineConfig.save();
            applyEnabled(client);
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
        if (enabled && !RedlineConfig.redlineOptimization) {
            captureSettings(client);
        }
        RedlineConfig.redlineOptimization = enabled;
        if (enabled) applyEnabled(client);
        else restore(client);
        RedlineConfig.save();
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
        client.options.getEntityDistanceScaling().setValue(0.5);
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
        client.options.getEntityDistanceScaling().setValue(
                Math.max(0.5, Math.min(10.0, RedlineConfig.savedEntityDistance)));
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