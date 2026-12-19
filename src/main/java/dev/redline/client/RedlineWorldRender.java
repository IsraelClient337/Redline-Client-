package dev.redline.client;

import net.fabricmc.fabric.api.client.rendering.v1.world.WorldRenderContext;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.render.RenderLayers;
import net.minecraft.client.render.VertexConsumer;
import net.minecraft.client.render.VertexRendering;
import net.minecraft.util.shape.VoxelShape;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Vec3d;

import java.util.ArrayList;
import java.util.List;

public final class RedlineWorldRender {
    private static final int XRAY_RADIUS = 12;
    private static final List<BlockPos> ORE_CACHE = new ArrayList<>();
    private static int lastScanTick = Integer.MIN_VALUE;

    private RedlineWorldRender() {}

    public static void render(WorldRenderContext context) {
        MinecraftClient client = MinecraftClient.getInstance();
        if (client.player == null || client.world == null || context.matrices() == null
                || context.consumers() == null) return;

        if (RedlineConfig.xray) {
            refreshOreCache(client);
        } else {
            ORE_CACHE.clear();
        }

        if (!RedlineConfig.xray && !RedlineConfig.playerHitboxes) return;

        MatrixStack matrices = context.matrices();
        Vec3d camera = context.gameRenderer().getCamera().getCameraPos();
        matrices.push();
        VertexConsumer lines = context.consumers().getBuffer(RenderLayers.LINES);

        if (RedlineConfig.xray) {
            for (BlockPos pos : ORE_CACHE) {
                BlockState state = client.world.getBlockState(pos);
                if (state.isAir() || !isOre(state)) continue;
                float[] color = oreColor(state);
                VoxelShape shape = state.getOutlineShape(client.world, pos);
                VertexRendering.drawOutline(matrices, lines, shape,
                        pos.getX() - camera.x, pos.getY() - camera.y, pos.getZ() - camera.z,
                        0xFFFFFFFF, 1.5F);
            }
        }

        if (RedlineConfig.playerHitboxes) {
            for (PlayerEntity player : client.world.getPlayers()) {
                if (player == client.player || !player.isAlive() || player.isRemoved()) continue;
                Box box = player.getBoundingBox().expand(0.025).offset(-camera.x, -camera.y, -camera.z);
                VertexRendering.drawOutline(matrices, lines, net.minecraft.util.shape.VoxelShapes.cuboid(box),
                        0.0, 0.0, 0.0, 0xFF26B8FF, 2.0F);
            }
        }
        matrices.pop();
    }

    private static void refreshOreCache(MinecraftClient client) {
        if (client.player.age - lastScanTick < 5) return;
        lastScanTick = client.player.age;
        ORE_CACHE.clear();

        BlockPos origin = client.player.getBlockPos();
        BlockPos.Mutable cursor = new BlockPos.Mutable();
        int radius = XRAY_RADIUS;
        for (int x = -radius; x <= radius; x++) {
            for (int y = -radius; y <= radius; y++) {
                for (int z = -radius; z <= radius; z++) {
                    cursor.set(origin.getX() + x, origin.getY() + y, origin.getZ() + z);
                    if (isOre(client.world.getBlockState(cursor))) {
                        ORE_CACHE.add(cursor.toImmutable());
                    }
                }
            }
        }
    }

    private static boolean isOre(BlockState state) {
        return state.isOf(Blocks.COAL_ORE) || state.isOf(Blocks.DEEPSLATE_COAL_ORE)
                || state.isOf(Blocks.IRON_ORE) || state.isOf(Blocks.DEEPSLATE_IRON_ORE)
                || state.isOf(Blocks.COPPER_ORE) || state.isOf(Blocks.DEEPSLATE_COPPER_ORE)
                || state.isOf(Blocks.GOLD_ORE) || state.isOf(Blocks.DEEPSLATE_GOLD_ORE)
                || state.isOf(Blocks.REDSTONE_ORE) || state.isOf(Blocks.DEEPSLATE_REDSTONE_ORE)
                || state.isOf(Blocks.LAPIS_ORE) || state.isOf(Blocks.DEEPSLATE_LAPIS_ORE)
                || state.isOf(Blocks.DIAMOND_ORE) || state.isOf(Blocks.DEEPSLATE_DIAMOND_ORE)
                || state.isOf(Blocks.EMERALD_ORE) || state.isOf(Blocks.DEEPSLATE_EMERALD_ORE)
                || state.isOf(Blocks.NETHER_QUARTZ_ORE) || state.isOf(Blocks.NETHER_GOLD_ORE)
                || state.isOf(Blocks.ANCIENT_DEBRIS);
    }

    private static float[] oreColor(BlockState state) {
        if (state.isOf(Blocks.DIAMOND_ORE) || state.isOf(Blocks.DEEPSLATE_DIAMOND_ORE)) return new float[]{0.2F, 0.9F, 1.0F};
        if (state.isOf(Blocks.EMERALD_ORE) || state.isOf(Blocks.DEEPSLATE_EMERALD_ORE)) return new float[]{0.2F, 1.0F, 0.35F};
        if (state.isOf(Blocks.GOLD_ORE) || state.isOf(Blocks.DEEPSLATE_GOLD_ORE) || state.isOf(Blocks.NETHER_GOLD_ORE)) return new float[]{1.0F, 0.8F, 0.15F};
        if (state.isOf(Blocks.IRON_ORE) || state.isOf(Blocks.DEEPSLATE_IRON_ORE)) return new float[]{0.85F, 0.85F, 0.9F};
        if (state.isOf(Blocks.COPPER_ORE) || state.isOf(Blocks.DEEPSLATE_COPPER_ORE)) return new float[]{1.0F, 0.45F, 0.2F};
        if (state.isOf(Blocks.REDSTONE_ORE) || state.isOf(Blocks.DEEPSLATE_REDSTONE_ORE)) return new float[]{1.0F, 0.15F, 0.15F};
        if (state.isOf(Blocks.LAPIS_ORE) || state.isOf(Blocks.DEEPSLATE_LAPIS_ORE)) return new float[]{0.2F, 0.35F, 1.0F};
        if (state.isOf(Blocks.COAL_ORE) || state.isOf(Blocks.DEEPSLATE_COAL_ORE)) return new float[]{0.35F, 0.35F, 0.4F};
        if (state.isOf(Blocks.ANCIENT_DEBRIS)) return new float[]{0.75F, 0.35F, 0.15F};
        return new float[]{0.9F, 0.9F, 0.9F};
    }
}
