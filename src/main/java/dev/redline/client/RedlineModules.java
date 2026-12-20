package dev.redline.client;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.screen.DeathScreen;
import net.minecraft.client.gui.screen.ingame.InventoryScreen;
import net.minecraft.client.util.InputUtil;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.EquipmentSlot;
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
import java.util.Map;
import java.util.UUID;

public final class RedlineModules {
    private static int lastCubeOrbitTick = -1;
    private static int lastArmorAlertTick = -1000;
    private static int lastProjectileWarningTick = -1000;
    private static int lastTotemCounterTick = -1000;
    private static final float MAX_YAW_STEP = 10.0F;
    private static final float MAX_PITCH_STEP = 8.0F;
    private static final float AIM_SMOOTHING = 0.30F;
    private static UUID currentAuraTarget;
    private static int lastAuraAttackTick = -1;
    private static int lastTotemSwapTick = -1000;
    private static int lastTrailTick = -1;
    private static int lastPlayerParticleTick = -1;
    private static boolean respawnRequested;
    private static boolean noFallActive;
    private static boolean wasOnGround = true;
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

        // Combat awareness helpers: lightweight action-bar alerts, no entity scans beyond five blocks.
        if (RedlineConfig.armorAlert && self.age - lastArmorAlertTick >= 60) {
            for (EquipmentSlot slot : new EquipmentSlot[]{EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET}) {
                var armorStack = self.getEquippedStack(slot);
                if (!armorStack.isEmpty() && armorStack.getMaxDamage() > 0
                        && armorStack.getMaxDamage() - armorStack.getDamage() <= armorStack.getMaxDamage() * 0.15F) {
                    self.sendMessage(net.minecraft.text.Text.literal("§c⚠ Броня почти сломана!"), true);
                    lastArmorAlertTick = self.age;
                    break;
                }
            }
        }
        if (RedlineConfig.projectileWarning && self.age - lastProjectileWarningTick >= 20) {
            boolean danger = !client.world.getEntitiesByClass(ProjectileEntity.class,
                    self.getBoundingBox().expand(5.0D), projectile -> !projectile.isRemoved()
                            && projectile.isAlive() && projectile.getOwner() != self).isEmpty();
            if (danger) {
                self.sendMessage(net.minecraft.text.Text.literal("§e⚠ Рядом летит снаряд!"), true);
                lastProjectileWarningTick = self.age;
            }
        }
        if (RedlineConfig.totemCounter && self.age - lastTotemCounterTick >= 60) {
            int totems = self.getOffHandStack().isOf(Items.TOTEM_OF_UNDYING) ? 1 : 0;
            for (int slot = 0; slot < 36; slot++) {
                if (self.getInventory().getStack(slot).isOf(Items.TOTEM_OF_UNDYING)) totems++;
            }
            self.sendMessage(net.minecraft.text.Text.literal("§6Тотемы: " + totems), true);
            lastTotemCounterTick = self.age;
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

        if (RedlineConfig.playerTrail && !RedlineConfig.lowEffects && self.age % 3 == 0) {
            for (PlayerEntity other : client.world.getPlayers()) {
                if (other != self && other.isAlive() && self.distanceTo(other) <= 25.0F) {
                    client.particleManager.addParticle(ParticleTypes.END_ROD,
                            other.getX(), other.getY() + 0.08, other.getZ(), 0.0, 0.015, 0.0);
                }
            }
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
                if (Math.abs(yawDelta) <= RedlineConfig.aimAssistFov && Math.abs(pitchDelta) <= RedlineConfig.aimAssistFov * 0.85F) {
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
                && self.distanceTo(target) <= RedlineConfig.killAuraRange && self.getAttackCooldownProgress(0.5F) >= 1.0F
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

        // Gold block fragments are emitted at points on a five-block orbit around the local player.
        // The effect is client-side only and is throttled to keep mobile rendering inexpensive.
        if (RedlineConfig.cubeOrbit && !RedlineConfig.lowEffects && self.age % 2 == 0
                && lastCubeOrbitTick != self.age) {
            lastCubeOrbitTick = self.age;
            BlockStateParticleEffect cube = new BlockStateParticleEffect(ParticleTypes.BLOCK, Blocks.GOLD_BLOCK.getDefaultState());
            for (int i = 0; i < 8; i++) {
                double angle = self.age * 0.055D + i * (Math.PI * 2.0D / 8.0D);
                double x = self.getX() + Math.cos(angle) * 5.0D;
                double z = self.getZ() + Math.sin(angle) * 5.0D;
                double y = self.getY() + 0.85D + Math.sin(angle * 2.0D) * 0.45D;
                client.particleManager.addParticle(cube, x, y, z, 0.0D, 0.015D, 0.0D);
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

        // KillAura: reacquire immediately when a target dies/disappears and resume
        // cleanly after respawn. Vanilla weapon cooldown is the only attack-rate limit.
        if (RedlineConfig.killAura) {
            try {
                if (lastAuraAttackTick > self.age) lastAuraAttackTick = -1;
                LivingEntity target = findTargetByUuid(client, self, currentAuraTarget);
                if (target == null) {
                    currentAuraTarget = null;
                    target = RedlineConfig.targetSelector
                            ? findCrosshairTarget(client, self) : findNextTarget(client, self, null);
                    if (target != null) currentAuraTarget = target.getUuid();
                }
                if (target != null && target.isAlive() && !target.isRemoved()) {
                    aimAt(self, target);
                    if (client.interactionManager != null
                            && self.distanceTo(target) <= RedlineConfig.killAuraRange
                            && self.canSee(target)
                            && self.getAttackCooldownProgress(0.5F) >= 1.0F
                            && prepareCriticalAttack(self, target)) {
                        if (RedlineConfig.autoWeapon) selectBestWeapon(self);
                        client.interactionManager.attackEntity(self, target);
                        self.swingHand(Hand.MAIN_HAND);
                        lastAuraAttackTick = self.age;
                    }
                } else {
                    currentAuraTarget = null;
                }
            } catch (RuntimeException exception) {
                currentAuraTarget = null;
                lastAuraAttackTick = -1;
            }
        } else {
            currentAuraTarget = null;
            lastAuraAttackTick = -1;
        }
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
                    && player.distanceTo(target) <= RedlineConfig.killAuraRange && player.canSee(target)) {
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
                && !(candidate instanceof PlayerEntity player && player.isCreative())
                && self.distanceTo(candidate) <= RedlineConfig.killAuraRange) {
            return candidate;
        }
        return findNextTarget(client, self, null);
    }

    private static LivingEntity findNextTarget(MinecraftClient client, PlayerEntity self, UUID currentUuid) {
        java.util.List<LivingEntity> targets = client.world.getEntitiesByClass(
                LivingEntity.class, self.getBoundingBox().expand(RedlineConfig.killAuraRange), candidate ->
                        candidate != self && !(candidate instanceof ArmorStandEntity)
                                && candidate.isAlive() && candidate.isAttackable() && !candidate.isRemoved()
                                && !candidate.isSpectator() && self.canSee(candidate)
                                && !(candidate instanceof PlayerEntity player && player.isCreative())
                                && self.distanceTo(candidate) <= RedlineConfig.killAuraRange);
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
                LivingEntity.class, self.getBoundingBox().expand(RedlineConfig.killAuraRange), entity ->
                        entity.getUuid().equals(uuid) && entity != self
                                && !(entity instanceof ArmorStandEntity) && entity.isAlive() && entity.isAttackable()
                                && !entity.isRemoved() && !entity.isSpectator() && self.canSee(entity)
                                && !(entity instanceof PlayerEntity player && player.isCreative())
                                && self.distanceTo(entity) <= RedlineConfig.killAuraRange)) return candidate;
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
