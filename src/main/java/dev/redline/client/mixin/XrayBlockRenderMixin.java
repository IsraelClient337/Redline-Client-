package dev.redline.client.mixin;

import dev.redline.client.RedlineConfig;
import net.minecraft.block.BlockState;
import net.minecraft.block.OreBlock;
import net.minecraft.block.Blocks;
import net.minecraft.client.render.VertexConsumer;
import net.minecraft.client.render.block.BlockRenderManager;
import net.minecraft.client.render.model.BlockModelPart;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.BlockRenderView;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.List;

@Mixin(BlockRenderManager.class)
public abstract class XrayBlockRenderMixin {
    @Inject(method = "renderBlock", at = @At("HEAD"), cancellable = true)
    private void redline$hideNonOres(BlockState state, BlockPos pos, BlockRenderView world,
                                     MatrixStack matrices, VertexConsumer vertexConsumer,
                                     boolean cull, List<BlockModelPart> parts, CallbackInfo ci) {
        if (!RedlineConfig.xray) return;

        boolean ore = state.getBlock() instanceof OreBlock
                || state.isOf(Blocks.ANCIENT_DEBRIS)
                || state.isOf(Blocks.NETHER_GOLD_ORE)
                || state.isOf(Blocks.NETHER_QUARTZ_ORE);
        if (!ore) ci.cancel();
    }
}
