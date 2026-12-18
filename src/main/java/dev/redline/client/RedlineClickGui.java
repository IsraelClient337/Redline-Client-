package dev.redline.client;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.Click;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.text.Text;

import java.util.ArrayList;
import java.util.List;
import java.util.function.BooleanSupplier;

public final class RedlineClickGui extends Screen {
    // REDLINE custom-drawn controls use Minecraft 1.21.11 Click input events.
    private static final int RED = 0xFFE52B42;
    private static final int RED_SOFT = 0xFF8F2032;
    private static final int BG = 0xF00A0B11;
    private static final int PANEL = 0xF0161822;
    private static final int CARD = 0xFF1D202B;
    private static final int CARD_HOVER = 0xFF292D3A;
    private static final int TEXT = 0xFFF3F3F7;
    private static final int MUTED = 0xFF969AA8;
    private static final int GREEN = 0xFF42D69A;
    private static final String[] CATEGORIES = {
            "HUD", "Visuals", "Movement", "Player", "Performance", "Combat", "Звуки", "Interface"
    };

    private record Setting(String name, String description, BooleanSupplier enabled, Runnable toggle) {}

    private int selected;
    private int categoryScroll;
    private int categoryMaxScroll;
    private int categoryListTop, categoryListBottom;
    private int scroll;
    private int panelX, panelY, panelW, panelH, sideW, contentX, contentW;
    private int listTop, listBottom, maxScroll;
    private boolean draggingPanel, draggingSettingsScrollbar, draggingCategoryScrollbar;
    private double dragOffsetX, dragOffsetY, settingsThumbGrabOffset, categoryThumbGrabOffset;
    private List<Setting> current = List.of();

    public RedlineClickGui() {
        super(Text.literal("REDLINE"));
    }

