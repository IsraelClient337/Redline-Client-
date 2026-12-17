package dev.redline.client;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gl.RenderPipelines;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.util.Identifier;
import net.minecraft.sound.SoundEvents;
import net.minecraft.text.Text;

import java.util.ArrayList;
import java.util.List;
import java.util.function.BooleanSupplier;

public final class RedlineClickGui extends Screen {
    private static final int RED = 0xFFE02B36;
    private static final int PANEL = 0xE5101018;
    private static final int MUTED = 0xFF9A9AA5;
    private static final Identifier BACKGROUND = Identifier.of("redlineclient", "textures/gui/background.jpg");
    private static final String[] CATEGORIES = {"HUD", "Render", "Movement", "Player", "Performance", "Combat"};
    private static final int ROW_HEIGHT = 34;
    private static final int LIST_TOP = 104;
    private static final int LIST_BOTTOM = 292;

    private int selected = 0;
    private int scrollOffset = 0;
    private List<Setting> visibleSettings = List.of();
    private int maxScroll = 0;
    private int panelX, panelY, panelW, panelH, listX, listW;
    private static final int SCROLLBAR_WIDTH = 10;

    public RedlineClickGui() { super(Text.literal("REDLINE Client")); }

    private record Setting(String name, String description, BooleanSupplier state, Runnable toggle) {}

    private List<Setting> settings() {
        List<Setting> list = new ArrayList<>();
        switch (selected) {
            case 0 -> {
                list.add(setting("FPS Counter", "Show current frame rate", () -> RedlineConfig.fps, () -> RedlineConfig.fps = !RedlineConfig.fps));
                list.add(setting("Coordinates", "Display player position", () -> RedlineConfig.coordinates, () -> RedlineConfig.coordinates = !RedlineConfig.coordinates));
                list.add(setting("Armor Status", "Show equipped armor", () -> RedlineConfig.armor, () -> RedlineConfig.armor = !RedlineConfig.armor));
                list.add(setting("Compact HUD", "Use a smaller HUD layout", () -> RedlineConfig.compactHud, () -> RedlineConfig.compactHud = !RedlineConfig.compactHud));
            }
            case 1 -> {
                list.add(setting("Player ESP", "Highlight other players", () -> RedlineConfig.playerEsp, () -> RedlineConfig.playerEsp = !RedlineConfig.playerEsp));
                list.add(setting("China Hat", "Render the cosmetic hat", () -> RedlineConfig.chinaHat, () -> RedlineConfig.chinaHat = !RedlineConfig.chinaHat));
                list.add(setting("Projectile Trails", "Show projectile trail effects", () -> RedlineConfig.projectileTrails, () -> RedlineConfig.projectileTrails = !RedlineConfig.projectileTrails));
                list.add(setting("Particles", "Enable visual particles", () -> RedlineConfig.particles, () -> RedlineConfig.particles = !RedlineConfig.particles));
            }
            case 2 -> list.add(setting("AutoSprint", "Sprint while moving forward", () -> RedlineConfig.autoSprint, () -> RedlineConfig.autoSprint = !RedlineConfig.autoSprint));
            case 3 -> list.add(setting("NoFall", "Reduce fall-distance effects", () -> RedlineConfig.noFall, () -> RedlineConfig.noFall = !RedlineConfig.noFall));
            case 4 -> {
                list.add(setting("REDLINE Optimization", "Apply client performance settings", () -> RedlineConfig.redlineOptimization,
                        () -> RedlineOptimization.setEnabled(MinecraftClient.getInstance(), !RedlineConfig.redlineOptimization)));
                list.add(setting("Low-effects Preference", "Prefer lighter visual effects", () -> RedlineConfig.lowEffects,
                        () -> RedlineConfig.lowEffects = !RedlineConfig.lowEffects));
            }
            case 5 -> list.add(setting("KillAura", "AimBot mode — aims only, does not attack", () -> RedlineConfig.killAura,
                    () -> RedlineConfig.killAura = !RedlineConfig.killAura));
        }
        return list;
    }

    private Setting setting(String name, String description, BooleanSupplier state, Runnable toggle) {
        return new Setting(name, description, state, toggle);
    }

    private static Text label(Setting s) {
        return Text.literal((s.state().getAsBoolean() ? "§a●  " : "§7○  ") + s.name());
    }

