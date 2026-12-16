package dev.redline.client;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

public final class RedlineScreen extends Screen {
    public RedlineScreen() { super(Component.literal("REDLINE Client")); }

    @Override
    public void render(GuiGraphics g, int mouseX, int mouseY, float partialTick) {
        this.renderBackground(g, mouseX, mouseY, partialTick);
        int cx = this.width / 2;
        int cy = this.height / 2;
        int left = cx - 145, top = cy - 105;
        g.fill(left, top, left + 290, top + 210, 0xEE10070B);
        g.fill(left, top, left + 290, top + 3, 0xFFF20D3A);
        g.drawString(this.font, "REDLINE CLIENT", left + 16, top + 16, 0xFFF20D3A, false);
        g.drawString(this.font, "VISUAL MENU", left + 16, top + 38, 0xFFF5E8EC, false);
        String[] rows = {"Visuals", "Interface", "HUD", "About"};
        for (int i = 0; i < rows.length; i++) {
            int y = top + 68 + i * 29;
            g.fill(left + 14, y, left + 276, y + 23, 0xFF281019);
            g.fill(left + 14, y, left + 17, y + 23, 0xFFF20D3A);
            g.drawString(this.font, rows[i], left + 26, y + 8, 0xFFF5E8EC, false);
        }
        g.drawString(this.font, "Enter / assigned key - close", left + 16, top + 190, 0xFFB98B99, false);
        super.render(g, mouseX, mouseY, partialTick);
    }

    @Override public boolean isPauseScreen() { return false; }
}
