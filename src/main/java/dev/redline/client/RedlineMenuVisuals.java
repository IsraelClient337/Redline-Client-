package dev.redline.client;

import net.minecraft.client.gl.RenderPipelines;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.widget.ClickableWidget;
import net.minecraft.util.Identifier;

import java.util.List;

public final class RedlineMenuVisuals {
    private static final Identifier BACKGROUND =
            Identifier.of("redlineclient", "textures/gui/background.jpg");
    private static final int TEXTURE_WIDTH = 384;
    private static final int TEXTURE_HEIGHT = 216;

    private RedlineMenuVisuals() {}

    public static void render(DrawContext context, int width, int height) {
        // Draw the same fixed image every frame: no scrolling, particles, zoom or parallax.
        context.drawTexture(RenderPipelines.GUI_TEXTURED, BACKGROUND,
                0, 0, 0.0F, 0.0F, width, height, TEXTURE_WIDTH, TEXTURE_HEIGHT);
        context.fill(0, 0, width, height, 0x26000000);
    }

    public static void positionButtons(List<? extends ClickableWidget> buttons, int width, int height) {
        int gap = 4;
        int totalHeight = 0;
        for (ClickableWidget button : buttons) totalHeight += button.getHeight() + gap;
        int y = Math.max(8, height - totalHeight - 10);
        for (ClickableWidget button : buttons) {
            button.setPosition(12, y);
            y += button.getHeight() + gap;
        }
    }
}
