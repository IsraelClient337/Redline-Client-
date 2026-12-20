package dev.redline.client;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.client.network.PlayerListEntry;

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
    }

    public static void recordConfirmedHit(float damage) {
        combo++;
        comboTicks = 40;
        if (damage > 0.0F) {
            lastDamage = damage;
            damageTicks = 40;
        }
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
        boolean hasHudExtras = RedlineConfig.keystrokes || RedlineConfig.targetHud || RedlineConfig.arrayList || RedlineConfig.equipmentHud;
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
        if (RedlineConfig.equipmentHud) {
            renderEquipmentHud(context, client, player);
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
    }


    private static void renderEquipmentHud(DrawContext context, MinecraftClient client, ClientPlayerEntity player) {
        int screenW = client.getWindow().getScaledWidth();
        int screenH = client.getWindow().getScaledHeight();
        int panelW = 126;
        int panelH = 28;
        int x = screenW - panelW - 8;
        int y = screenH - panelH - 8;

        int totemCount = 0;
        for (int i = 0; i < player.getInventory().size(); i++) {
            net.minecraft.item.ItemStack stack = player.getInventory().getStack(i);
            if (stack.isOf(net.minecraft.item.Items.TOTEM_OF_UNDYING)) totemCount += stack.getCount();
        }
        net.minecraft.item.ItemStack offhand = player.getOffHandStack();
        if (offhand.isOf(net.minecraft.item.Items.TOTEM_OF_UNDYING)) totemCount += offhand.getCount();

        context.fill(x, y, x + panelW, y + panelH, 0xB808090D);
        context.fill(x, y, x + 2, y + panelH, RED);

        net.minecraft.item.ItemStack totemIcon = new net.minecraft.item.ItemStack(net.minecraft.item.Items.TOTEM_OF_UNDYING);
        context.drawItem(totemIcon, x + 7, y + 6);
        context.drawTextWithShadow(client.textRenderer, Integer.toString(totemCount), x + 26, y + 10, 0xFFFFFFFF);

        EquipmentSlot[] slots = {EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET};
        int armorX = x + 48;
        for (int i = 0; i < slots.length; i++) {
            net.minecraft.item.ItemStack armorStack = player.getEquippedStack(slots[i]);
            if (!armorStack.isEmpty()) {
                context.drawItem(armorStack, armorX + i * 18, y + 6);
                context.drawStackOverlay(client.textRenderer, armorStack, armorX + i * 18, y + 6);
            } else {
                context.fill(armorX + i * 18 + 4, y + 10, armorX + i * 18 + 13, y + 18, 0x665A5D66);
            }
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
