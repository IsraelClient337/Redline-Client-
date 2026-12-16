package dev.redline.client;

import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.ChatScreen;
import net.minecraft.resources.Identifier;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.RegisterKeyMappingsEvent;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import org.lwjgl.glfw.GLFW;

@EventBusSubscriber(modid = RedlineClient.MOD_ID, value = Dist.CLIENT)
public final class RedlineClientClient {
    private static final KeyMapping.Category CATEGORY = KeyMapping.Category.register(Identifier.fromNamespaceAndPath(RedlineClient.MOD_ID, "main"));
    private static final KeyMapping OPEN_MENU = new KeyMapping("key.redlineclient.open_menu", InputConstants.Type.KEYSYM, GLFW.GLFW_KEY_ENTER, CATEGORY);
    private static boolean introShown;
    private static boolean chatWasOpen;

    private RedlineClientClient() {}

    @SubscribeEvent
    public static void registerKeys(RegisterKeyMappingsEvent event) { event.register(OPEN_MENU); }

    @SubscribeEvent
    public static void onClientTick(ClientTickEvent.Post event) {
        Minecraft mc = Minecraft.getInstance();
        boolean chatOpenNow = mc.screen instanceof ChatScreen;
        // Remember the previous tick too: Enter may close ChatScreen before this
        // tick event runs. Consume that Enter without opening the REDLINE menu.
        boolean suppressMenuThisTick = chatOpenNow || chatWasOpen;
        chatWasOpen = chatOpenNow;

        // Show the REDLINE intro once, when the player first enters a world.
        if (!introShown && mc.player != null && mc.level != null && mc.screen == null) {
            introShown = true;
            mc.setScreen(new RedlineIntroScreen());
        }

        while (OPEN_MENU.consumeClick()) {
            if (suppressMenuThisTick) continue;
            if (mc.screen == null) mc.setScreen(new RedlineScreen());
            else if (mc.screen instanceof RedlineScreen) mc.setScreen(null);
        }
    }
}