    private List<Setting> settings() {
        List<Setting> list = new ArrayList<>();
        switch (selected) {
            case 0 -> {
                list.add(s("FPS Counter", "Displays the current frame rate", () -> RedlineConfig.fps, () -> RedlineConfig.fps = !RedlineConfig.fps));
                list.add(s("Coordinates", "Shows your world position", () -> RedlineConfig.coordinates, () -> RedlineConfig.coordinates = !RedlineConfig.coordinates));
                list.add(s("Armor Status", "Displays equipped armor pieces", () -> RedlineConfig.armor, () -> RedlineConfig.armor = !RedlineConfig.armor));
                list.add(s("Ping HUD", "Show your server latency", () -> RedlineConfig.pingHud, () -> RedlineConfig.pingHud = !RedlineConfig.pingHud));
                list.add(s("Direction HUD", "Show the direction you are facing", () -> RedlineConfig.directionHud, () -> RedlineConfig.directionHud = !RedlineConfig.directionHud));
                list.add(s("Speed HUD", "Show horizontal movement speed", () -> RedlineConfig.speedHud, () -> RedlineConfig.speedHud = !RedlineConfig.speedHud));
                list.add(s("Biome HUD", "Show the current biome identifier", () -> RedlineConfig.biomeHud, () -> RedlineConfig.biomeHud = !RedlineConfig.biomeHud));
                list.add(s("World Time HUD", "Show the current world time tick", () -> RedlineConfig.worldTimeHud, () -> RedlineConfig.worldTimeHud = !RedlineConfig.worldTimeHud));
                list.add(s("Compact HUD", "Use a tighter information layout", () -> RedlineConfig.compactHud, () -> RedlineConfig.compactHud = !RedlineConfig.compactHud));
            }
            case 1 -> {
                list.add(s("Player ESP", "Highlights other players", () -> RedlineConfig.playerEsp, () -> RedlineConfig.playerEsp = !RedlineConfig.playerEsp));
                list.add(s("China Hat", "Render the cosmetic hat", () -> RedlineConfig.chinaHat, () -> RedlineConfig.chinaHat = !RedlineConfig.chinaHat));
                list.add(s("Projectile Trails", "Show projectile trail effects", () -> RedlineConfig.projectileTrails, () -> RedlineConfig.projectileTrails = !RedlineConfig.projectileTrails));
                list.add(s("Particles", "Enable visual particles", () -> RedlineConfig.particles, () -> RedlineConfig.particles = !RedlineConfig.particles));
                list.add(s("Hit Sounds", "Play the selected sound when nearby entities take damage", () -> RedlineConfig.hitSounds, () -> RedlineConfig.hitSounds = !RedlineConfig.hitSounds));
                list.add(s("Pixel Size", "Tap to change visual pixel size: " + RedlineConfig.pixelSize + " px", () -> true, () -> RedlineConfig.pixelSize = RedlineConfig.pixelSize >= 8 ? 1 : RedlineConfig.pixelSize + 1));
                list.add(s("REDLINE Resource Pack", "Download and enable the custom REDLINE textures", () -> RedlineConfig.resourcePackEnabled, () -> {
                    boolean next = !RedlineConfig.resourcePackEnabled;
                    RedlineConfig.resourcePackEnabled = next;
                    RedlineResourcePackInstaller.setEnabled(MinecraftClient.getInstance(), next);
                }));
            }
            case 2 -> list.add(s("AutoSprint", "Automatically sprint while moving forward", () -> RedlineConfig.autoSprint, () -> RedlineConfig.autoSprint = !RedlineConfig.autoSprint));
            case 3 -> {
                list.add(s("NoFall", "Reset fall distance while falling", () -> RedlineConfig.noFall, () -> RedlineConfig.noFall = !RedlineConfig.noFall));
                list.add(s("AutoRespawn", "Automatically respawn after death", () -> RedlineConfig.autoRespawn, () -> RedlineConfig.autoRespawn = !RedlineConfig.autoRespawn));
            }
            case 4 -> {
                list.add(s("REDLINE Optimization", "Apply performance-focused game settings", () -> RedlineConfig.redlineOptimization,
                        () -> RedlineOptimization.setEnabled(MinecraftClient.getInstance(), !RedlineConfig.redlineOptimization)));
                list.add(s("Low-effects Preference", "Prefer lighter visual effects", () -> RedlineConfig.lowEffects, () -> RedlineConfig.lowEffects = !RedlineConfig.lowEffects));
            }
            case 5 -> list.add(s("KillAura", "Aim-assist mode: rotates view, never attacks", () -> RedlineConfig.killAura, () -> RedlineConfig.killAura = !RedlineConfig.killAura));
            case 6 -> {
                list.add(s("Hit Sounds", "Play a sound when a nearby entity takes damage", () -> RedlineConfig.hitSounds, () -> RedlineConfig.hitSounds = !RedlineConfig.hitSounds));
                list.add(s("Hit Sound Style", "Tap to select one of 8 different hit sounds", () -> true, () -> RedlineConfig.hitSoundStyle = (RedlineConfig.hitSoundStyle + 1) % 8));
                list.add(s("Hit Sound Volume", "Tap the bar to set volume from 0% to 100%", () -> RedlineConfig.hitSoundVolume > 0.0F, () -> {
                    RedlineConfig.hitSoundVolume = RedlineConfig.hitSoundVolume >= 0.99F ? 0.25F : RedlineConfig.hitSoundVolume + 0.25F;
                }));
                list.add(s("Preview Hit Sound", "Play a sample without hitting an entity", () -> false, () -> {}));
            }
            case 7 -> {
                list.add(s("GUI Width: " + RedlineConfig.guiWidthPercent + "%", "Tap to increase window width by 5%", () -> true,
                        () -> RedlineConfig.guiWidthPercent = RedlineConfig.guiWidthPercent >= 95 ? 25 : RedlineConfig.guiWidthPercent + 5));
                list.add(s("GUI Height: " + RedlineConfig.guiHeightPercent + "%", "Tap to increase window height by 5%", () -> true,
                        () -> RedlineConfig.guiHeightPercent = RedlineConfig.guiHeightPercent >= 95 ? 25 : RedlineConfig.guiHeightPercent + 5));
                list.add(s("Reset GUI Size", "Restore the default quarter-screen window", () -> false, () -> {
                    RedlineConfig.guiWidthPercent = 50;
                    RedlineConfig.guiHeightPercent = 50;
                }));
            }
        }
        return list;
    }

    private Setting s(String name, String description, BooleanSupplier enabled, Runnable toggle) {
        return new Setting(name, description, enabled, toggle);
    }

