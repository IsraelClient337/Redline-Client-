package dev.redline.client;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.client.network.PlayerListEntry;
import net.minecraft.item.Items;
import net.minecraft.item.ItemStack;

import java.util.Locale;

public final class RedlineHud {
    private static final int PANEL = 0x9908080C;
    private static int attackCps;
    private static int attackTicks;
    private static int combo;
    private static int comboTicks;
    private static float lastAttackCooldown = 1.0F;
    private static float lastDamage;
    private static int damageTicks;
    private static final int RED = 0xFFFFC928;
    private RedlineHud() {}

    public static void tick(MinecraftClient client) {
        if (client == null || client.player == null) return;
        float cooldown = client.player.getAttackCooldownProgress(1.0F);
        if (lastAttackCooldown >= 0.99F && cooldown < 0.99F) attackCps++;
        lastAttackCooldown = cooldown;
        if (++attackTicks >= 20) {
            attackTicks = 0;
            attackCps = 0;
        }
        if (comboTicks > 0) comboTicks--;
        else combo = 0;
        if (damageTicks > 0) damageTicks--;
        RedlineExtraHud.tick(client);
    }

    public static void recordConfirmedHit(float damage) {
        combo++;
        comboTicks = 40;
        if (damage > 0.0F) {
            lastDamage = damage;
            damageTicks = 40;
        }
        RedlineExtraHud.onConfirmedHit(damage);
    }

