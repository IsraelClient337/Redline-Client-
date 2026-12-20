package dev.redline.client;

import net.fabricmc.fabric.api.client.rendering.v1.world.WorldRenderContext;
import net.fabricmc.fabric.api.client.rendering.v1.world.WorldRenderEvents;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.render.RenderLayers;
import net.minecraft.client.render.VertexConsumer;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.util.math.Vec3d;

public final class RedlineCosmetics {
    private RedlineCosmetics() {}

    public static void register() {
        WorldRenderEvents.AFTER_ENTITIES.register(RedlineCosmetics::renderChinaHat);
    }

    private static void renderChinaHat(WorldRenderContext context) {
        MinecraftClient client = MinecraftClient.getInstance();
        if (!RedlineConfig.chinaHat || client.player == null || context.consumers() == null
                || client.options.getPerspective().isFirstPerson()) return;

        var player = client.player;
        Vec3d camera = client.gameRenderer.getCamera().getCameraPos();
        MatrixStack matrices = context.matrices();
        if (matrices == null) return;

        matrices.push();
        matrices.translate(player.getX() - camera.x,
                player.getY() + player.getHeight() + 0.10 - camera.y,
                player.getZ() - camera.z);

        MatrixStack.Entry entry = matrices.peek();
        VertexConsumer vertices = context.consumers().getBuffer(RenderLayers.debugTriangleFan());

        // Fixed, restrained cosmetic dimensions; independent from the pixelation setting.
        vertices.vertex(entry, 0.0F, 0.20F, 0.0F).color(242, 42, 58, 235);
        for (int i = 0; i <= 32; i++) {
            double angle = Math.PI * 2.0 * i / 32.0;
            float x = (float) Math.cos(angle) * 0.30F;
            float z = (float) Math.sin(angle) * 0.30F;
            vertices.vertex(entry, x, 0.035F, z).color(190, 22, 39, 235);
        }

        // Thin black brim accent.
        vertices.vertex(entry, 0.0F, 0.032F, 0.0F).color(22, 13, 19, 245);
        for (int i = 0; i <= 32; i++) {
            double angle = Math.PI * 2.0 * i / 32.0;
            float x = (float) Math.cos(angle) * 0.315F;
            float z = (float) Math.sin(angle) * 0.315F;
            vertices.vertex(entry, x, 0.032F, z).color(22, 13, 19, 245);
        }
        matrices.pop();
    }
}
