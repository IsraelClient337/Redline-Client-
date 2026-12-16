package dev.redline.client;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

/** Short, lightweight brand intro shown once after entering a world. */
public final class RedlineIntroScreen extends Screen {
    private final long startedAt = System.currentTimeMillis();
    private static final long REDLINE_END = 1700L;
    private static final long CLIENT_END = 3050L;
    private static final long TOTAL_TIME = 3900L;

    public RedlineIntroScreen() {
        super(Component.literal("REDLINE"));
    }

    @Override
    public void tick() {
        if (System.currentTimeMillis() - startedAt >= TOTAL_TIME) {
            Minecraft.getInstance().setScreen(null);
        }
    }

    @Override
    public void render(GuiGraphics g, int mouseX, int mouseY, float partialTick) {
        long elapsed = System.currentTimeMillis() - startedAt;
        float fade = elapsed < 250L ? elapsed / 250.0F
                : elapsed > 3400L ? Math.max(0.0F, (TOTAL_TIME - elapsed) / 500.0F) : 1.0F;
        int alpha = Math.max(0, Math.min(255, (int)(fade * 220.0F)));
        int textAlpha = Math.max(0, Math.min(255, (int)(fade * 255.0F)));

        g.fill(0, 0, this.width, this.height, (alpha << 24) | 0x08050A);

        int centerX = this.width / 2;
        int centerY = this.height / 2;
        int pulse = (int)(Math.sin(elapsed / 180.0) * 12.0);
        int barWidth = 150 + pulse;
        g.fill(centerX - barWidth, centerY + 23, centerX + barWidth, centerY + 25,
                (textAlpha << 24) | 0xF20D3A);

        if (elapsed < REDLINE_END) {
            int a = Math.min(255, textAlpha);
            g.drawCenteredString(this.font, Component.literal("REDLINE"),
                    centerX, centerY - 12, (a << 24) | 0xFFFFFF);
        } else if (elapsed < CLIENT_END) {
            float phase = Math.min(1.0F, (elapsed - REDLINE_END) / 280.0F);
            int a = (int)(textAlpha * phase);
            g.drawCenteredString(this.font, Component.literal("CLIENT"),
                    centerX, centerY - 12, (a << 24) | 0xF20D3A);
        }

        super.render(g, mouseX, mouseY, partialTick);
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }

    @Override
    public boolean shouldCloseOnEsc() {
        return true;
    }
}
