package dev.redline.client;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.screen.DeathScreen;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.mob.MobEntity;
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
    private static final double DEFAULT_AIM_RANGE = 4.2D;
    private static final float MAX_AIM_STEP = 24.0F;
    private static int lastMobAttackTick = -1000;
    private static int lastTrailTick = -1;
    private static int lastPlayerParticleTick = -1;
    private static boolean respawnRequested;
    private static boolean noFallActive;
    private static final Map<UUID, Boolean> ORIGINAL_GLOW = new HashMap<>();

    private RedlineModules() {}

    public static void tick(MinecraftClient client) {
        if (client == null || client.player == null || client.world == null) {
            restorePlayerGlow();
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

        updatePlayerEsp(client, self);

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

        // KillAura can target both mobs and other players.
        if (RedlineConfig.killAura && (RedlineConfig.killAuraPlayers || RedlineConfig.killAuraMobs)) {
            try {
                LivingEntity target = findLivingTarget(client, self);
                if (target != null) {
                    aimAt(self, target);
                    if (client.interactionManager != null && self.age - lastMobAttackTick >= 10
                            && self.distanceTo(target) <= RedlineConfig.killAuraRange && self.canSee(target)) {
                        client.interactionManager.attackEntity(self, target);
                        self.swingHand(Hand.MAIN_HAND);
                        lastMobAttackTick = self.age;
                    }
                }
            } catch (RuntimeException exception) {
                RedlineConfig.killAura = false;
                RedlineConfig.killAuraPlayers = false;
                RedlineConfig.killAuraMobs = false;
                RedlineConfig.save();
            }
        }
    }

    private static void updatePlayerEsp(MinecraftClient client, PlayerEntity self) {
        if (!RedlineConfig.playerEsp) {
            restorePlayerGlow();
            return;
        }
        for (PlayerEntity other : client.world.getPlayers()) {
            if (other == self) continue;
            ORIGINAL_GLOW.putIfAbsent(other.getUuid(), other.isGlowing());
            if (!other.isGlowing()) other.setGlowing(true);
        }
        // Restore state for players who left the loaded world.
        ORIGINAL_GLOW.keySet().removeIf(uuid -> client.world.getPlayers().stream()
                .noneMatch(player -> player.getUuid().equals(uuid)));
    }

    private static void restorePlayerGlow() {
        if (ORIGINAL_GLOW.isEmpty()) return;
        MinecraftClient client = MinecraftClient.getInstance();
        if (client.world != null) {
            for (PlayerEntity player : client.world.getPlayers()) {
                Boolean wasGlowing = ORIGINAL_GLOW.get(player.getUuid());
                if (wasGlowing != null) player.setGlowing(wasGlowing);
            }
        }
        ORIGINAL_GLOW.clear();
    }

    private static LivingEntity findLivingTarget(MinecraftClient client, PlayerEntity self) {
        LivingEntity target = null;
        double range = Math.max(1.0D, Math.min(6.0D, RedlineConfig.killAuraRange));
        double bestDistance = range;
        for (LivingEntity candidate : client.world.getEntitiesByClass(LivingEntity.class,
                self.getBoundingBox().expand(range), entity -> {
                    if (entity == self || !entity.isAlive() || entity.isRemoved()) return false;
                    if (entity instanceof PlayerEntity player) {
                        return RedlineConfig.killAuraPlayers && !player.isSpectator() && !player.isCreative();
                    }
                    return RedlineConfig.killAuraMobs && entity instanceof MobEntity;
                })) {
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
