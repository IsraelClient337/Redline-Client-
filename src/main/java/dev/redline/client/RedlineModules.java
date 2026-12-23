package dev.redline.client;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.screen.DeathScreen;
import net.minecraft.client.gui.screen.ingame.InventoryScreen;
import net.minecraft.client.util.InputUtil;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.decoration.ArmorStandEntity;
import net.minecraft.entity.projectile.ProjectileEntity;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.particle.BlockStateParticleEffect;
import net.minecraft.block.Blocks;
import net.minecraft.network.packet.c2s.play.PlayerMoveC2SPacket;
import net.minecraft.util.Hand;
import net.minecraft.screen.slot.SlotActionType;
import net.minecraft.item.Items;
import net.minecraft.util.math.MathHelper;

import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import net.minecraft.util.math.Vec3d;

public final class RedlineModules {
    private static final double AIM_RANGE = 4.2D;
    private static final float MAX_YAW_STEP = 10.0F;
    private static final float MAX_PITCH_STEP = 8.0F;
    private static final float AIM_SMOOTHING = 0.30F;
    private static UUID currentAuraTarget;
    private static int lastAuraAttackTick = -1;
    private static int lastTotemSwapTick = -1000;
    private static int lastTrailTick = -1;
    private static final Map<UUID, Vec3d> PROJECTILE_TRAIL_POSITIONS = new HashMap<>();
    private static final Map<UUID, Vec3d> PLAYER_TRAIL_POSITIONS = new HashMap<>();
    private static int lastPlayerParticleTick = -1;
    private static boolean respawnRequested;
    private static boolean noFallActive;
    private static boolean wasOnGround = true;
    private static boolean jumpKeyWasPressed = false;
    private static int lastAutoJumpTick = -1;
    private static int lastVisualTick = -1;
    private static Integer savedMaxFps;
    private static boolean dynamicFpsLimited;
    private static final Map<UUID, Boolean> OTHER_PLAYER_GROUND = new HashMap<>();

    private RedlineModules() {}

