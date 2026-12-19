package dev.redline.client;

/** Player hitboxes are rendered by Better X-Ray's Player ESP in BOX mode.
 * Its entity render layer explicitly draws through terrain, unlike vanilla line buffers.
 */
public final class RedlineWorldRender {
    private RedlineWorldRender() {}
    public static void render(net.fabricmc.fabric.api.client.rendering.v1.world.WorldRenderContext context) {
        // Intentionally empty: Better X-Ray owns the through-wall Player ESP pass.
    }
}
