package dev.redline.client;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback;
import net.fabricmc.fabric.api.client.screen.v1.ScreenEvents;
import net.minecraft.client.gui.screen.TitleScreen;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import org.lwjgl.glfw.GLFW;

public final class RedlineClient implements ClientModInitializer {
    private KeyBinding openMenuKey;
    private KeyBinding toggleXrayKey;

    @Override
    public void onInitializeClient() {
        RedlineConfig.load();
        RedlineCosmetics.register();

        openMenuKey = KeyBindingHelper.registerKeyBinding(new KeyBinding(
                "key.redlineclient.open_menu",
                InputUtil.Type.KEYSYM,
                GLFW.GLFW_KEY_ENTER,
                KeyBinding.Category.MISC
        ));

        toggleXrayKey = KeyBindingHelper.registerKeyBinding(new KeyBinding(
                "key.redlineclient.toggle_xray",
                InputUtil.Type.KEYSYM,
                GLFW.GLFW_KEY_X,
                KeyBinding.Category.MISC
        ));

        ScreenEvents.AFTER_INIT.register((client, screen, scaledWidth, scaledHeight) -> {
            if (screen instanceof TitleScreen) {
                ScreenEvents.beforeRender(screen).register((s, context, mouseX, mouseY, tickDelta) ->
                        RedlineMenuVisuals.render(context, scaledWidth, scaledHeight));
            }
        });

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            RedlineOptimization.applyOnStartup(client);
            RedlineHud.tick(client);
            while (toggleXrayKey.wasPressed()) {
                RedlineConfig.xray = !RedlineConfig.xray;
                RedlineConfig.save();
            }
            while (openMenuKey.wasPressed()) {
                if (client.currentScreen == null) client.setScreen(new RedlineClickGui());
                else if (client.currentScreen instanceof RedlineClickGui) client.setScreen(null);
            }
        });

        HudRenderCallback.EVENT.register((drawContext, tickCounter) ->
                RedlineHud.render(drawContext));
    }
}
