package dev.redline.client;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.screen.DeathScreen;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.projectile.ProjectileEntity;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.network.packet.c2s.play.PlayerMoveC2SPacket;
import net.minecraft.util.Hand;
import net.minecraft.util.math.MathHelper;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public final class RedlineModules {
    private static final double AIM_RANGE = 4.2D;
    private static final float MAX_AIM_STEP = 24.0F;
    private static int lastMobAttackTick = -1000;
    private static UUID currentAuraTarget;
    private static int lastTrailTick = -1;
    private static int lastPlayerParticleTick = -1;
    private static boolean respawnRequested;
    private static boolean noFallActive;

    private RedlineModules() {}

    public static void tick(MinecraftClient client) {
        if (client == null || client.player == null || client.world == null) {
            return;
        }
        PlayerEntity self = client.player;

        // Respawn only after the death screen is actually open; retry if the screen
        // remains open and the server has not accepted the request yet.
        if (!RedlineConfig.autoRespawn || self.isAlive()) {
            respawnRequested = false;
        } else if (client.currentScreen instanceof DeathScreen && !respawnRequested
                && self instanceof ClientPlayerEntity clientPlayer) {
            clientPlayer.requestRespawn();
            respawnRequested = true;
        }

        // Keep the existing sprint behavior unchanged.
        if (RedlineConfig.autoSprint) {
            try {
                self.setSprinting(self.forwardSpeed > 0.0F && !self.isSneaking() && !self.horizontalCollision);
            } catch (RuntimeException exception) {
                RedlineConfig.autoSprint = false;
                RedlineConfig.save();
            }
        }

        // Client-side fall protection: clear accumulated fall distance and mark the
        // next movement update grounded once the configured threshold is reached.
        if (!RedlineConfig.noFall) {
            noFallActive = false;
        } else if (!self.isOnGround() && self.fallDistance > 2.5F) {
            noFallActive = true;
        }
        if (noFallActive && client.getNetworkHandler() != null) {
            // Send the vanilla on-ground movement flag while falling; servers with
            // strict anti-cheat may reject this client-side protection.
            client.getNetworkHandler().sendPacket(new PlayerMoveC2SPacket.OnGroundOnly(true, false));
            self.fallDistance = 0.0F;
            if (self.isOnGround()) noFallActive = false;
        }


        if (RedlineConfig.projectileTrails && !RedlineConfig.lowEffects && self.age % 2 == 0
                && lastTrailTick != self.age) {
            lastTrailTick = self.age;
            for (ProjectileEntity projectile : client.world.getEntitiesByClass(
                    ProjectileEntity.class, self.getBoundingBox().expand(64.0),
                    entity -> !entity.isRemoved())) {
                client.particleManager.addParticle(ParticleTypes.CRIT,
                        projectile.getX(), projectile.getY(), projectile.getZ(), 0.0, 0.0, 0.0);
            }
        }

        if (RedlineConfig.particles && !RedlineConfig.lowEffects && self.age % 4 == 0
                && lastPlayerParticleTick != self.age) {
            lastPlayerParticleTick = self.age;
            double horizontalSpeed = Math.sqrt(self.getVelocity().x * self.getVelocity().x
                    + self.getVelocity().z * self.getVelocity().z);
            if (horizontalSpeed > 0.08 && self.isOnGround()) {
                client.particleManager.addParticle(ParticleTypes.END_ROD,
                        self.getX(), self.getY() + 0.12, self.getZ(), 0.0, 0.015, 0.0);
            }
        }

        // Living-entity KillAura: supports hostile/passive mobs and players, excluding self, spectators and creative players.
        if (RedlineConfig.killAura) {
            try {
                // Cycle through every eligible player in range instead of holding one
                // target until it leaves the radius.
                LivingEntity target = findTargetByUuid(client, self, currentAuraTarget);
                boolean switchTarget = target == null || self.age - lastMobAttackTick >= 10;
                if (switchTarget) {
                    target = findNextTarget(client, self, currentAuraTarget);
                    currentAuraTarget = target == null ? null : target.getUuid();
                }
                if (target != null) {
                    aimAt(self, target);
                    if (client.interactionManager != null && self.age - lastMobAttackTick >= 10
                            && self.distanceTo(target) <= AIM_RANGE && self.canSee(target)) {
                        client.interactionManager.attackEntity(self, target);
                        self.swingHand(Hand.MAIN_HAND);
                        lastMobAttackTick = self.age;
                    }
                } else {
                    currentAuraTarget = null;
                }
            } catch (RuntimeException exception) {
                currentAuraTarget = null;
                RedlineConfig.killAura = false;
                RedlineConfig.save();
            }
        } else {
            currentAuraTarget = null;
        }
    }

    private static LivingEntity findNextTarget(MinecraftClient client, PlayerEntity self, UUID currentUuid) {
        java.util.List<LivingEntity> targets = client.world.getEntitiesByClass(
                LivingEntity.class, self.getBoundingBox().expand(AIM_RANGE), candidate ->
                        candidate != self && candidate.isAlive() && !candidate.isRemoved()
                                && !candidate.isSpectator()
                                && !(candidate instanceof PlayerEntity player && player.isCreative())
                                && self.distanceTo(candidate) <= AIM_RANGE);
        if (targets.isEmpty()) return null;
        if (currentUuid == null) return targets.get(0);
        for (int i = 0; i < targets.size(); i++) {
            if (targets.get(i).getUuid().equals(currentUuid)) {
                return targets.get((i + 1) % targets.size());
            }
        }
        return targets.get(0);
    }

    private static LivingEntity findTargetByUuid(MinecraftClient client, PlayerEntity self, UUID uuid) {
        if (uuid == null) return null;
        for (LivingEntity candidate : client.world.getEntitiesByClass(
                LivingEntity.class, self.getBoundingBox().expand(AIM_RANGE), entity ->
                        entity.getUuid().equals(uuid) && entity != self && entity.isAlive()
                                && !entity.isRemoved() && !entity.isSpectator()
                                && !(entity instanceof PlayerEntity player && player.isCreative())
                                && self.distanceTo(entity) <= AIM_RANGE)) return candidate;
        return null;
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
