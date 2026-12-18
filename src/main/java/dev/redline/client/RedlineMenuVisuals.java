package dev.redline.client;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.widget.ClickableWidget;

import java.util.List;

public final class RedlineMenuVisuals {
    private static final int RED = 0xFFFF3157;
    private static final int RED_DARK = 0xFF8D1835;
    private static final int WHITE = 0xFFF8F1F5;
    private static final int MUTED = 0xFFD7AAB8;

    private RedlineMenuVisuals() {}

    public static void renderOverlay(DrawContext context, int width, int height) {
        var renderer = MinecraftClient.getInstance().textRenderer;
        // A subtle dark glass plate keeps the buttons readable without hiding the wallpaper.
        int left = Math.max(12, width * 7 / 100);
        int top = Math.max(12, height * 39 / 100);
        int right = Math.min(width - 12, left + width * 43 / 100);
        int bottom = Math.min(height - 12, top + height * 52 / 100);
        context.fill(left - 8, top - 18, right + 8, bottom + 8, 0x6506000B);
        context.fill(left - 8, top - 18, right + 8, top - 16, RED_DARK);

        context.drawTextWithShadow(renderer, "REDLINE", left, Math.max(12, height * 7 / 100), RED);
        context.drawTextWithShadow(renderer, "CLIENT  /  FABRIC 1.21.11",
                left, Math.max(25, height * 7 / 100 + 15), WHITE);

        String tagline = "Play with style...";
        int taglineWidth = renderer.getWidth(tagline);
        context.drawTextWithShadow(renderer, tagline, width - taglineWidth - 18,
                height - 24, RED);
        context.fill(width - taglineWidth - 20, height - 9, width - 18, height - 7, RED);
    }

    public static void renderModernButtons(DrawContext context,
            List<? extends ClickableWidget> buttons, int mouseX, int mouseY) {
        var renderer = MinecraftClient.getInstance().textRenderer;
        for (int i = 0; i < buttons.size(); i++) {
            ClickableWidget button = buttons.get(i);
            int x = button.getX(), y = button.getY();
            int w = button.getWidth(), h = button.getHeight();
            boolean hovered = mouseX >= x && mouseX < x + w && mouseY >= y && mouseY < y + h;
            int fill = hovered ? 0xD52A0718 : 0xC90B050D;
            context.fill(x, y, x + w, y + h, fill);
            context.fill(x, y, x + w, y + 2, hovered ? 0xFFFF8198 : RED);
            context.fill(x, y + h - 2, x + w, y + h, RED_DARK);
            context.fill(x, y, x + 3, y + h, RED);
            context.fill(x + w - 2, y, x + w, y + h, 0xAAE52B55);

            String label = button.getMessage().getString();
            int tx = x + (w - renderer.getWidth(label)) / 2;
            int ty = y + (h - 8) / 2;
            context.drawTextWithShadow(renderer, label, tx, ty,
                    button.active ? WHITE : 0xFF88818A);
        }
    }

    public static void positionButtons(List<? extends ClickableWidget> buttons,
            int width, int height) {
        if (buttons.isEmpty()) return;
        int left = Math.max(12, width * 7 / 100);
        int top = Math.max(12, height * 42 / 100);
        int mainWidth = Math.max(120, Math.min(width * 43 / 100, width - left - 16));
        int buttonHeight = Math.max(28, Math.min(46, height / 10));
        int gap = Math.max(5, Math.min(10, height / 65));
        int bottomWidth = Math.max(56, (mainWidth - gap) / 2);

        for (int i = 0; i < buttons.size(); i++) {
            ClickableWidget button = buttons.get(i);
            button.setDimensions(i < 3 ? mainWidth : bottomWidth, buttonHeight);
            if (i < 3) {
                button.setPosition(left, top + i * (buttonHeight + gap));
            } else {
                int slot = i - 3;
                button.setPosition(left + slot * (bottomWidth + gap),
                        top + 3 * (buttonHeight + gap));
            }
        }
    }
}