    public static void tick(MinecraftClient client) {
        if (client == null) return;
        // Restore the user's frame-rate cap even after disconnecting or leaving a world.
        if (client.player == null || client.world == null) {
            // A death/respawn or world transition resets the player's age counter.
            // Clear KillAura's lock and attack timer so the negative age delta cannot
            // freeze automatic attacks after the player respawns.
            currentAuraTarget = null;
            lastAuraAttackTick = -1;
            respawnRequested = false;
            OTHER_PLAYER_GROUND.clear();
            if (dynamicFpsLimited) {
                if (savedMaxFps != null) client.options.getMaxFps().setValue(savedMaxFps);
                client.options.write();
                savedMaxFps = null;
                dynamicFpsLimited = false;
            }
            return;
        }
        PlayerEntity self = client.player;

        // Movement helpers are deliberately isolated from Step and Spider so they
        // cannot repeatedly push the player into walls or undo each other's velocity.
        if (RedlineConfig.speed && !self.isGliding() && !self.isTouchingWater()
                && (self.forwardSpeed != 0.0F || self.sidewaysSpeed != 0.0F)) {
            var velocity = self.getVelocity();
            double horizontal = Math.sqrt(velocity.x * velocity.x + velocity.z * velocity.z);
            double cap = 0.42D * RedlineConfig.speedMultiplier;
            if (horizontal > 0.001D && horizontal < cap) {
                double scale = Math.min(1.08D, cap / horizontal);
                self.setVelocity(velocity.x * scale, velocity.y, velocity.z * scale);
            }
        }

        if (RedlineConfig.noSlow && self.isUsingItem()
                && (self.forwardSpeed != 0.0F || self.sidewaysSpeed != 0.0F)) {
            // Compensate for vanilla's item-use movement reduction without changing
            // the active hand or interrupting eating, blocking, or bow use.
            var velocity = self.getVelocity();
            self.setVelocity(velocity.x * 1.12D, velocity.y, velocity.z * 1.12D);
        }

        if (RedlineConfig.safeWalk && self.isOnGround()
                && (self.forwardSpeed != 0.0F || self.sidewaysSpeed != 0.0F)) {
            var movement = self.getRotationVec(1.0F);
            double checkX = self.getX() + movement.x * 0.45D;
            double checkZ = self.getZ() + movement.z * 0.45D;
            var support = net.minecraft.util.math.BlockPos.ofFloored(checkX, self.getY() - 0.15D, checkZ);
            if (client.world.getBlockState(support).isAir()) {
                var velocity = self.getVelocity();
                self.setVelocity(0.0D, velocity.y, 0.0D);
            }
        }

        if (RedlineConfig.autoJump && self.isOnGround() && self.forwardSpeed > 0.05F
                && self.age != lastAutoJumpTick && !self.isSneaking()) {
            self.jump();
            lastAutoJumpTick = self.age;
        }

        boolean jumpPressed = client.options.jumpKey.isPressed();
        if (RedlineConfig.airJump && jumpPressed && !jumpKeyWasPressed && !self.isOnGround()
                && !self.isTouchingWater() && !self.isClimbing() && !self.isGliding()) {
            var velocity = self.getVelocity();
            self.setVelocity(velocity.x, 0.42D, velocity.z);
            self.fallDistance = 0.0F;
        }
        jumpKeyWasPressed = jumpPressed;

        if (RedlineConfig.jesus && self.isTouchingWater()
                && client.world.getFluidState(self.getBlockPos().up()).isEmpty()
                && self.getVelocity().y <= 0.02D) {
            var velocity = self.getVelocity();
            self.setVelocity(velocity.x, 0.08D, velocity.z);
            self.fallDistance = 0.0F;
        }

        if (RedlineConfig.elytraFly && self.isGliding()) {
            var look = self.getRotationVec(1.0F);
            var velocity = self.getVelocity();
            double forwardBoost = client.options.forwardKey.isPressed() ? 0.045D : 0.0D;
            double vertical = client.options.jumpKey.isPressed() ? 0.055D
                    : client.options.sneakKey.isPressed() ? -0.055D : 0.0D;
            self.setVelocity(velocity.x + look.x * forwardBoost,
                    Math.max(-0.35D, Math.min(0.35D, velocity.y + vertical)),
                    velocity.z + look.z * forwardBoost);
        }

        // Small 3D block-cube particles fall around the player while the visual
        // particle option is enabled. A strict tick budget keeps this inexpensive.
        if (RedlineConfig.particles && !RedlineConfig.lowEffects && self.age % 5 == 0) {
            for (int cube = 0; cube < 2; cube++) {
                double phase = self.age * 0.19D + cube * Math.PI;
                double x = self.getX() + Math.sin(phase) * (3.5D + cube * 1.8D);
                double z = self.getZ() + Math.cos(phase * 0.83D) * (3.5D + cube * 1.8D);
                double y = self.getY() + 7.0D + cube * 2.5D;
                var block = ((self.age / 5 + cube) % 3 == 0)
                        ? Blocks.RED_CONCRETE.getDefaultState()
                        : Blocks.YELLOW_CONCRETE.getDefaultState();
                var cubeParticle = new BlockStateParticleEffect(ParticleTypes.BLOCK, block);
                client.particleManager.addParticle(cubeParticle, x, y, z,
                        Math.sin(phase) * 0.012D, -0.045D, Math.cos(phase) * 0.012D);
            }
        }

        if (RedlineConfig.autoTotem) equipTotem(client, self);

        // Auto Weapon also works for ordinary manual attacks, not only when
        // KillAura or TriggerBot are enabled.
        if (RedlineConfig.autoWeapon && !self.isUsingItem() && client.options.attackKey.isPressed()
                && client.crosshairTarget instanceof net.minecraft.util.hit.EntityHitResult
                && self.getAttackCooldownProgress(1.0F) >= 0.9F) {
            selectBestWeapon(self);
        }

        if (RedlineConfig.dynamicFps && !client.isWindowFocused()) {
            if (!dynamicFpsLimited) {
                savedMaxFps = client.options.getMaxFps().getValue();
                client.options.getMaxFps().setValue(15);
                client.options.write();
                dynamicFpsLimited = true;
            }
        } else if (dynamicFpsLimited) {
            if (savedMaxFps != null) client.options.getMaxFps().setValue(savedMaxFps);
            client.options.write();
            savedMaxFps = null;
            dynamicFpsLimited = false;
        }

        if (RedlineConfig.inventoryMove && client.currentScreen instanceof InventoryScreen) {
            syncMovementKey(client, client.options.forwardKey);
            syncMovementKey(client, client.options.backKey);
            syncMovementKey(client, client.options.leftKey);
            syncMovementKey(client, client.options.rightKey);
            syncMovementKey(client, client.options.jumpKey);
            syncMovementKey(client, client.options.sprintKey);
            syncMovementKey(client, client.options.sneakKey);
        }

        if (self.age != lastVisualTick) {
            lastVisualTick = self.age;
            boolean onGround = self.isOnGround();
            if (wasOnGround && !onGround) {
                if (RedlineConfig.jumpCircle || RedlineConfig.jumpEffect) {
                    for (int i = 0; i < 20; i++) {
                        double angle = Math.PI * 2.0 * i / 20.0;
                        double px = self.getX() + Math.cos(angle) * 0.72;
                        double pz = self.getZ() + Math.sin(angle) * 0.72;
                        if (RedlineConfig.jumpCircle) client.particleManager.addParticle(ParticleTypes.END_ROD, px, self.getY() + 0.04, pz, 0, 0.01, 0);
                        if (RedlineConfig.jumpEffect && i % 2 == 0) client.particleManager.addParticle(ParticleTypes.CRIT, px, self.getY() + 0.12, pz, 0, 0.04, 0);
                    }
                }
            }
            wasOnGround = onGround;

            // Track remote players too, so Jump Circle/Jump Effect trigger on
            // nearby players rather than only on the local player.
            if (RedlineConfig.jumpCircle || RedlineConfig.jumpEffect) {
                for (PlayerEntity other : client.world.getPlayers()) {
                    if (other == self || !other.isAlive() || self.distanceTo(other) > 25.0F) continue;
                    boolean otherOnGround = other.isOnGround();
                    Boolean previousGround = OTHER_PLAYER_GROUND.put(other.getUuid(), otherOnGround);
                    if (previousGround != null && previousGround && !otherOnGround) {
                        for (int i = 0; i < 20; i++) {
                            double angle = Math.PI * 2.0 * i / 20.0;
                            double px = other.getX() + Math.cos(angle) * 0.72;
                            double pz = other.getZ() + Math.sin(angle) * 0.72;
                            if (RedlineConfig.jumpCircle) client.particleManager.addParticle(
                                    ParticleTypes.END_ROD, px, other.getY() + 0.04, pz, 0, 0.01, 0);
                            if (RedlineConfig.jumpEffect && i % 2 == 0) client.particleManager.addParticle(
                                    ParticleTypes.CRIT, px, other.getY() + 0.12, pz, 0, 0.04, 0);
                        }
                    }
                }
                if (OTHER_PLAYER_GROUND.size() > 256) OTHER_PLAYER_GROUND.clear();
            } else {
                OTHER_PLAYER_GROUND.clear();
            }
        }

        if (RedlineConfig.playerTrail && !RedlineConfig.lowEffects && self.age % 2 == 0) {
            Set<UUID> seenPlayers = new HashSet<>();
            for (PlayerEntity tracked : client.world.getPlayers()) {
                if (!tracked.isAlive() || (tracked != self && self.distanceTo(tracked) > 25.0F)) continue;
                UUID id = tracked.getUuid();
                seenPlayers.add(id);
                Vec3d current = new Vec3d(tracked.getX(), tracked.getY(), tracked.getZ());
                Vec3d previous = PLAYER_TRAIL_POSITIONS.put(id, current);
                if (previous == null) continue;
                Vec3d movement = current.subtract(previous);
                double distance = movement.length();
                if (distance < 0.025D || distance > 4.0D) continue;
                int points = Math.min(5, Math.max(1, (int) Math.ceil(distance / 0.18D)));
                for (int point = 0; point < points; point++) {
                    double t = (point + 1.0D) / (points + 1.0D);
                    client.particleManager.addParticle(ParticleTypes.END_ROD,
                            previous.x + movement.x * t,
                            previous.y + movement.y * t + 0.08D,
                            previous.z + movement.z * t,
                            -movement.x * 0.08D, 0.012D, -movement.z * 0.08D);
                }
            }
            PLAYER_TRAIL_POSITIONS.keySet().retainAll(seenPlayers);
        } else {
            PLAYER_TRAIL_POSITIONS.clear();
        }

        // Step only jumps when the obstruction is a single-block step with clear space above.
        // This avoids repeatedly jumping into full-height walls, which feels like getting stuck.
        if (RedlineConfig.step && self.isOnGround() && self.horizontalCollision && self.forwardSpeed > 0.02F) {
            net.minecraft.util.math.BlockPos ahead = self.getBlockPos().offset(self.getHorizontalFacing());
            boolean oneBlockStep = client.world.getBlockState(ahead).isSolidBlock(client.world, ahead)
                    && client.world.getBlockState(ahead.up()).isAir()
                    && client.world.getBlockState(ahead.up(2)).isAir();
            if (oneBlockStep) self.jump();
        }

        if (RedlineConfig.aimAssist && !RedlineConfig.killAura) {
            // Prefer the entity under the crosshair; otherwise acquire the nearest
            // valid living target in range. A small aim cone prevents camera snapping
            // toward entities far outside the player's current view.
            LivingEntity aimTarget = findCrosshairTarget(client, self);
            if (aimTarget != null && self.canSee(aimTarget)) {
                double ax = aimTarget.getX() - self.getX();
                double az = aimTarget.getZ() - self.getZ();
                double ay = aimTarget.getY() + aimTarget.getHeight() * 0.55D - self.getEyeY();
                double ah = Math.sqrt(ax * ax + az * az);
                float targetYaw = (float)(MathHelper.atan2(az, ax) * (180.0D / Math.PI)) - 90.0F;
                float targetPitch = (float)(-(MathHelper.atan2(ay, ah) * (180.0D / Math.PI)));
                float yawDelta = MathHelper.wrapDegrees(targetYaw - self.getYaw());
                float pitchDelta = MathHelper.wrapDegrees(targetPitch - self.getPitch());
                if (Math.abs(yawDelta) <= 35.0F && Math.abs(pitchDelta) <= 30.0F) {
                    self.setYaw(self.getYaw() + MathHelper.clamp(yawDelta * 0.08F, -2.0F, 2.0F));
                    self.setPitch(MathHelper.clamp(self.getPitch()
                            + MathHelper.clamp(pitchDelta * 0.08F, -1.5F, 1.5F), -90.0F, 90.0F));
                }
            }
        }

        if (RedlineConfig.parkour && self.isOnGround() && self.forwardSpeed > 0.05F) {
            net.minecraft.util.math.BlockPos ahead = self.getBlockPos().offset(self.getHorizontalFacing());
            if (client.world.getBlockState(ahead.down()).isAir() && !client.world.getBlockState(ahead).isSolidBlock(client.world, ahead)) {
                self.jump();
            }
        }

        if (RedlineConfig.triggerBot && client.crosshairTarget instanceof net.minecraft.util.hit.EntityHitResult hit
                && hit.getEntity() instanceof LivingEntity target && target != self && target.isAlive()
                && !isProtectedTarget(self, target)
                && self.distanceTo(target) <= AIM_RANGE && self.getAttackCooldownProgress(0.5F) >= 1.0F
                && prepareCriticalAttack(self, target) && client.interactionManager != null) {
            if (RedlineConfig.autoWeapon && !self.isUsingItem()) selectBestWeapon(self);
            client.interactionManager.attackEntity(self, target);
            self.swingHand(Hand.MAIN_HAND);
        }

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

        // Spider must not activate from merely brushing a wall sideways.
        // Require forward movement and a solid block directly in the player's facing direction.
        if (RedlineConfig.spider && self.horizontalCollision && self.forwardSpeed > 0.08F
                && !self.isOnGround() && !self.isTouchingWater()) {
            net.minecraft.util.math.BlockPos spiderWall = self.getBlockPos().offset(self.getHorizontalFacing());
            boolean facingWall = client.world.getBlockState(spiderWall).isSolidBlock(client.world, spiderWall);
            if (facingWall) {
                self.setVelocity(self.getVelocity().x,
                        Math.max(self.getVelocity().y, RedlineConfig.spiderSpeed), self.getVelocity().z);
                self.fallDistance = 0.0F;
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


        if (!RedlineConfig.projectileTrails) PROJECTILE_TRAIL_POSITIONS.clear();
        if ((RedlineConfig.projectileTrails || RedlineConfig.projectileTrajectoryHud)
                && !RedlineConfig.lowEffects && self.age % 2 == 0 && lastTrailTick != self.age) {
            lastTrailTick = self.age;
            for (ProjectileEntity projectile : client.world.getEntitiesByClass(
                    ProjectileEntity.class, self.getBoundingBox().expand(64.0),
                    entity -> !entity.isRemoved())) {
                if (RedlineConfig.projectileTrails) {
                    UUID projectileId = projectile.getUuid();
                    Vec3d current = new Vec3d(projectile.getX(), projectile.getY(), projectile.getZ());
                    Vec3d previous = PROJECTILE_TRAIL_POSITIONS.put(projectileId, current);
                    if (previous != null) {
                        Vec3d movement = current.subtract(previous);
                        double distance = movement.length();
                        if (distance >= 0.015D && distance <= 8.0D) {
                            int points = Math.min(6, Math.max(1, (int) Math.ceil(distance / 0.16D)));
                            for (int point = 0; point < points; point++) {
                                double t = (point + 1.0D) / (points + 1.0D);
                                client.particleManager.addParticle(ParticleTypes.CRIT,
                                        previous.x + movement.x * t,
                                        previous.y + movement.y * t,
                                        previous.z + movement.z * t,
                                        0.0D, 0.0D, 0.0D);
                            }
                        }
                    }
                }
                if (RedlineConfig.projectileTrajectoryHud) {
                    var velocity = projectile.getVelocity();
                    for (int step = 1; step <= 8; step += 2) {
                        double px = projectile.getX() + velocity.x * step;
                        double py = projectile.getY() + velocity.y * step - 0.025D * step * step;
                        double pz = projectile.getZ() + velocity.z * step;
                        client.particleManager.addParticle(ParticleTypes.END_ROD, px, py, pz, 0.0, 0.0, 0.0);
                    }
                }
            }
        }

        // Square particles are drawn in the HUD renderer with a fixed 14-sprite budget.

        // KillAura acquires targets independently of the crosshair, keeps a stable
        // target lock, rotates the player's view toward the target, and attacks when ready.
        // The scan includes players and ordinary living mobs; armor stands and protected
        // teammates are excluded by the shared target filter.
        if (RedlineConfig.killAura) {
            LivingEntity auraTarget = findTargetByUuid(client, self, currentAuraTarget);
            if (auraTarget == null) {
                auraTarget = findNextTarget(client, self, null);
                currentAuraTarget = auraTarget == null ? null : auraTarget.getUuid();
            }
            if (auraTarget != null) {
                aimAt(self, auraTarget);
                if (client.interactionManager != null
                        && self.distanceTo(auraTarget) <= AIM_RANGE
                        && self.canSee(auraTarget)
                        && self.getAttackCooldownProgress(0.5F) >= 1.0F
                        && prepareCriticalAttack(self, auraTarget)) {
                    if (RedlineConfig.autoWeapon) selectBestWeapon(self);
                    client.interactionManager.attackEntity(self, auraTarget);
                    self.swingHand(Hand.MAIN_HAND);
                    lastAuraAttackTick = self.age;
                }
            } else {
                currentAuraTarget = null;
            }
        } else {
            currentAuraTarget = null;
            lastAuraAttackTick = -1;
        }
    }


    /**
     * On ReallyWorld, clan identity is exposed inconsistently by server-side
     * scoreboard teams and visible name prefixes. Check both, and always protect
     * the local player's own scoreboard team plus the manually selected clan tag.
     */
    private static boolean isProtectedTarget(PlayerEntity self, LivingEntity target) {
        if (!RedlineConfig.clanProtection || !(target instanceof PlayerEntity player)) return false;
        String ownTeam = self.getScoreboardTeam() == null ? "" : self.getScoreboardTeam().getName();
        String targetTeam = player.getScoreboardTeam() == null ? "" : player.getScoreboardTeam().getName();
        if (!ownTeam.isBlank() && ownTeam.equalsIgnoreCase(targetTeam)) return true;

        String ownTag = RedlineConfig.ownClanTag == null ? "" : RedlineConfig.ownClanTag.trim();
        String selected = RedlineConfig.protectedClanTag == null ? "" : RedlineConfig.protectedClanTag.trim();
        String visible = player.getDisplayName().getString();
        String profile = player.getName().getString();
        return containsIgnoreCase(visible, ownTag) || containsIgnoreCase(profile, ownTag)
                || containsIgnoreCase(targetTeam, ownTag)
                || containsIgnoreCase(visible, selected) || containsIgnoreCase(profile, selected)
                || containsIgnoreCase(targetTeam, selected);
    }

    private static boolean containsIgnoreCase(String value, String needle) {
        return value != null && needle != null && !needle.isBlank()
                && value.toLowerCase(java.util.Locale.ROOT).contains(needle.toLowerCase(java.util.Locale.ROOT));
    }

    private static void equipTotem(MinecraftClient client, PlayerEntity player) {
        if (player.getOffHandStack().isOf(Items.TOTEM_OF_UNDYING)
                || client.interactionManager == null || client.currentScreen != null
                || player.currentScreenHandler != player.playerScreenHandler
                || player.age - lastTotemSwapTick < 10) return;
        for (int inventorySlot = 0; inventorySlot < 36; inventorySlot++) {
            if (!player.getInventory().getStack(inventorySlot).isOf(Items.TOTEM_OF_UNDYING)) continue;
            int handlerSlot = inventorySlot < 9 ? 36 + inventorySlot : inventorySlot;
            client.interactionManager.clickSlot(player.playerScreenHandler.syncId, handlerSlot, 40,
                    SlotActionType.SWAP, player);
            lastTotemSwapTick = player.age;
            return;
        }
    }

    private static boolean prepareCriticalAttack(PlayerEntity player, LivingEntity target) {
        if (!RedlineConfig.criticals) return true;
        if (player.isTouchingWater() || player.isClimbing() || player.isInLava()) return false;
        // Start a jump when the weapon is ready, then wait for the falling phase
        // so automated attacks can actually land as critical hits.
        if (player.isOnGround()) {
            if (player.getAttackCooldownProgress(0.5F) >= 0.9F
                    && player.distanceTo(target) <= AIM_RANGE && player.canSee(target)) {
                player.jump();
            }
            return false;
        }
        return player.getVelocity().y < -0.08;
    }

    private static void selectBestWeapon(PlayerEntity player) {
        if (player.isUsingItem()) return;
        int bestSlot = -1;
        int bestScore = 0;
        for (int slot = 0; slot < 9; slot++) {
            var stack = player.getInventory().getStack(slot);
            int score = stack.isOf(Items.NETHERITE_SWORD) ? 8
                    : stack.isOf(Items.DIAMOND_SWORD) ? 7
                    : stack.isOf(Items.IRON_SWORD) ? 6
                    : stack.isOf(Items.NETHERITE_AXE) ? 5
                    : stack.isOf(Items.DIAMOND_AXE) ? 4
                    : stack.isOf(Items.GOLDEN_SWORD) ? 3
                    : stack.isOf(Items.IRON_AXE) ? 3
                    : stack.isOf(Items.STONE_SWORD) ? 2
                    : stack.isOf(Items.STONE_AXE) ? 2
                    : stack.isOf(Items.WOODEN_SWORD) || stack.isOf(Items.WOODEN_AXE)
                    || stack.isOf(Items.GOLDEN_AXE) ? 1 : 0;
            if (score > bestScore) {
                bestScore = score;
                bestSlot = slot;
            }
        }
        if (bestSlot >= 0) player.getInventory().setSelectedSlot(bestSlot);
    }

    private static void syncMovementKey(MinecraftClient client, KeyBinding key) {
        int code = InputUtil.fromTranslationKey(key.getBoundKeyTranslationKey()).getCode();
        key.setPressed(code >= 0 && InputUtil.isKeyPressed(client.getWindow(), code));
    }

    private static LivingEntity findCrosshairTarget(MinecraftClient client, PlayerEntity self) {
        if (client.crosshairTarget instanceof net.minecraft.util.hit.EntityHitResult hit
                && hit.getEntity() instanceof LivingEntity candidate
                && candidate != self && candidate.isAlive() && candidate.isAttackable()
                && !candidate.isRemoved() && !candidate.isSpectator()
                && !(candidate instanceof ArmorStandEntity)
                    && !isProtectedTarget(self, candidate)
                && !(candidate instanceof PlayerEntity player && player.isCreative())
                && self.distanceTo(candidate) <= AIM_RANGE) {
            return candidate;
        }
        return findNextTarget(client, self, null);
    }

    private static LivingEntity findNextTarget(MinecraftClient client, PlayerEntity self, UUID currentUuid) {
        java.util.List<LivingEntity> targets = client.world.getEntitiesByClass(
                LivingEntity.class, self.getBoundingBox().expand(AIM_RANGE), candidate ->
                        candidate != self && !(candidate instanceof ArmorStandEntity)
                                && candidate.isAlive() && candidate.isAttackable() && !candidate.isRemoved()
                                && !isProtectedTarget(self, candidate) && !candidate.isSpectator() && self.canSee(candidate)
                                && !(candidate instanceof PlayerEntity player && player.isCreative())
                                && self.distanceTo(candidate) <= AIM_RANGE);
        if (targets.isEmpty()) return null;
        // Prefer the nearest attackable living entity; hologram/nameplate entities
        // that cannot be attacked are filtered before this point.
        targets.sort(java.util.Comparator.comparingDouble(self::squaredDistanceTo));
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
                        entity.getUuid().equals(uuid) && entity != self
                                && !(entity instanceof ArmorStandEntity) && entity.isAlive() && entity.isAttackable()
                                && !entity.isRemoved() && !entity.isSpectator() && !isProtectedTarget(self, entity) && self.canSee(entity)
                                && !(entity instanceof PlayerEntity player && player.isCreative())
                                && self.distanceTo(entity) <= AIM_RANGE)) return candidate;
        return null;
    }

