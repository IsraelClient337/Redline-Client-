package dev.redline.client;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.util.Identifier;

public final class RedlineMenuVisuals {
    private static final Identifier BACKGROUND =
            Identifier.of("redlineclient", "textures/gui/background.jpg");

    private RedlineMenuVisuals() {}

    public static void render(DrawContext context, int width, int height) {
        // Background drawing is omitted until the mapped texture pipeline is verified.
        // Subtle dark tint keeps the vanilla menu labels readable.
        context.fill(0, 0, width, height, 0x18000000);
    }
}
