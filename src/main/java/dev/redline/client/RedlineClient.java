package dev.redline.client;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback;
import net.fabricmc.fabric.api.client.screen.v1.ScreenEvents;
import net.minecraft.client.gui.screen.TitleScreen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import net.minecraft.text.Text;
import org.lwjgl.glfw.GLFW;

public final class RedlineClient implements ClientModInitializer {
    private KeyBinding openMenuKey;

    @Override
    public void onInitializeClient() {
        RedlineConfig.load();

        openMenuKey = KeyBindingHelper.registerKeyBinding(new KeyBinding(
                "key.redlineclient.open_menu",
                InputUtil.Type.KEYSYM,
                GLFW.GLFW_KEY_ENTER,
                KeyBinding.Category.MISC
        ));

        // Add a REDLINE button directly to Minecraft's main title screen.
        ScreenEvents.AFTER_INIT.register((client, screen, scaledWidth, scaledHeight) -> {
            if (screen instanceof TitleScreen) {
                int buttonWidth = 150;
                int buttonHeight = 20;
                int x = 8;
                int y = scaledHeight - buttonHeight - 8;
                screen.addDrawableChild(ButtonWidget.builder(
                        Text.literal("REDLINE ClickGUI"),
                        button -> client.setScreen(new RedlineClickGui())
                ).dimensions(x, y, buttonWidth, buttonHeight).build());
            }
        });

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            RedlineOptimization.applyOnStartup(client);
            RedlineHud.tick(client);
            while (openMenuKey.wasPressed()) {
                if (client.currentScreen == null) client.setScreen(new RedlineClickGui());
                else if (client.currentScreen instanceof RedlineClickGui) client.setScreen(null);
            }
        });

        HudRenderCallback.EVENT.register((drawContext, tickCounter) ->
                RedlineHud.render(drawContext));
    }
}
