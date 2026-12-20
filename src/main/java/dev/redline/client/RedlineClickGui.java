package dev.redline.client;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.Click;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.text.Text;

import java.util.ArrayList;
import java.util.List;
import java.util.function.BooleanSupplier;

public final class RedlineClickGui extends Screen {
    private static final int PURPLE = 0xFF8B5CF6;
    private static final int PANEL = 0xF0101018;
    private static final int CARD = 0xE51A1A25;
    private static final String[] CATEGORIES = {"Combat", "Visuals", "HUD", "World", "Settings"};
    private int selected;
    private int panelX, panelY, panelW, panelH, sidebarW;
    private int dragOffsetX, dragOffsetY;
    private boolean dragging;

    private record Module(String name, String description, BooleanSupplier enabled, Runnable toggle) {}

    public RedlineClickGui() {
        super(Text.literal("REDLINE ClickGUI"));
    }

    private List<Module> modules() {
        List<Module> result = new ArrayList<>();
        switch (selected) {
            case 0 -> result.add(new Module("Combat HUD", "Displays combat-related status only",
                    () -> RedlineConfig.compactHud, () -> RedlineConfig.compactHud = !RedlineConfig.compactHud));
            case 1 -> {
                result.add(new Module("China Hat", "Cosmetic player render",
                        () -> RedlineConfig.chinaHat, () -> RedlineConfig.chinaHat = !RedlineConfig.chinaHat));
                result.add(new Module("Projectile Trails", "Visual projectile trail effect",
                        () -> RedlineConfig.projectileTrails, () -> RedlineConfig.projectileTrails = !RedlineConfig.projectileTrails));
            }
            case 2 -> {
                result.add(new Module("FPS Counter", "Show current frames per second",
                        () -> RedlineConfig.fps, () -> RedlineConfig.fps = !RedlineConfig.fps));
                result.add(new Module("Coordinates", "Show player coordinates",
                        () -> RedlineConfig.coordinates, () -> RedlineConfig.coordinates = !RedlineConfig.coordinates));
                result.add(new Module("Armor Status", "Show equipped armor status",
                        () -> RedlineConfig.armor, () -> RedlineConfig.armor = !RedlineConfig.armor));
                result.add(new Module("Compact HUD", "Use a compact HUD layout",
                        () -> RedlineConfig.compactHud, () -> RedlineConfig.compactHud = !RedlineConfig.compactHud));
            }
            case 3 -> {
                result.add(new Module("Particles", "Enable supported visual particles",
                        () -> RedlineConfig.particles, () -> RedlineConfig.particles = !RedlineConfig.particles));
                result.add(new Module("Low Effects", "Prefer reduced visual effects",
                        () -> RedlineConfig.lowEffects, () -> RedlineConfig.lowEffects = !RedlineConfig.lowEffects));
            }
            case 4 -> result.add(new Module("REDLINE Optimization", "Apply the client performance profile",
                    () -> RedlineConfig.redlineOptimization,
                    () -> RedlineOptimization.setEnabled(MinecraftClient.getInstance(), !RedlineConfig.redlineOptimization)));
        }
        return result;
    }

    @Override
    protected void init() {
        clearChildren();
        // Use almost the whole available screen instead of the old 620x390 cap.
        panelW = Math.max(280, Math.min(1100, width - 20));
        panelH = Math.max(220, Math.min(760, height - 20));
        panelX = Math.max(4, Math.min(width - panelW - 4, (width - panelW) / 2 + dragOffsetX));
        panelY = Math.max(4, Math.min(height - panelH - 4, (height - panelH) / 2 + dragOffsetY));
        sidebarW = Math.max(100, Math.min(220, panelW / 4));

        int navX = panelX + 14;
        int navY = panelY + 82;
        int navW = sidebarW - 26;
        int navH = Math.max(30, Math.min(44, (panelH - 150) / CATEGORIES.length));
        for (int i = 0; i < CATEGORIES.length; i++) {
            final int category = i;
            addDrawableChild(ButtonWidget.builder(Text.literal(CATEGORIES[i]), b -> {
                selected = category;
                clearAndInit();
            }).dimensions(navX, navY + i * (navH + 8), navW, navH).build());
        }

        int contentX = panelX + sidebarW + 22;
        int contentW = panelW - sidebarW - 42;
        int rowY = panelY + 104;
        int rowH = 48;
        for (Module module : modules()) {
            final Module item = module;
            addDrawableChild(ButtonWidget.builder(
                    Text.literal((module.enabled().getAsBoolean() ? "§aON  §f" : "§7OFF  §f") + module.name()),
                    b -> {
                        item.toggle().run();
                        RedlineConfig.save();
                        b.setMessage(Text.literal((item.enabled().getAsBoolean() ? "§aON  §f" : "§7OFF  §f") + item.name()));
                    })
                    .dimensions(contentX, rowY, contentW, rowH).build());
            rowY += rowH + 12;
        }

        int footerY = panelY + panelH - 48;
        int halfW = Math.max(70, contentW / 2 - 8);
        addDrawableChild(ButtonWidget.builder(Text.literal("Save"), b -> RedlineConfig.save())
                .dimensions(contentX, footerY, halfW, 32).build());
        addDrawableChild(ButtonWidget.builder(Text.literal("Close"), b -> close())
                .dimensions(contentX + halfW + 12, footerY, Math.max(70, contentW - halfW - 12), 32).build());
    }

