package dev.redline.client;

import net.fabricmc.fabric.api.client.rendering.v1.world.WorldRenderContext;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.render.RenderLayers;
import net.minecraft.client.render.VertexConsumer;
import net.minecraft.client.render.VertexRendering;
import net.minecraft.util.shape.VoxelShapes;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Vec3d;


public final class RedlineWorldRender {
    private RedlineWorldRender() {}

    public static void render(WorldRenderContext context) {
        MinecraftClient client = MinecraftClient.getInstance();
        if (client.player == null || client.world == null || context.matrices() == null
                || context.consumers() == null || !RedlineConfig.playerHitboxes) return;

        MatrixStack matrices = context.matrices();
        Vec3d camera = context.gameRenderer().getCamera().getCameraPos();
        matrices.push();
        VertexConsumer lines = context.consumers().getBuffer(RenderLayers.LINES);
        for (PlayerEntity player : client.world.getPlayers()) {
            if (player == client.player || !player.isAlive() || player.isRemoved()) continue;
            Box box = player.getBoundingBox().offset(-camera.x, -camera.y, -camera.z);
            VertexRendering.drawOutline(matrices, lines, VoxelShapes.cuboid(box),
                    0.0, 0.0, 0.0, 0xFF26B8FF, 2.0F);
        }
        matrices.pop();
    }
}
