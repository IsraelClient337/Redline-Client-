package dev.redline.client;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.Click;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.TextFieldWidget;
import net.minecraft.text.Text;
import net.minecraft.util.Util;

public final class RedlineSkinLookupScreen extends Screen {
    private static final int YELLOW = 0xFFFFD21A;
    private static final int DARK = 0xE6100E08;
    private static final int MUTED = 0xFFC7B985;
    private final Screen parent;
    private TextFieldWidget nickname;
    private String status = "Введи ник игрока Minecraft Java.";
    private int buttonX, buttonY, buttonW;

    public RedlineSkinLookupScreen(Screen parent) {
        super(Text.literal("LUNARIS • СКИНЫ"));
        this.parent = parent;
    }

    @Override
    protected void init() {
        int center = width / 2;
        nickname = new TextFieldWidget(textRenderer, center - 112, height / 2 - 18, 224, 24, Text.literal("Ник игрока"));
        nickname.setMaxLength(16);
        nickname.setPlaceholder(Text.literal("Например: Notch"));
        addDrawableChild(nickname);
        buttonW = 224;
        buttonX = center - buttonW / 2;
        buttonY = height / 2 + 18;
    }

    private void openSkinPage() {
        String name = nickname.getText().trim();
        if (!name.matches("[A-Za-z0-9_]{3,16}")) {
            status = "Ник: 3–16 символов, только латиница, цифры и _.";
            return;
        }
        try {
            Util.getOperatingSystem().open("https://namemc.com/profile/" + name);
            status = "Открываю скины игрока " + name + " в браузере.";
        } catch (Exception exception) {
            status = "Не удалось открыть браузер. Попробуй namemc.com/profile/" + name;
        }
    }

    @Override
    public boolean mouseClicked(Click click, boolean doubleClick) {
        if (click.button() == 0 && click.x() >= buttonX && click.x() <= buttonX + buttonW
                && click.y() >= buttonY && click.y() <= buttonY + 30) {
            openSkinPage();
            return true;
        }
        return super.mouseClicked(click, doubleClick);
    }

    @Override
    public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        renderBackground(context, mouseX, mouseY, delta);
        int center = width / 2;
        int panelW = Math.min(360, width - 24);
        int panelH = 190;
        int left = center - panelW / 2;
        int top = height / 2 - panelH / 2;
        context.fill(left, top, left + panelW, top + panelH, DARK);
        context.fill(left, top, left + panelW, top + 3, YELLOW);
        context.drawCenteredTextWithShadow(textRenderer, "LUNARIS  /  СКИНЫ", center, top + 17, YELLOW);
        context.drawCenteredTextWithShadow(textRenderer, "Введи ник — откроется страница со скинами этого игрока.", center, top + 43, 0xFFFFF8E6);
        context.fill(buttonX - 2, buttonY - 2, buttonX + buttonW + 2, buttonY + 32, YELLOW);
        boolean hovered = mouseX >= buttonX && mouseX <= buttonX + buttonW && mouseY >= buttonY && mouseY <= buttonY + 30;
        context.fill(buttonX, buttonY, buttonX + buttonW, buttonY + 30, hovered ? 0xFFFFE36B : 0xFFB98A00);
        context.drawCenteredTextWithShadow(textRenderer, "ОТКРЫТЬ СКИНЫ ПО НИКУ", center, buttonY + 10, 0xFF171006);
        context.drawCenteredTextWithShadow(textRenderer, status, center, buttonY + 43, MUTED);
        context.drawCenteredTextWithShadow(textRenderer, "Чтобы применить скин к своему аккаунту, используй официальный сайт Minecraft.", center, top + panelH - 18, MUTED);
        super.render(context, mouseX, mouseY, delta);
    }

    @Override
    public void close() {
        if (client != null) client.setScreen(parent);
    }
}