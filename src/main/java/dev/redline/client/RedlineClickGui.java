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
import java.util.HashMap;
import java.util.Map;
import java.util.function.BooleanSupplier;

public final class RedlineClickGui extends Screen {
    private static final int RED = 0xFFE02B36;
    private static final int PANEL = 0xB0101015;
    private static final Identifier BACKGROUND = Identifier.of("redlineclient", "textures/gui/background.jpg");
    private static final String[] CATEGORIES = {"HUD", "Render", "Effects", "Interface", "Performance", "Combat"};
    private static final long SIP_INTERVAL_MS = 30_000L;
    private static final long SIP_ANIMATION_MS = 5_000L;
    private int selected = 0;
    private boolean compact = false;
    private long nextSipAt;
    private long sipEndsAt;
    private final Map<String, Float> toggleProgress = new HashMap<>();
    private List<Setting> visibleSettings = List.of();
    private int toggleX, toggleY;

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
            case 1 -> {
                list.add(new Setting("China Hat", () -> RedlineConfig.chinaHat, () -> RedlineConfig.chinaHat = !RedlineConfig.chinaHat));
                list.add(new Setting("Projectile trail visuals", () -> RedlineConfig.projectileTrails, () -> RedlineConfig.projectileTrails = !RedlineConfig.projectileTrails));
            }
            case 2 -> list.add(new Setting("Particle effects preference", () -> RedlineConfig.particles, () -> RedlineConfig.particles = !RedlineConfig.particles));
            case 3 -> { }
            case 4 -> {
                list.add(new Setting("REDLINE Optimization", () -> RedlineConfig.redlineOptimization,
                        () -> RedlineOptimization.setEnabled(MinecraftClient.getInstance(), !RedlineConfig.redlineOptimization)));
                list.add(new Setting("Low-effects preference", () -> RedlineConfig.lowEffects,
                        () -> RedlineConfig.lowEffects = !RedlineConfig.lowEffects));
            }
            case 5 -> {
                list.add(new Setting("KillAura", () -> RedlineConfig.killAura, () -> RedlineConfig.killAura = !RedlineConfig.killAura));
                list.add(new Setting("Player ESP", () -> RedlineConfig.playerEsp, () -> RedlineConfig.playerEsp = !RedlineConfig.playerEsp));
            }
        }
        return list;
    }

    private static Text label(Setting s) {
        return Text.literal((s.state().getAsBoolean() ? "§a[ON] " : "§7[OFF] ") + s.name());
    }

    @Override
    protected void init() {
        clearChildren();
        if (nextSipAt == 0L) nextSipAt = System.currentTimeMillis() + SIP_INTERVAL_MS;
        int w = Math.min(compact ? 420 : 540, width - 20), h = Math.min(compact ? 260 : 330, height - 20);
        int x = (width - w) / 2, y = (height - h) / 2;
        int side = Math.min(130, w / 3);
        addDrawableChild(ButtonWidget.builder(Text.literal(compact ? "Size: small" : "Size: normal"), b -> {
            compact = !compact;
            clearAndInit();
        }).dimensions(x + w - 112, y + 10, 100, 22).build());
        for (int i = 0; i < CATEGORIES.length; i++) {
            final int n = i;
            addDrawableChild(ButtonWidget.builder(Text.literal(CATEGORIES[i]), b -> {
                selected = n;
                clearAndInit();
            }).dimensions(x + 10, y + 54 + i * 32, side - 16, 25).build());
        }
        int cx = x + side + 16, cw = w - side - 28, cy = y + 78;
        visibleSettings = settings();
        toggleX = cx + cw - 38;
        toggleY = cy;
        for (Setting s : visibleSettings) {
            addDrawableChild(ButtonWidget.builder(label(s), b -> {
                s.toggle();
                MinecraftClient mc = MinecraftClient.getInstance();
                if (s.name().equals("KillAura") && mc.player != null) mc.player.sendMessage(Text.literal(RedlineConfig.killAura ? "§aKillAura: АКТИВНА" : "§cKillAura: ВЫКЛЮЧЕНА"), true);
                if (mc.player != null) mc.player.playSound(SoundEvents.UI_BUTTON_CLICK.value(), 0.55F, 1.0F);
                toggleProgress.put(s.name(), s.state().getAsBoolean() ? 0.0F : 1.0F);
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
        long now = System.currentTimeMillis();
        if (now >= nextSipAt) {
            sipEndsAt = now + SIP_ANIMATION_MS;
            nextSipAt = now + SIP_INTERVAL_MS;
            MinecraftClient client = MinecraftClient.getInstance();
            if (client.player != null) {
                client.player.playSound(SoundEvents.ENTITY_GENERIC_DRINK.value(), 0.85F, 1.0F);
            }
        }

        // The background is a fixed image; no moving particles or camera effects.
        context.drawTexture(RenderPipelines.GUI_TEXTURED, BACKGROUND,
                0, 0, 0.0F, 0.0F, width, height, 384, 216);
        context.fill(0, 0, width, height, 0x30000000);
        int w = Math.min(540, width - 20), h = Math.min(330, height - 20);
        int x = (width - w) / 2, y = (height - h) / 2;
        int side = Math.min(130, w / 3);
        context.fill(x, y, x + w, y + h, PANEL);
        context.fill(x, y, x + w, y + 3, RED);
        context.fill(x + side, y + 45, x + side + 1, y + h - 10, 0xFF393940);
        context.drawTextWithShadow(textRenderer, "REDLINE", x + 14, y + 14, 0xFFFFFFFF);
        context.drawTextWithShadow(textRenderer, "VISUAL CLIENT  /  1.21.11", x + 105, y + 16, RED);
        context.drawTextWithShadow(textRenderer, CATEGORIES[selected], x + side + 16, y + 56, 0xFFFFFFFF);
        context.drawTextWithShadow(textRenderer, "Static background. Settings are stored locally.", x + side + 16, y + h - 57, 0xFFAAAAAA);
        renderMonsterBottle(context, x + w - 48, y + 12, now);
        super.render(context, mouseX, mouseY, delta);
        renderAnimatedToggles(context, delta);
    }

    private void renderAnimatedToggles(DrawContext context, float delta) {
        int rowY = toggleY;
        for (Setting setting : visibleSettings) {
            float target = setting.state().getAsBoolean() ? 1.0F : 0.0F;
            float current = toggleProgress.getOrDefault(setting.name(), target);
            float step = Math.min(1.0F, Math.max(0.0F, delta) * 4.5F);
            current += (target - current) * step;
            if (Math.abs(target - current) < 0.015F) current = target;
            toggleProgress.put(setting.name(), current);
            int sy = rowY + 6;
            int track = current > 0.5F ? 0xFF8F1F2A : 0xFF45454D;
            context.fill(toggleX, sy, toggleX + 30, sy + 14, track);
            int thumbX = toggleX + 2 + Math.round(current * 14.0F);
            context.fill(thumbX, sy + 2, thumbX + 10, sy + 12, 0xFFF4F4F4);
            rowY += 33;
        }
    }

    private void renderMonsterBottle(DrawContext context, int x, int y, long now) {
        boolean sipping = now < sipEndsAt;
        int lift = sipping ? (int) (Math.sin((now - (sipEndsAt - SIP_ANIMATION_MS)) / 1100.0 * Math.PI) * 9) : 0;
        int bx = x + (sipping ? 5 : 0);
        int by = y + 11 - lift;
        context.fill(bx + 7, by, bx + 17, by + 5, 0xFFF4F4F4);
        context.fill(bx + 5, by + 5, bx + 19, by + 9, 0xFFE8E8E8);
        context.fill(bx + 3, by + 9, bx + 21, by + 34, 0xFFF7F7F7);
        context.fill(bx + 5, by + 13, bx + 19, by + 29, 0xFF24242A);
        context.fill(bx + 7, by + 16, bx + 17, by + 18, RED);
        context.drawTextWithShadow(textRenderer, "M", bx + 9, by + 19, 0xFFFFFFFF);
        context.drawTextWithShadow(textRenderer, "MONSTER", x - 25, y + 48, 0xFFEEEEEE);
        if (sipping) context.drawTextWithShadow(textRenderer, "SIP!", x + 1, y + 59, RED);
    }

    @Override
    public void close() {
        RedlineConfig.save();
        super.close();
    }

    @Override
    public boolean shouldPause() { return false; }
}
