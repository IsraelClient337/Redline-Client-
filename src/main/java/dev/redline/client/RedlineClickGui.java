package dev.redline.client;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.Click;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.input.CharInput;
import net.minecraft.client.input.KeyInput;
import net.minecraft.text.Text;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.function.BooleanSupplier;

public final class RedlineClickGui extends Screen {
    // LUNARIS custom-drawn controls use Minecraft 1.21.11 Click input events.
    private static final int RED = 0xFFFFC928;
    private static final int RED_SOFT = 0xFF8A5A08;
    private static final int BG = 0xE611100A;
    private static final int PANEL = 0xE611100A;
    private static final int CARD = 0xC0181713;
    private static final int CARD_HOVER = 0xD02A251A;
    private static final int TEXT = 0xFFF1F6FC;
    private static final int MUTED = 0xFFC5B58D;
    private static final int GREEN = 0xFFFFE28A;
    private static final String[] CATEGORIES = {
            "Combat", "Visuals", "HUD", "Movement", "Player", "Misc"
    };
    private static final String[] TABS = {"Combat", "Render", "Cosmetic"};
    // Pulse-inspired three-column navigation, while retaining Lunaris' original six categories.
    private static final int[][] TAB_CATEGORIES = {{0, 3}, {1, 2}, {4, 5}};

    private int settingsCategory() {
        return switch (selected) {
            case 0 -> 5; // Combat
            case 1 -> 1; // Visuals
            case 2 -> 0; // HUD
            case 3 -> 2; // Movement
            case 4 -> 3; // Player
            default -> 4; // Misc (optimization, sounds and GUI settings)
        };
    }

    private record Setting(String name, String description, BooleanSupplier enabled, Runnable toggle) {}

    // Open on the Combat tab with Combat selected at the top of the category rail.
    private int selected = 0;
    private int selectedTab = 0;
    private boolean previewMode;
    private boolean accentPickerOpen;
    private int accentDragChannel = -1;
    private int accentPickerX, accentPickerY;
    private int categoryScroll;
    private int categoryMaxScroll;
    private int categoryListTop, categoryListBottom;
    private int scroll;
    private int panelX, panelY, panelW, panelH, sideW, contentX, contentW;
    private int listTop, listBottom, maxScroll;
    private int rowHeight = 56;
    private boolean compactLayout;
    private float layoutScale = 1.0F;
    private int u(int value) { return Math.max(1, Math.round(value * layoutScale)); }
    private boolean soundPickerOpen;
    private boolean searchActive;
    private boolean clanTagEditing;
    private boolean ownClanTagEditing;
    private String searchQuery = "";
    private boolean draggingPanel, draggingSettingsScrollbar, draggingCategoryScrollbar, draggingHandScale, draggingHandPosition;
    private double dragOffsetX, dragOffsetY, settingsThumbGrabOffset, categoryThumbGrabOffset;
    private List<Setting> current = List.of();
    private final Map<String, Float> switchProgress = new HashMap<>();
    private final Map<String, Float> rowProgress = new HashMap<>();
    private float categoryTransition = 1.0F;
    private float logoAngle;
    private float toggleSpin;
    private float openAnimation = 0.0F;
    private String detailModule = null;
    private float detailAnimation = 0.0F;

    private boolean hasSwitch(String name) {
        return switch (name) {
            case "Счётчик FPS", "Координаты", "Броня", "Пинг", "Направление", "Скорость", "Биом", "Время мира",
                    "Компактный интерфейс", "Подсветка игроков", "X-Ray", "Fulbright", "Хитбоксы игроков", "Китайская шляпа",
                    "Следы снарядов", "Частицы", "Lunaris Theme Pack", "Автобег", "Spider", "Без урона от падения",
                    "Автовозрождение", "Оптимизация Lunaris", "Упрощённые эффекты", "Киллаура", "Звуки попаданий",
                    "Player Trail", "Jump Circle", "Jump Effect", "Motion Blur", "Target ESP", "Tracers",
                    "Damage Indicator", "Kill Effect", "Player Chams", "CPS Counter", "Aim Assist", "TriggerBot",
                    "Criticals", "Auto Weapon", "Auto Totem", "Target Selector", "Combo Counter", "Hit Particles", "PvP Status HUD", "Target Distance", "Attack Cooldown",
                    "Step", "Parkour", "Inventory Move", "Speed", "Elytra Fly", "No Slow", "Safe Walk", "Auto Jump", "Jesus", "Air Jump", "Target HUD", "Array List", "Keystrokes",
                    "CPS Display", "Ping Display", "Inventory HUD", "Duel Info", "Player Radar", "Potion Status", "Trajectories", "Защита клана", "Entity Culling", "Particle Limiter", "Dynamic FPS",
                    "Low Graphics Profile", "FPS Monitor", "Оптимизация игроков", "Поиск функций", "Темы", "Particles",
                    "Прозрачность", "Плавные анимации", "Тень текста", "Автосбор", "World Time", "Render Effects",
                    "Watermark", "Notifications", "Consumable HUD", "Player Info", "Ambient Particles", "Hit Bubbles" -> true;
            default -> false;
        };
    }

    private int accentColor() { return RedlineConfig.guiAccentColor; }

    private int tabY() { return panelY + u(48); }
    private int tabHeight() { return u(21); }
    private int[] visibleCategoryGroup() { return TAB_CATEGORIES[selectedTab]; }
    private String styleName() {
        return switch (RedlineConfig.guiStyle) { case 1 -> "Solid"; case 2 -> "Minimal"; default -> "Glass"; };
    }

    private void drawUiText(DrawContext ctx, String value, int x, int y, int color) {
        Text label = Text.literal(value).styled(style -> style.withBold(RedlineConfig.guiBoldFont));
        if (RedlineConfig.guiTextShadow) ctx.drawTextWithShadow(textRenderer, label, x, y, color);
        else ctx.drawText(textRenderer, label, x, y, color, false);
    }

    private static void fillRounded(DrawContext ctx, int x, int y, int w, int h, int radius, int color) {
        if (w <= 0 || h <= 0) return;
        int r = Math.max(0, Math.min(radius, Math.min(w, h) / 2));
        for (int row = 0; row < h; row++) {
            int inset = 0;
            if (r > 0 && row < r) {
                double dy = r - row - 0.5;
                inset = r - (int)Math.floor(Math.sqrt(Math.max(0, r * r - dy * dy)));
            } else if (r > 0 && row >= h - r) {
                double dy = row - (h - r) + 0.5;
                inset = r - (int)Math.floor(Math.sqrt(Math.max(0, r * r - dy * dy)));
            }
            ctx.fill(x + inset, y + row, x + w - inset, y + row + 1, color);
        }
    }

    private void setAccentChannel(int channel, double mouseX) {
        int barX = accentPickerX + 42;
        int barW = 150;
        int value = Math.max(0, Math.min(255, (int)Math.round((mouseX - barX) / (double)barW * 255.0)));
        int color = RedlineConfig.guiAccentColor;
        if (channel == 0) color = (color & 0xFF00FFFF) | (value << 16);
        else if (channel == 1) color = (color & 0xFFFF00FF) | (value << 8);
        else color = (color & 0xFFFFFF00) | value;
        RedlineConfig.guiAccentColor = color;
        RedlineConfig.save();
    }

    private void renderAccentPicker(DrawContext ctx) {
        int w = 214, h = 112;
        accentPickerX = Math.max(4, Math.min(width - w - 4, panelX + (panelW - w) / 2));
        accentPickerY = Math.max(4, Math.min(height - h - 4, panelY + (panelH - h) / 2));
        fillRounded(ctx, accentPickerX, accentPickerY, w, h, 8, 0xF21A150B);
        fillRounded(ctx, accentPickerX, accentPickerY, w, 3, 2, accentColor());
        drawUiText(ctx, "LUNARIS ACCENT", accentPickerX + 10, accentPickerY + 10, TEXT);
        String[] names = {"R", "G", "B"};
        int color = RedlineConfig.guiAccentColor;
        int[] values = {(color >> 16) & 255, (color >> 8) & 255, color & 255};
        for (int ch = 0; ch < 3; ch++) {
            int yy = accentPickerY + 31 + ch * 23;
            drawUiText(ctx, names[ch], accentPickerX + 10, yy + 2, MUTED);
            for (int px = 0; px < 150; px++) {
                int v = px * 255 / 149;
                int sample = ch == 0 ? (color & 0xFF00FFFF) | (v << 16)
                        : ch == 1 ? (color & 0xFFFF00FF) | (v << 8) : (color & 0xFFFFFF00) | v;
                ctx.fill(accentPickerX + 42 + px, yy, accentPickerX + 43 + px, yy + 9, sample);
            }
            int marker = accentPickerX + 42 + values[ch] * 149 / 255;
            ctx.fill(marker - 2, yy - 2, marker + 3, yy + 11, TEXT);
        }
        fillRounded(ctx, accentPickerX + w - 23, accentPickerY + 7, 15, 15, 4, accentColor());
    }

    /** Draw a small isometric solid cube from three shaded faces. */
    private static void drawCube(DrawContext ctx, int x, int y, int size, int top, int left, int right) {
        int half = Math.max(2, size / 2);
        // Left and right side faces.
        for (int row = 0; row < size; row++) {
            int inset = row / 2;
            ctx.fill(x + inset, y + size + row, x + size - inset, y + size + row + 1, left);
            ctx.fill(x + size + inset, y + size + row, x + size * 2 - inset, y + size + row + 1, right);
        }
        // Diamond-shaped top face.
        for (int row = 0; row <= size; row++) {
            int span = row <= half ? row * 2 : (size - row) * 2;
            int start = x + size - span;
            ctx.fill(start, y + row, x + size + span + 1, y + row + 1, top);
        }
    }

