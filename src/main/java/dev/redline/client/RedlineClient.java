package dev.redline.client;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback;
import net.fabricmc.fabric.api.client.rendering.v1.world.WorldRenderEvents;
import net.fabricmc.fabric.api.client.screen.v1.ScreenEvents;
import net.fabricmc.fabric.api.client.screen.v1.Screens;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.screen.TitleScreen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import net.minecraft.util.Identifier;
import net.minecraft.text.Text;
import org.lwjgl.glfw.GLFW;
import dev.betterxray.config.MobEspGroup;
import dev.betterxray.config.XRayConfig;
import dev.betterxray.config.XRayConfigManager;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.HashSet;
import java.util.Set;

public final class RedlineClient implements ClientModInitializer {
    private static final Logger LOGGER = LoggerFactory.getLogger("ISRAEL_CLIENT");
    private static final Set<String> REPORTED_FAILURES = new HashSet<>();
    private static boolean lastHitboxEspState = false;
    private static boolean hitboxEspSynced = false;
    private static boolean lastTracerState = false;
    private static int lastEspColor = 0;
    private static boolean lastXrayState = false;
    private static boolean xraySynced = false;
    private static net.minecraft.entity.Entity targetEspEntity;
    private static boolean targetEspOriginalGlow;

    private KeyBinding openMenuKey;
    private KeyBinding killAuraKey;
    private KeyBinding playerEspKey;
    private KeyBinding autoSprintKey;
    private KeyBinding noFallKey;