    @Override
    protected void init() {
        clearChildren();
        panelW = Math.min(520, width - 24);
        panelH = Math.min(350, height - 20);
        panelX = (width - panelW) / 2;
        panelY = (height - panelH) / 2;
        int sidebarW = Math.min(148, panelW / 3);
        listX = panelX + sidebarW + 18;
        listW = panelW - sidebarW - 56;

        addDrawableChild(ButtonWidget.builder(Text.literal("×"), b -> close())
                .dimensions(panelX + panelW - 34, panelY + 12, 22, 22).build());

        for (int i = 0; i < CATEGORIES.length; i++) {
            final int index = i;
            addDrawableChild(ButtonWidget.builder(Text.literal((selected == i ? "»  " : "") + CATEGORIES[i]), b -> {
                selected = index;
                scrollOffset = 0;
                clearAndInit();
            }).dimensions(panelX + 12, panelY + 62 + i * 34, sidebarW - 24, 27).build());
        }

        visibleSettings = settings();
        int visibleRows = Math.max(1, (LIST_BOTTOM - LIST_TOP) / ROW_HEIGHT);
        maxScroll = Math.max(0, visibleSettings.size() - visibleRows);
        scrollOffset = Math.max(0, Math.min(scrollOffset, maxScroll));

        int first = scrollOffset;
        int last = Math.min(visibleSettings.size(), first + visibleRows);
        int row = 0;
        for (int i = first; i < last; i++) {
            Setting s = visibleSettings.get(i);
            int y = panelY + LIST_TOP + row * ROW_HEIGHT;
            addDrawableChild(ButtonWidget.builder(label(s), b -> {
                s.toggle();
                MinecraftClient mc = MinecraftClient.getInstance();
                if (s.name().equals("KillAura") && mc.player != null)
                    mc.player.sendMessage(Text.literal(RedlineConfig.killAura ? "§aKillAura AimBot: ON" : "§cKillAura AimBot: OFF"), true);
                RedlineConfig.save();
                clearAndInit();
            }).dimensions(listX, y, listW, 27).build());
            row++;
        }

        addDrawableChild(ButtonWidget.builder(Text.literal("SAVE SETTINGS"), b -> RedlineConfig.save())
                .dimensions(listX, panelY + panelH - 42, Math.max(90, listW / 2 - 4), 26).build());
        addDrawableChild(ButtonWidget.builder(Text.literal("CLOSE"), b -> close())
                .dimensions(listX + Math.max(90, listW / 2), panelY + panelH - 42,
                        Math.max(65, listW - Math.max(90, listW / 2)), 26).build());
    }

    @Override
    public boolean mouseScrolled(double mouseX, double mouseY, double horizontalAmount, double verticalAmount) {
        int trackX = panelX + panelW - 22;
        int trackY = panelY + LIST_TOP;
        int trackBottom = panelY + LIST_BOTTOM;
        if (mouseX >= listX && mouseX <= trackX + SCROLLBAR_WIDTH
                && mouseY >= trackY && mouseY <= trackBottom && maxScroll > 0) {
            scrollOffset = Math.max(0, Math.min(maxScroll, scrollOffset + (verticalAmount < 0 ? 1 : -1)));
            clearAndInit();
            return true;
        }
        return super.mouseScrolled(mouseX, mouseY, horizontalAmount, verticalAmount);
    }

    @Override
    public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        context.drawTexture(RenderPipelines.GUI_TEXTURED, BACKGROUND, 0, 0, 0.0F, 0.0F, width, height, 384, 216);
        context.fill(0, 0, width, height, 0x55000000);
        context.fill(panelX, panelY, panelX + panelW, panelY + panelH, PANEL);
        context.fill(panelX, panelY, panelX + panelW, panelY + 3, RED);
        int sidebarW = listX - panelX - 18;
        context.fill(panelX + sidebarW, panelY + 52, panelX + sidebarW + 1, panelY + panelH - 12, 0xFF393943);
        context.drawTextWithShadow(textRenderer, "REDLINE", panelX + 16, panelY + 16, 0xFFFFFFFF);
        context.drawTextWithShadow(textRenderer, "CLIENT  /  CONTROL CENTER", panelX + 94, panelY + 18, RED);
        context.drawTextWithShadow(textRenderer, CATEGORIES[selected].toUpperCase(), listX, panelY + 64, 0xFFFFFFFF);
        context.drawTextWithShadow(textRenderer, "Toggle modules • Changes save automatically", listX, panelY + 82, MUTED);

        int trackX = panelX + panelW - 22;
        int trackY = panelY + LIST_TOP;
        int trackH = LIST_BOTTOM - LIST_TOP;
        context.fill(trackX, trackY, trackX + SCROLLBAR_WIDTH, trackY + trackH, 0xFF393943);
        int total = Math.max(1, visibleSettings.size());
        int visibleRows = Math.max(1, trackH / ROW_HEIGHT);
        int thumbH = Math.max(24, trackH * Math.min(total, visibleRows) / total);
        int thumbY = maxScroll == 0 ? trackY : trackY + (trackH - thumbH) * scrollOffset / maxScroll;
        context.fill(trackX, thumbY, trackX + SCROLLBAR_WIDTH, thumbY + thumbH, RED);
        context.fill(trackX + 2, thumbY + 3, trackX + SCROLLBAR_WIDTH - 2, thumbY + thumbH - 3, 0xFFFF6972);
        context.drawTextWithShadow(textRenderer, "REDLINE CLIENT", panelX + 16, panelY + panelH - 24, MUTED);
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