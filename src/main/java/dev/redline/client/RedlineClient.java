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
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import net.minecraft.util.Identifier;
import net.minecraft.text.Text;
import org.lwjgl.glfw.GLFW;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.HashSet;
import java.util.Set;

public final class RedlineClient implements ClientModInitializer {
    private static final Logger LOGGER = LoggerFactory.getLogger("SKYLINE");
    private static final Set<String> REPORTED_FAILURES = new HashSet<>();

    private KeyBinding openMenuKey;
    private KeyBinding killAuraKey;
    private KeyBinding playerEspKey;
    private KeyBinding autoSprintKey;
    private KeyBinding noFallKey;

    @Override
    public void onInitializeClient() {
        RedlineConfig.load();
        // Respect the user's saved ClickGUI toggle; do not force-enable Rust on every launch.
        if (RedlineConfig.rustEngineEnabled && !RedlineRustEngine.load()) {
            RedlineConfig.rustEngineEnabled = false;
            RedlineConfig.save();
        }

        // Never restore automated combat from disk: stale settings can attack players on join.
        RedlineConfig.killAura = false;
        RedlineConfig.save();

        safe("cosmetics registration", RedlineCosmetics::register);
        if (RedlineConfig.resourcePackEnabled) {
            safe("resource pack installer", () -> RedlineResourcePackInstaller.setEnabled(MinecraftClient.getInstance(), true));
        }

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
                ScreenEvents.afterBackground(screen).register((s, context, mouseX, mouseY, tickDelta) ->
                        safe("title menu overlay", () ->
                                RedlineMenuVisuals.renderOverlay(context, scaledWidth, scaledHeight)));
                ScreenEvents.afterRender(screen).register((s, context, mouseX, mouseY, tickDelta) ->
                        safe("title menu buttons", () ->
                                RedlineMenuVisuals.renderModernButtons(context, Screens.getButtons(screen), mouseX, mouseY)));
            }
        });

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            safe("startup options", () -> RedlineOptimization.applyOnStartup(client));
            safe("HUD tick", () -> RedlineHud.tick(client));
            safe("module tick", () -> RedlineModules.tick(client));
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
                safe("player hitbox ESP", () -> RedlinePlayerEspRenderer.render(context)));
    }

    private static void safe(String feature, Runnable action) {
        try {
            action.run();
        } catch (RuntimeException exception) {
            if (REPORTED_FAILURES.add(feature)) {
                LOGGER.error("SKYLINE callback failed: {}", feature, exception);
            }
        }
    }
}
