package dev.redline.client;

import net.fabricmc.fabric.api.client.rendering.v1.world.WorldRenderContext;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.client.render.VertexConsumer;
import net.minecraft.client.render.VertexRendering;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Vec3d;

public final class RedlinePlayerEspRenderer {
    private RedlinePlayerEspRenderer() {}

    public static void render(WorldRenderContext context) {
        if (!RedlineConfig.playerEsp || context.world() == null
                || context.matrixStack() == null || context.consumers() == null
                || context.camera().getFocusedEntity() == null) return;

        Vec3d camera = context.camera().getPos();
        var matrices = context.matrixStack();
        VertexConsumer lines = context.consumers().getBuffer(RenderLayer.getDebugLineStrip(2.0D));
        var localPlayer = context.camera().getFocusedEntity();

        matrices.push();
        try {
            for (PlayerEntity player : context.world().getPlayers()) {
                if (player == localPlayer || !player.isAlive() || player.isRemoved()) continue;
                Box box = player.getBoundingBox().offset(-camera.x, -camera.y, -camera.z).expand(0.035D);
                VertexRendering.drawBox(matrices, lines, box, 0.20F, 0.66F, 1.0F, 0.95F);
            }
        } finally {
            matrices.pop();
        }
    }
}
