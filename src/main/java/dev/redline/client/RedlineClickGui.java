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
    private static final int RED = 0xFFFFD23F;
    private static final int RED_SOFT = 0xFF72520D;
    private static final int BG = 0xE9101116;
    private static final int PANEL = 0xE9101116;
    private static final int CARD = 0xD0191B22;
    private static final int CARD_HOVER = 0xE02A2D36;
    private static final int TEXT = 0xFFF5F6F8;
    private static final int MUTED = 0xFF9DA3B0;
    private static final int GREEN = 0xFFFFD95C;
    private static final String[] CATEGORIES = {
            "HUD", "Visuals", "Movement", "Player", "Optimization", "Combat", "Sounds", "ClickGUI"
    };

    private record Setting(String name, String description, BooleanSupplier enabled, Runnable toggle) {}

    private int selected;
    private int categoryScroll;
    private int categoryMaxScroll;
    private int categoryListTop, categoryListBottom;
    private int scroll;
    private int panelX, panelY, panelW, panelH, sideW, contentX, contentW;
    private int listTop, listBottom, maxScroll;
    private int rowHeight = 56;
    private boolean compactLayout;
    private boolean soundPickerOpen;
    private boolean searchActive;
    private String searchQuery = "";
    private boolean draggingPanel, draggingSettingsScrollbar, draggingCategoryScrollbar, draggingHandScale, draggingHandPosition;
    private double dragOffsetX, dragOffsetY, settingsThumbGrabOffset, categoryThumbGrabOffset;
    private List<Setting> current = List.of();
    private final Map<String, Float> switchProgress = new HashMap<>();
    private float logoAngle;
    private float toggleSpin;
    private float openAnimation = 0.0F;

    private boolean hasSwitch(String name) {
        return switch (name) {
            case "Счётчик FPS", "Координаты", "Броня", "HUD экипировки", "Пинг", "Направление", "Скорость", "Биом", "Время мира",
                    "Компактный интерфейс", "Подсветка игроков", "X-Ray", "Fulbright", "Хитбоксы игроков", "Китайская шляпа",
                    "Следы снарядов", "Частицы", "Сетевые частицы GUI", "Кубы вокруг игрока", "Броня: предупреждение", "Projectile Warning", "Счётчик тотемов", "Lunaris Theme Pack", "Автобег", "Spider", "Без урона от падения",
                    "Автовозрождение", "Оптимизация Lunaris", "Упрощённые эффекты", "Киллаура", "Звуки попаданий",
                    "Player Trail", "Jump Circle", "Jump Effect", "Motion Blur", "Target ESP", "Tracers",
                    "Damage Indicator", "Kill Effect", "Player Chams", "CPS Counter", "Aim Assist", "TriggerBot",
                    "Criticals", "Auto Weapon", "Auto Totem", "Target Selector", "Combo Counter", "Hit Particles",
                    "Step", "Parkour", "Inventory Move", "Target HUD", "Array List", "Keystrokes",
                    "CPS Display", "Ping Display", "Entity Culling", "Particle Limiter", "Dynamic FPS",
                    "Low Graphics Profile", "FPS Monitor", "Оптимизация игроков", "Поиск функций", "Темы",
                    "Прозрачность", "Плавные анимации", "Автосбор", "World Time", "Render Effects" -> true;
            default -> false;
        };
    }

    private int accentColor() { return 0xFFFFC928; }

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
        switch (selected) {
            case 0 -> {
                list.add(s("Счётчик FPS", "Показывает текущую частоту кадров", () -> RedlineConfig.fps, () -> RedlineConfig.fps = !RedlineConfig.fps));
                list.add(s("Координаты", "Показывает ваши координаты в мире", () -> RedlineConfig.coordinates, () -> RedlineConfig.coordinates = !RedlineConfig.coordinates));
                list.add(s("Броня", "Показывает количество надетых частей брони в левом HUD", () -> RedlineConfig.armor, () -> RedlineConfig.armor = !RedlineConfig.armor));
                list.add(s("HUD экипировки", "Показывает тотемы и иконки брони справа снизу", () -> RedlineConfig.equipmentHud, () -> RedlineConfig.equipmentHud = !RedlineConfig.equipmentHud));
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
            }
            case 1 -> {
                list.add(s("Подсветка игроков", "Подсвечивает других игроков сквозь стены", () -> RedlineConfig.playerEsp, () -> RedlineConfig.playerEsp = !RedlineConfig.playerEsp));
                list.add(s("X-Ray", "Показывает руды сквозь блоки", () -> RedlineConfig.xray, () -> RedlineConfig.xray = !RedlineConfig.xray));
                list.add(s("Fulbright", "Максимальная яркость без постоянного изменения настроек", () -> RedlineConfig.fulbright, () -> RedlineFulbright.setEnabled(MinecraftClient.getInstance(), !RedlineConfig.fulbright)));
                list.add(s("Хитбоксы игроков", "Показывает рамки игроков сквозь стены", () -> RedlineConfig.playerHitboxes, () -> RedlineConfig.playerHitboxes = !RedlineConfig.playerHitboxes));
                list.add(s("Китайская шляпа", "Отображает декоративную шляпу", () -> RedlineConfig.chinaHat, () -> RedlineConfig.chinaHat = !RedlineConfig.chinaHat));
                list.add(s("Следы снарядов", "Показывает следы летящих снарядов", () -> RedlineConfig.projectileTrails, () -> RedlineConfig.projectileTrails = !RedlineConfig.projectileTrails));
                list.add(s("Частицы", "Включает визуальные частицы", () -> RedlineConfig.particles, () -> RedlineConfig.particles = !RedlineConfig.particles));
                list.add(s("Сетевые частицы GUI", "Летающие шарики, соединённые линиями на фоне меню", () -> RedlineConfig.networkParticles, () -> RedlineConfig.networkParticles = !RedlineConfig.networkParticles));
                list.add(s("Кубы вокруг игрока", "Золотые кубики вращаются вокруг игрока в радиусе 5 блоков", () -> RedlineConfig.cubeOrbit, () -> RedlineConfig.cubeOrbit = !RedlineConfig.cubeOrbit));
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
                list.add(s("Настройки рук View Model", "Открывает полноценный редактор рук: нажми V после закрытия меню", () -> false, () -> {}));
            }
            case 2 -> {
                list.add(s("Автобег", "Автоматически включает бег при движении вперёд", () -> RedlineConfig.autoSprint, () -> RedlineConfig.autoSprint = !RedlineConfig.autoSprint));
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
                list.add(s("Киллаура", "Наводится на ближайшую цель и атакует её", () -> RedlineConfig.killAura, () -> RedlineConfig.killAura = !RedlineConfig.killAura));
                list.add(s("CPS Counter", "Счётчик атак в секунду", () -> RedlineConfig.cpsCounter, () -> RedlineConfig.cpsCounter = !RedlineConfig.cpsCounter));
                list.add(s("Aim Assist", "Плавная помощь при наведении", () -> RedlineConfig.aimAssist, () -> RedlineConfig.aimAssist = !RedlineConfig.aimAssist));
                list.add(s("TriggerBot", "Атака при наведении на цель", () -> RedlineConfig.triggerBot, () -> RedlineConfig.triggerBot = !RedlineConfig.triggerBot));
                list.add(s("Criticals", "Помощь с критическими ударами", () -> RedlineConfig.criticals, () -> RedlineConfig.criticals = !RedlineConfig.criticals));
                list.add(s("Auto Weapon", "Выбор подходящего оружия; не переключает во время еды", () -> RedlineConfig.autoWeapon, () -> RedlineConfig.autoWeapon = !RedlineConfig.autoWeapon));
                list.add(s("Auto Totem", "Автоматически ставит тотем в левую руку, если он есть в инвентаре", () -> RedlineConfig.autoTotem, () -> RedlineConfig.autoTotem = !RedlineConfig.autoTotem));
                list.add(s("Задержка Auto Totem", "Интервал между заменами тотема: " + RedlineConfig.autoTotemDelayTicks + " тиков", () -> true, () -> RedlineConfig.autoTotemDelayTicks = RedlineConfig.autoTotemDelayTicks >= 40 ? 2 : RedlineConfig.autoTotemDelayTicks + 2));
                list.add(s("Дальность KillAura", "Радиус поиска и атаки: " + String.format(java.util.Locale.ROOT, "%.1f", RedlineConfig.killAuraRange) + " блока", () -> true, () -> RedlineConfig.killAuraRange = RedlineConfig.killAuraRange >= 6.0F ? 3.0F : RedlineConfig.killAuraRange + 0.5F));
                list.add(s("Угол Aim Assist", "Ширина угла наведения: " + Math.round(RedlineConfig.aimAssistFov) + "°", () -> true, () -> RedlineConfig.aimAssistFov = RedlineConfig.aimAssistFov >= 90.0F ? 15.0F : RedlineConfig.aimAssistFov + 5.0F));
                list.add(s("Target Selector", "Выбор ближайшей подходящей цели", () -> RedlineConfig.targetSelector, () -> RedlineConfig.targetSelector = !RedlineConfig.targetSelector));
                list.add(s("Combo Counter", "Считает последовательные попадания", () -> RedlineConfig.comboCounter, () -> RedlineConfig.comboCounter = !RedlineConfig.comboCounter));
                list.add(s("Hit Particles", "Частицы при подтверждённом попадании", () -> RedlineConfig.hitParticles, () -> RedlineConfig.hitParticles = !RedlineConfig.hitParticles));
                list.add(s("Броня: предупреждение", "Сообщает, когда прочность любой части брони падает ниже 15%", () -> RedlineConfig.armorAlert, () -> RedlineConfig.armorAlert = !RedlineConfig.armorAlert));
                list.add(s("Projectile Warning", "Предупреждает о летящих снарядах в радиусе 5 блоков", () -> RedlineConfig.projectileWarning, () -> RedlineConfig.projectileWarning = !RedlineConfig.projectileWarning));
                list.add(s("Счётчик тотемов", "Показывает количество тотемов в инвентаре и второй руке", () -> RedlineConfig.totemCounter, () -> RedlineConfig.totemCounter = !RedlineConfig.totemCounter));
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
                list.add(s("Поиск функций", "Включает строку поиска в списке модулей", () -> RedlineConfig.guiSearch, () -> RedlineConfig.guiSearch = !RedlineConfig.guiSearch));
                list.add(s("Темы", "Переключает доступные цветовые темы", () -> RedlineConfig.guiThemes, () -> RedlineConfig.guiThemes = !RedlineConfig.guiThemes));
                list.add(s("Прозрачность", "Переключает прозрачный фон ClickGUI", () -> RedlineConfig.guiTransparency, () -> RedlineConfig.guiTransparency = !RedlineConfig.guiTransparency));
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
        return list;
    }

    private void refreshCurrent() {
        List<Setting> all = settings();
        if (RedlineConfig.guiSearch && !searchQuery.isBlank()) {
            String query = searchQuery.toLowerCase(java.util.Locale.ROOT);
            all = all.stream().filter(setting -> setting.name().toLowerCase(java.util.Locale.ROOT).contains(query)
                    || setting.description().toLowerCase(java.util.Locale.ROOT).contains(query)).toList();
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
        panelW = compactLayout
                ? Math.max(210, Math.min(width - 20, Math.max(width * 88 / 100, width * RedlineConfig.guiWidthPercent / 100)))
                : Math.min(width - 32, Math.max(300, width * RedlineConfig.guiWidthPercent / 100));
        panelH = compactLayout
                ? Math.max(170, Math.min(height - 20, Math.max(height * 82 / 100, height * RedlineConfig.guiHeightPercent / 100)))
                : Math.min(height - 32, Math.max(240, height * RedlineConfig.guiHeightPercent / 100));
        panelW = Math.min(panelW, Math.max(1, width - 20));
        panelH = Math.min(panelH, Math.max(1, height - 20));
        panelX = RedlineConfig.guiX < 0 ? Math.max(8, width - panelW - 12) : Math.max(0, Math.min(width - panelW, RedlineConfig.guiX));
        panelY = RedlineConfig.guiY < 0 ? 12 : Math.max(0, Math.min(height - panelH, RedlineConfig.guiY));
        sideW = compactLayout ? Math.min(78, Math.max(64, panelW / 4))
                : Math.min(150, Math.max(112, panelW / 4));
        contentX = panelX + sideW + (compactLayout ? 10 : 20);
        contentW = Math.max(40, panelW - sideW - (compactLayout ? 26 : 40));
        categoryListTop = panelY + (compactLayout ? 48 : 72);
        categoryListBottom = panelY + panelH - (compactLayout ? 28 : 54);
        rowHeight = compactLayout
                ? Math.max(32, Math.min(38, (panelH - 88) / 4))
                : 56;
        int visibleCategories = Math.max(1, (categoryListBottom - categoryListTop + 7) / 37);
        categoryMaxScroll = Math.max(0, CATEGORIES.length - visibleCategories);
        categoryScroll = Math.max(0, Math.min(categoryScroll, categoryMaxScroll));
        listTop = panelY + (compactLayout ? (RedlineConfig.guiSearch ? 82 : 60) : (RedlineConfig.guiSearch ? 116 : 96));
        listBottom = panelY + panelH - (compactLayout ? 24 : 48);
        refreshCurrent();
        int visible = Math.max(1, Math.min(4, (listBottom - listTop + 6) / rowHeight));
        maxScroll = Math.max(0, current.size() - visible);
        scroll = Math.max(0, Math.min(scroll, maxScroll));
    }

    private void renderNetworkParticles(DrawContext ctx) {
        int left = panelX + sideW + 8;
        int right = panelX + panelW - 30;
        int top = panelY + 56;
        int bottom = panelY + panelH - 48;
        int width = right - left;
        int height = bottom - top;
        if (width < 40 || height < 40) return;
        int count = RedlineConfig.lowEffects ? 8 : 16;
        int[] xs = new int[count];
        int[] ys = new int[count];
        double time = System.nanoTime() / 1_000_000_000.0;
        for (int i = 0; i < count; i++) {
            double phase = i * 2.399963229728653;
            double nx = 0.5 + Math.sin(time * 0.34 + phase) * 0.43;
            double ny = 0.5 + Math.cos(time * 0.27 + phase * 1.31) * 0.43;
            xs[i] = left + (int) (nx * width);
            ys[i] = top + (int) (ny * height);
        }
        for (int i = 0; i < count; i++) {
            for (int j = i + 1; j < count; j++) {
                int dx = xs[j] - xs[i];
                int dy = ys[j] - ys[i];
                double distanceSquared = (double) dx * dx + (double) dy * dy;
                if (distanceSquared > 82.0 * 82.0) continue;
                int steps = Math.max(1, Math.max(Math.abs(dx), Math.abs(dy)) / 3);
                for (int step = 0; step <= steps; step++) {
                    int px = xs[i] + dx * step / steps;
                    int py = ys[i] + dy * step / steps;
                    ctx.fill(px, py, px + 1, py + 1, 0x55FFD34F);
                }
            }
            ctx.fill(xs[i] - 2, ys[i] - 2, xs[i] + 3, ys[i] + 3, 0xBFFFD45A);
        }
    }

    @Override
    public void render(DrawContext ctx, int mouseX, int mouseY, float delta) {
        openAnimation = Math.min(1.0F, openAnimation + 0.12F);
        logoAngle = (logoAngle + 5.0F) % 360.0F;
        if (toggleSpin > 0.0F) toggleSpin = Math.max(0.0F, toggleSpin - 9.0F);
        // Keep the live game visible behind the GUI; only the panel receives a soft dark tint.
        ctx.fill(panelX, panelY, panelX + panelW, panelY + panelH, 0xE9101116);
        ctx.fill(panelX, panelY, panelX + panelW, panelY + 3, accentColor());
        ctx.fill(panelX, panelY + 3, panelX + panelW, panelY + 54, 0xF016181E);
        ctx.fill(panelX + 1, panelY + 3, panelX + sideW, panelY + panelH - 1, 0xE516181E);
        ctx.fill(panelX + 8, panelY + 45, panelX + sideW - 8, panelY + 46, 0xFF353943);
        ctx.fill(panelX + sideW, panelY + 54, panelX + sideW + 1, panelY + panelH - 16, 0xFF353943);
        if (RedlineConfig.networkParticles) renderNetworkParticles(ctx);

        int logoCx = panelX + 22, logoCy = panelY + 22;
        float spin = logoAngle + (toggleSpin > 0.0F ? (180.0F - toggleSpin) * 2.0F : 0.0F);
        for (int dot = 0; dot < 12; dot++) {
            double a = Math.toRadians(spin + dot * 30.0);
            int dx = logoCx + (int)Math.round(Math.cos(a) * 11.0);
            int dy = logoCy + (int)Math.round(Math.sin(a) * 11.0);
            ctx.fill(dx - 2, dy - 2, dx + 2, dy + 2, dot % 3 == 0 ? 0xFFFFEDB3 : accentColor());
        }
        ctx.fill(logoCx - 4, logoCy - 4, logoCx + 4, logoCy + 4, 0xFF9A6708);
        ctx.drawTextWithShadow(textRenderer, "L", logoCx - 2, logoCy - 5, TEXT);
        ctx.drawTextWithShadow(textRenderer, "LUNARIS", panelX + 39, panelY + 16, TEXT);
        if (!compactLayout && panelW >= 560) {
            ctx.drawTextWithShadow(textRenderer, "КЛИЕНТ  /  ПАНЕЛЬ УПРАВЛЕНИЯ", panelX + 150, panelY + 19, accentColor());
            ctx.drawTextWithShadow(textRenderer, "ПРАВЫЙ SHIFT", panelX + panelW - 103, panelY + 21, MUTED);
        }
        ctx.fill(panelX + panelW - 38, panelY + 10, panelX + panelW - 14, panelY + 34, 0xFF3B2A0B);
        ctx.drawTextWithShadow(textRenderer, "X", panelX + panelW - 30, panelY + 18, TEXT);
        ctx.drawTextWithShadow(textRenderer, compactLayout ? "МЕНЮ" : "ФУНКЦИИ", panelX + 16, panelY + (compactLayout ? 40 : 52), MUTED);

        int visibleCategories = Math.max(1, (categoryListBottom - categoryListTop + 7) / 37);
        for (int i = categoryScroll; i < Math.min(CATEGORIES.length, categoryScroll + visibleCategories); i++) {
            int y = categoryListTop + (i - categoryScroll) * 37;
            boolean active = i == selected;
            boolean hover = mouseX >= panelX + 10 && mouseX <= panelX + sideW - 10 && mouseY >= y && mouseY <= y + 29;
            if (active) {
                ctx.fill(panelX + 10, y, panelX + sideW - 10, y + 29, 0xFF34302A);
                ctx.fill(panelX + 10, y + 3, panelX + 13, y + 26, accentColor());
            } else if (hover) {
                ctx.fill(panelX + 10, y, panelX + sideW - 10, y + 29, CARD_HOVER);
            }
            ctx.drawTextWithShadow(textRenderer, fitText(CATEGORIES[i], sideW - 40), panelX + 22, y + 10, active ? TEXT : MUTED);
        }
        // Wide category scrollbar for touch screens.
        if (categoryMaxScroll > 0) {
            int categoryTrackX = panelX + sideW - 15;
            int categoryTrackH = categoryListBottom - categoryListTop;
            int categoryThumbH = Math.max(34, categoryTrackH * visibleCategories / CATEGORIES.length);
            int categoryThumbY = categoryListTop + (categoryTrackH - categoryThumbH) * categoryScroll / categoryMaxScroll;
            ctx.fill(categoryTrackX, categoryListTop, categoryTrackX + 10, categoryListBottom, 0xFF6B5325);
            ctx.fill(categoryTrackX - 1, categoryThumbY, categoryTrackX + 11, categoryThumbY + categoryThumbH, accentColor());
            ctx.fill(categoryTrackX + 2, categoryThumbY + 5, categoryTrackX + 8, categoryThumbY + categoryThumbH - 5, 0xFFFFE39A);
        }

        ctx.drawTextWithShadow(textRenderer, fitText(CATEGORIES[selected].toUpperCase(), contentW), contentX, panelY + (compactLayout ? 48 : 61), TEXT);
        if (RedlineConfig.guiSearch) {
            int searchY = panelY + (compactLayout ? 62 : 80);
            ctx.fill(contentX, searchY, contentX + contentW - 14, searchY + 20, 0xA81B160B);
            ctx.drawTextWithShadow(textRenderer, "⌕ " + (searchQuery.isEmpty() ? "Поиск функций..." : searchQuery), contentX + 8, searchY + 6,
                    searchActive ? accentColor() : MUTED);
        } else if (!compactLayout) {
            ctx.drawTextWithShadow(textRenderer, "Нажмите на функцию, чтобы включить или выключить её.", contentX, panelY + 80, MUTED);
        }

        int visible = Math.max(1, Math.min(4, (listBottom - listTop + 6) / rowHeight));
        int end = Math.min(current.size(), scroll + visible);
        for (int i = scroll; i < end; i++) {
            int y = listTop + (i - scroll) * rowHeight;
            Setting setting = current.get(i);
            boolean enabled = setting.enabled().getAsBoolean();
            boolean hover = mouseX >= contentX && mouseX <= contentX + contentW - 14 && mouseY >= y && mouseY <= y + rowHeight;
            boolean toggle = hasSwitch(setting.name());
            int cardH = rowHeight - (compactLayout ? 4 : 6);
            ctx.fill(contentX, y, contentX + contentW - 14, y + cardH, hover ? CARD_HOVER : CARD);
            ctx.fill(contentX, y, contentX + 3, y + cardH, enabled ? accentColor() : 0xFF414651);
            int titleSpace = toggle ? 94 : (setting.name().equals("Выбор звука") || setting.name().equals("Размер пикселя") || setting.name().equals("Громкость звука") || setting.name().equals("Прослушать") || setting.name().equals("Задержка Auto Totem") || setting.name().equals("Дальность KillAura") || setting.name().equals("Угол Aim Assist") || setting.name().equals("Размер предметов") || setting.name().equals("Перемещение предметов") ? 132 : 18);
            int titleX = contentX + (compactLayout ? 7 : 13);
            int titleWidth = Math.max(12, contentW - titleSpace - (compactLayout ? 7 : 13));
            ctx.drawTextWithShadow(textRenderer, fitText(setting.name(), titleWidth), titleX, y + (compactLayout ? 7 : 11), TEXT);
            if (!compactLayout) {
                ctx.drawTextWithShadow(textRenderer, fitText(setting.description(), contentW - 28), contentX + 13, y + 31, MUTED);
            }
            if (setting.name().equals("Выбор звука")) {
                ctx.drawTextWithShadow(textRenderer, RedlineHitSounds.getStyleName(), contentX + contentW - 124, y + 23, accentColor());
                ctx.drawTextWithShadow(textRenderer, "▼", contentX + contentW - 24, y + 23, accentColor());
            }
            if (setting.name().equals("Задержка Auto Totem")) {
                ctx.drawTextWithShadow(textRenderer, RedlineConfig.autoTotemDelayTicks + " T", contentX + contentW - 75, y + 23, accentColor());
            }
            if (setting.name().equals("Дальность KillAura")) {
                ctx.drawTextWithShadow(textRenderer, String.format(java.util.Locale.ROOT, "%.1f B", RedlineConfig.killAuraRange), contentX + contentW - 88, y + 23, accentColor());
            }
            if (setting.name().equals("Угол Aim Assist")) {
                ctx.drawTextWithShadow(textRenderer, Math.round(RedlineConfig.aimAssistFov) + "°", contentX + contentW - 75, y + 23, accentColor());
            }
            if (setting.name().equals("Размер пикселя")) {
                ctx.drawTextWithShadow(textRenderer, RedlineConfig.pixelSize + " PX", contentX + contentW - 105, y + 23, accentColor());
            }
            if (setting.name().equals("Размер предметов")) {
                int hx = contentX + contentW - 126;
                int hw = 104;
                int hy = y + (compactLayout ? 25 : 42);
                float normalized = (RedlineConfig.handScale - 0.25F) / 3.75F;
                ctx.fill(hx, hy, hx + hw, hy + 5, 0xFF5A4824);
                ctx.fill(hx, hy, hx + Math.round(hw * normalized), hy + 5, accentColor());
                ctx.fill(hx + Math.round(hw * normalized) - 4, hy - 3, hx + Math.round(hw * normalized) + 5, hy + 8, TEXT);
                ctx.drawTextWithShadow(textRenderer, String.format(java.util.Locale.ROOT, "%.2fx", RedlineConfig.handScale), hx + hw + 5, hy - 3, TEXT);
            }
            if (setting.name().equals("Перемещение предметов")) {
                ctx.fill(contentX + contentW - 122, y + (compactLayout ? 7 : 16), contentX + contentW - 22, y + (compactLayout ? 28 : 39), 0xFF8A5A08);
                ctx.drawTextWithShadow(textRenderer, "DRAG", contentX + contentW - 94, y + (compactLayout ? 13 : 23), TEXT);
            }
            if (setting.name().equals("Громкость звука")) {
                int vx = contentX + contentW - 115;
                int vy = y + (compactLayout ? 25 : 42);
                int vw = 92;
                ctx.fill(vx, vy, vx + vw, vy + 5, 0xFF5A4824);
                ctx.fill(vx, vy, vx + Math.round(vw * RedlineConfig.hitSoundVolume), vy + 5, accentColor());
                ctx.drawTextWithShadow(textRenderer, Math.round(RedlineConfig.hitSoundVolume * 100) + "%", vx + vw + 5, vy - 3, TEXT);
            }
            if (setting.name().equals("Прослушать")) {
                ctx.fill(contentX + contentW - 69, y + 16, contentX + contentW - 20, y + 40, 0xFFB8790B);
                ctx.drawTextWithShadow(textRenderer, "▶", contentX + contentW - 60, y + 23, TEXT);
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
                ctx.fill(sx, sy, sx + sw, sy + sh, progress > 0.5F ? 0xFF66501A : 0xFF343841);
                int knobX = sx + 3 + Math.round((sw - 22) * progress);
                ctx.fill(knobX, sy + 3, knobX + 16, sy + sh - 3, progress > 0.5F ? accentColor() : 0xFFD7C69B);
                ctx.drawTextWithShadow(textRenderer, progress > 0.5F ? "ВКЛ" : "ВЫКЛ", sx - 27, sy + 7, progress > 0.5F ? GREEN : MUTED);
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

        if (soundPickerOpen) {
            int pw = Math.min(300, width - 20);
            int ph = Math.min(270, height - 20);
            int px = (width - pw) / 2;
            int py = (height - ph) / 2;
            ctx.fill(px, py, px + pw, py + ph, 0xFF221B0C);
            ctx.fill(px, py, px + pw, py + 3, accentColor());
            ctx.drawTextWithShadow(textRenderer, "ВЫБЕРИТЕ ЗВУК", px + 14, py + 13, TEXT);
            ctx.drawTextWithShadow(textRenderer, "×", px + pw - 20, py + 13, MUTED);
            int cols = pw < 190 ? 1 : (pw < 270 ? 2 : 3);
            int cellW = (pw - 28) / cols;
            int cellH = 25;
            for (int n = 0; n < RedlineHitSounds.getStyleCount(); n++) {
                int col = n % cols;
                int row = n / cols;
                int cx = px + 14 + col * cellW;
                int cy = py + 40 + row * cellH;
                boolean chosen = n == RedlineConfig.hitSoundStyle;
                ctx.fill(cx, cy, cx + cellW - 6, cy + 21, chosen ? 0xFF8A5A08 : CARD);
                ctx.drawTextWithShadow(textRenderer, RedlineHitSounds.getStyleName(n), cx + 8, cy + 7, chosen ? TEXT : MUTED);
                if (chosen) ctx.fill(cx, cy, cx + 3, cy + 29, accentColor());
            }
        }

        ctx.fill(panelX + 14, panelY + panelH - 43, panelX + panelW - 14, panelY + panelH - 42, 0xFF353943);
        ctx.drawTextWithShadow(textRenderer, fitText("LUNARIS  •  FABRIC 1.21.11", panelW - 130), panelX + 18, panelY + panelH - 27, MUTED);
        ctx.drawTextWithShadow(textRenderer, "СОХРАНИТЬ", panelX + panelW - 76, panelY + panelH - 27, TEXT);
        ctx.fill(panelX + panelW - 13, panelY + panelH - 4, panelX + panelW - 4, panelY + panelH - 2, accentColor());
        ctx.fill(panelX + panelW - 7, panelY + panelH - 10, panelX + panelW - 4, panelY + panelH - 2, accentColor());
    }

    @Override
    public boolean mouseClicked(Click click, boolean doubleClick) {
        double mouseX = click.x();
        double mouseY = click.y();
        int button = click.button();
        if (button != 0) return super.mouseClicked(click, doubleClick);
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
        if (mouseX >= panelX + 12 && mouseX <= panelX + panelW - 48 && mouseY >= panelY + 6 && mouseY <= panelY + 42) {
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
                refreshCurrent();
                RedlineUiSound.play(false);
                return true;
            }
        }
        int searchY = panelY + (compactLayout ? 62 : 80);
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
            int y = listTop + (i - scroll) * rowHeight;
            if (mouseX >= contentX && mouseX <= contentX + contentW - 14 && mouseY >= y && mouseY <= y + rowHeight) {
                Setting setting = current.get(i);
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
                RedlineConfig.save();
                refreshCurrent();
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
            categoryListTop = panelY + (compactLayout ? 48 : 72);
            categoryListBottom = panelY + panelH - (compactLayout ? 28 : 54);
            listTop = panelY + (compactLayout ? 60 : 96);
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
            int visible = Math.max(1, (trackH + 7) / 37);
            int thumbH = Math.max(34, trackH * visible / CATEGORIES.length);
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