    @Override
    public void onInitializeClient() {
        RedlineConfig.load();
        safe("motion blur startup", () -> RedlineMotionBlur.sync(RedlineConfig.motionBlur));
        dev.tr7zw.entityculling.versionless.EntityCullingVersionlessBase.enabled = RedlineConfig.entityCulling;
        RedlineHitSounds.register();
        // Never restore automated combat from disk: stale settings can attack players on join.
        RedlineConfig.killAura = false;
        RedlineConfig.save();

        safe("cosmetics registration", RedlineCosmetics::register);

        KeyBinding.Category category = KeyBinding.Category.create(Identifier.of("redlineclient", "modules"));
        openMenuKey = KeyBindingHelper.registerKeyBinding(new KeyBinding(
                "key.redlineclient.open_menu", InputUtil.Type.KEYSYM, GLFW.GLFW_KEY_RIGHT_SHIFT, category));
        killAuraKey = KeyBindingHelper.registerKeyBinding(new KeyBinding(
                "key.redlineclient.toggle_killaura", InputUtil.Type.KEYSYM, GLFW.GLFW_KEY_R, category));
        playerEspKey = KeyBindingHelper.registerKeyBinding(new KeyBinding(
                "key.redlineclient.toggle_player_esp", InputUtil.Type.KEYSYM, GLFW.GLFW_KEY_G, category));
        autoSprintKey = KeyBindingHelper.registerKeyBinding(new KeyBinding(
                "key.redlineclient.toggle_auto_sprint", InputUtil.Type.KEYSYM, GLFW.GLFW_KEY_UNKNOWN, category));
        noFallKey = KeyBindingHelper.registerKeyBinding(new KeyBinding(
                "key.redlineclient.toggle_no_fall", InputUtil.Type.KEYSYM, GLFW.GLFW_KEY_UNKNOWN, category));

        ScreenEvents.AFTER_INIT.register((client, screen, scaledWidth, scaledHeight) -> {
            if (screen instanceof TitleScreen) {
                safe("title menu button layout", () ->
                        RedlineMenuVisuals.positionButtons(Screens.getButtons(screen), scaledWidth, scaledHeight));
                safe("skin catalog button", () -> Screens.getButtons(screen).add(
                        ButtonWidget.builder(Text.literal("Скины"), button ->
                                client.setScreen(new RedlineSkinCatalogScreen(screen)))
                                .dimensions(Math.max(8, scaledWidth - 126), Math.max(8, scaledHeight - 34), 116, 24)
                                .build()));
                ScreenEvents.afterBackground(screen).register((s, context, mouseX, mouseY, tickDelta) ->
                        safe("black title background", () ->
                                RedlineMenuVisuals.renderBackdrop(context, scaledWidth, scaledHeight)));
                ScreenEvents.afterRender(screen).register((s, context, mouseX, mouseY, tickDelta) -> {
                    safe("hide vanilla title logo", () ->
                            RedlineMenuVisuals.renderTitleMask(context, scaledWidth, scaledHeight));
                    safe("title menu overlay", () ->
                            RedlineMenuVisuals.renderOverlay(context, scaledWidth, scaledHeight));
                    safe("title menu buttons", () ->
                            RedlineMenuVisuals.renderModernButtons(context, Screens.getButtons(screen), mouseX, mouseY));
                });
            }
        });

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            safe("startup options", () -> RedlineOptimization.applyOnStartup(client));
            safe("HUD tick", () -> RedlineHud.tick(client));
            safe("module tick", () -> RedlineModules.tick(client));
            safe("through-wall player hitboxes", RedlineClient::syncPlayerHitboxes);
            safe("target ESP outline", () -> syncTargetEsp(client));
            safe("X-Ray state sync", RedlineClient::syncXray);
            safe("Fulbright state sync", () -> RedlineFulbright.sync(client));
            safe("hit sounds", () -> RedlineHitSounds.tick(client));

            while (openMenuKey.wasPressed()) {
                if (client.currentScreen == null) client.setScreen(new RedlineClickGui());
                else if (client.currentScreen instanceof RedlineClickGui) client.setScreen(null);
            }
            while (killAuraKey.wasPressed()) {
                RedlineConfig.killAura = !RedlineConfig.killAura;
                if (client.player != null) client.player.sendMessage(Text.literal(
                        RedlineConfig.killAura ? "§aКиллаура: ВКЛЮЧЕНА" : "§cКиллаура: ВЫКЛЮЧЕНА"), true);
                RedlineConfig.save();
            }
            while (playerEspKey.wasPressed()) {
                RedlineConfig.playerEsp = !RedlineConfig.playerEsp;
                RedlineConfig.save();
            }
            while (autoSprintKey.wasPressed()) {
                RedlineConfig.autoSprint = !RedlineConfig.autoSprint;
                RedlineConfig.save();
            }
            while (noFallKey.wasPressed()) {
                RedlineConfig.noFall = !RedlineConfig.noFall;
                RedlineConfig.save();
            }
        });

        HudRenderCallback.EVENT.register((drawContext, tickCounter) ->
                safe("HUD rendering", () -> RedlineHud.render(drawContext)));
        WorldRenderEvents.AFTER_ENTITIES.register(context ->
                safe("X-Ray and player hitbox rendering", () -> RedlineWorldRender.render(context)));
    }

    private static void syncXray() {
        boolean enabled = RedlineConfig.xray;
        if (xraySynced && lastXrayState == enabled) return;
        dev.betterxray.config.XRayConfigManager.get().enabled = enabled;
        dev.betterxray.render.XRayRenderController.apply();
        lastXrayState = enabled;
        xraySynced = true;
    }

    private static void syncTargetEsp(MinecraftClient client) {
        net.minecraft.entity.Entity next = null;
        if (RedlineConfig.targetEsp && client != null && client.player != null
                && client.crosshairTarget instanceof net.minecraft.util.hit.EntityHitResult hit
                && hit.getEntity() != client.player && !hit.getEntity().isRemoved()) {
            next = hit.getEntity();
        }
        if (targetEspEntity != next) {
            if (targetEspEntity != null && !targetEspOriginalGlow) {
                targetEspEntity.setGlowing(false);
            }
            targetEspEntity = next;
            targetEspOriginalGlow = next != null && next.isGlowing();
        }
        if (targetEspEntity != null) targetEspEntity.setGlowing(true);
    }

    private static void syncPlayerHitboxes() {
        // Player ESP, hitboxes and Chams use Better X-Ray's through-wall player pass.
        // Target ESP is handled separately so it highlights only the selected entity.
        boolean enabled = RedlineConfig.playerHitboxes || RedlineConfig.playerEsp
                || RedlineConfig.playerChams || RedlineConfig.tracers;
        boolean tracer = RedlineConfig.tracers;
        int color = RedlineConfig.playerChams ? 0xFF35D6C2 : 0xFF26B8FF;
        if (hitboxEspSynced && lastHitboxEspState == enabled && lastTracerState == tracer && lastEspColor == color) return;
        var group = XRayConfigManager.get().espGroup(MobEspGroup.PLAYERS);
        group.enabled = enabled;
        group.style = XRayConfig.EspStyle.BOX;
        group.color = color;
        group.tracer = tracer;
        XRayConfigManager.get().mobEspEnabled = true;
        XRayConfigManager.save();
        lastHitboxEspState = enabled;
        lastTracerState = tracer;
        lastEspColor = color;
        hitboxEspSynced = true;
    }

    private static void safe(String feature, Runnable action) {
        try {
            action.run();
        } catch (RuntimeException exception) {
            if (REPORTED_FAILURES.add(feature)) {
                LOGGER.error("ISRAEL CLIENT callback failed: {}", feature, exception);
            }
        }
    }
}