    private String fitText(String value, int maxWidth) {
        if (maxWidth <= 0) return "";
        if (textRenderer.getWidth(value) <= maxWidth) return value;
        String ellipsis = "…";
        int end = value.length();
        while (end > 0 && textRenderer.getWidth(value.substring(0, end) + ellipsis) > maxWidth) end--;
        return end == 0 ? "" : value.substring(0, end) + ellipsis;
    }

    public RedlineClickGui() {
        super(Text.literal("LUNARIS"));
    }

    private List<Setting> settings() {
        List<Setting> list = new ArrayList<>();
        switch (settingsCategory()) {
            case 0 -> {
                list.add(s("Счётчик FPS", "Показывает текущую частоту кадров", () -> RedlineConfig.fps, () -> RedlineConfig.fps = !RedlineConfig.fps));
                list.add(s("Координаты", "Показывает ваши координаты в мире", () -> RedlineConfig.coordinates, () -> RedlineConfig.coordinates = !RedlineConfig.coordinates));
                list.add(s("Броня", "Показывает надетую броню", () -> RedlineConfig.armor, () -> RedlineConfig.armor = !RedlineConfig.armor));
                list.add(s("Пинг", "Показывает задержку до сервера", () -> RedlineConfig.pingHud, () -> RedlineConfig.pingHud = !RedlineConfig.pingHud));
                list.add(s("Направление", "Показывает направление взгляда", () -> RedlineConfig.directionHud, () -> RedlineConfig.directionHud = !RedlineConfig.directionHud));
                list.add(s("Скорость", "Показывает скорость передвижения", () -> RedlineConfig.speedHud, () -> RedlineConfig.speedHud = !RedlineConfig.speedHud));
                list.add(s("Биом", "Показывает название текущего биома", () -> RedlineConfig.biomeHud, () -> RedlineConfig.biomeHud = !RedlineConfig.biomeHud));
                list.add(s("Время мира", "Показывает игровое время", () -> RedlineConfig.worldTimeHud, () -> RedlineConfig.worldTimeHud = !RedlineConfig.worldTimeHud));
                list.add(s("Компактный интерфейс", "Уменьшает размер элементов HUD", () -> RedlineConfig.compactHud, () -> RedlineConfig.compactHud = !RedlineConfig.compactHud));
                list.add(s("Target HUD", "Показывает текущую цель и её здоровье", () -> RedlineConfig.targetHud, () -> RedlineConfig.targetHud = !RedlineConfig.targetHud));
                list.add(s("Array List", "Список включённых функций", () -> RedlineConfig.arrayList, () -> RedlineConfig.arrayList = !RedlineConfig.arrayList));
                list.add(s("Keystrokes", "Отображает нажатия WASD и прыжок", () -> RedlineConfig.keystrokes, () -> RedlineConfig.keystrokes = !RedlineConfig.keystrokes));
                list.add(s("CPS Display", "Показывает клики в секунду", () -> RedlineConfig.cpsDisplay, () -> RedlineConfig.cpsDisplay = !RedlineConfig.cpsDisplay));
                list.add(s("Ping Display", "Показывает сетевую задержку", () -> RedlineConfig.pingDisplay, () -> RedlineConfig.pingDisplay = !RedlineConfig.pingDisplay));
                list.add(s("Inventory HUD", "Показывает содержимое хотбара и инвентаря прямо на экране", () -> RedlineConfig.inventoryHud, () -> RedlineConfig.inventoryHud = !RedlineConfig.inventoryHud));
                list.add(s("Potion Status", "Показывает активные эффекты и оставшееся время", () -> RedlineConfig.potionStatusHud, () -> RedlineConfig.potionStatusHud = !RedlineConfig.potionStatusHud));
                list.add(s("Player Radar", "Мини-радар ближайших игроков вокруг тебя", () -> RedlineConfig.playerRadarHud, () -> RedlineConfig.playerRadarHud = !RedlineConfig.playerRadarHud));
                list.add(s("Watermark", "Компактный логотип Lunaris с текущим FPS", () -> RedlineConfig.watermarkHud, () -> RedlineConfig.watermarkHud = !RedlineConfig.watermarkHud));
                list.add(s("Notifications", "Показывает уведомления при включении и выключении модулей", () -> RedlineConfig.notificationsHud, () -> RedlineConfig.notificationsHud = !RedlineConfig.notificationsHud));
                list.add(s("Consumable HUD", "Отдельные счётчики тотемов, жемчуга, яблок и кристаллов", () -> RedlineConfig.consumableHud, () -> RedlineConfig.consumableHud = !RedlineConfig.consumableHud));
                list.add(s("Player Info", "Имя, здоровье, пинг и FPS в компактной панели", () -> RedlineConfig.playerInfoHud, () -> RedlineConfig.playerInfoHud = !RedlineConfig.playerInfoHud));
                list.add(s("Ambient Particles", "Лёгкие фоновые частицы с ограничением количества", () -> RedlineConfig.ambientParticles, () -> RedlineConfig.ambientParticles = !RedlineConfig.ambientParticles));
                list.add(s("Hit Bubbles", "Короткий эффект пузырьков при подтверждённом попадании", () -> RedlineConfig.hitBubbles, () -> RedlineConfig.hitBubbles = !RedlineConfig.hitBubbles));
            }
            case 1 -> {
                list.add(s("Particles", "Летающие квадратные частицы вокруг прицела; лёгкий HUD-эффект", () -> RedlineConfig.particles, () -> RedlineConfig.particles = !RedlineConfig.particles));
                list.add(s("Подсветка игроков", "Подсвечивает других игроков сквозь стены", () -> RedlineConfig.playerEsp, () -> RedlineConfig.playerEsp = !RedlineConfig.playerEsp));
                list.add(s("X-Ray", "Показывает руды сквозь блоки", () -> RedlineConfig.xray, () -> RedlineConfig.xray = !RedlineConfig.xray));
                list.add(s("Fulbright", "Максимальная яркость без постоянного изменения настроек", () -> RedlineConfig.fulbright, () -> RedlineFulbright.setEnabled(MinecraftClient.getInstance(), !RedlineConfig.fulbright)));
                list.add(s("Хитбоксы игроков", "Показывает рамки игроков сквозь стены", () -> RedlineConfig.playerHitboxes, () -> RedlineConfig.playerHitboxes = !RedlineConfig.playerHitboxes));
                list.add(s("Китайская шляпа", "Отображает декоративную шляпу", () -> RedlineConfig.chinaHat, () -> RedlineConfig.chinaHat = !RedlineConfig.chinaHat));
                list.add(s("Следы снарядов", "Показывает следы летящих снарядов", () -> RedlineConfig.projectileTrails, () -> RedlineConfig.projectileTrails = !RedlineConfig.projectileTrails));
                list.add(s("Размер пикселя", "Нажмите, чтобы изменить размер: " + RedlineConfig.pixelSize + " px", () -> true, () -> RedlineConfig.pixelSize = RedlineConfig.pixelSize >= 8 ? 1 : RedlineConfig.pixelSize + 1));
                list.add(s("Player Trail", "Плавный след за игроками в радиусе до 25 блоков", () -> RedlineConfig.playerTrail, () -> RedlineConfig.playerTrail = !RedlineConfig.playerTrail));
                list.add(s("Jump Circle", "Кольцо в момент прыжка", () -> RedlineConfig.jumpCircle, () -> RedlineConfig.jumpCircle = !RedlineConfig.jumpCircle));
                list.add(s("Jump Effect", "Частицы и эффект при прыжке", () -> RedlineConfig.jumpEffect, () -> RedlineConfig.jumpEffect = !RedlineConfig.jumpEffect));
                list.add(s("Motion Blur", "Настоящее размытие движения камеры", () -> RedlineConfig.motionBlur,
                        () -> RedlineMotionBlur.setEnabled(MinecraftClient.getInstance(), !RedlineConfig.motionBlur)));
                list.add(s("Target ESP", "Выделение выбранной цели", () -> RedlineConfig.targetEsp, () -> RedlineConfig.targetEsp = !RedlineConfig.targetEsp));
                list.add(s("Tracers", "Линии и рамки к игрокам сквозь стены", () -> RedlineConfig.tracers, () -> RedlineConfig.tracers = !RedlineConfig.tracers));
                list.add(s("Damage Indicator", "Отображение полученного целью урона", () -> RedlineConfig.damageIndicator, () -> RedlineConfig.damageIndicator = !RedlineConfig.damageIndicator));
                list.add(s("Kill Effect", "Эффект при подтверждённом убийстве", () -> RedlineConfig.killEffect, () -> RedlineConfig.killEffect = !RedlineConfig.killEffect));
                list.add(s("Player Chams", "Цветные бирюзовые ESP-рамки игроков сквозь стены", () -> RedlineConfig.playerChams, () -> RedlineConfig.playerChams = !RedlineConfig.playerChams));
                list.add(s("Render Effects", "Переключает облегчённые визуальные эффекты", () -> RedlineConfig.lowEffects, () -> RedlineConfig.lowEffects = !RedlineConfig.lowEffects));
                list.add(s("Fog / Туман", "Многослойная атмосферная дымка на экране; сила настраивается ниже", () -> RedlineConfig.atmosphereFog, () -> RedlineConfig.atmosphereFog = !RedlineConfig.atmosphereFog));
                list.add(s("No Fog / Убрать игровой туман", "Отключает дальний игровой туман в мире; не отключает воду и лаву", () -> RedlineConfig.worldNoFog, () -> RedlineConfig.worldNoFog = !RedlineConfig.worldNoFog));
                list.add(s("Fog Strength: " + RedlineConfig.atmosphereFogStrength, "Меняет плотность тумана от 1 до 5", () -> true, () -> RedlineConfig.atmosphereFogStrength = RedlineConfig.atmosphereFogStrength >= 5 ? 1 : RedlineConfig.atmosphereFogStrength + 1));
                list.add(s("Snowfall", "Локальный снегопад вокруг игрока", () -> RedlineConfig.atmosphereSnow, () -> RedlineConfig.atmosphereSnow = !RedlineConfig.atmosphereSnow));
                list.add(s("Rain Streaks", "Капли дождя вокруг игрока", () -> RedlineConfig.atmosphereRain, () -> RedlineConfig.atmosphereRain = !RedlineConfig.atmosphereRain));
                list.add(s("Starfield", "Мерцающие звёздные частицы ночью", () -> RedlineConfig.atmosphereStars, () -> RedlineConfig.atmosphereStars = !RedlineConfig.atmosphereStars));
                list.add(s("Portal Aura", "Вращающиеся частицы портала вокруг игрока", () -> RedlineConfig.atmospherePortal, () -> RedlineConfig.atmospherePortal = !RedlineConfig.atmospherePortal));
                list.add(s("Ambient Dust", "Мягкие парящие облачка пыли", () -> RedlineConfig.atmosphereDust, () -> RedlineConfig.atmosphereDust = !RedlineConfig.atmosphereDust));
                list.add(s("Ashfall", "Пепел, медленно падающий вокруг игрока", () -> RedlineConfig.atmosphereAsh, () -> RedlineConfig.atmosphereAsh = !RedlineConfig.atmosphereAsh));
                list.add(s("Color Grading", "Лёгкая цветокоррекция всего игрового кадра", () -> RedlineConfig.atmosphereColorGrade, () -> RedlineConfig.atmosphereColorGrade = !RedlineConfig.atmosphereColorGrade));
                list.add(s("Atmosphere Palette: " + new String[]{"Gold", "Arctic", "Violet", "Emerald", "Sunset"}[RedlineConfig.atmospherePalette], "Переключает цветовую палитру атмосферных эффектов", () -> true, () -> RedlineConfig.atmospherePalette = (RedlineConfig.atmospherePalette + 1) % 5));
                list.add(s("Настройки рук View Model", "Открывает полноценный редактор рук: нажми V после закрытия меню", () -> false, () -> {}));
            }
            case 2 -> {
                list.add(s("Автобег", "Автоматически включает бег при движении вперёд", () -> RedlineConfig.autoSprint, () -> RedlineConfig.autoSprint = !RedlineConfig.autoSprint));
                list.add(s("Speed", "Умеренное ускорение горизонтального движения", () -> RedlineConfig.speed, () -> RedlineConfig.speed = !RedlineConfig.speed));
                list.add(s("Скорость Speed", "Множитель скорости: " + Math.round(RedlineConfig.speedMultiplier * 100) + "%", () -> true, () -> RedlineConfig.speedMultiplier = RedlineConfig.speedMultiplier >= 1.50F ? 1.05F : Math.min(1.50F, RedlineConfig.speedMultiplier + 0.05F)));
                list.add(s("Elytra Fly", "Управление вертикальной и горизонтальной скоростью во время полёта на элитрах", () -> RedlineConfig.elytraFly, () -> RedlineConfig.elytraFly = !RedlineConfig.elytraFly));
                list.add(s("No Slow", "Компенсирует замедление при использовании предметов", () -> RedlineConfig.noSlow, () -> RedlineConfig.noSlow = !RedlineConfig.noSlow));
                list.add(s("Safe Walk", "Останавливает движение к краю без опоры", () -> RedlineConfig.safeWalk, () -> RedlineConfig.safeWalk = !RedlineConfig.safeWalk));
                list.add(s("Auto Jump", "Автоматически прыгает при движении вперёд", () -> RedlineConfig.autoJump, () -> RedlineConfig.autoJump = !RedlineConfig.autoJump));
                list.add(s("Jesus", "Помогает удерживаться на поверхности воды", () -> RedlineConfig.jesus, () -> RedlineConfig.jesus = !RedlineConfig.jesus));
                list.add(s("Air Jump", "Позволяет выполнить дополнительный прыжок в воздухе повторным нажатием", () -> RedlineConfig.airJump, () -> RedlineConfig.airJump = !RedlineConfig.airJump));
                list.add(s("Spider", "Поднимает игрока вверх при движении в стену", () -> RedlineConfig.spider, () -> RedlineConfig.spider = !RedlineConfig.spider));
                list.add(s("Скорость Spider", "Меняет скорость подъёма: " + Math.round(RedlineConfig.spiderSpeed * 100) + "%", () -> true, () -> RedlineConfig.spiderSpeed = RedlineConfig.spiderSpeed >= 0.40F ? 0.08F : RedlineConfig.spiderSpeed + 0.04F));
                list.add(s("Step", "Поднимает небольшие ступени", () -> RedlineConfig.step, () -> RedlineConfig.step = !RedlineConfig.step));
                list.add(s("Parkour", "Автоматически прыгает на краю блока", () -> RedlineConfig.parkour, () -> RedlineConfig.parkour = !RedlineConfig.parkour));
                list.add(s("Inventory Move", "Позволяет двигаться с открытым инвентарём", () -> RedlineConfig.inventoryMove, () -> RedlineConfig.inventoryMove = !RedlineConfig.inventoryMove));
            }
            case 3 -> {
                list.add(s("Без урона от падения", "Сбрасывает расстояние падения", () -> RedlineConfig.noFall, () -> RedlineConfig.noFall = !RedlineConfig.noFall));
                list.add(s("Автовозрождение", "Автоматически возрождает после смерти", () -> RedlineConfig.autoRespawn, () -> RedlineConfig.autoRespawn = !RedlineConfig.autoRespawn));
            }
            case 4 -> {
                list.add(s("Оптимизация Lunaris", "Снижает дальность мира, симуляцию, облака, частицы и тени; сохраняет ваши настройки", () -> RedlineConfig.redlineOptimization,
                        () -> RedlineOptimization.setEnabled(MinecraftClient.getInstance(), !RedlineConfig.redlineOptimization)));
                list.add(s("Упрощённые эффекты", "Использует менее ресурсоёмкие эффекты", () -> RedlineConfig.lowEffects, () -> RedlineConfig.lowEffects = !RedlineConfig.lowEffects));
                list.add(s("Entity Culling", "Включает или отключает встроенный Entity Culling", () -> RedlineConfig.entityCulling, () -> {
                    RedlineConfig.entityCulling = !RedlineConfig.entityCulling;
                    dev.tr7zw.entityculling.versionless.EntityCullingVersionlessBase.enabled = RedlineConfig.entityCulling;
                }));
                list.add(s("Оптимизация игроков", "Снижает дальность отрисовки дальних игроков и сущностей; ближние остаются видимыми", () -> RedlineConfig.playerOptimization,
                        () -> RedlineOptimization.setPlayerOptimization(MinecraftClient.getInstance(), !RedlineConfig.playerOptimization)));
                list.add(s("Particle Limiter", "Ограничивает частицы на уровне настроек Minecraft", () -> RedlineConfig.particleLimiter,
                        () -> RedlineOptimization.setParticleLimiter(MinecraftClient.getInstance(), !RedlineConfig.particleLimiter)));
                list.add(s("Dynamic FPS", "Снижает нагрузку в фоне", () -> RedlineConfig.dynamicFps, () -> RedlineConfig.dynamicFps = !RedlineConfig.dynamicFps));
                list.add(s("Low Graphics Profile", "Минимальные графические настройки", () -> RedlineConfig.lowGraphicsProfile, () -> {
                    RedlineConfig.lowGraphicsProfile = !RedlineConfig.lowGraphicsProfile;
                    RedlineOptimization.setEnabled(MinecraftClient.getInstance(), RedlineConfig.lowGraphicsProfile);
                }));
                list.add(s("FPS Monitor", "Мониторит текущую частоту кадров", () -> RedlineConfig.fpsMonitor, () -> RedlineConfig.fpsMonitor = !RedlineConfig.fpsMonitor));
            }
            case 5 -> {
                list.add(s("Киллаура", "Атакует только существо под прицелом: игроков и мобов", () -> RedlineConfig.killAura, () -> RedlineConfig.killAura = !RedlineConfig.killAura));
                list.add(s("CPS Counter", "Счётчик атак в секунду", () -> RedlineConfig.cpsCounter, () -> RedlineConfig.cpsCounter = !RedlineConfig.cpsCounter));
                list.add(s("Aim Assist", "Плавная помощь при наведении", () -> RedlineConfig.aimAssist, () -> RedlineConfig.aimAssist = !RedlineConfig.aimAssist));
                list.add(s("TriggerBot", "Атака при наведении на цель", () -> RedlineConfig.triggerBot, () -> RedlineConfig.triggerBot = !RedlineConfig.triggerBot));
                list.add(s("Criticals", "Помощь с критическими ударами", () -> RedlineConfig.criticals, () -> RedlineConfig.criticals = !RedlineConfig.criticals));
                list.add(s("Auto Weapon", "Выбор подходящего оружия; не переключает во время еды", () -> RedlineConfig.autoWeapon, () -> RedlineConfig.autoWeapon = !RedlineConfig.autoWeapon));
                list.add(s("Auto Totem", "Автоматически ставит тотем в левую руку, если он есть в инвентаре", () -> RedlineConfig.autoTotem, () -> RedlineConfig.autoTotem = !RedlineConfig.autoTotem));
                list.add(s("Target Selector", "Выбор ближайшей подходящей цели", () -> RedlineConfig.targetSelector, () -> RedlineConfig.targetSelector = !RedlineConfig.targetSelector));
                list.add(s("Combo Counter", "Считает последовательные попадания", () -> RedlineConfig.comboCounter, () -> RedlineConfig.comboCounter = !RedlineConfig.comboCounter));
                list.add(s("Hit Particles", "Частицы при подтверждённом попадании", () -> RedlineConfig.hitParticles, () -> RedlineConfig.hitParticles = !RedlineConfig.hitParticles));
                list.add(s("PvP Status HUD", "Счётчик тотемов, золотых яблок, жемчуга и прочности брони справа снизу", () -> RedlineConfig.pvpStatusHud, () -> RedlineConfig.pvpStatusHud = !RedlineConfig.pvpStatusHud));
                list.add(s("Target Distance", "Показывает дистанцию до существа под прицелом", () -> RedlineConfig.targetDistanceHud, () -> RedlineConfig.targetDistanceHud = !RedlineConfig.targetDistanceHud));
                list.add(s("Attack Cooldown", "Показывает готовность следующего удара", () -> RedlineConfig.cooldownHud, () -> RedlineConfig.cooldownHud = !RedlineConfig.cooldownHud));
                list.add(s("Duel Info", "Счётчик попаданий, серии ударов и статистика текущего боя", () -> RedlineConfig.duelInfoHud, () -> RedlineConfig.duelInfoHud = !RedlineConfig.duelInfoHud));
                list.add(s("Trajectories", "Показывает расчётную траекторию жемчуга и стрел", () -> RedlineConfig.projectileTrajectoryHud, () -> RedlineConfig.projectileTrajectoryHud = !RedlineConfig.projectileTrajectoryHud));
                list.add(s("Защита клана", "Не выбирает для атаки игроков из твоего scoreboard-клана и выбранного клана", () -> RedlineConfig.clanProtection, () -> RedlineConfig.clanProtection = !RedlineConfig.clanProtection));
                list.add(s("Мой тег клана: " + (RedlineConfig.ownClanTag.isBlank() ? "авто" : RedlineConfig.ownClanTag), "Тег своего клана вручную, если сервер не передаёт его через scoreboard. Enter — сохранить.", () -> ownClanTagEditing, () -> ownClanTagEditing = true));
                list.add(s("Тег союзного клана: " + (RedlineConfig.protectedClanTag.isBlank() ? "не задан" : RedlineConfig.protectedClanTag), "Клан, который тоже нельзя атаковать. Enter — сохранить, Backspace — удалить.", () -> clanTagEditing, () -> clanTagEditing = true));
            }
            case 6 -> {
                list.add(s("Звуки попаданий", "Воспроизводит выбранный звук при нанесении урона", () -> RedlineConfig.hitSounds, () -> RedlineConfig.hitSounds = !RedlineConfig.hitSounds));
                list.add(s("Выбор звука", "Откройте список и выберите понравившийся звук", () -> true, () -> {}));
                list.add(s("Громкость звука", "Настройте громкость от 0% до 100%", () -> RedlineConfig.hitSoundVolume > 0.0F, () -> {
                    RedlineConfig.hitSoundVolume = RedlineConfig.hitSoundVolume >= 0.99F ? 0.25F : RedlineConfig.hitSoundVolume + 0.25F;
                }));
                list.add(s("Прослушать", "Воспроизвести пример выбранного звука", () -> false, () -> {}));
            }
            case 7 -> {
                list.add(s("Поиск функций", "Включает строку поиска по всем категориям", () -> RedlineConfig.guiSearch, () -> RedlineConfig.guiSearch = !RedlineConfig.guiSearch));
                list.add(s("Стиль меню: " + styleName(), "Glass / Solid / Minimal — стиль панели Pulse", () -> true, () -> RedlineConfig.guiStyle = (RedlineConfig.guiStyle + 1) % 3));
                list.add(s("Прозрачность: " + RedlineConfig.guiOpacity + "%", "Меняет прозрачность фона меню", () -> true, () -> RedlineConfig.guiOpacity = RedlineConfig.guiOpacity >= 100 ? 35 : Math.min(100, RedlineConfig.guiOpacity + 5)));
                list.add(s("Скругление: " + RedlineConfig.guiCornerRadius, "Меняет радиус углов панелей", () -> true, () -> RedlineConfig.guiCornerRadius = RedlineConfig.guiCornerRadius >= 18 ? 2 : Math.min(18, RedlineConfig.guiCornerRadius + 2)));
                list.add(s("Шрифт: " + (RedlineConfig.guiBoldFont ? "Bold" : "Default"), "Переключает обычный и жирный шрифт", () -> RedlineConfig.guiBoldFont, () -> RedlineConfig.guiBoldFont = !RedlineConfig.guiBoldFont));
                list.add(s("Тень текста", "Включает тень текста интерфейса", () -> RedlineConfig.guiTextShadow, () -> RedlineConfig.guiTextShadow = !RedlineConfig.guiTextShadow));
                list.add(s("Цвет темы", "Открывает RGB-палитру жёлтого акцента Lunaris", () -> true, () -> {}));
                list.add(s("Плавные анимации", "Включает плавные анимации интерфейса", () -> RedlineConfig.guiSmoothAnimations, () -> RedlineConfig.guiSmoothAnimations = !RedlineConfig.guiSmoothAnimations));
                list.add(s("Ширина меню: " + RedlineConfig.guiWidthPercent + "%", "Нажмите, чтобы изменить ширину на 5%", () -> true,
                        () -> RedlineConfig.guiWidthPercent = RedlineConfig.guiWidthPercent >= 95 ? 25 : RedlineConfig.guiWidthPercent + 5));
                list.add(s("Высота меню: " + RedlineConfig.guiHeightPercent + "%", "Нажмите, чтобы изменить высоту на 5%", () -> true,
                        () -> RedlineConfig.guiHeightPercent = RedlineConfig.guiHeightPercent >= 95 ? 25 : RedlineConfig.guiHeightPercent + 5));
                list.add(s("Сбросить размер меню", "Вернуть стандартный размер окна", () -> false, () -> {
                    RedlineConfig.guiWidthPercent = 50;
                    RedlineConfig.guiHeightPercent = 50;
                }));
            }
        }
        if (selected == 5) {
            list.add(s("Звуки попаданий", "Воспроизводит выбранный звук при нанесении урона", () -> RedlineConfig.hitSounds, () -> RedlineConfig.hitSounds = !RedlineConfig.hitSounds));
            list.add(s("Выбор звука", "Откройте список и выберите понравившийся звук", () -> true, () -> {}));
            list.add(s("Громкость звука", "Настройте громкость от 0% до 100%", () -> RedlineConfig.hitSoundVolume > 0.0F, () -> {
                RedlineConfig.hitSoundVolume = RedlineConfig.hitSoundVolume >= 0.99F ? 0.25F : RedlineConfig.hitSoundVolume + 0.25F;
            }));
            list.add(s("Прослушать", "Воспроизвести пример выбранного звука", () -> false, () -> {}));
            list.add(s("Поиск функций", "Включает строку поиска по всем категориям", () -> RedlineConfig.guiSearch, () -> RedlineConfig.guiSearch = !RedlineConfig.guiSearch));
            list.add(s("Стиль меню: " + styleName(), "Glass / Solid / Minimal — стиль панели Lunaris", () -> true, () -> RedlineConfig.guiStyle = (RedlineConfig.guiStyle + 1) % 3));
            list.add(s("Прозрачность: " + RedlineConfig.guiOpacity + "%", "Меняет прозрачность фона меню", () -> true, () -> RedlineConfig.guiOpacity = RedlineConfig.guiOpacity >= 100 ? 35 : Math.min(100, RedlineConfig.guiOpacity + 5)));
            list.add(s("Скругление: " + RedlineConfig.guiCornerRadius, "Меняет радиус углов панелей", () -> true, () -> RedlineConfig.guiCornerRadius = RedlineConfig.guiCornerRadius >= 18 ? 2 : Math.min(18, RedlineConfig.guiCornerRadius + 2)));
            list.add(s("Шрифт: " + (RedlineConfig.guiBoldFont ? "Bold" : "Default"), "Переключает обычный и жирный шрифт", () -> RedlineConfig.guiBoldFont, () -> RedlineConfig.guiBoldFont = !RedlineConfig.guiBoldFont));
            list.add(s("Тень текста", "Включает тень текста интерфейса", () -> RedlineConfig.guiTextShadow, () -> RedlineConfig.guiTextShadow = !RedlineConfig.guiTextShadow));
            list.add(s("Цвет темы", "Открывает RGB-палитру жёлтого акцента Lunaris", () -> true, () -> {}));
            list.add(s("Плавные анимации", "Включает плавные анимации интерфейса", () -> RedlineConfig.guiSmoothAnimations, () -> RedlineConfig.guiSmoothAnimations = !RedlineConfig.guiSmoothAnimations));
            list.add(s("Ширина меню: " + RedlineConfig.guiWidthPercent + "%", "Нажмите, чтобы изменить ширину на 5%", () -> true,
                    () -> RedlineConfig.guiWidthPercent = RedlineConfig.guiWidthPercent >= 95 ? 25 : RedlineConfig.guiWidthPercent + 5));
            list.add(s("Высота меню: " + RedlineConfig.guiHeightPercent + "%", "Нажмите, чтобы изменить высоту на 5%", () -> true,
                    () -> RedlineConfig.guiHeightPercent = RedlineConfig.guiHeightPercent >= 95 ? 25 : RedlineConfig.guiHeightPercent + 5));
            list.add(s("Сбросить размер меню", "Вернуть стандартный размер окна", () -> false, () -> {
                RedlineConfig.guiWidthPercent = 50;
                RedlineConfig.guiHeightPercent = 50;
            }));
        }
        return list;
    }

