package dev.redline.client;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.entity.EquipmentSlot;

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
                + (RedlineConfig.armor ? 1 : 0);
        if (rows == 0) return;
        int x = 8, y = 8, lineHeight = RedlineConfig.compactHud ? 11 : 13;
        int height = rows * lineHeight + 8, width = 142;
        context.fill(x, y, x + width, y + height, PANEL);
        context.fill(x, y, x + 2, y + height, RED);
        int ty = y + 5;
        if (RedlineConfig.fps) {
            context.drawTextWithShadow(client.textRenderer, "FPS  " + client.getCurrentFps(), x + 8, ty, 0xFFF5E8EC);
            ty += lineHeight;
        }
        if (RedlineConfig.coordinates) {
            String coords = String.format(java.util.Locale.ROOT, "XYZ  %.1f / %.1f / %.1f",
                    player.getX(), player.getY(), player.getZ());
            context.drawTextWithShadow(client.textRenderer, coords, x + 8, ty, 0xFFF5E8EC);
            ty += lineHeight;
        }
        if (RedlineConfig.armor) {
            int pieces = 0;
            for (EquipmentSlot slot : new EquipmentSlot[]{EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET})
                if (!player.getEquippedStack(slot).isEmpty()) pieces++;
            context.drawTextWithShadow(client.textRenderer, "ARMOR  " + pieces + "/4", x + 8, ty, 0xFFA99AA0);
        }
    }
}