    public static void render(DrawContext context) {
        MinecraftClient client = MinecraftClient.getInstance();
        ClientPlayerEntity player = client.player;
        if (client.options.hudHidden || client.currentScreen instanceof RedlineClickGui || player == null) return;

        int rows = (RedlineConfig.fps ? 1 : 0) + (RedlineConfig.coordinates ? 1 : 0)
                + (RedlineConfig.armor ? 1 : 0) + (RedlineConfig.pingHud || RedlineConfig.pingDisplay ? 1 : 0)
                + (RedlineConfig.directionHud ? 1 : 0) + (RedlineConfig.speedHud ? 1 : 0)
                + (RedlineConfig.biomeHud ? 1 : 0) + (RedlineConfig.worldTimeHud ? 1 : 0)
                + (RedlineConfig.cpsDisplay || RedlineConfig.cpsCounter ? 1 : 0)
                + (RedlineConfig.comboCounter ? 1 : 0) + (RedlineConfig.fpsMonitor ? 1 : 0)
                + (RedlineConfig.damageIndicator && damageTicks > 0 ? 1 : 0);
        boolean hasHudExtras = RedlineConfig.keystrokes || RedlineConfig.targetHud || RedlineConfig.arrayList || RedlineConfig.inventoryHud || RedlineConfig.duelInfoHud || RedlineConfig.playerRadarHud || RedlineConfig.potionStatusHud || RedlineConfig.watermarkHud || RedlineConfig.notificationsHud || RedlineConfig.consumableHud || RedlineConfig.playerInfoHud || RedlineConfig.ambientParticles || RedlineConfig.hitBubbles;
        if (rows == 0 && !hasHudExtras && !RedlineConfig.particles) return;
        if (RedlineConfig.particles && !RedlineConfig.lowEffects) renderSquareParticles(context, client, player);
        if (rows == 0 && !hasHudExtras) return;
        int x = 8, y = 8, lineHeight = RedlineConfig.compactHud ? 11 : 13;
        int height = Math.max(8, rows * lineHeight + 8), width = 190;
        context.fill(x, y, x + width, y + height, PANEL);
        context.fill(x, y, x + 2, y + height, RED);
        int ty = y + 5;
        if (RedlineConfig.fps) {
            draw(context, client, "КАДРЫ  " + client.getCurrentFps(), x, ty); ty += lineHeight;
        }
        if (RedlineConfig.coordinates) {
            String coords = String.format(Locale.ROOT, "XYZ  %.1f / %.1f / %.1f", player.getX(), player.getY(), player.getZ());
            draw(context, client, coords, x, ty); ty += lineHeight;
        }
        if (RedlineConfig.armor) {
            int pieces = 0;
            for (EquipmentSlot slot : new EquipmentSlot[]{EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET})
                if (!player.getEquippedStack(slot).isEmpty()) pieces++;
            draw(context, client, "БРОНЯ  " + pieces + "/4", x, ty); ty += lineHeight;
        }
        if (RedlineConfig.pingHud || RedlineConfig.pingDisplay) {
            PlayerListEntry entry = client.getNetworkHandler() == null ? null : client.getNetworkHandler().getPlayerListEntry(player.getUuid());
            draw(context, client, "ПИНГ  " + (entry == null ? "--" : entry.getLatency() + " ms"), x, ty); ty += lineHeight;
        }
        if (RedlineConfig.directionHud) {
            String[] directions = {"Ю", "З", "С", "В"};
            int index = Math.floorMod(Math.round(player.getYaw() / 90.0f), 4);
            draw(context, client, "НАПРАВЛЕНИЕ  " + directions[index], x, ty); ty += lineHeight;
        }
        if (RedlineConfig.speedHud) {
            double speed = Math.sqrt(player.getVelocity().x * player.getVelocity().x + player.getVelocity().z * player.getVelocity().z) * 20.0;
            draw(context, client, String.format(Locale.ROOT, "СКОРОСТЬ  %.2f м/с", speed), x, ty); ty += lineHeight;
        }
        if (RedlineConfig.biomeHud) {
            String biome = client.world == null ? "--" : client.world.getBiome(player.getBlockPos()).getKey()
                    .map(key -> key.getValue().toString()).orElse("неизвестно");
            draw(context, client, "БИОМ  " + biome, x, ty); ty += lineHeight;
        }
        if (RedlineConfig.worldTimeHud && client.world != null) {
            draw(context, client, "ВРЕМЯ  " + (client.world.getTimeOfDay() % 24000L), x, ty); ty += lineHeight;
        }
        if (RedlineConfig.cpsDisplay || RedlineConfig.cpsCounter) {
            draw(context, client, "CPS  " + attackCps, x, ty); ty += lineHeight;
        }
        if (RedlineConfig.comboCounter) {
            draw(context, client, "COMBO  " + combo, x, ty); ty += lineHeight;
        }
        if (RedlineConfig.fpsMonitor) {
            draw(context, client, "FPS MONITOR  " + client.getCurrentFps(), x, ty); ty += lineHeight;
        }
        if (RedlineConfig.damageIndicator && damageTicks > 0) {
            draw(context, client, String.format(Locale.ROOT, "DAMAGE  -%.1f", lastDamage), x, ty); ty += lineHeight;
        }
        if (RedlineConfig.keystrokes) {
            int ky = y + height + 8;
            context.fill(x, ky, x + 82, ky + 64, PANEL);
            drawKey(context, client, "W", x + 31, ky + 3, client.options.forwardKey.isPressed());
            drawKey(context, client, "A", x + 8, ky + 23, client.options.leftKey.isPressed());
            drawKey(context, client, "S", x + 31, ky + 23, client.options.backKey.isPressed());
            drawKey(context, client, "D", x + 54, ky + 23, client.options.rightKey.isPressed());
            drawWideKey(context, client, "SPACE", x + 8, ky + 44, 66, client.options.jumpKey.isPressed());
        }
        if (RedlineConfig.targetHud && client.crosshairTarget instanceof net.minecraft.util.hit.EntityHitResult hit
                && hit.getEntity() instanceof net.minecraft.entity.LivingEntity target) {
            int tx = client.getWindow().getScaledWidth() / 2 + 12;
            int tyHud = client.getWindow().getScaledHeight() / 2 + 12;
            context.fill(tx, tyHud, tx + 132, tyHud + 34, PANEL);
            context.fill(tx, tyHud, tx + 2, tyHud + 34, RED);
            draw(context, client, target.getName().getString(), tx, tyHud + 5);
            draw(context, client, String.format(Locale.ROOT, "%.1f / %.1f HP", target.getHealth(), target.getMaxHealth()), tx, tyHud + 19);
        }
        if (RedlineConfig.pvpStatusHud) {
            int right = client.getWindow().getScaledWidth() - 8;
            int bottom = client.getWindow().getScaledHeight() - 8;
            int panelW = 142, panelH = 48;
            int px = right - panelW, py = bottom - panelH;
            context.fill(px, py, right, bottom, PANEL);
            context.fill(px, py, px + 2, bottom, RED);
            context.drawItem(Items.TOTEM_OF_UNDYING.getDefaultStack(), px + 7, py + 5);
            context.drawTextWithShadow(client.textRenderer, "×" + player.getInventory().count(Items.TOTEM_OF_UNDYING), px + 27, py + 10, 0xFFFFD65A);
            context.drawItem(Items.ENDER_PEARL.getDefaultStack(), px + 62, py + 5);
            context.drawTextWithShadow(client.textRenderer, "×" + player.getInventory().count(Items.ENDER_PEARL), px + 82, py + 10, 0xFFF1F6FC);
            context.drawItem(Items.GOLDEN_APPLE.getDefaultStack(), px + 7, py + 27);
            context.drawTextWithShadow(client.textRenderer, "×" + player.getInventory().count(Items.GOLDEN_APPLE), px + 27, py + 32, 0xFFF1F6FC);
            int armorX = px + 62;
            for (EquipmentSlot slot : new EquipmentSlot[]{EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET}) {
                ItemStack stack = player.getEquippedStack(slot);
                if (stack.isEmpty()) continue;
                int remaining = stack.isDamageable() ? Math.max(0, stack.getMaxDamage() - stack.getDamage()) : 0;
                int percent = stack.isDamageable() ? remaining * 100 / Math.max(1, stack.getMaxDamage()) : 100;
                context.drawItem(stack, armorX, py + 25);
                context.drawTextWithShadow(client.textRenderer, percent + "%", armorX + 18, py + 32,
                        percent <= 20 ? 0xFFFF5555 : percent <= 45 ? 0xFFFFC928 : 0xFF8FE39A);
                armorX += 20;
                if (armorX > right - 18) break;
            }
        }
        if (RedlineConfig.targetDistanceHud && client.crosshairTarget instanceof net.minecraft.util.hit.EntityHitResult distanceHit) {
            double distance = player.distanceTo(distanceHit.getEntity());
            String value = String.format(Locale.ROOT, "DIST  %.1f m", distance);
            int tx = client.getWindow().getScaledWidth() / 2 + 12;
            int tyHud = client.getWindow().getScaledHeight() / 2 + 52;
            context.fill(tx, tyHud, tx + client.textRenderer.getWidth(value) + 18, tyHud + 18, PANEL);
            context.drawTextWithShadow(client.textRenderer, value, tx + 8, tyHud + 5, RED);
        }
        if (RedlineConfig.cooldownHud) {
            float progress = player.getAttackCooldownProgress(1.0F);
            int cx = client.getWindow().getScaledWidth() / 2 - 42;
            int cy = client.getWindow().getScaledHeight() / 2 + 34;
            context.fill(cx, cy, cx + 84, cy + 7, PANEL);
            context.fill(cx, cy, cx + Math.round(84 * progress), cy + 7, RED);
            String state = progress >= 0.99F ? "READY" : Math.round(progress * 100) + "%";
            context.drawCenteredTextWithShadow(client.textRenderer, state, cx + 42, cy + 9, 0xFFF1F6FC);
        }

        if (RedlineConfig.duelInfoHud) {
            int dx = 8, dy = client.getWindow().getScaledHeight() - 54;
            context.fill(dx, dy, dx + 126, dy + 42, PANEL);
            context.fill(dx, dy, dx + 2, dy + 42, RED);
            draw(context, client, "DUEL STATS", dx, dy + 5);
            draw(context, client, "HITS  " + combo + "   LAST  " + String.format(Locale.ROOT, "%.1f", lastDamage),
                    dx, dy + 21);
        }

        if (RedlineConfig.inventoryHud) {
            int slots = 9, cell = 20;
            int totalW = slots * cell;
            int ix = (client.getWindow().getScaledWidth() - totalW) / 2;
            int iy = client.getWindow().getScaledHeight() - 52;
            context.fill(ix - 3, iy - 3, ix + totalW + 3, iy + cell + 3, PANEL);
            for (int slot = 0; slot < slots; slot++) {
                int sx = ix + slot * cell;
                context.fill(sx, iy, sx + 18, iy + 18, slot == player.getInventory().getSelectedSlot()
                        ? 0xAA9B6A16 : 0x7730200A);
                ItemStack stack = player.getInventory().getStack(slot);
                if (!stack.isEmpty()) context.drawItem(stack, sx + 1, iy + 1);
                if (!stack.isEmpty() && stack.getCount() > 1)
                    context.drawStackOverlay(client.textRenderer, stack, sx + 1, iy + 1);
            }
        }

        if (RedlineConfig.potionStatusHud) {
            int px = client.getWindow().getScaledWidth() - 138;
            int py = 8;
            int row = 0;
            for (var effect : player.getStatusEffects()) {
                if (row >= 6) break;
                String name = effect.getEffectType().value().getName().getString();
                int seconds = Math.max(0, effect.getDuration() / 20);
                String duration = String.format(Locale.ROOT, "%d:%02d", seconds / 60, seconds % 60);
                context.fill(px, py + row * 15, px + 130, py + row * 15 + 13, PANEL);
                context.drawTextWithShadow(client.textRenderer, name + " " + duration,
                        px + 4, py + row * 15 + 3, 0xFFF1F6FC);
                row++;
            }
        }

        if (RedlineConfig.playerRadarHud && client.world != null) {
            int rx = client.getWindow().getScaledWidth() - 58;
            int ry = client.getWindow().getScaledHeight() / 2;
            context.fill(rx - 42, ry - 42, rx + 42, ry + 42, PANEL);
            context.fill(rx - 1, ry - 1, rx + 2, ry + 2, RED);
            double yaw = Math.toRadians(player.getYaw());
            for (var other : client.world.getPlayers()) {
                if (other == player || !other.isAlive()) continue;
                double dx = other.getX() - player.getX();
                double dz = other.getZ() - player.getZ();
                double forward = -(dx * -Math.sin(yaw) + dz * Math.cos(yaw));
                double side = dx * Math.cos(yaw) - dz * Math.sin(yaw);
                int dotX = rx + (int) Math.round(Math.max(-34, Math.min(34, side * 1.1)));
                int dotY = ry + (int) Math.round(Math.max(-34, Math.min(34, forward * 1.1)));
                context.fill(dotX - 2, dotY - 2, dotX + 3, dotY + 3, 0xFFFF5B5B);
            }
        }

        if (RedlineConfig.arrayList) {
            String[] active = {
                    RedlineConfig.killAura ? "KillAura" : null, RedlineConfig.spider ? "Spider" : null,
                    RedlineConfig.noFall ? "NoFall" : null, RedlineConfig.autoSprint ? "AutoSprint" : null,
                    RedlineConfig.playerTrail ? "Player Trail" : null, RedlineConfig.jumpCircle ? "Jump Circle" : null,
                    RedlineConfig.jumpEffect ? "Jump Effect" : null, RedlineConfig.motionBlur ? "Motion Blur" : null,
                    RedlineConfig.targetEsp ? "Target ESP" : null, RedlineConfig.tracers ? "Tracers" : null,
                    RedlineConfig.damageIndicator ? "Damage Indicator" : null, RedlineConfig.killEffect ? "Kill Effect" : null,
                    RedlineConfig.playerChams ? "Player Chams" : null, RedlineConfig.cpsCounter ? "CPS Counter" : null,
                    RedlineConfig.aimAssist ? "Aim Assist" : null, RedlineConfig.triggerBot ? "TriggerBot" : null,
                    RedlineConfig.criticals ? "Criticals" : null, RedlineConfig.autoWeapon ? "Auto Weapon" : null,
                    RedlineConfig.targetSelector ? "Target Selector" : null, RedlineConfig.comboCounter ? "Combo Counter" : null,
                    RedlineConfig.hitParticles ? "Hit Particles" : null, RedlineConfig.step ? "Step" : null,
                    RedlineConfig.parkour ? "Parkour" : null, RedlineConfig.inventoryMove ? "Inventory Move" : null,
                    RedlineConfig.targetHud ? "Target HUD" : null, RedlineConfig.keystrokes ? "Keystrokes" : null,
                    RedlineConfig.cpsDisplay ? "CPS Display" : null, RedlineConfig.pingDisplay ? "Ping Display" : null,
                    RedlineConfig.entityCulling ? "Entity Culling" : null, RedlineConfig.particleLimiter ? "Particle Limiter" : null,
                    RedlineConfig.dynamicFps ? "Dynamic FPS" : null, RedlineConfig.redlineOptimization ? "Optimization" : null,
                    RedlineConfig.fpsMonitor ? "FPS Monitor" : null, RedlineConfig.fulbright ? "Fulbright" : null,
                    RedlineConfig.xray ? "X-Ray" : null, RedlineConfig.playerHitboxes ? "Hitboxes" : null,
                    RedlineConfig.playerEsp ? "Player ESP" : null, RedlineConfig.playerChams ? "Player Chams" : null,
                    RedlineConfig.hitSounds ? "Hit Sounds" : null, RedlineConfig.hitParticles ? "Hit Particles" : null,
                    RedlineConfig.autoRespawn ? "Auto Respawn" : null, RedlineConfig.inventoryMove ? "Inventory Move" : null,
                    RedlineConfig.parkour ? "Parkour" : null, RedlineConfig.step ? "Step" : null,
                    RedlineConfig.playerOptimization ? "Player Optimization" : null,
                    RedlineConfig.lowGraphicsProfile ? "Low Graphics" : null,
                    RedlineConfig.projectileTrails ? "Projectile Trails" : null
            };
            int ay = 8;
            for (String module : active) if (module != null) {
                int w = client.textRenderer.getWidth(module);
                context.fill(client.getWindow().getScaledWidth() - w - 18, ay - 2, client.getWindow().getScaledWidth() - 6, ay + 10, PANEL);
                context.drawTextWithShadow(client.textRenderer, module, client.getWindow().getScaledWidth() - w - 12, ay, RED);
                ay += 13;
            }
        }
        RedlineExtraHud.render(context, client);
    }