    @Override
    protected void init() {
        panelW = Math.min(width - 16, Math.max(180, width * RedlineConfig.guiWidthPercent / 100));
        panelH = Math.min(height - 16, Math.max(180, height * RedlineConfig.guiHeightPercent / 100));
        panelX = (width - panelW) / 2;
        panelY = (height - panelH) / 2;
        sideW = Math.min(154, Math.max(104, panelW / 4));
        contentX = panelX + sideW + 22;
        contentW = panelW - sideW - 42;
        categoryListTop = panelY + 72;
        categoryListBottom = panelY + panelH - 54;
        int visibleCategories = Math.max(1, (categoryListBottom - categoryListTop + 7) / 37);
        categoryMaxScroll = Math.max(0, CATEGORIES.length - visibleCategories);
        categoryScroll = Math.max(0, Math.min(categoryScroll, categoryMaxScroll));
        listTop = panelY + 96;
        listBottom = panelY + panelH - 48;
        current = settings();
        int visible = Math.max(1, (listBottom - listTop + 6) / 56);
        maxScroll = Math.max(0, current.size() - visible);
        scroll = Math.max(0, Math.min(scroll, maxScroll));
    }

    @Override
    public void render(DrawContext ctx, int mouseX, int mouseY, float delta) {
        ctx.fill(0, 0, width, height, 0xB9000000);
        ctx.fill(panelX, panelY, panelX + panelW, panelY + panelH, BG);
        ctx.fill(panelX, panelY, panelX + panelW, panelY + 3, RED);
        ctx.fill(panelX + 1, panelY + 3, panelX + sideW, panelY + panelH - 1, 0xF510121A);
        ctx.fill(panelX + sideW, panelY + 54, panelX + sideW + 1, panelY + panelH - 16, 0xFF303340);

        ctx.fill(panelX + 18, panelY + 17, panelX + 22, panelY + 39, RED);
        ctx.drawTextWithShadow(textRenderer, "REDLINE", panelX + 31, panelY + 16, TEXT);
        ctx.drawTextWithShadow(textRenderer, "CLIENT  /  CONTROL CENTER", panelX + 112, panelY + 19, RED);
        ctx.drawTextWithShadow(textRenderer, "RIGHT SHIFT", panelX + panelW - 103, panelY + 21, MUTED);
        ctx.fill(panelX + panelW - 38, panelY + 10, panelX + panelW - 14, panelY + 34, 0xFF29202A);
        ctx.drawTextWithShadow(textRenderer, "X", panelX + panelW - 30, panelY + 18, TEXT);
        ctx.drawTextWithShadow(textRenderer, "MODULES", panelX + 16, panelY + 52, MUTED);

        int visibleCategories = Math.max(1, (categoryListBottom - categoryListTop + 7) / 37);
        for (int i = categoryScroll; i < Math.min(CATEGORIES.length, categoryScroll + visibleCategories); i++) {
            int y = categoryListTop + (i - categoryScroll) * 37;
            boolean active = i == selected;
            boolean hover = mouseX >= panelX + 10 && mouseX <= panelX + sideW - 10 && mouseY >= y && mouseY <= y + 29;
            if (active) {
                ctx.fill(panelX + 10, y, panelX + sideW - 10, y + 29, 0xFF30202B);
                ctx.fill(panelX + 10, y + 3, panelX + 13, y + 26, RED);
            } else if (hover) {
                ctx.fill(panelX + 10, y, panelX + sideW - 10, y + 29, CARD_HOVER);
            }
            ctx.drawTextWithShadow(textRenderer, CATEGORIES[i], panelX + 22, y + 10, active ? TEXT : MUTED);
        }
        // Wide category scrollbar for touch screens.
        if (categoryMaxScroll > 0) {
            int categoryTrackX = panelX + sideW - 15;
            int categoryTrackH = categoryListBottom - categoryListTop;
            int categoryThumbH = Math.max(34, categoryTrackH * visibleCategories / CATEGORIES.length);
            int categoryThumbY = categoryListTop + (categoryTrackH - categoryThumbH) * categoryScroll / categoryMaxScroll;
            ctx.fill(categoryTrackX, categoryListTop, categoryTrackX + 10, categoryListBottom, 0xFF303340);
            ctx.fill(categoryTrackX - 1, categoryThumbY, categoryTrackX + 11, categoryThumbY + categoryThumbH, RED);
            ctx.fill(categoryTrackX + 2, categoryThumbY + 5, categoryTrackX + 8, categoryThumbY + categoryThumbH - 5, 0xFFFF8995);
        }

        ctx.drawTextWithShadow(textRenderer, CATEGORIES[selected].toUpperCase(), contentX, panelY + 61, TEXT);
        ctx.drawTextWithShadow(textRenderer, "Click a module to toggle it. Your settings are saved automatically.", contentX, panelY + 80, MUTED);

        int visible = Math.max(1, (listBottom - listTop + 6) / 56);
        int end = Math.min(current.size(), scroll + visible);
        for (int i = scroll; i < end; i++) {
            int y = listTop + (i - scroll) * 56;
            Setting setting = current.get(i);
            boolean enabled = setting.enabled().getAsBoolean();
            boolean hover = mouseX >= contentX && mouseX <= contentX + contentW - 14 && mouseY >= y && mouseY <= y + 50;
            ctx.fill(contentX, y, contentX + contentW - 14, y + 50, hover ? CARD_HOVER : CARD);
            ctx.fill(contentX, y, contentX + 2, y + 50, enabled ? RED : 0xFF414451);
            ctx.drawTextWithShadow(textRenderer, setting.name(), contentX + 13, y + 11, TEXT);
            ctx.drawTextWithShadow(textRenderer, setting.description(), contentX + 13, y + 31, MUTED);
            if (setting.name().equals("Hit Sound Style")) {
                ctx.drawTextWithShadow(textRenderer, "SOUND " + (RedlineConfig.hitSoundStyle + 1) + " / 8", contentX + contentW - 124, y + 23, RED);
            }
            if (setting.name().equals("Pixel Size")) {
                ctx.drawTextWithShadow(textRenderer, RedlineConfig.pixelSize + " PX", contentX + contentW - 105, y + 23, RED);
            }
            if (setting.name().equals("Hit Sound Volume")) {
                int vx = contentX + contentW - 115;
                int vy = y + 42;
                int vw = 92;
                ctx.fill(vx, vy, vx + vw, vy + 5, 0xFF414451);
                ctx.fill(vx, vy, vx + Math.round(vw * RedlineConfig.hitSoundVolume), vy + 5, RED);
                ctx.drawTextWithShadow(textRenderer, Math.round(RedlineConfig.hitSoundVolume * 100) + "%", vx + vw + 5, vy - 3, TEXT);
            }
            if (setting.name().equals("Preview Hit Sound")) {
                ctx.fill(contentX + contentW - 69, y + 16, contentX + contentW - 20, y + 40, RED_SOFT);
                ctx.drawTextWithShadow(textRenderer, "PLAY", contentX + contentW - 60, y + 23, TEXT);
            }
            int sx = contentX + contentW - 61;
            int sy = y + 14;
            int sw = 42;
            int sh = 22;
            ctx.fill(sx, sy, sx + sw, sy + sh, enabled ? RED_SOFT : 0xFF3B3F4C);
            int knobX = enabled ? sx + sw - 19 : sx + 3;
            ctx.fill(knobX, sy + 3, knobX + 16, sy + sh - 3, enabled ? RED : 0xFF9A9EAA);
            ctx.drawTextWithShadow(textRenderer, enabled ? "ON" : "OFF", sx - 27, sy + 7, enabled ? GREEN : MUTED);
        }

        int trackX = panelX + panelW - 25;
        int trackY = listTop;
        int trackH = Math.max(24, listBottom - listTop);
        ctx.fill(trackX, trackY, trackX + 10, trackY + trackH, 0xFF303340);
        int thumbH = Math.max(28, trackH * visible / Math.max(1, current.size()));
        int thumbY = maxScroll == 0 ? trackY : trackY + (trackH - thumbH) * scroll / maxScroll;
        ctx.fill(trackX - 1, thumbY, trackX + 11, thumbY + thumbH, RED);
        ctx.fill(trackX + 2, thumbY + 5, trackX + 8, thumbY + thumbH - 5, 0xFFFF8995);

        ctx.fill(panelX + 14, panelY + panelH - 43, panelX + panelW - 14, panelY + panelH - 42, 0xFF303340);
        ctx.drawTextWithShadow(textRenderer, "REDLINE CLIENT  •  FABRIC 1.21.11", panelX + 18, panelY + panelH - 27, MUTED);
        ctx.drawTextWithShadow(textRenderer, "SAVE", panelX + panelW - 76, panelY + panelH - 27, TEXT);
    }

