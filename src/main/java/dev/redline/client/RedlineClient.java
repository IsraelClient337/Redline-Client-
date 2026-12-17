package dev.redline.client;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback;
import net.fabricmc.fabric.api.client.screen.v1.ScreenEvents;
import net.fabricmc.fabric.api.client.screen.v1.Screens;
import net.minecraft.client.gui.screen.TitleScreen;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import net.minecraft.util.Identifier;
import net.minecraft.text.Text;
import org.lwjgl.glfw.GLFW;

public final class RedlineClient implements ClientModInitializer {
    private KeyBinding openMenuKey;
    private KeyBinding killAuraKey;
    private KeyBinding playerEspKey;
    private KeyBinding autoSprintKey;
    private KeyBinding noFallKey;

    @Override
    public void onInitializeClient() {
        RedlineConfig.load();
        RedlineCosmetics.register();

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
                RedlineMenuVisuals.positionButtons(Screens.getButtons(screen), scaledWidth, scaledHeight);
                ScreenEvents.afterBackground(screen).register((s, context, mouseX, mouseY, tickDelta) ->
                        RedlineMenuVisuals.render(context, scaledWidth, scaledHeight));
            }
        });

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            RedlineOptimization.applyOnStartup(client);
            RedlineHud.tick(client);
            RedlineModules.tick(client);

            while (openMenuKey.wasPressed()) {
                if (client.currentScreen == null) client.setScreen(new RedlineClickGui());
                else if (client.currentScreen instanceof RedlineClickGui) client.setScreen(null);
            }
            while (killAuraKey.wasPressed()) {
                RedlineConfig.killAura = !RedlineConfig.killAura;
                if (client.player != null) client.player.sendMessage(Text.literal(RedlineConfig.killAura ? "§aKillAura: АКТИВНА" : "§cKillAura: ВЫКЛЮЧЕНА"), true);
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
                RedlineHud.render(drawContext));
    }
}