package dev.redline.client;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.widget.ClickableWidget;

import java.util.List;

public final class RedlineMenuVisuals {
    private static final int RED = 0xFFE52B42;

    private RedlineMenuVisuals() {}

    public static void renderOverlay(DrawContext context, int width, int height) {
        int panelWidth = Math.min(250, Math.max(190, width / 3));
        context.fill(0, 0, panelWidth, height, 0xB5090B12);
        context.fill(0, 0, 3, height, RED);
        context.fill(18, Math.max(18, height / 2 - 112), 22, Math.max(46, height / 2 - 76), RED);
        context.drawTextWithShadow(net.minecraft.client.MinecraftClient.getInstance().textRenderer,
                "REDLINE", 32, Math.max(18, height / 2 - 110), 0xFFF4F2F5);
        context.drawTextWithShadow(net.minecraft.client.MinecraftClient.getInstance().textRenderer,
                "CLIENT  /  1.21.11", 32, Math.max(35, height / 2 - 92), RED);
        context.drawTextWithShadow(net.minecraft.client.MinecraftClient.getInstance().textRenderer,
                "A cleaner way to play.", 20, Math.max(62, height / 2 - 58), 0xFFAAAAB5);
    }

    public static void positionButtons(List<? extends ClickableWidget> buttons, int width, int height) {
        int gap = 5;
        int totalHeight = 0;
        for (ClickableWidget button : buttons) totalHeight += button.getHeight() + gap;
        int y = Math.max(8, height - totalHeight - 16);
        for (ClickableWidget button : buttons) {
            button.setPosition(18, y);
            y += button.getHeight() + gap;
        }
    }
}
