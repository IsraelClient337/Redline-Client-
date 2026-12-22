package dev.redline.client.mixin;

import dev.redline.client.RedlineConfig;
import net.minecraft.client.render.fog.FogRenderer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import net.minecraft.client.render.Camera;
import net.minecraft.client.render.RenderTickCounter;
import net.minecraft.client.world.ClientWorld;
import org.joml.Vector4f;

/** Applies the No Fog toggle to Minecraft's actual world fog renderer. */
@Mixin(FogRenderer.class)
public abstract class FogRendererMixin {
    @Shadow
    private static boolean fogEnabled;

    @Inject(
            method = "applyFog(Lnet/minecraft/client/render/Camera;ILnet/minecraft/client/render/RenderTickCounter;FLnet/minecraft/client/world/ClientWorld;)Lorg/joml/Vector4f;",
            at = @At("HEAD")
    )
    private void lunaris$syncWorldFog(Camera camera, int viewDistance, RenderTickCounter tickCounter,
                                      float tickDelta, ClientWorld world,
                                      CallbackInfoReturnable<Vector4f> cir) {
        fogEnabled = !RedlineConfig.worldNoFog;
    }
}
