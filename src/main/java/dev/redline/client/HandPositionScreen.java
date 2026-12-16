package dev.redline.client;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.text.Text;

public final class HandPositionScreen extends Screen {
    private final Screen parent;
    private boolean leftHand = false;

    public HandPositionScreen(Screen parent) {
        super(Text.literal("REDLINE Hand Position Editor"));
        this.parent = parent;
    }

    private float get(int i) {
        return switch (i) {
            case 0 -> leftHand ? RedlineConfig.leftX : RedlineConfig.rightX;
            case 1 -> leftHand ? RedlineConfig.leftY : RedlineConfig.rightY;
            case 2 -> leftHand ? RedlineConfig.leftZ : RedlineConfig.rightZ;
            case 3 -> leftHand ? RedlineConfig.leftScale : RedlineConfig.rightScale;
            case 4 -> leftHand ? RedlineConfig.leftRotX : RedlineConfig.rightRotX;
            case 5 -> leftHand ? RedlineConfig.leftRotY : RedlineConfig.rightRotY;
            default -> leftHand ? RedlineConfig.leftRotZ : RedlineConfig.rightRotZ;
        };
    }

    private void set(int i, float v) {
        switch (i) {
            case 0 -> { if (leftHand) RedlineConfig.leftX = v; else RedlineConfig.rightX = v; }
            case 1 -> { if (leftHand) RedlineConfig.leftY = v; else RedlineConfig.rightY = v; }
            case 2 -> { if (leftHand) RedlineConfig.leftZ = v; else RedlineConfig.rightZ = v; }
            case 3 -> { if (leftHand) RedlineConfig.leftScale = Math.max(0.1F, Math.min(2.5F, v)); else RedlineConfig.rightScale = Math.max(0.1F, Math.min(2.5F, v)); }
            case 4 -> { if (leftHand) RedlineConfig.leftRotX = v; else RedlineConfig.rightRotX = v; }
            case 5 -> { if (leftHand) RedlineConfig.leftRotY = v; else RedlineConfig.rightRotY = v; }
            case 6 -> { if (leftHand) RedlineConfig.leftRotZ = v; else RedlineConfig.rightRotZ = v; }
        }
        RedlineConfig.save();
        clearAndInit();
    }

    private String name(int i) {
        return switch (i) {
            case 0 -> "X position";
            case 1 -> "Y position";
            case 2 -> "Z position";
            case 3 -> "Scale";
            case 4 -> "Rotate X";
            case 5 -> "Rotate Y";
            default -> "Rotate Z";
        };
    }

    @Override
    protected void init() {
        clearChildren();
        int panelWidth = Math.min(390, width - 20);
        int x = (width - panelWidth) / 2;
        int y = Math.max(8, (height - 350) / 2);
        int rowY = y + 72;
        addDrawableChild(ButtonWidget.builder(Text.literal(leftHand ? "Editing: LEFT hand" : "Editing: RIGHT hand"), b -> {
            leftHand = !leftHand;
            clearAndInit();
        }).dimensions(x + 12, y + 35, panelWidth - 24, 25).build());

        for (int i = 0; i < 7; i++) {
            final int index = i;
            int yy = rowY + i * 31;
            addDrawableChild(ButtonWidget.builder(Text.literal("-"), b -> set(index, get(index) - (index >= 4 ? 5.0F : index == 3 ? 0.05F : 0.02F)))
                    .dimensions(x + 12, yy, 34, 24).build());
            addDrawableChild(ButtonWidget.builder(Text.literal("+"), b -> set(index, get(index) + (index >= 4 ? 5.0F : index == 3 ? 0.05F : 0.02F)))
                    .dimensions(x + panelWidth - 46, yy, 34, 24).build());
        }
        addDrawableChild(ButtonWidget.builder(Text.literal("Reset hand"), b -> {
            for (int i = 0; i < 7; i++) setValueOnly(i, i == 3 ? 1.0F : 0.0F);
            RedlineConfig.save();
            clearAndInit();
        }).dimensions(x + 12, rowY + 7 * 31 + 3, (panelWidth - 30) / 2, 25).build());
        addDrawableChild(ButtonWidget.builder(Text.literal("Back"), b -> {
            RedlineConfig.save();
            client.setScreen(parent);
        }).dimensions(x + 18 + (panelWidth - 30) / 2, rowY + 7 * 31 + 3, (panelWidth - 30) / 2, 25).build());
    }

    private void setValueOnly(int i, float value) {
        boolean old = leftHand;
        setDirect(i, value, leftHand);
        leftHand = old;
    }

    private void setDirect(int i, float v, boolean left) {
        switch (i) {
            case 0 -> { if (left) RedlineConfig.leftX = v; else RedlineConfig.rightX = v; }
            case 1 -> { if (left) RedlineConfig.leftY = v; else RedlineConfig.rightY = v; }
            case 2 -> { if (left) RedlineConfig.leftZ = v; else RedlineConfig.rightZ = v; }
            case 3 -> { if (left) RedlineConfig.leftScale = v; else RedlineConfig.rightScale = v; }
            case 4 -> { if (left) RedlineConfig.leftRotX = v; else RedlineConfig.rightRotX = v; }
            case 5 -> { if (left) RedlineConfig.leftRotY = v; else RedlineConfig.rightRotY = v; }
            case 6 -> { if (left) RedlineConfig.leftRotZ = v; else RedlineConfig.rightRotZ = v; }
        }
    }

    @Override
    public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        context.fill(0, 0, width, height, 0xAA050508);
        int panelWidth = Math.min(390, width - 20);
        int x = (width - panelWidth) / 2;
        int y = Math.max(8, (height - 350) / 2);
        context.fill(x, y, x + panelWidth, y + 350, 0xF0101015);
        context.fill(x, y, x + panelWidth, y + 3, 0xFFE02B36);
        context.drawCenteredTextWithShadow(textRenderer, "HAND POSITION EDITOR", width / 2, y + 12, 0xFFFFFFFF);
        for (int i = 0; i < 7; i++) {
            int yy = y + 80 + i * 31;
            context.drawTextWithShadow(textRenderer, name(i) + ": " + String.format(java.util.Locale.ROOT, "%.2f", get(i)), x + 56, yy + 7, 0xFFFFFFFF);
        }
        context.drawTextWithShadow(textRenderer, "Changes affect first-person item rendering.", x + 12, y + 330, 0xFFAAAAAA);
        super.render(context, mouseX, mouseY, delta);
    }

    @Override
    public void close() {
        RedlineConfig.save();
        if (client != null) client.setScreen(parent);
    }

    @Override
    public boolean shouldPause() { return false; }
}
