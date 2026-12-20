package dev.redline.client;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.widget.ClickableWidget;
import net.minecraft.util.Identifier;

import java.util.List;
import java.util.Map;
import java.util.WeakHashMap;

public final class RedlineMenuVisuals {
    private static final int GOLD = 0xFFFFC928;
    private static final int GOLD_DARK = 0xFF94630A;
    private static final int WHITE = 0xFFF8F1F5;
    private static final Identifier MENU_BACKGROUND =
            Identifier.of("redlineclient", "textures/gui/israel_menu_background.png");
    private static final Map<ClickableWidget, Float> HOVER_PROGRESS = new WeakHashMap<>();

    private RedlineMenuVisuals() {}

    public static void renderBackdrop(DrawContext context, int width, int height) {
        // The previous implementation painted the whole title screen black and
        // never drew MENU_BACKGROUND, even though the texture was generated at build time.
        context.fill(0, 0, width, height, 0xFF050608);
        context.drawTexturedQuad(MENU_BACKGROUND,
                0, 0, width, height, 0.0F, 1.0F, 0.0F, 1.0F);
        // Keep the image visible while slightly reducing glare behind the menu buttons.
        context.fill(0, 0, width, height, 0x26301A00);
        context.fill(0, 0, width, height, 0x18FFC928);
    }

    public static void renderClickGuiBackdrop(DrawContext context, int width, int height) {
        context.fill(0, 0, width, height, 0xFF050608);
        context.drawTexturedQuad(MENU_BACKGROUND, 0, 0, width, height, 0.0F, 1.0F, 0.0F, 1.0F);
        context.fill(0, 0, width, height, 0xA60D0900);
        context.fill(0, 0, width, height, 0x18FFC928);
    }

    public static void renderClickGuiBackdrop(DrawContext context, int width, int height) {
        context.fill(0, 0, width, height, 0xFF050608);
        context.drawTexturedQuad(MENU_BACKGROUND, 0, 0, width, height, 0.0F, 1.0F, 0.0F, 1.0F);
        context.fill(0, 0, width, height, 0xA60D0900);
        context.fill(0, 0, width, height, 0x18FFC928);
    }

    public static void renderTitleMask(DrawContext context, int width, int height) {
        int left = Math.max(0, width / 2 - 190);
        int right = Math.min(width, width / 2 + 190);
        int bottom = Math.min(height, Math.max(96, height / 2 - 8));
        // Tint the logo area instead of covering the background with an opaque black box.
        context.fill(left, 0, right, bottom, 0x55301800);
    }

    public static void renderOverlay(DrawContext context, int width, int height) {
        var renderer = MinecraftClient.getInstance().textRenderer;
        int left = Math.max(12, width * 7 / 100);
        int top = Math.max(12, height * 7 / 100);
        context.drawTextWithShadow(renderer, "LUNARIS", left, top, GOLD);
    }

    public static void renderModernButtons(DrawContext context, List<? extends ClickableWidget> buttons, int mouseX, int mouseY) {
        var renderer = MinecraftClient.getInstance().textRenderer;
        long now = System.nanoTime();
        int index = 0;
        for (ClickableWidget button : buttons) {
            int x = button.getX(), y = button.getY(), w = button.getWidth(), h = button.getHeight();
            boolean hovered = button.active && mouseX >= x && mouseX < x + w && mouseY >= y && mouseY < y + h;
            float previous = HOVER_PROGRESS.getOrDefault(button, 0.0F);
            float progress = previous + ((hovered ? 1.0F : 0.0F) - previous) * 0.24F;
            HOVER_PROGRESS.put(button, progress);

            float pulse = (float) (0.5 + 0.5 * Math.sin(now / 520_000_000.0 + index * 0.72));
            int outerAlpha = Math.round(18 + progress * (34 + pulse * 24));
            int outerGlow = (outerAlpha << 24) | 0x00FFC928;
            context.fill(x - 2, y - 2, x + w + 2, y + h + 2, outerGlow);

            int baseAlpha = Math.round(202 + progress * 35);
            context.fill(x, y, x + w, y + h, (baseAlpha << 24) | 0x00081420);
            context.fill(x, y, x + w, y + 2, hovered ? 0xFFFFF0B5 : 0xFFFFC928);
            context.fill(x, y + h - 2, x + w, y + h, 0xFF94630A);
            context.fill(x, y, x + 2, y + h, 0xFFFFC928);
            context.fill(x + w - 2, y, x + w, y + h, 0xAAE3A51A);

            // A moving blue-white sheen gives each button a subtle idle animation.
            float sweep = (float) ((now / 3_200_000_000.0 + index * 0.19) % 1.0);
            int shineX = x + Math.round(sweep * (w + 24)) - 12;
            int shineAlpha = Math.round(18 + progress * 42);
            context.fill(Math.max(x + 2, shineX), y + 2, Math.min(x + w - 2, shineX + 9), y + h - 2,
                    (shineAlpha << 24) | 0x00FFF0B0);

            if (hovered) {
                context.fill(x + 3, y + 3, x + w - 3, y + 4, 0xA8FFF0B5);
            }
            String label = button.getMessage().getString();
            int labelColor = button.active ? (hovered ? 0xFFFFFFFF : WHITE) : 0xFF88818A;
            context.drawTextWithShadow(renderer, label,
                    x + (w - renderer.getWidth(label)) / 2, y + (h - 8) / 2, labelColor);
            index++;
        }
    }

    public static void positionButtons(List<? extends ClickableWidget> buttons, int width, int height) {
        if (buttons.isEmpty()) return;
        int left = Math.max(10, width * 2 / 100);
        int buttonWidth = Math.max(96, Math.min(176, width * 15 / 100));
        buttonWidth = Math.min(buttonWidth, Math.max(72, width - left * 2));
        int buttonHeight = Math.max(22, Math.min(29, height / 16)), gap = 5;
        int rows = buttons.size() <= 3 ? buttons.size() : 4;
        int totalHeight = rows * buttonHeight + (rows - 1) * gap;
        int top = Math.max(8, height - totalHeight - Math.max(10, height * 3 / 100));
        int halfWidth = Math.max(44, (buttonWidth - gap) / 2);
        for (int i = 0; i < buttons.size(); i++) {
            ClickableWidget button = buttons.get(i);
            button.setDimensions(buttonWidth, buttonHeight);
            if (i < 3) button.setPosition(left, top + i * (buttonHeight + gap));
            else {
                int slot = i - 3;
                button.setDimensions(halfWidth, buttonHeight);
                button.setPosition(left + slot * (halfWidth + gap), top + 3 * (buttonHeight + gap));
            }
        }
    }
}