    private static void aimAt(PlayerEntity self, LivingEntity target) {
        double dx = target.getX() - self.getX();
        double dz = target.getZ() - self.getZ();
        // Aim around the upper torso instead of the entity's eye/nameplate height.
        double aimY = target.getY() + target.getHeight() * 0.58D;
        double dy = aimY - self.getEyeY();
        double horizontal = Math.sqrt(dx * dx + dz * dz);
        float desiredYaw = (float) (MathHelper.atan2(dz, dx) * (180.0D / Math.PI)) - 90.0F;
        float desiredPitch = (float) (-(MathHelper.atan2(dy, horizontal) * (180.0D / Math.PI)));
        float yawDelta = MathHelper.wrapDegrees(desiredYaw - self.getYaw());
        float pitchDelta = MathHelper.wrapDegrees(desiredPitch - self.getPitch());
        // Exponential smoothing with a safety cap prevents abrupt camera snaps.
        float yawStep = MathHelper.clamp(yawDelta * AIM_SMOOTHING, -MAX_YAW_STEP, MAX_YAW_STEP);
        float pitchStep = MathHelper.clamp(pitchDelta * AIM_SMOOTHING, -MAX_PITCH_STEP, MAX_PITCH_STEP);
        self.setYaw(self.getYaw() + yawStep);
        self.setPitch(MathHelper.clamp(self.getPitch() + pitchStep, -90.0F, 90.0F));
    }
}