    private void refreshCurrent() {
        List<Setting> all;
        if (RedlineConfig.guiSearch && !searchQuery.isBlank()) {
            // Pulse-style global search: search every category, not only the open tab.
            int previousCategory = selected;
            List<Setting> everyCategory = new ArrayList<>();
            try {
                for (int category = 0; category < CATEGORIES.length; category++) {
                    selected = category;
                    everyCategory.addAll(settings());
                }
            } finally {
                selected = previousCategory;
            }
            String query = searchQuery.toLowerCase(java.util.Locale.ROOT);
            all = everyCategory.stream().filter(setting -> setting.name().toLowerCase(java.util.Locale.ROOT).contains(query)
                    || setting.description().toLowerCase(java.util.Locale.ROOT).contains(query)).toList();
        } else {
            all = settings();
        }
        current = all;
        int visible = Math.max(1, Math.min(4, (listBottom - listTop + 6) / rowHeight));
        maxScroll = Math.max(0, current.size() - visible);
        scroll = Math.max(0, Math.min(scroll, maxScroll));
    }

    private Setting s(String name, String description, BooleanSupplier enabled, Runnable toggle) {
        return new Setting(name, description, enabled, toggle);
    }

    @Override
    protected void init() {
        compactLayout = width < 520 || height < 360;
        // Pulse Visuals 2.2.1 reference proportions: 650x440 canvas,
        // 142px navigation rail, 158px content inset, 95px content top.
        layoutScale = Math.max(0.50F, Math.min(1.0F,
                Math.min((width - 20) / 650.0F, (height - 20) / 330.0F)));
        panelW = Math.min(width - 20, u(650));
        panelH = Math.min(height - 20, u(440));
        if (previewMode) {
            panelW = Math.min(panelW, Math.max(u(210), width * 72 / 100));
            panelH = Math.min(panelH, Math.max(u(170), height * 78 / 100));
        }
        panelX = previewMode ? 8 : (RedlineConfig.guiX < 0 ? Math.max(8, width - panelW - 12) : Math.max(0, Math.min(width - panelW, RedlineConfig.guiX)));
        panelY = RedlineConfig.guiY < 0 ? 12 : Math.max(0, Math.min(height - panelH, RedlineConfig.guiY));
        sideW = u(142);
        contentX = panelX + u(142);
        contentW = Math.max(u(40), panelW - u(158));
        categoryListTop = panelY + u(95);
        categoryListBottom = panelY + panelH - u(36);
        rowHeight = u(47);
        int visibleCategories = Math.max(1, (categoryListBottom - categoryListTop + u(10)) / u(31));
        categoryMaxScroll = Math.max(0, visibleCategoryGroup().length - visibleCategories);
        categoryScroll = Math.max(0, Math.min(categoryScroll, categoryMaxScroll));
        listTop = categoryListTop + (RedlineConfig.guiSearch ? u(27) : 0);
        listBottom = categoryListBottom;
        refreshCurrent();
        int visible = Math.max(1, Math.min(4, (listBottom - listTop + 6) / rowHeight));
        maxScroll = Math.max(0, current.size() - visible);
        scroll = Math.max(0, Math.min(scroll, maxScroll));
    }

