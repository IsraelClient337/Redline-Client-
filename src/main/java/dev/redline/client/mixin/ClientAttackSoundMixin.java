package dev.redline.client.mixin;

import dev.redline.client.RedlineHitSounds;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.ClientPlayerInteractionManager;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.PlayerEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ClientPlayerInteractionManager.class)
public abstract class ClientAttackSoundMixin {
    @Inject(method = "attackEntity", at = @At("HEAD"))
    private void lunaris$recordLocalAttack(PlayerEntity player, Entity target, CallbackInfo ci) {
        MinecraftClient client = MinecraftClient.getInstance();
        if (client.player != null && player == client.player) {
            RedlineHitSounds.recordLocalAttack(target, client);
        }
    }
}
