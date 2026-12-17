package dev.redline.client;

import net.minecraft.client.gui.widget.ClickableWidget;

import java.util.List;

public final class RedlineMenuVisuals {
    private RedlineMenuVisuals() {}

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