    @Override
    public void render(DrawContext ctx, int mouseX, int mouseY, float delta) {
        openAnimation = Math.min(1.0F, openAnimation + 0.12F);
        categoryTransition = Math.max(0.0F, categoryTransition - 0.075F);
        logoAngle = (logoAngle + 5.0F) % 360.0F;
        if (toggleSpin > 0.0F) toggleSpin = Math.max(0.0F, toggleSpin - 9.0F);
        // Animated yellow geometric cubes: fixed budget, no world scans or per-frame objects.
        if (RedlineConfig.guiSmoothAnimations || RedlineConfig.particles) {
            for (int p = 0; p < 12; p++) {
                double phase = Math.toRadians(logoAngle * 0.72F + p * 30.0F);
                int size = 5 + (p % 4) * 2;
                int px = Math.floorMod((int) (p * 91 + Math.sin(phase) * 42 + width * (p % 3) / 3), Math.max(1, width));
                int py = Math.floorMod((int) (p * 53 + Math.cos(phase * 0.8) * 32 + logoAngle * (0.18 + (p % 4) * 0.05)), Math.max(1, height));
                int alpha = 105 + (int) (65 * (0.5 + 0.5 * Math.sin(phase)));
                int top = (alpha << 24) | 0x00FFE28A;
                int left = (alpha << 24) | 0x00B8790B;
                int right = (alpha << 24) | 0x00D49A18;
                drawCube(ctx, px, py, size, top, left, right);
            }
        }
        // Pulse-inspired floating panel; the world remains visible around it.
        int panelAlpha = RedlineConfig.guiStyle == 1 ? 245 : Math.max(90, Math.min(235, RedlineConfig.guiOpacity * 255 / 100));
        if (RedlineConfig.guiSmoothAnimations) panelAlpha = Math.round(panelAlpha * openAnimation);
        if (RedlineConfig.guiStyle == 2) panelAlpha = Math.min(panelAlpha, 155);
        int panelColor = (panelAlpha << 24) | 0x00110D05;
        int panelRadius = RedlineConfig.guiStyle == 2 ? 2 : Math.max(12, RedlineConfig.guiCornerRadius);
        fillRounded(ctx, panelX, panelY, panelW, panelH, panelRadius, panelColor);
        fillRounded(ctx, panelX, panelY, panelW, 3, Math.min(2, panelRadius), accentColor());
        fillRounded(ctx, panelX + 1, panelY + 3, sideW, panelH - 4, panelRadius, (Math.min(220, panelAlpha + 10) << 24) | 0x001B1508);
        ctx.fill(panelX + sideW, panelY + 68, panelX + sideW + 1, panelY + panelH - 16, 0xFF6B5325);

        int logoCx = panelX + 22, logoCy = panelY + 22;
        float spin = logoAngle + (toggleSpin > 0.0F ? (180.0F - toggleSpin) * 2.0F : 0.0F);
        for (int dot = 0; dot < 12; dot++) {
            double a = Math.toRadians(spin + dot * 30.0);
            int dx = logoCx + (int)Math.round(Math.cos(a) * 11.0);
            int dy = logoCy + (int)Math.round(Math.sin(a) * 11.0);
            ctx.fill(dx - 2, dy - 2, dx + 2, dy + 2, dot % 3 == 0 ? 0xFFFFEDB3 : accentColor());
        }
        ctx.fill(logoCx - 4, logoCy - 4, logoCx + 4, logoCy + 4, 0xFF9A6708);
        drawUiText(ctx, "L", logoCx - 2, logoCy - 5, TEXT);
        drawUiText(ctx, "LUNARIS", panelX + 39, panelY + 16, TEXT);
        if (!compactLayout && panelW >= 560) {
            drawUiText(ctx, "КЛИЕНТ  /  ПАНЕЛЬ УПРАВЛЕНИЯ", panelX + 150, panelY + 19, accentColor());
            drawUiText(ctx, "R-SHIFT", panelX + panelW - 160, panelY + 21, MUTED);
        }
        fillRounded(ctx, panelX + panelW - 38, panelY + 10, 24, 24, 6, 0xFF3B2A0B);
        drawUiText(ctx, "X", panelX + panelW - 30, panelY + 18, TEXT);
        fillRounded(ctx, panelX + panelW - 96, panelY + 10, 50, 24, 6, previewMode ? accentColor() : 0xFF3B2A0B);
        drawUiText(ctx, previewMode ? "FULL" : "PREVIEW", panelX + panelW - 91, panelY + 18, previewMode ? 0xFF171108 : TEXT);
        drawUiText(ctx, compactLayout ? "МЕНЮ" : "КАТЕГОРИИ", panelX + 16, panelY + (compactLayout ? 62 : 67), MUTED);

        int tabWidth = u(92);
        for (int tab = 0; tab < TABS.length; tab++) {
            int tx = contentX + tab * tabWidth;
            boolean activeTab = tab == selectedTab;
            fillRounded(ctx, tx, tabY(), u(86), tabHeight(), u(6),
                    activeTab ? ((panelAlpha << 24) | 0x003B2A0B) : ((panelAlpha / 2 << 24) | 0x001B1508));
            drawUiText(ctx, fitText(TABS[tab], tabWidth - 12), tx + 7, tabY() + 8, activeTab ? accentColor() : MUTED);
        }

        int[] categoryGroup = visibleCategoryGroup();
        int visibleCategories = Math.max(1, (categoryListBottom - categoryListTop + u(10)) / u(31));
        for (int i = categoryScroll; i < Math.min(categoryGroup.length, categoryScroll + visibleCategories); i++) {
            int category = categoryGroup[i];
            int y = categoryListTop + (i - categoryScroll) * u(31);
            boolean active = category == selected;
            boolean hover = mouseX >= panelX + 10 && mouseX <= panelX + sideW - 10 && mouseY >= y && mouseY <= y + u(21);
            if (active) {
                fillRounded(ctx, panelX + 10, y, sideW - 20, 29, 6, 0xB83A2A0B);
                ctx.fill(panelX + 10, y + 3, panelX + 13, y + 26, accentColor());
            } else if (hover) {
                fillRounded(ctx, panelX + 10, y, sideW - 20, 29, 6, CARD_HOVER);
            }
            drawUiText(ctx, fitText(CATEGORIES[category], sideW - 40), panelX + 22, y + 10, active ? TEXT : MUTED);
        }
        // Wide category scrollbar for touch screens.
        if (categoryMaxScroll > 0) {
            int categoryTrackX = panelX + sideW - 15;
            int categoryTrackH = categoryListBottom - categoryListTop;
            int categoryThumbH = Math.max(34, categoryTrackH * visibleCategories / categoryGroup.length);
            int categoryThumbY = categoryListTop + (categoryTrackH - categoryThumbH) * categoryScroll / categoryMaxScroll;
            ctx.fill(categoryTrackX, categoryListTop, categoryTrackX + 10, categoryListBottom, 0xFF6B5325);
            ctx.fill(categoryTrackX - 1, categoryThumbY, categoryTrackX + 11, categoryThumbY + categoryThumbH, accentColor());
            ctx.fill(categoryTrackX + 2, categoryThumbY + 5, categoryTrackX + 8, categoryThumbY + categoryThumbH - 5, 0xFFFFE39A);
        }

        float categoryIn = 1.0F - categoryTransition;
        int categoryTextAlpha = Math.max(0, Math.min(255, Math.round(categoryIn * 255.0F)));
        int categoryTextColor = (categoryTextAlpha << 24) | 0x00F1F6FC;
        drawUiText(ctx, fitText(CATEGORIES[selected].toUpperCase(), contentW), contentX + Math.round(categoryTransition * 10.0F),
                panelY + (compactLayout ? 76 : 77), categoryTextColor);
        if (RedlineConfig.guiSearch) {
            int searchY = panelY + (compactLayout ? 91 : 96);
            fillRounded(ctx, contentX, searchY, contentW - 14, 20, 6, 0xA81B160B);
            drawUiText(ctx, "⌕ " + (searchQuery.isEmpty() ? "Поиск функций..." : searchQuery), contentX + 8, searchY + 6,
                    searchActive ? accentColor() : MUTED);
        } else if (!compactLayout) {
            drawUiText(ctx, "Нажмите на функцию, чтобы включить или выключить её.", contentX, panelY + 97, MUTED);
        }

        int visible = Math.max(1, Math.min(4, (listBottom - listTop + 6) / rowHeight));
        int end = Math.min(current.size(), scroll + visible);
        for (int i = scroll; i < end; i++) {
            Setting setting = current.get(i);
            float rowIn = rowProgress.getOrDefault(setting.name(), 0.0F);
            rowIn = RedlineConfig.guiSmoothAnimations ? Math.min(1.0F, rowIn + 0.18F) : 1.0F;
            rowProgress.put(setting.name(), rowIn);
            int y = listTop + (i - scroll) * rowHeight + Math.round((1.0F - rowIn) * 9.0F);
            boolean enabled = setting.enabled().getAsBoolean();
            boolean hover = mouseX >= contentX && mouseX <= contentX + contentW - 14 && mouseY >= y && mouseY <= y + rowHeight;
            boolean toggle = hasSwitch(setting.name());
            int cardH = rowHeight - (compactLayout ? 4 : 6);
            fillRounded(ctx, contentX, y, contentW - 14, cardH, RedlineConfig.guiStyle == 2 ? 2 : Math.max(3, RedlineConfig.guiCornerRadius - 2),
                    selectedTab == 1 ? (hover ? 0x805C3C08 : 0x702B1D08) : (hover ? CARD_HOVER : CARD));
            ctx.fill(contentX, y, contentX + 2, y + cardH, enabled ? accentColor() : 0xFF5A4824);
            int titleSpace = toggle ? 94 : (setting.name().equals("Выбор звука") || setting.name().equals("Размер пикселя") || setting.name().equals("Громкость звука") || setting.name().equals("Прослушать") || setting.name().equals("Размер предметов") || setting.name().equals("Перемещение предметов") || setting.name().startsWith("Стиль меню:") || setting.name().startsWith("Прозрачность:") || setting.name().startsWith("Скругление:") || setting.name().startsWith("Шрифт:") || setting.name().equals("Цвет темы") || (setting.name().startsWith("Тег клана для защиты:") || setting.name().startsWith("Мой тег клана:") || setting.name().startsWith("Тег союзного клана:")) ? 132 : 18);
            int titleX = contentX + (compactLayout ? 7 : 13);
            int titleWidth = Math.max(12, contentW - titleSpace - (compactLayout ? 7 : 13));
            drawUiText(ctx, fitText(setting.name(), titleWidth), titleX, y + (compactLayout ? 7 : 11), TEXT);
            if (!compactLayout) {
                drawUiText(ctx, fitText(setting.description(), contentW - 28), contentX + 13, y + 31, MUTED);
            }
            if (setting.name().startsWith("Стиль меню:")) drawUiText(ctx, styleName().toUpperCase(), contentX + contentW - 104, y + 23, accentColor());
            if (setting.name().startsWith("Прозрачность:")) drawUiText(ctx, RedlineConfig.guiOpacity + "%", contentX + contentW - 70, y + 23, accentColor());
            if (setting.name().startsWith("Скругление:")) drawUiText(ctx, Integer.toString(RedlineConfig.guiCornerRadius), contentX + contentW - 48, y + 23, accentColor());
            if (setting.name().startsWith("Шрифт:")) drawUiText(ctx, RedlineConfig.guiBoldFont ? "BOLD" : "DEFAULT", contentX + contentW - 94, y + 23, accentColor());
            if (setting.name().equals("Цвет темы")) fillRounded(ctx, contentX + contentW - 57, y + 13, 38, 18, 5, accentColor());
            if (setting.name().equals("Выбор звука")) {
                drawUiText(ctx, RedlineHitSounds.getStyleName(), contentX + contentW - 124, y + 23, accentColor());
                drawUiText(ctx, "▼", contentX + contentW - 24, y + 23, accentColor());
            }
            if (setting.name().equals("Размер пикселя")) {
                drawUiText(ctx, RedlineConfig.pixelSize + " PX", contentX + contentW - 105, y + 23, accentColor());
            }
            if (setting.name().equals("Размер предметов")) {
                int hx = contentX + contentW - 126;
                int hw = 104;
                int hy = y + (compactLayout ? 25 : 42);
                float normalized = (RedlineConfig.handScale - 0.25F) / 3.75F;
                ctx.fill(hx, hy, hx + hw, hy + 5, 0xFF5A4824);
                ctx.fill(hx, hy, hx + Math.round(hw * normalized), hy + 5, accentColor());
                ctx.fill(hx + Math.round(hw * normalized) - 4, hy - 3, hx + Math.round(hw * normalized) + 5, hy + 8, TEXT);
                drawUiText(ctx, String.format(java.util.Locale.ROOT, "%.2fx", RedlineConfig.handScale), hx + hw + 5, hy - 3, TEXT);
            }
            if (setting.name().equals("Перемещение предметов")) {
                ctx.fill(contentX + contentW - 122, y + (compactLayout ? 7 : 16), contentX + contentW - 22, y + (compactLayout ? 28 : 39), 0xFF8A5A08);
                drawUiText(ctx, "DRAG", contentX + contentW - 94, y + (compactLayout ? 13 : 23), TEXT);
            }
            if (setting.name().equals("Громкость звука")) {
                int vx = contentX + contentW - 115;
                int vy = y + (compactLayout ? 25 : 42);
                int vw = 92;
                ctx.fill(vx, vy, vx + vw, vy + 5, 0xFF5A4824);
                ctx.fill(vx, vy, vx + Math.round(vw * RedlineConfig.hitSoundVolume), vy + 5, accentColor());
                drawUiText(ctx, Math.round(RedlineConfig.hitSoundVolume * 100) + "%", vx + vw + 5, vy - 3, TEXT);
            }
            if (setting.name().startsWith("Мой тег клана:") || setting.name().startsWith("Тег союзного клана:") || setting.name().startsWith("Тег клана для защиты:")) {
                drawUiText(ctx, (clanTagEditing || ownClanTagEditing) ? "ВВОД..." : "EDIT", contentX + contentW - 75, y + 23, (clanTagEditing || ownClanTagEditing) ? GREEN : accentColor());
            }
            if (setting.name().equals("Прослушать")) {
                ctx.fill(contentX + contentW - 69, y + 16, contentX + contentW - 20, y + 40, 0xFFB8790B);
                drawUiText(ctx, "▶", contentX + contentW - 60, y + 23, TEXT);
            }
            if (toggle) {
                int sx = contentX + contentW - 61;
                int sy = y + (compactLayout ? 6 : 14);
                int sw = 42;
                int sh = compactLayout ? 20 : 22;
                float target = enabled ? 1.0F : 0.0F;
                float progress = switchProgress.getOrDefault(setting.name(), target);
                progress = RedlineConfig.guiSmoothAnimations ? progress + (target - progress) * 0.28F : target;
                if (Math.abs(target - progress) < 0.01F) progress = target;
                switchProgress.put(setting.name(), progress);
                fillRounded(ctx, sx, sy, sw, sh, sh / 2, progress > 0.5F ? 0xFFB8790B : 0xFF2B1D08);
                int knobX = sx + 3 + Math.round((sw - 22) * progress);
                fillRounded(ctx, knobX, sy + 3, 16, sh - 6, (sh - 6) / 2, progress > 0.5F ? accentColor() : 0xFFD7C69B);
                drawUiText(ctx, progress > 0.5F ? "ВКЛ" : "ВЫКЛ", sx - 27, sy + 7, progress > 0.5F ? GREEN : MUTED);
            }
        }

        int trackX = panelX + panelW - 25;
        int trackY = listTop;
        int trackH = Math.max(24, listBottom - listTop);
        ctx.fill(trackX, trackY, trackX + 10, trackY + trackH, 0xFF6B5325);
        int thumbH = Math.max(28, trackH * visible / Math.max(1, current.size()));
        int thumbY = maxScroll == 0 ? trackY : trackY + (trackH - thumbH) * scroll / maxScroll;
        ctx.fill(trackX - 1, thumbY, trackX + 11, thumbY + thumbH, accentColor());
        ctx.fill(trackX + 2, thumbY + 5, trackX + 8, thumbY + thumbH - 5, 0xFFFFE39A);

        if (detailModule != null) {
            detailAnimation = Math.min(1.0F, detailAnimation + 0.18F);
            Setting detail = current.stream().filter(item -> item.name().equals(detailModule)).findFirst().orElse(null);
            if (detail == null) detailModule = null;
            else {
                int dw = Math.min(280, Math.max(150, panelW - 24));
                int dh = compactLayout ? 92 : 116;
                int dx = panelX + (panelW - dw) / 2;
                int dy = panelY + (panelH - dh) / 2 + Math.round((1.0F - detailAnimation) * 18.0F);
                fillRounded(ctx, dx - 3, dy - 3, dw + 6, dh + 6, 10, 0xA0000000);
                fillRounded(ctx, dx, dy, dw, dh, 8, 0xF21A150B);
                fillRounded(ctx, dx, dy, dw, 3, 2, accentColor());
                drawUiText(ctx, fitText(detail.name(), dw - 42), dx + 12, dy + 12, TEXT);
                drawUiText(ctx, "×", dx + dw - 18, dy + 12, MUTED);
                drawUiText(ctx, fitText(detail.description(), dw - 24), dx + 12, dy + 34, MUTED);
                String state = hasSwitch(detail.name()) ? (detail.enabled().getAsBoolean() ? "ВКЛЮЧЕНО" : "ВЫКЛЮЧЕНО") : "НАСТРОЙКА";
                ctx.fill(dx + 12, dy + dh - 27, dx + dw - 12, dy + dh - 10, 0xFF33270F);
                drawUiText(ctx, state + "  •  " + CATEGORIES[selected].toUpperCase(), dx + 18, dy + dh - 21, accentColor());
            }
        }

        if (accentPickerOpen) renderAccentPicker(ctx);

        if (soundPickerOpen) {
            int pw = Math.min(300, width - 20);
            int ph = Math.min(270, height - 20);
            int px = (width - pw) / 2;
            int py = (height - ph) / 2;
            fillRounded(ctx, px, py, pw, ph, 10, 0xFF221B0C);
            fillRounded(ctx, px, py, pw, 3, 2, accentColor());
            drawUiText(ctx, "ВЫБЕРИТЕ ЗВУК", px + 14, py + 13, TEXT);
            drawUiText(ctx, "×", px + pw - 20, py + 13, MUTED);
            int cols = pw < 190 ? 1 : (pw < 270 ? 2 : 3);
            int cellW = (pw - 28) / cols;
            int cellH = 25;
            for (int n = 0; n < RedlineHitSounds.getStyleCount(); n++) {
                int col = n % cols;
                int row = n / cols;
                int cx = px + 14 + col * cellW;
                int cy = py + 40 + row * cellH;
                boolean chosen = n == RedlineConfig.hitSoundStyle;
                fillRounded(ctx, cx, cy, cellW - 6, 21, 5, chosen ? 0xFF8A5A08 : CARD);
                drawUiText(ctx, RedlineHitSounds.getStyleName(n), cx + 8, cy + 7, chosen ? TEXT : MUTED);
                if (chosen) ctx.fill(cx, cy, cx + 3, cy + u(21), accentColor());
            }
        }

        ctx.fill(panelX + 14, panelY + panelH - 43, panelX + panelW - 14, panelY + panelH - 42, 0xFF6B5325);
        drawUiText(ctx, fitText("LUNARIS  •  FABRIC 1.21.11", panelW - 130), panelX + 18, panelY + panelH - 27, MUTED);
        drawUiText(ctx, "СОХРАНИТЬ", panelX + panelW - 76, panelY + panelH - 27, TEXT);
        ctx.fill(panelX + panelW - 13, panelY + panelH - 4, panelX + panelW - 4, panelY + panelH - 2, accentColor());
        ctx.fill(panelX + panelW - 7, panelY + panelH - 10, panelX + panelW - 4, panelY + panelH - 2, accentColor());
    }

