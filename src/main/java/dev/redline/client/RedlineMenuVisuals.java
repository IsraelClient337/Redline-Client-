package dev.redline.client;

import net.minecraft.client.gui.DrawContext;

public final class RedlineMenuVisuals {
    private RedlineMenuVisuals() {}

    public static void render(DrawContext context, int width, int height) {
        final int tile = 32;
        for (int y = 0, row = 0; y < height; y += tile, row++) {
            for (int x = 0, col = 0; x < width; x += tile, col++) {
                int color = (((row + col) & 1) == 0) ? 0xFF21152F : 0xFF09090E;
                context.fill(x, y, Math.min(width, x + tile), Math.min(height, y + tile), color);
            }
        }
        context.fill(0, 0, width, height, 0x22000000);
    }
}
