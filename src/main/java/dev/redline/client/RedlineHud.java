package dev.redline.client;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.text.Text;
import net.minecraft.entity.EquipmentSlot;
import org.lwjgl.glfw.GLFW;
import org.lwjgl.system.MemoryStack;

import java.nio.DoubleBuffer;

public final class RedlineHud {
    private static final int RED = 0xFFE02B36;
    private static final int WHITE = 0xFFF2F2F2;
    private static final int MUTED = 0xFFB8B8B8;
    private static final int PANEL = 0x9909090D;
    private static boolean wasMouseDown;
    private static boolean dragging;
    private static int dragOffsetX;
    private static int dragOffsetY;

    private RedlineHud() {}

    public static void tick(MinecraftClient client) {
        if (client.player == null || client.currentScreen != null) {
            dragging = false;
            wasMouseDown = false;
            return;
        }

        long handle = client.getWindow().getHandle();
        boolean mouseDown = GLFW.glfwGetMouseButton(handle, GLFW.GLFW_MOUSE_BUTTON_LEFT) == GLFW.GLFW_PRESS;
        try (MemoryStack stack = MemoryStack.stackPush()) {
            DoubleBuffer mx = stack.mallocDouble(1);
            DoubleBuffer my = stack.mallocDouble(1);
            GLFW.glfwGetCursorPos(handle, mx, my);
            int mouseX = (int) (mx.get(0) * client.getWindow().getScaledWidth() / client.getWindow().getWidth());
            int mouseY = (int) (my.get(0) * client.getWindow().getScaledHeight() / client.getWindow().getHeight());

            int width = client.textRenderer.getWidth("REDLINE CLIENT") + 14;
            int height = 16;
            int x = watermarkX(client, width);
            int y = watermarkY(client, height);

            if (mouseDown && !wasMouseDown && mouseX >= x && mouseX <= x + width
                    && mouseY >= y && mouseY <= y + height) {
                dragging = true;
                dragOffsetX = mouseX - x;
                dragOffsetY = mouseY - y;
            }
            if (dragging && mouseDown) {
                RedlineConfig.watermarkX = clamp(mouseX - dragOffsetX, 0,
                        client.getWindow().getScaledWidth() - width);
                RedlineConfig.watermarkY = clamp(mouseY - dragOffsetY, 0,
                        client.getWindow().getScaledHeight() - height);
            }
            if (dragging && !mouseDown) {
                dragging = false;
                RedlineConfig.save();
            }
            wasMouseDown = mouseDown;
        }
    }

    private static int watermarkX(MinecraftClient client, int width) {
        return RedlineConfig.watermarkX < 0
                ? client.getWindow().getScaledWidth() - width - 8
                : clamp(RedlineConfig.watermarkX, 0, client.getWindow().getScaledWidth() - width);
    }

    private static int watermarkY(MinecraftClient client, int height) {
        return RedlineConfig.watermarkY < 0
                ? client.getWindow().getScaledHeight() / 2 - height / 2
                : clamp(RedlineConfig.watermarkY, 0, client.getWindow().getScaledHeight() - height);
    }

    private static int clamp(int value, int min, int max) {
        return Math.max(min, Math.min(value, max));
    }

    public static void render(DrawContext context) {
        MinecraftClient client = MinecraftClient.getInstance();
        ClientPlayerEntity player = client.player;
        if (client.options.hudHidden || client.currentScreen instanceof RedlineClickGui) return;

        String watermark = "REDLINE CLIENT";
        int watermarkWidth = client.textRenderer.getWidth(watermark);
        int watermarkX = watermarkX(client, watermarkWidth + 14);
        int watermarkY = watermarkY(client, 16);
        context.fill(watermarkX, watermarkY, watermarkX + watermarkWidth + 14,
                watermarkY + 16, PANEL);
        context.fill(watermarkX, watermarkY, watermarkX + 2, watermarkY + 16, RED);
        context.drawTextWithShadow(client.textRenderer, Text.literal(watermark),
                watermarkX + 7, watermarkY + 4, WHITE);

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