    @Override
    public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        drawStaticPurpleSquares(context);
        context.fill(panelX, panelY, panelX + panelW, panelY + panelH, PANEL);
        context.fill(panelX, panelY, panelX + panelW, panelY + 4, PURPLE);
        context.fill(panelX + sidebarW, panelY + 58, panelX + sidebarW + 1, panelY + panelH - 16, 0xFF34313F);
        context.fill(panelX + 14, panelY + 66, panelX + panelW - 14, panelY + 67, 0x553F3A50);

        context.drawTextWithShadow(textRenderer, "REDLINE", panelX + 18, panelY + 22, 0xFFFFFFFF);
        context.drawTextWithShadow(textRenderer, "CLIENT  /  1.21.11", panelX + 112, panelY + 23, PURPLE);
        context.drawTextWithShadow(textRenderer, "DRAG HERE TO MOVE", panelX + panelW - 156, panelY + 23, 0xFFAAA4B8);
        context.drawTextWithShadow(textRenderer, "MODULES", panelX + 18, panelY + 48, 0xFFAAA4B8);
        context.drawTextWithShadow(textRenderer, CATEGORIES[selected].toUpperCase(), panelX + sidebarW + 22, panelY + 78, 0xFFFFFFFF);

        int contentX = panelX + sidebarW + 22;
        int contentW = panelW - sidebarW - 42;
        int rowY = panelY + 104;
        for (Module module : modules()) {
            context.fill(contentX, rowY, contentX + contentW, rowY + 48, CARD);
            context.fill(contentX, rowY, contentX + 3, rowY + 48,
                    module.enabled().getAsBoolean() ? PURPLE : 0xFF4A4655);
            context.drawTextWithShadow(textRenderer, module.name(), contentX + 14, rowY + 9, 0xFFF4F1FA);
            context.drawTextWithShadow(textRenderer, trimDescription(module.description(), contentW - 28),
                    contentX + 14, rowY + 28, 0xFFAAA5B5);
            rowY += 60;
        }
        context.drawTextWithShadow(textRenderer, "RIGHT SHIFT / ENTER  •  CLICK TO TOGGLE",
                panelX + 18, panelY + panelH - 20, 0xFF8E899A);
        super.render(context, mouseX, mouseY, delta);
    }

    private String trimDescription(String value, int maxWidth) {
        if (maxWidth < 12) return "";
        String result = value;
        while (!result.isEmpty() && textRenderer.getWidth(result) > maxWidth) {
            result = result.substring(0, result.length() - 2) + "…";
        }
        return result;
    }

    private void drawStaticPurpleSquares(DrawContext context) {
        final int tile = 32;
        for (int y = 0, row = 0; y < height; y += tile, row++) {
            for (int x = 0, col = 0; x < width; x += tile, col++) {
                boolean purple = ((row + col) & 1) == 0;
                int color = purple ? 0xFF21152F : 0xFF09090E;
                context.fill(x, y, Math.min(width, x + tile), Math.min(height, y + tile), color);
            }
        }
        context.fill(0, 0, width, height, 0x22000000);
    }

    @Override
    public boolean mouseClicked(Click click, boolean doubled) {
        double mouseX = click.x();
        double mouseY = click.y();
        int button = click.button();
        if (button == 0 && mouseX >= panelX && mouseX <= panelX + panelW
                && mouseY >= panelY && mouseY <= panelY + 58) {
            dragging = true;
            dragOffsetX = (int) (panelX - (width - panelW) / 2);
            dragOffsetY = (int) (panelY - (height - panelH) / 2);
            return true;
        }
        return super.mouseClicked(click, doubled);
    }

    @Override
    public boolean mouseDragged(Click click, double deltaX, double deltaY) {
        if (dragging && click.button() == 0) {
            dragOffsetX += (int) deltaX;
            dragOffsetY += (int) deltaY;
            panelX = Math.max(4, Math.min(width - panelW - 4, panelX + (int) deltaX));
            panelY = Math.max(4, Math.min(height - panelH - 4, panelY + (int) deltaY));
            clearAndInit();
            return true;
        }
        return super.mouseDragged(click, deltaX, deltaY);
    }

    @Override
    public boolean mouseReleased(Click click) {
        if (click.button() == 0 && dragging) {
            dragging = false;
            return true;
        }
        return super.mouseReleased(click);
    }

    @Override
    public void close() {
        RedlineConfig.save();
        super.close();
    }

    @Override
    public boolean shouldPause() {
        return false;
    }
}