    @Override
    public boolean mouseClicked(Click click, boolean doubleClick) {
        double mouseX = click.x();
        double mouseY = click.y();
        int button = click.button();
        if (button == 1) {
            int visibleRows = Math.max(1, Math.min(4, (listBottom - listTop + 6) / rowHeight));
            for (int i = scroll; i < Math.min(current.size(), scroll + visibleRows); i++) {
                int rowY = listTop + (i - scroll) * rowHeight;
                if (mouseX >= contentX && mouseX <= contentX + contentW - 14 && mouseY >= rowY && mouseY <= rowY + rowHeight) {
                    detailModule = current.get(i).name();
                    detailAnimation = 0.0F;
                    RedlineUiSound.play(false);
                    return true;
                }
            }
            if (detailModule != null) { detailModule = null; return true; }
            return super.mouseClicked(click, doubleClick);
        }
        if (button != 0) return super.mouseClicked(click, doubleClick);
        if (detailModule != null) {
            detailModule = null;
            RedlineUiSound.play(false);
            return true;
        }
        if (accentPickerOpen) {
            int px = accentPickerX, py = accentPickerY;
            if (mouseX >= px + 42 && mouseX <= px + 192 && mouseY >= py + 29 && mouseY <= py + 101) {
                accentDragChannel = Math.max(0, Math.min(2, (int)((mouseY - py - 31) / 23)));
                setAccentChannel(accentDragChannel, mouseX);
                return true;
            }
            accentPickerOpen = false;
            accentDragChannel = -1;
            return true;
        }
        if (soundPickerOpen) {
            int pw = Math.min(300, width - 20);
            int ph = Math.min(270, height - 20);
            int px = (width - pw) / 2;
            int py = (height - ph) / 2;
            // Keep the click targets on the exact same grid as the rendered sound cards.
            int cols = pw < 190 ? 1 : (pw < 270 ? 2 : 3);
            int cellW = (pw - 28) / cols;
            int cellH = 25;
            for (int n = 0; n < RedlineHitSounds.getStyleCount(); n++) {
                int col = n % cols;
                int row = n / cols;
                int cx = px + 14 + col * cellW;
                int cy = py + 40 + row * cellH;
                if (mouseX >= cx && mouseX <= cx + cellW - 6 && mouseY >= cy && mouseY <= cy + 29) {
                    RedlineConfig.hitSoundStyle = n;
                    RedlineConfig.save();
                    soundPickerOpen = false;
                    RedlineHitSounds.playPreview();
                    RedlineUiSound.play(true);
                    return true;
                }
            }
            soundPickerOpen = false;
            return true;
        }
        if (mouseX >= panelX + panelW - 96 && mouseX <= panelX + panelW - 46 && mouseY >= panelY + 10 && mouseY <= panelY + 34) {
            previewMode = !previewMode;
            init();
            RedlineUiSound.play(false);
            return true;
        }
        if (mouseX >= panelX + 12 && mouseX <= panelX + panelW - 102 && mouseY >= panelY + 6 && mouseY <= panelY + 42) {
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
        int tabWidth = u(92);
        if (mouseY >= tabY() && mouseY <= tabY() + tabHeight() && mouseX >= contentX && mouseX <= contentX + contentW - 14) {
            int nextTab = Math.max(0, Math.min(TABS.length - 1, (int)((mouseX - contentX) / tabWidth)));
            if (nextTab != selectedTab) {
                selectedTab = nextTab;
                selected = visibleCategoryGroup()[0];
                categoryTransition = 1.0F;
                rowProgress.clear();
                categoryScroll = 0;
                int categoryVisible = Math.max(1, (categoryListBottom - categoryListTop + u(10)) / u(31));
                categoryMaxScroll = Math.max(0, visibleCategoryGroup().length - categoryVisible);
                scroll = 0;
                refreshCurrent();
                RedlineUiSound.play(false);
            }
            return true;
        }
        int[] categoryGroup = visibleCategoryGroup();
        int visibleCategories = Math.max(1, (categoryListBottom - categoryListTop + u(10)) / u(31));
        for (int i = categoryScroll; i < Math.min(categoryGroup.length, categoryScroll + visibleCategories); i++) {
            int category = categoryGroup[i];
            int y = categoryListTop + (i - categoryScroll) * u(31);
            if (mouseX >= panelX + 10 && mouseX <= panelX + sideW - 10 && mouseY >= y && mouseY <= y + u(21)) {
                selected = category;
                scroll = 0;
                categoryTransition = 1.0F;
                rowProgress.clear();
                refreshCurrent();
                RedlineUiSound.play(false);
                return true;
            }
        }
        int searchY = panelY + (compactLayout ? 91 : 96);
        if (RedlineConfig.guiSearch && mouseX >= contentX && mouseX <= contentX + contentW - 14
                && mouseY >= searchY && mouseY <= searchY + 20) {
            searchActive = true;
            return true;
        }
        int visible = Math.max(1, Math.min(4, (listBottom - listTop + 6) / rowHeight));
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
        int visibleCategoriesForDrag = Math.max(1, (categoryTrackH + u(10)) / u(31));
        int categoryThumbH = Math.max(34, categoryTrackH * visibleCategoriesForDrag / visibleCategoryGroup().length);
        int categoryThumbY = categoryMaxScroll == 0 ? categoryListTop : categoryListTop
                + (categoryTrackH - categoryThumbH) * categoryScroll / categoryMaxScroll;
        if (categoryMaxScroll > 0 && mouseX >= categoryTrackX - 4 && mouseX <= categoryTrackX + 15
                && mouseY >= categoryThumbY && mouseY <= categoryThumbY + categoryThumbH) {
            draggingCategoryScrollbar = true;
            categoryThumbGrabOffset = mouseY - categoryThumbY;
            return true;
        }
        for (int i = scroll; i < Math.min(current.size(), scroll + visible); i++) {
            int y = listTop + (i - scroll) * rowHeight;
            if (mouseX >= contentX && mouseX <= contentX + contentW - 14 && mouseY >= y && mouseY <= y + rowHeight) {
                Setting setting = current.get(i);
                if (setting.name().equals("Цвет темы")) {
                    accentPickerOpen = true;
                    accentPickerX = Math.max(4, Math.min(width - 218, panelX + (panelW - 214) / 2));
                    accentPickerY = Math.max(4, Math.min(height - 116, panelY + (panelH - 112) / 2));
                    RedlineUiSound.play(false);
                    return true;
                }
                if (setting.name().equals("Настройки рук View Model")) {
                    if (client != null && client.player != null) client.player.sendMessage(Text.literal("§eView Model: нажми V, чтобы открыть редактор рук"), true);
                    RedlineUiSound.play(false);
                    return true;
                }
                if (setting.name().equals("Выбор звука")) {
                    soundPickerOpen = true;
                    RedlineUiSound.play(false);
                    return true;
                }
                if (setting.name().equals("Прослушать")) {
                    RedlineHitSounds.playPreview();
                    RedlineUiSound.play(false);
                    return true;
                }
                if (setting.name().startsWith("Мой тег клана:")) {
                    ownClanTagEditing = true;
                    searchActive = false;
                    RedlineUiSound.play(false);
                    return true;
                }
                if (setting.name().startsWith("Тег союзного клана:") || setting.name().startsWith("Тег клана для защиты:")) {
                    clanTagEditing = true;
                    searchActive = false;
                    RedlineUiSound.play(false);
                    return true;
                }
                if (setting.name().equals("Размер предметов")) {
                    int sx = contentX + contentW - 126;
                    if (mouseX < sx - 6 || mouseX > sx + 110) return true;
                    setHandScaleFromMouse(mouseX, sx, 104);
                    draggingHandScale = true;
                } else if (setting.name().equals("Перемещение предметов")) {
                    draggingHandPosition = true;
                    dragOffsetX = mouseX;
                    dragOffsetY = mouseY;
                } else if (setting.name().equals("Громкость звука")) {
                    int vx = contentX + contentW - 115;
                    RedlineConfig.hitSoundVolume = Math.max(0.0F, Math.min(1.0F, (float) ((mouseX - vx) / 92.0)));
                } else {
                    setting.toggle().run();
                }
                if (hasSwitch(setting.name())) RedlineExtraHud.notifyToggle(setting.name(), setting.enabled().getAsBoolean());
                RedlineConfig.save();
                toggleSpin = 180.0F;
                if (selected == 7) init();
                RedlineUiSound.play(setting.enabled().getAsBoolean());
                if (setting.name().equals("Киллаура") && client != null && client.player != null) {
                    client.player.sendMessage(Text.literal(RedlineConfig.killAura ? "§aКиллаура: ВКЛ" : "§cКиллаура: ВЫКЛ"), true);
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
    public boolean charTyped(CharInput input) {
        if ((clanTagEditing || ownClanTagEditing) && input.isValidChar()
                && (clanTagEditing ? RedlineConfig.protectedClanTag.length() : RedlineConfig.ownClanTag.length()) < 24) {
            if (clanTagEditing) RedlineConfig.protectedClanTag += input.asString();
            else RedlineConfig.ownClanTag += input.asString();
            RedlineConfig.save();
            refreshCurrent();
            return true;
        }
        if (RedlineConfig.guiSearch && searchActive && input.isValidChar() && searchQuery.length() < 32) {
            searchQuery += input.asString();
            scroll = 0;
            refreshCurrent();
            return true;
        }
        return super.charTyped(input);
    }

    @Override
    public boolean keyPressed(KeyInput input) {
        int keyCode = input.key();
        if (clanTagEditing || ownClanTagEditing) {
            if (keyCode == 259) {
                if (clanTagEditing && !RedlineConfig.protectedClanTag.isEmpty())
                    RedlineConfig.protectedClanTag = RedlineConfig.protectedClanTag.substring(0, RedlineConfig.protectedClanTag.length() - 1);
                else if (ownClanTagEditing && !RedlineConfig.ownClanTag.isEmpty())
                    RedlineConfig.ownClanTag = RedlineConfig.ownClanTag.substring(0, RedlineConfig.ownClanTag.length() - 1);
                RedlineConfig.save();
                refreshCurrent();
                return true;
            }
            if (keyCode == 257 || keyCode == 256) {
                clanTagEditing = false;
                ownClanTagEditing = false;
                RedlineConfig.save();
                refreshCurrent();
                return true;
            }
        }
        if (accentPickerOpen && keyCode == 256) {
            accentPickerOpen = false;
            accentDragChannel = -1;
            return true;
        }
        if (detailModule != null && keyCode == 256) {
            detailModule = null;
            return true;
        }
        if (searchActive) {
            if (keyCode == 259) {
                if (!searchQuery.isEmpty()) searchQuery = searchQuery.substring(0, searchQuery.length() - 1);
                scroll = 0;
                refreshCurrent();
                return true;
            }
            if (keyCode == 256 || keyCode == 257) {
                searchActive = false;
                return true;
            }
        }
        return super.keyPressed(input);
    }

    @Override
    public boolean mouseDragged(Click click, double deltaX, double deltaY) {
        double mouseX = click.x();
        double mouseY = click.y();
        if (accentDragChannel >= 0) {
            setAccentChannel(accentDragChannel, accentPickerX + 42 + ((RedlineConfig.guiAccentColor >> (16 - accentDragChannel * 8)) & 255) * 150.0 / 255.0 + deltaX);
            return true;
        }
        if (draggingHandScale) {
            setHandScaleFromMouse(mouseX, contentX + contentW - 126, 104);
            RedlineConfig.save();
            return true;
        }
        if (draggingHandPosition) {
            // In 1.21.11 Click keeps the original press coordinates during a drag;
            // deltaX/deltaY are the actual per-frame pointer movement.
            RedlineConfig.handOffsetX = Math.max(-1.5F, Math.min(1.5F,
                    RedlineConfig.handOffsetX + (float) (deltaX * 0.02)));
            RedlineConfig.handOffsetY = Math.max(-1.5F, Math.min(1.5F,
                    RedlineConfig.handOffsetY + (float) (deltaY * 0.02)));
            RedlineConfig.save();
            return true;
        }
        if (draggingPanel) {
            panelX = Math.max(0, Math.min(width - panelW, (int) (mouseX - dragOffsetX)));
            panelY = Math.max(0, Math.min(height - panelH, (int) (mouseY - dragOffsetY)));
            contentX = panelX + sideW + (compactLayout ? 10 : 20);
            categoryListTop = panelY + (compactLayout ? 78 : 82);
            categoryListBottom = panelY + panelH - (compactLayout ? 28 : 54);
            listTop = panelY + (compactLayout ? (RedlineConfig.guiSearch ? 116 : 92) : (RedlineConfig.guiSearch ? 138 : 116));
            listBottom = panelY + panelH - (compactLayout ? 24 : 48);
            return true;
        }
        if (draggingSettingsScrollbar && maxScroll > 0) {
            int trackH = listBottom - listTop;
            int visible = Math.max(1, Math.min(4, (trackH + 6) / rowHeight));
            int thumbH = Math.max(28, trackH * visible / Math.max(1, current.size()));
            double usable = Math.max(1, trackH - thumbH);
            double thumbTop = Math.max(listTop, Math.min(listBottom - thumbH, mouseY - settingsThumbGrabOffset));
            scroll = Math.max(0, Math.min(maxScroll, (int) Math.round((thumbTop - listTop) / usable * maxScroll)));
            return true;
        }
        if (draggingCategoryScrollbar && categoryMaxScroll > 0) {
            int trackH = categoryListBottom - categoryListTop;
            int visible = Math.max(1, (trackH + u(10)) / u(31));
            int thumbH = Math.max(34, trackH * visible / visibleCategoryGroup().length);
            double usable = Math.max(1, trackH - thumbH);
            double thumbTop = Math.max(categoryListTop, Math.min(categoryListBottom - thumbH, mouseY - categoryThumbGrabOffset));
            categoryScroll = Math.max(0, Math.min(categoryMaxScroll, (int) Math.round((thumbTop - categoryListTop) / usable * categoryMaxScroll)));
            return true;
        }
        return super.mouseDragged(click, deltaX, deltaY);
    }

    private static void setHandScaleFromMouse(double mouseX, int sliderX, int sliderWidth) {
        double normalized = Math.max(0.0, Math.min(1.0, (mouseX - sliderX) / sliderWidth));
        RedlineConfig.handScale = 0.25F + (float) normalized * 3.75F;
    }

    @Override
    public boolean mouseReleased(Click click) {
        accentDragChannel = -1;
        if (draggingHandScale || draggingHandPosition) {
            draggingHandScale = false;
            draggingHandPosition = false;
            RedlineConfig.save();
            return true;
        }
        if (draggingPanel) {
            RedlineConfig.guiX = panelX;
            RedlineConfig.guiY = panelY;
            RedlineConfig.save();
        }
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