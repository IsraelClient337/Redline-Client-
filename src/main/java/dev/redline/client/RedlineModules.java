package dev.redline.client;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.mob.MobEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.util.Hand;
import net.minecraft.util.math.MathHelper;

public final class RedlineModules {
    private static final double AIM_RANGE = 4.2D;
    private static final float MAX_AIM_STEP = 24.0F;
    private static int lastMobAttackTick = -1000;
    private static boolean respawnRequested;

    private RedlineModules() {}

    public static void tick(MinecraftClient client) {
        if (client == null || client.world == null || client.player == null) return;
        PlayerEntity self = client.player;

        if (!RedlineConfig.autoRespawn || self.isAlive()) {
            respawnRequested = false;
        } else if (!respawnRequested) {
            try {
                if (client.player instanceof ClientPlayerEntity clientPlayer) clientPlayer.requestRespawn();
                respawnRequested = true;
            } catch (RuntimeException exception) {
                RedlineConfig.autoRespawn = false;
                RedlineConfig.save();
            }
        }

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

        // KillAura targets MobEntity only; player entities are never attacked.
        if (RedlineConfig.killAura) {
            try {
                MobEntity target = findMobTarget(client, self);
                if (target != null) {
                    aimAt(self, target);
                    if (client.interactionManager != null && self.age - lastMobAttackTick >= 10
                            && self.distanceTo(target) <= AIM_RANGE && self.canSee(target)) {
                        client.interactionManager.attackEntity(self, target);
                        self.swingHand(Hand.MAIN_HAND);
                        lastMobAttackTick = self.age;
                    }
                }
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

    private static MobEntity findMobTarget(MinecraftClient client, PlayerEntity self) {
        MobEntity target = null;
        double bestDistance = AIM_RANGE;
        for (MobEntity candidate : client.world.getEntitiesByClass(MobEntity.class,
                self.getBoundingBox().expand(AIM_RANGE), mob -> mob.isAlive() && !mob.isRemoved())) {
            double distance = self.distanceTo(candidate);
            if (distance < bestDistance) {
                bestDistance = distance;
                target = candidate;
            }
        }
        return target;
    }

    private static void aimAt(PlayerEntity self, LivingEntity target) {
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