    @Override
    public boolean mouseClicked(Click click, boolean doubleClick) {
        double mouseX = click.x();
        double mouseY = click.y();
        int button = click.button();
        if (button != 0) return super.mouseClicked(click, doubleClick);
        if (mouseX >= panelX + 12 && mouseX <= panelX + panelW - 48 && mouseY >= panelY + 6 && mouseY <= panelY + 48) {
            draggingPanel = true;
            dragOffsetX = mouseX - panelX;
            dragOffsetY = mouseY - panelY;
            return true;
        }
        if (mouseX >= panelX + panelW - 42 && mouseY >= panelY + 8 && mouseY <= panelY + 44) {
            RedlineUiSound.play(false);
            close();
            return true;
        }
        int visibleCategories = Math.max(1, (categoryListBottom - categoryListTop + 7) / 37);
        for (int i = categoryScroll; i < Math.min(CATEGORIES.length, categoryScroll + visibleCategories); i++) {
            int y = categoryListTop + (i - categoryScroll) * 37;
            if (mouseX >= panelX + 10 && mouseX <= panelX + sideW - 10 && mouseY >= y && mouseY <= y + 29) {
                selected = i;
                scroll = 0;
                current = settings();
                int visible = Math.max(1, (listBottom - listTop + 6) / 56);
                maxScroll = Math.max(0, current.size() - visible);
                RedlineUiSound.play(false);
                return true;
            }
        }
        int visible = Math.max(1, (listBottom - listTop + 6) / 56);
        int settingsTrackX = panelX + panelW - 25;
        int settingsTrackH = listBottom - listTop;
        int settingsThumbH = Math.max(28, settingsTrackH * visible / Math.max(1, current.size()));
        int settingsThumbY = maxScroll == 0 ? listTop : listTop + (settingsTrackH - settingsThumbH) * scroll / maxScroll;
        if (maxScroll > 0 && mouseX >= settingsTrackX - 4 && mouseX <= settingsTrackX + 15
                && mouseY >= settingsThumbY && mouseY <= settingsThumbY + settingsThumbH) {
            draggingSettingsScrollbar = true;
            settingsThumbGrabOffset = mouseY - settingsThumbY;
            return true;
        }
        int categoryTrackX = panelX + sideW - 15;
        int categoryTrackH = categoryListBottom - categoryListTop;
        int visibleCategoriesForDrag = Math.max(1, (categoryTrackH + 7) / 37);
        int categoryThumbH = Math.max(34, categoryTrackH * visibleCategoriesForDrag / CATEGORIES.length);
        int categoryThumbY = categoryMaxScroll == 0 ? categoryListTop : categoryListTop
                + (categoryTrackH - categoryThumbH) * categoryScroll / categoryMaxScroll;
        if (categoryMaxScroll > 0 && mouseX >= categoryTrackX - 4 && mouseX <= categoryTrackX + 15
                && mouseY >= categoryThumbY && mouseY <= categoryThumbY + categoryThumbH) {
            draggingCategoryScrollbar = true;
            categoryThumbGrabOffset = mouseY - categoryThumbY;
            return true;
        }
        for (int i = scroll; i < Math.min(current.size(), scroll + visible); i++) {
            int y = listTop + (i - scroll) * 56;
            if (mouseX >= contentX && mouseX <= contentX + contentW - 14 && mouseY >= y && mouseY <= y + 56) {
                Setting setting = current.get(i);
                if (setting.name().equals("Hit Sound Volume")) {
                    int vx = contentX + contentW - 115;
                    RedlineConfig.hitSoundVolume = Math.max(0.0F, Math.min(1.0F, (float) ((mouseX - vx) / 92.0)));
                } else {
                    setting.toggle().run();
                }
                RedlineConfig.save();
                if (selected == 7) init();
                if (setting.name().equals("Preview Hit Sound")) RedlineHitSounds.playPreview();
                RedlineUiSound.play(setting.enabled().getAsBoolean());
                if (setting.name().equals("KillAura") && client != null && client.player != null) {
                    client.player.sendMessage(Text.literal(RedlineConfig.killAura ? "§aAim Assist: ON" : "§cAim Assist: OFF"), true);
                }
                return true;
            }
        }
        int categoryTrackClickX = panelX + sideW - 17;
        if (categoryMaxScroll > 0 && mouseX >= categoryTrackClickX - 5 && mouseX <= categoryTrackClickX + 14 && mouseY >= categoryListTop && mouseY <= categoryListBottom) {
            int trackH = categoryListBottom - categoryListTop;
            categoryScroll = Math.max(0, Math.min(categoryMaxScroll, (int) ((mouseY - categoryListTop) / Math.max(1, trackH) * (categoryMaxScroll + 1))));
            RedlineUiSound.play(false);
            return true;
        }
        int trackX = panelX + panelW - 29;
        if (maxScroll > 0 && mouseX >= trackX - 5 && mouseX <= trackX + 18 && mouseY >= listTop && mouseY <= listBottom) {
            int trackH = listBottom - listTop;
            scroll = Math.max(0, Math.min(maxScroll, (int) ((mouseY - listTop) / Math.max(1, trackH) * (maxScroll + 1))));
            RedlineUiSound.play(false);
            return true;
        }
        if (mouseX >= panelX + panelW - 92 && mouseY >= panelY + panelH - 42 && mouseY <= panelY + panelH - 12) {
            RedlineConfig.save();
            RedlineUiSound.play(false);
            return true;
        }
        return super.mouseClicked(click, doubleClick);
    }

