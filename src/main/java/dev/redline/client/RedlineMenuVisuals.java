package dev.redline.client;

import net.minecraft.client.gui.DrawContext;

public final class RedlineMenuVisuals {
    private RedlineMenuVisuals() {}

    public static void render(DrawContext context, int width, int height) {
        context.fill(0, 0, width, height, 0xFF09070D);
        for (int i = 0; i < 18; i++) {
            int y = i * height / 18;
            context.fill(0, y, width, y + Math.max(1, height / 90), 0x183A1720);
        }
        int cx = width * 3 / 4;
        int cy = height / 2 + 4;
        context.fill(cx - 90, cy - 120, cx + 90, cy + 145, 0x18220E18);
        // Stylized anime-inspired silhouette, drawn with lightweight GUI primitives.
        context.fill(cx - 42, cy - 82, cx + 42, cy + 22, 0xFF17121D);
        context.fill(cx - 35, cy - 76, cx + 35, cy + 5, 0xFFFFD9D0);
        context.fill(cx - 45, cy - 100, cx + 45, cy - 45, 0xFF211321);
        context.fill(cx - 52, cy - 62, cx - 31, cy + 72, 0xFF211321);
        context.fill(cx + 31, cy - 62, cx + 52, cy + 72, 0xFF211321);
        context.fill(cx - 26, cy - 18, cx - 8, cy - 13, 0xFF49243A);
        context.fill(cx + 8, cy - 18, cx + 26, cy - 13, 0xFF49243A);
        context.fill(cx - 22, cy - 17, cx - 13, cy - 15, 0xFFFF7890);
        context.fill(cx + 13, cy - 17, cx + 22, cy - 15, 0xFFFF7890);
        context.fill(cx - 7, cy + 5, cx + 7, cy + 8, 0xFFB65C72);
        context.fill(cx - 70, cy + 30, cx + 70, cy + 145, 0xFF17131E);
        context.fill(cx - 70, cy + 30, cx + 70, cy + 35, 0xFFE02B36);
        context.fill(0, height - 3, width, height, 0xFFE02B36);
        context.drawTextWithShadow(net.minecraft.client.MinecraftClient.getInstance().textRenderer,
                "REDLINE CLIENT", 18, 18, 0xFFE02B36);
        context.drawTextWithShadow(net.minecraft.client.MinecraftClient.getInstance().textRenderer,
                "VISUAL EDITION", 19, 31, 0xFFDDCBD0);
    }
}
