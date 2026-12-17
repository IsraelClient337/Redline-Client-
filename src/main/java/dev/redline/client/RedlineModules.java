package dev.redline.client;

import net.minecraft.client.MinecraftClient;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.Hand;

public final class RedlineModules {
    private static final double KILL_AURA_RANGE = 4.2D;
    private static final float MAX_ROTATION_STEP = 180.0F;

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

        if (RedlineConfig.killAura) {
            try {
                PlayerEntity target = findTarget(client, self);
                if (target != null && client.interactionManager != null) {
                    faceTarget(self, target);
                    if (self.getAttackCooldownProgress(0.0F) >= 1.0F) {
                        client.interactionManager.attackEntity(self, target);
                        self.swingHand(Hand.MAIN_HAND);
                    }
                }
            } catch (RuntimeException exception) {
                // A bad target/state must not take down the whole client tick.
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
        double bestDistance = KILL_AURA_RANGE;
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

    private static void faceTarget(PlayerEntity self, PlayerEntity target) {
        double dx = target.getX() - self.getX();
        double dz = target.getZ() - self.getZ();
        double dy = target.getEyeY() - self.getEyeY();
        double horizontal = Math.sqrt(dx * dx + dz * dz);

        float desiredYaw = (float) (MathHelper.atan2(dz, dx) * (180.0D / Math.PI)) - 90.0F;
        float desiredPitch = (float) (-(MathHelper.atan2(dy, horizontal) * (180.0D / Math.PI)));
        self.setYaw(self.getYaw() + MathHelper.clamp(MathHelper.wrapDegrees(desiredYaw - self.getYaw()),
                -MAX_ROTATION_STEP, MAX_ROTATION_STEP));
        self.setPitch(self.getPitch() + MathHelper.clamp(MathHelper.wrapDegrees(desiredPitch - self.getPitch()),
                -MAX_ROTATION_STEP, MAX_ROTATION_STEP));
    }
}