package dev.redline.client.mixin;

import dev.redline.client.RedlineConfig;
import net.minecraft.client.network.AbstractClientPlayerEntity;
import net.minecraft.client.render.command.OrderedRenderCommandQueue;
import net.minecraft.client.render.item.HeldItemRenderer;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.item.ItemStack;
import net.minecraft.util.Hand;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(HeldItemRenderer.class)
public abstract class HeldItemPositionMixin {
    @Inject(method = "renderFirstPersonItem", at = @At("HEAD"))
    private void lunaris$adjustHeldItem(AbstractClientPlayerEntity player, float tickProgress, float pitch,
                                        Hand hand, float swingProgress, ItemStack item, float equipProgress,
                                        MatrixStack matrices, OrderedRenderCommandQueue queue, int light,
                                        CallbackInfo ci) {
        if (player != null && player == net.minecraft.client.MinecraftClient.getInstance().player) {
            matrices.push();
            matrices.translate(RedlineConfig.handOffsetX, RedlineConfig.handOffsetY, RedlineConfig.handOffsetZ);
            matrices.scale(RedlineConfig.handScale, RedlineConfig.handScale, RedlineConfig.handScale);
        }
    }

    @Inject(method = "renderFirstPersonItem", at = @At("RETURN"))
    private void lunaris$restoreHeldItemMatrix(AbstractClientPlayerEntity player, float tickProgress, float pitch,
                                               Hand hand, float swingProgress, ItemStack item, float equipProgress,
                                               MatrixStack matrices, OrderedRenderCommandQueue queue, int light,
                                               CallbackInfo ci) {
        if (player != null && player == net.minecraft.client.MinecraftClient.getInstance().player) {
            matrices.pop();
        }
    }
}
