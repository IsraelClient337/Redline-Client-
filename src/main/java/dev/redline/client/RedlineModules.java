package dev.redline.client;

import net.minecraft.client.MinecraftClient;
import net.minecraft.entity.player.PlayerEntity;\nimport net.minecraft.entity.mob.MobEntity;\nimport net.minecraft.util.Hand;
import net.minecraft.util.math.MathHelper;

public final class RedlineModules {
    private static final double AIM_RANGE = 4.2D;
    private static final float MAX_AIM_STEP = 24.0F;\n    private static int lastMobAttackTick = -1000;

    private RedlineModules() {}

    public static void tick(MinecraftClient client) {
        if (client == null || client.world == null || client.player == null) return;
        PlayerEntity self = client.player;

        if (RedlineConfig.autoSprint) {
            try {
                self.setSprinting(self.forwardSpeed > 0.0F && !self.isSneaking() && !self.horizontalCollision);
            } catch (RuntimeException exception) {
                RedlineConfig.autoSprint = false;
            }
        }

        if (RedlineConfig.noFall) {
            try {
                if (self.fallDistance > 2.5F) self.fallDistance = 0.0F;
            } catch (RuntimeException exception) {
                RedlineConfig.noFall = false;
            }
        }

        // The module named "KillAura" is intentionally aim-only: it never performs attacks.
        if (RedlineConfig.killAura) {
            try {
                PlayerEntity target = findTarget(client, self);
                if (target != null) aimAt(self, target);
            } catch (RuntimeException exception) {
                RedlineConfig.killAura = false;
                RedlineConfig.save();
            }
        }

        if (RedlineConfig.playerEsp) {
            try {
                for (PlayerEntity other : client.world.getPlayers()) {
                    if (other != self) other.setGlowing(true);
                }
            } catch (RuntimeException exception) {
                RedlineConfig.playerEsp = false;
                RedlineConfig.save();
            }
        }
    }

    private static PlayerEntity findTarget(MinecraftClient client, PlayerEntity self) {
        PlayerEntity target = null;
        double bestDistance = AIM_RANGE;
        for (PlayerEntity candidate : client.world.getPlayers()) {
            if (candidate == self || !candidate.isAlive() || candidate.isSpectator()) continue;
            double distance = self.distanceTo(candidate);
            if (distance < bestDistance) {
                bestDistance = distance;
                target = candidate;
            }
        }
        return target;
    }

    private static void aimAt(PlayerEntity self, net.minecraft.entity.LivingEntity target) {
        double dx = target.getX() - self.getX();
        double dz = target.getZ() - self.getZ();
        double dy = target.getEyeY() - self.getEyeY();
        double horizontal = Math.sqrt(dx * dx + dz * dz);
        float desiredYaw = (float) (MathHelper.atan2(dz, dx) * (180.0D / Math.PI)) - 90.0F;
        float desiredPitch = (float) (-(MathHelper.atan2(dy, horizontal) * (180.0D / Math.PI)));
        float yawDelta = MathHelper.clamp(MathHelper.wrapDegrees(desiredYaw - self.getYaw()), -MAX_AIM_STEP, MAX_AIM_STEP);
        float pitchDelta = MathHelper.clamp(MathHelper.wrapDegrees(desiredPitch - self.getPitch()), -MAX_AIM_STEP, MAX_AIM_STEP);
        self.setYaw(self.getYaw() + yawDelta);
        self.setPitch(MathHelper.clamp(self.getPitch() + pitchDelta, -90.0F, 90.0F));
    }
}