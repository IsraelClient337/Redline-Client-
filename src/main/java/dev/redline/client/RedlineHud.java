package dev.redline.client;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.client.network.PlayerListEntry;

import java.util.Locale;

public final class RedlineHud {
    private static final int PANEL = 0x9908080C;
    private static final int RED = 0xFFF20D3A;
    private RedlineHud() {}

    public static void tick(MinecraftClient client) { }

    public static void render(DrawContext context) {
        MinecraftClient client = MinecraftClient.getInstance();
        ClientPlayerEntity player = client.player;
        if (client.options.hudHidden || client.currentScreen instanceof RedlineClickGui || player == null) return;

        int rows = (RedlineConfig.fps ? 1 : 0) + (RedlineConfig.coordinates ? 1 : 0)
                + (RedlineConfig.armor ? 1 : 0) + (RedlineConfig.pingHud ? 1 : 0)
                + (RedlineConfig.directionHud ? 1 : 0) + (RedlineConfig.speedHud ? 1 : 0)
                + (RedlineConfig.biomeHud ? 1 : 0) + (RedlineConfig.worldTimeHud ? 1 : 0);
        if (rows == 0) return;
        int x = 8, y = 8, lineHeight = RedlineConfig.compactHud ? 11 : 13;
        int height = rows * lineHeight + 8, width = 190;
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
        if (RedlineConfig.pingHud) {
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
            draw(context, client, "ВРЕМЯ  " + (client.world.getTimeOfDay() % 24000L), x, ty);
        }
    }

    private static void draw(DrawContext context, MinecraftClient client, String text, int x, int y) {
        context.drawTextWithShadow(client.textRenderer, text, x + 8, y, 0xFFF5E8EC);
    }
}
