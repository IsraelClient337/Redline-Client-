package dev.redline.client;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.particle.ParticleTypes;

/**
 * Lightweight local atmosphere effects for Lunaris.
 * Particle work is throttled and capped so the effects remain usable on mobile.
 */
public final class RedlineAtmosphere {
    private static final int[] PALETTES = {
            0xFFFFC928, // Lunaris gold
            0xFF9BDCF5, // Arctic
            0xFFB59AFF, // Violet
            0xFF8FE0B0, // Emerald
            0xFFFF986B  // Sunset
    };

    private RedlineAtmosphere() {}

    public static void tick(MinecraftClient client) {
        if (client == null || client.player == null || client.world == null) return;
        if (RedlineConfig.lowEffects || client.player.age % 4 != 0) return;

        ClientPlayerEntity player = client.player;
        int density = Math.max(1, Math.min(3, RedlineConfig.atmosphereFogStrength / 2 + 1));
        long time = client.world.getTimeOfDay() % 24000L;
        boolean night = time >= 13000L && time <= 23000L;

        if (RedlineConfig.atmosphereSnow) {
            for (int i = 0; i < density; i++) {
                double x = player.getX() + offset(player.age, i, 1.7D, 9.0D);
                double z = player.getZ() + offset(player.age, i + 7, 2.3D, 9.0D);
                client.particleManager.addParticle(ParticleTypes.SNOWFLAKE,
                        x, player.getY() + 5.0D + i, z,
                        0.008D, -0.035D, 0.004D);
            }
        }

        if (RedlineConfig.atmosphereRain) {
            for (int i = 0; i < density; i++) {
                double x = player.getX() + offset(player.age, i + 13, 1.3D, 8.0D);
                double z = player.getZ() + offset(player.age, i + 23, 1.9D, 8.0D);
                client.particleManager.addParticle(ParticleTypes.DRIPPING_WATER,
                        x, player.getY() + 6.0D, z, 0.0D, -0.18D, 0.0D);
            }
        }

        if (RedlineConfig.atmosphereStars && night) {
            for (int i = 0; i < 2; i++) {
                double x = player.getX() + offset(player.age, i + 31, 2.1D, 14.0D);
                double z = player.getZ() + offset(player.age, i + 41, 2.7D, 14.0D);
                client.particleManager.addParticle(ParticleTypes.END_ROD,
                        x, player.getY() + 13.0D + (i * 2.0D), z, 0.0D, 0.002D, 0.0D);
            }
        }

        if (RedlineConfig.atmospherePortal) {
            double angle = player.age * 0.12D;
            for (int i = 0; i < 2; i++) {
                double a = angle + i * Math.PI;
                double x = player.getX() + Math.cos(a) * 1.25D;
                double z = player.getZ() + Math.sin(a) * 1.25D;
                client.particleManager.addParticle(ParticleTypes.PORTAL,
                        x, player.getY() + 0.45D + i * 0.65D, z,
                        -Math.cos(a) * 0.015D, 0.025D, -Math.sin(a) * 0.015D);
            }
        }

        if (RedlineConfig.atmosphereDust) {
            for (int i = 0; i < density; i++) {
                double x = player.getX() + offset(player.age, i + 51, 1.8D, 7.0D);
                double z = player.getZ() + offset(player.age, i + 61, 2.2D, 7.0D);
                client.particleManager.addParticle(ParticleTypes.CLOUD,
                        x, player.getY() + 0.7D + i * 0.35D, z,
                        0.0D, 0.006D, 0.0D);
            }
        }

        if (RedlineConfig.atmosphereAsh) {
            for (int i = 0; i < density; i++) {
                double x = player.getX() + offset(player.age, i + 71, 1.5D, 8.0D);
                double z = player.getZ() + offset(player.age, i + 81, 2.4D, 8.0D);
                client.particleManager.addParticle(ParticleTypes.WHITE_ASH,
                        x, player.getY() + 4.0D + i, z,
                        0.004D, -0.018D, 0.003D);
            }
        }
    }

    public static void render(DrawContext context) {
        MinecraftClient client = MinecraftClient.getInstance();
        if (client == null || client.player == null || client.world == null
                || client.options.hudHidden || client.currentScreen instanceof RedlineClickGui) return;
        if (!RedlineConfig.atmosphereFog && !RedlineConfig.atmosphereColorGrade) return;

        int width = client.getWindow().getScaledWidth();
        int height = client.getWindow().getScaledHeight();
        int palette = PALETTES[Math.floorMod(RedlineConfig.atmospherePalette, PALETTES.length)];

        if (RedlineConfig.atmosphereColorGrade) {
            int tint = (6 << 24) | (palette & 0x00FFFFFF);
            context.fill(0, 0, width, height, tint);
        }

        if (RedlineConfig.atmosphereFog) {
            int strength = Math.max(1, Math.min(5, RedlineConfig.atmosphereFogStrength));
            int alpha = 2 + strength * 2;
            int fog = (alpha << 24) | (palette & 0x00FFFFFF);
            context.fill(0, height / 3, width, height, fog);
            context.fill(0, height / 2, width, height, ((alpha + 2) << 24) | 0x00D6D2C4);
            context.fill(0, height * 2 / 3, width, height, ((alpha + 1) << 24) | 0x00D6D2C4);
        }
    }

    private static double offset(int age, int index, double speed, double radius) {
        double phase = age * 0.035D + index * 2.399963D;
        return Math.sin(phase * speed) * radius;
    }
}
