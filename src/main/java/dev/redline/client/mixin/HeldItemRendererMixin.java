package dev.redline.client.mixin;

import dev.redline.client.RedlineConfig;
import net.minecraft.client.network.AbstractClientPlayerEntity;
import net.minecraft.client.render.command.OrderedRenderCommandQueue;
import net.minecraft.client.render.item.HeldItemRenderer;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.item.ItemStack;
import net.minecraft.util.Hand;
import net.minecraft.util.math.RotationAxis;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(HeldItemRenderer.class)
public abstract class HeldItemRendererMixin {
    @Inject(method = "renderFirstPersonItem", at = @At("HEAD"))
    private void redline$pushHandTransform(AbstractClientPlayerEntity player, float tickProgress, float pitch,
                                           Hand hand, float swingProgress, ItemStack item, float equipProgress,
                                           MatrixStack matrices, OrderedRenderCommandQueue queue, int light,
                                           CallbackInfo ci) {
        matrices.push();
        if (!RedlineConfig.handPositionEnabled || item.isEmpty()) return;

        boolean left = hand == Hand.OFF_HAND;
        float x = left ? RedlineConfig.leftX : RedlineConfig.rightX;
        float y = left ? RedlineConfig.leftY : RedlineConfig.rightY;
        float z = left ? RedlineConfig.leftZ : RedlineConfig.rightZ;
        float scale = left ? RedlineConfig.leftScale : RedlineConfig.rightScale;
        float rx = left ? RedlineConfig.leftRotX : RedlineConfig.rightRotX;
        float ry = left ? RedlineConfig.leftRotY : RedlineConfig.rightRotY;
        float rz = left ? RedlineConfig.leftRotZ : RedlineConfig.rightRotZ;

        matrices.translate(x, y, z);
        matrices.multiply(RotationAxis.POSITIVE_X.rotationDegrees(rx));
        matrices.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(ry));
        matrices.multiply(RotationAxis.POSITIVE_Z.rotationDegrees(rz));
        matrices.scale(scale, scale, scale);
    }

    @Inject(method = "renderFirstPersonItem", at = @At("RETURN"))
    private void redline$popHandTransform(AbstractClientPlayerEntity player, float tickProgress, float pitch,
                                          Hand hand, float swingProgress, ItemStack item, float equipProgress,
                                          MatrixStack matrices, OrderedRenderCommandQueue queue, int light,
                                          CallbackInfo ci) {
        matrices.pop();
    }
}
