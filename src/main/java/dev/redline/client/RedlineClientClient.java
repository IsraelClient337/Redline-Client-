package dev.redline.client;

import com.mojang.blaze3d.platform.InputConstants;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.ChatScreen;
import net.minecraft.resources.Identifier;
import org.lwjgl.glfw.GLFW;

public final class RedlineClientClient {
    private static KeyMapping openMenu;
    private static boolean introShown;
    private static boolean chatWasOpen;

    private RedlineClientClient() {}

    public static void initialize() {
        KeyMapping.Category category = KeyMapping.Category.register(
                Identifier.fromNamespaceAndPath(RedlineClient.MOD_ID, "main"));
        openMenu = KeyBindingHelper.registerKeyBinding(new KeyMapping(
                "key.redlineclient.open_menu", InputConstants.Type.KEYSYM,
                GLFW.GLFW_KEY_RIGHT_SHIFT, category));

        ClientPlayConnectionEvents.JOIN.register((handler, sender, client) -> introShown = false);
        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            boolean chatOpen = client.screen instanceof ChatScreen;
            boolean suppress = chatOpen || chatWasOpen;
            chatWasOpen = chatOpen;

            if (!introShown && client.player != null && client.level != null && client.screen == null) {
                introShown = true;
                client.setScreen(new RedlineIntroScreen());
            }

            while (openMenu.consumeClick()) {
                if (!suppress && client.screen == null) client.setScreen(new RedlineScreen());
                else if (!suppress && client.screen instanceof RedlineScreen) client.setScreen(null);
            }
        });
    }
}
