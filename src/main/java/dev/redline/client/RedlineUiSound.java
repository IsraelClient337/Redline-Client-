package dev.redline.client;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.sound.PositionedSoundInstance;
import net.minecraft.sound.SoundEvents;

public final class RedlineUiSound {
    private RedlineUiSound() {}

    public static void play(boolean enabled) {
        MinecraftClient client = MinecraftClient.getInstance();
        if (client == null) return;
        float pitch = enabled ? 1.35F : 0.9F;
        client.getSoundManager().play(PositionedSoundInstance.master(SoundEvents.UI_BUTTON_CLICK.value(), pitch, 0.85F));
    }
}
