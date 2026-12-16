package dev.redline.client;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.text.Text;

import java.util.ArrayList;
import java.util.List;
import java.util.function.BooleanSupplier;

public final class RedlineClickGui extends Screen {
    private static final int RED = 0xFFE02B36;
    private static final int PANEL = 0xF0101015;
    private static final String[] CATEGORIES = {"HUD", "Render", "Effects", "Interface", "Performance"};
    private int selected = 0;

    public RedlineClickGui() { super(Text.literal("REDLINE Client")); }

    private record Setting(String name, BooleanSupplier state, Runnable toggle) {}

    private List<Setting> settings() {
        List<Setting> list = new ArrayList<>();
        switch (selected) {
            case 0 -> {
                list.add(new Setting("FPS counter", () -> RedlineConfig.fps, () -> RedlineConfig.fps = !RedlineConfig.fps));
                list.add(new Setting("Coordinates", () -> RedlineConfig.coordinates, () -> RedlineConfig.coordinates = !RedlineConfig.coordinates));
                list.add(new Setting("Armor status", () -> RedlineConfig.armor, () -> RedlineConfig.armor = !RedlineConfig.armor));
                list.add(new Setting("Compact HUD", () -> RedlineConfig.compactHud, () -> RedlineConfig.compactHud = !RedlineConfig.compactHud));
            }
            case 1 -> list.add(new Setting("Projectile trail visuals", () -> RedlineConfig.projectileTrails, () -> RedlineConfig.projectileTrails = !RedlineConfig.projectileTrails));
            case 2 -> list.add(new Setting("Particle effects preference", () -> RedlineConfig.particles, () -> RedlineConfig.particles = !RedlineConfig.particles));
            case 3 -> list.add(new Setting("Menu animations", () -> RedlineConfig.menuMotion, () -> RedlineConfig.menuMotion = !RedlineConfig.menuMotion));
            case 4 -> list.add(new Setting("Low-effects preference", () -> RedlineConfig.lowEffects, () -> RedlineConfig.lowEffects = !RedlineConfig.lowEffects));
        }
        return list;
    }

    private static Text label(Setting s) {
        return Text.literal((s.state().getAsBoolean() ? "§a[ON] " : "§7[OFF] ") + s.name());
    }

    @Override
    protected void init() {
        clearChildren();
        int w = Math.min(540, width - 20), h = Math.min(330, height - 20);
        int x = (width - w) / 2, y = (height - h) / 2;
        int side = Math.min(130, w / 3);
        for (int i = 0; i < CATEGORIES.length; i++) {
            final int n = i;
            addDrawableChild(ButtonWidget.builder(Text.literal(CATEGORIES[i]), b -> {
                selected = n;
                clearAndInit();
            }).dimensions(x + 10, y + 54 + i * 32, side - 16, 25).build());
        }
        int cx = x + side + 16, cw = w - side - 28, cy = y + 78;
        for (Setting s : settings()) {
            addDrawableChild(ButtonWidget.builder(label(s), b -> {
                s.toggle();
                RedlineConfig.save();
                b.setMessage(label(s));
            }).dimensions(cx, cy, cw, 26).build());
            cy += 33;
        }
        addDrawableChild(ButtonWidget.builder(Text.literal("Save"), b -> RedlineConfig.save())
                .dimensions(cx, y + h - 39, Math.max(70, cw / 2 - 3), 25).build());
        addDrawableChild(ButtonWidget.builder(Text.literal("Close"), b -> close())
                .dimensions(cx + Math.max(70, cw / 2), y + h - 39, Math.max(65, cw - Math.max(70, cw / 2)), 25).build());
    }

    @Override
    public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        context.fill(0, 0, width, height, 0xAA050508);
        int w = Math.min(540, width - 20), h = Math.min(330, height - 20);
        int x = (width - w) / 2, y = (height - h) / 2;
        int side = Math.min(130, w / 3);
        context.fill(x, y, x + w, y + h, PANEL);
        context.fill(x, y, x + w, y + 3, RED);
        context.fill(x + side, y + 45, x + side + 1, y + h - 10, 0xFF393940);
        context.drawTextWithShadow(textRenderer, "REDLINE", x + 14, y + 14, 0xFFFFFFFF);
        context.drawTextWithShadow(textRenderer, "VISUAL CLIENT  /  1.21.11", x + 105, y + 16, RED);
        context.drawTextWithShadow(textRenderer, CATEGORIES[selected], x + side + 16, y + 56, 0xFFFFFFFF);
        context.drawTextWithShadow(textRenderer, "Visual settings are stored locally.", x + side + 16, y + h - 57, 0xFFAAAAAA);
        super.render(context, mouseX, mouseY, delta);
    }

    @Override
    public void close() {
        RedlineConfig.save();
        super.close();
    }

    @Override
    public boolean shouldPause() { return false; }
}
