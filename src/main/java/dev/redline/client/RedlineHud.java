package dev.redline.client;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.text.Text;
import net.minecraft.entity.EquipmentSlot;

public final class RedlineHud {
    private static final int RED = 0xFFE02B36;
    private static final int WHITE = 0xFFF2F2F2;
    private static final int MUTED = 0xFFB8B8B8;
    private static final int PANEL = 0x9909090D;

    private RedlineHud() {}

    public static void render(DrawContext context) {
        MinecraftClient client = MinecraftClient.getInstance();
        ClientPlayerEntity player = client.player;
        if (client.options.hudHidden || client.currentScreen instanceof RedlineClickGui) return;

        // Compact REDLINE watermark in the top-right corner.
        String watermark = "REDLINE CLIENT";
        int watermarkWidth = client.textRenderer.getWidth(watermark);
        int watermarkX = client.getWindow().getScaledWidth() - watermarkWidth - 20;
        context.fill(watermarkX - 7, 7, watermarkX + watermarkWidth + 7, 23, PANEL);
        context.fill(watermarkX - 7, 7, watermarkX - 5, 23, RED);
        context.drawTextWithShadow(client.textRenderer, Text.literal(watermark),
                watermarkX, 11, WHITE);

        if (player == null) return;

        int x = 7;
        int y = 7;
        int lineHeight = RedlineConfig.compactHud ? 11 : 13;
        int width = 112;
        int rows = (RedlineConfig.fps ? 1 : 0) + (RedlineConfig.coordinates ? 1 : 0)
                + (RedlineConfig.armor ? 1 : 0);
        if (rows == 0) return;
        int height = rows * lineHeight + 8;

        context.fill(x, y, x + width, y + height, PANEL);
        context.fill(x, y, x + 2, y + height, RED);
        int textY = y + 5;

        if (RedlineConfig.fps) {
            drawLine(context, client, "FPS  " + client.getCurrentFps(), x + 7, textY, WHITE);
            textY += lineHeight;
        }
        if (RedlineConfig.coordinates) {
            String coords = String.format(java.util.Locale.ROOT, "XYZ  %.1f / %.1f / %.1f",
                    player.getX(), player.getY(), player.getZ());
            drawLine(context, client, coords, x + 7, textY, WHITE);
            textY += lineHeight;
        }
        if (RedlineConfig.armor) {
            int pieces = 0;
            for (EquipmentSlot slot : new EquipmentSlot[]{EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET}) {
                if (!player.getEquippedStack(slot).isEmpty()) pieces++;
            }
            drawLine(context, client, "ARMOR  " + pieces + "/4", x + 7, textY, MUTED);
        }
    }

    private static void drawLine(DrawContext context, MinecraftClient client,
                                 String value, int x, int y, int color) {
        context.drawTextWithShadow(client.textRenderer, Text.literal(value), x, y, color);
    }
}