    // Tiny screen-space squares: fixed particle count, no entity scans or per-frame allocations.
    // This keeps the visual effect inexpensive on mobile devices.
    private static void renderSquareParticles(DrawContext context, MinecraftClient client, ClientPlayerEntity player) {
        int centerX = client.getWindow().getScaledWidth() / 2;
        int centerY = client.getWindow().getScaledHeight() / 2;
        double age = player.age;
        for (int i = 0; i < 14; i++) {
            double phase = age * 0.035D + i * 2.399963D;
            int rise = (int) ((age * 0.8D + i * 17.0D) % 76.0D);
            int radius = 24 + (i % 4) * 13;
            int px = centerX + (int) (Math.sin(phase) * radius) + (i % 3 - 1) * 5;
            int py = centerY + 42 - rise;
            int size = 3 + (i % 3);
            if (py < 4 || py > client.getWindow().getScaledHeight() - 4) continue;
            context.fill(px, py, px + size, py + size, 0xBFFFC928);
        }
    }

    private static void drawKey(DrawContext context, MinecraftClient client, String key, int x, int y, boolean pressed) {
        context.fill(x, y, x + 19, y + 18, pressed ? 0xFF174B78 : PANEL);
        context.drawCenteredTextWithShadow(client.textRenderer, key, x + 9, y + 5, 0xFFF5E8EC);
    }

    private static void drawWideKey(DrawContext context, MinecraftClient client, String key,
                                    int x, int y, int width, boolean pressed) {
        context.fill(x, y, x + width, y + 16, pressed ? 0xFF174B78 : PANEL);
        context.drawCenteredTextWithShadow(client.textRenderer, key, x + width / 2, y + 4, 0xFFF5E8EC);
    }

    private static void draw(DrawContext context, MinecraftClient client, String text, int x, int y) {
        context.drawTextWithShadow(client.textRenderer, text, x + 8, y, 0xFFF5E8EC);
    }
}