    @Override
    public boolean mouseDragged(Click click, double deltaX, double deltaY) {
        double mouseX = click.x();
        double mouseY = click.y();
        if (draggingPanel) {
            panelX = Math.max(0, Math.min(width - panelW, (int) (mouseX - dragOffsetX)));
            panelY = Math.max(0, Math.min(height - panelH, (int) (mouseY - dragOffsetY)));
            contentX = panelX + sideW + 22;
            categoryListTop = panelY + 72;
            categoryListBottom = panelY + panelH - 54;
            listTop = panelY + 96;
            listBottom = panelY + panelH - 48;
            return true;
        }
        if (draggingSettingsScrollbar && maxScroll > 0) {
            int trackH = listBottom - listTop;
            int visible = Math.max(1, (trackH + 6) / 56);
            int thumbH = Math.max(28, trackH * visible / Math.max(1, current.size()));
            double usable = Math.max(1, trackH - thumbH);
            double thumbTop = Math.max(listTop, Math.min(listBottom - thumbH, mouseY - settingsThumbGrabOffset));
            scroll = Math.max(0, Math.min(maxScroll, (int) Math.round((thumbTop - listTop) / usable * maxScroll)));
            return true;
        }
        if (draggingCategoryScrollbar && categoryMaxScroll > 0) {
            int trackH = categoryListBottom - categoryListTop;
            int visible = Math.max(1, (trackH + 7) / 37);
            int thumbH = Math.max(34, trackH * visible / CATEGORIES.length);
            double usable = Math.max(1, trackH - thumbH);
            double thumbTop = Math.max(categoryListTop, Math.min(categoryListBottom - thumbH, mouseY - categoryThumbGrabOffset));
            categoryScroll = Math.max(0, Math.min(categoryMaxScroll, (int) Math.round((thumbTop - categoryListTop) / usable * categoryMaxScroll)));
            return true;
        }
        return super.mouseDragged(click, deltaX, deltaY);
    }

