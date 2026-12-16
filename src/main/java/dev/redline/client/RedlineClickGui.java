package dev.redline.client;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.text.Text;

public final class RedlineClickGui extends Screen {
    private static final int RED = 0xFFE02B36;
    private static final int PANEL = 0xE8101014;
    private static final String[] CATEGORIES = {"Combat", "Movement", "Render", "Player", "World", "Misc"};
    private int selectedCategory = 2;

    public RedlineClickGui() { super(Text.literal("REDLINE Client")); }

    @Override
    protected void init() {
        clearChildren();
        int left = Math.max(12, (width - 520) / 2);
        int top = Math.max(12, (height - 300) / 2);
        for (int i = 0; i < CATEGORIES.length; i++) {
            final int index = i;
            addDrawableChild(ButtonWidget.builder(Text.literal(CATEGORIES[i]), button -> {
                selectedCategory = index;
                clearAndInit();
            }).dimensions(left + 14, top + 58 + i * 34, 112, 28).build());
        }
        addDrawableChild(ButtonWidget.builder(Text.literal("Закрыть"), button -> close())
                .dimensions(left + 404, top + 254, 100, 28).build());
    }

    @Override
    public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        context.fill(0, 0, width, height, 0x99000000);
        int left = Math.max(12, (width - 520) / 2);
        int top = Math.max(12, (height - 300) / 2);
        context.fill(left, top, left + 520, top + 300, PANEL);
        context.fill(left, top, left + 520, top + 3, RED);
        context.fill(left + 138, top + 44, left + 139, top + 280, 0xFF38383F);
        context.drawTextWithShadow(textRenderer, "REDLINE", left + 16, top + 14, 0xFFFFFFFF);
        context.drawTextWithShadow(textRenderer, "CLIENT / VISUAL EDITION", left + 110, top + 16, RED);
        context.drawTextWithShadow(textRenderer, CATEGORIES[selectedCategory], left + 158, top + 62, 0xFFFFFFFF);
        context.drawTextWithShadow(textRenderer, "Раздел интерфейса готовится к наполнению.",
                left + 158, top + 86, 0xFFB8B8C0);
        context.drawTextWithShadow(textRenderer, "Здесь будут отображаться только реализованные функции.",
                left + 158, top + 104, 0xFF85858F);
        super.render(context, mouseX, mouseY, delta);
    }

    @Override
    public boolean shouldPause() { return false; }
}