    @Override
    public boolean mouseReleased(Click click) {
        draggingPanel = false;
        draggingSettingsScrollbar = false;
        draggingCategoryScrollbar = false;
        return super.mouseReleased(click);
    }

    @Override
    public boolean mouseScrolled(double mouseX, double mouseY, double horizontalAmount, double verticalAmount) {
        if (mouseX >= panelX + 8 && mouseX <= panelX + sideW && mouseY >= categoryListTop && mouseY <= categoryListBottom && categoryMaxScroll > 0) {
            int nextCategory = Math.max(0, Math.min(categoryMaxScroll, categoryScroll + (verticalAmount < 0 ? 1 : -1)));
            if (nextCategory != categoryScroll) {
                categoryScroll = nextCategory;
                RedlineUiSound.play(false);
            }
            return true;
        }
        if (mouseX >= contentX - 4 && mouseX <= panelX + panelW - 8 && mouseY >= listTop && mouseY <= listBottom && maxScroll > 0) {
            int next = Math.max(0, Math.min(maxScroll, scroll + (verticalAmount < 0 ? 1 : -1)));
            if (next != scroll) {
                scroll = next;
                RedlineUiSound.play(false);
            }
            return true;
        }
        return super.mouseScrolled(mouseX, mouseY, horizontalAmount, verticalAmount);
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
