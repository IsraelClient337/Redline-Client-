package dev.redline.client;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.network.PlayerListEntry;
import net.minecraft.entity.player.PlayerInventory;
import net.minecraft.item.Items;

import java.util.ArrayDeque;
import java.util.Iterator;
import java.util.Locale;

public final class RedlineExtraHud {
    private record Notice(String text, boolean enabled, long createdAt) {}
    private static final ArrayDeque<Notice> NOTICES = new ArrayDeque<>();
    private static int hitBubbleTicks;
    private static float lastHitDamage;

    private RedlineExtraHud() {}

    public static void notifyToggle(String module, boolean enabled) {
        if (module == null || module.isBlank()) return;
        while (NOTICES.size() >= 4) NOTICES.removeFirst();
        NOTICES.addLast(new Notice(module, enabled, System.currentTimeMillis()));
    }

    public static void onConfirmedHit(float damage) {
        hitBubbleTicks = 18;
        lastHitDamage = Math.max(0.0F, damage);
    }

    public static void tick(MinecraftClient client) {
        if (client == null || client.player == null) {
            NOTICES.clear();
            hitBubbleTicks = 0;
            return;
        }
        if (hitBubbleTicks > 0) hitBubbleTicks--;
        long now = System.currentTimeMillis();
        while (!NOTICES.isEmpty() && now - NOTICES.peekFirst().createdAt() > 2600L) NOTICES.removeFirst();
    }

    public static void render(DrawContext context, MinecraftClient client) {
        if (client == null || client.player == null || client.options.hudHidden) return;
        int screenW = client.getWindow().getScaledWidth();
        int screenH = client.getWindow().getScaledHeight();
        var player = client.player;

        if (RedlineConfig.watermarkHud) {
            String text = "LUNARIS  •  " + client.getCurrentFps() + " FPS";
            int w = client.textRenderer.getWidth(text);
            int x = RedlineConfig.watermarkX >= 0 ? Math.max(2, Math.min(screenW - w - 14, RedlineConfig.watermarkX)) : 8;
            int y = RedlineConfig.watermarkY >= 0 ? Math.max(2, Math.min(screenH - 16, RedlineConfig.watermarkY)) : 8;
            context.fill(x, y, x + w + 12, y + 16, 0xB8100F0B);
            context.fill(x, y, x + 2, y + 16, 0xFFFFC928);
            context.drawTextWithShadow(client.textRenderer, text, x + 7, y + 4, 0xFFFFD76A);
        }

        if (RedlineConfig.consumableHud) {
            int y = screenH - 30;
            int x = screenW - 176;
            context.fill(x - 5, y - 4, x + 172, y + 25, 0xA8100F0B);
            context.fill(x - 5, y - 4, x - 3, y + 25, 0xFFFFC928);
            int[] ids = {Items.TOTEM_OF_UNDYING.getDefaultStack().getCount(), 0, 0, 0};
            context.drawItem(Items.TOTEM_OF_UNDYING.getDefaultStack(), x, y);
            context.drawTextWithShadow(client.textRenderer, "×" + player.getInventory().count(Items.TOTEM_OF_UNDYING), x + 19, y + 6, 0xFFFFD76A);
            context.drawItem(Items.ENDER_PEARL.getDefaultStack(), x + 48, y);
            context.drawTextWithShadow(client.textRenderer, "×" + player.getInventory().count(Items.ENDER_PEARL), x + 67, y + 6, 0xFFF1F6FC);
            context.drawItem(Items.GOLDEN_APPLE.getDefaultStack(), x + 96, y);
            context.drawTextWithShadow(client.textRenderer, "×" + player.getInventory().count(Items.GOLDEN_APPLE), x + 115, y + 6, 0xFFF1F6FC);
            context.drawItem(Items.END_CRYSTAL.getDefaultStack(), x + 140, y);
            context.drawTextWithShadow(client.textRenderer, "×" + player.getInventory().count(Items.END_CRYSTAL), x + 159, y + 6, 0xFFF1F6FC);
        }

        if (RedlineConfig.playerInfoHud) {
            PlayerListEntry entry = client.getNetworkHandler() == null ? null : client.getNetworkHandler().getPlayerListEntry(player.getUuid());
            String ping = entry == null ? "--" : entry.getLatency() + "ms";
            String line1 = player.getName().getString();
            String line2 = String.format(Locale.ROOT, "%.1f HP  •  %s  •  %d FPS", player.getHealth(), ping, client.getCurrentFps());
            int w = Math.max(client.textRenderer.getWidth(line1), client.textRenderer.getWidth(line2)) + 16;
            int x = 8, y = screenH - 38;
            context.fill(x, y, x + w, y + 30, 0xA8100F0B);
            context.fill(x, y, x + 2, y + 30, 0xFFFFC928);
            context.drawTextWithShadow(client.textRenderer, line1, x + 7, y + 5, 0xFFFFD76A);
            context.drawTextWithShadow(client.textRenderer, line2, x + 7, y + 17, 0xFFF1F6FC);
        }

        if (RedlineConfig.ambientParticles && !RedlineConfig.lowEffects) {
            int count = RedlineConfig.particleLimiter ? 7 : 14;
            long age = player.age;
            for (int i = 0; i < count; i++) {
                double phase = age * 0.018D + i * 2.399963D;
                int px = (int) (screenW * (0.12D + (i * 0.137D) % 0.76D) + Math.sin(phase) * 12.0D);
                int py = (int) ((age * (0.28D + (i % 3) * 0.08D) + i * 29L) % Math.max(1, screenH));
                int size = 2 + (i % 2);
                context.fill(px, py, px + size, py + size, 0x99FFC928);
            }
        }

        if (RedlineConfig.hitBubbles && hitBubbleTicks > 0) {
            int cx = screenW / 2;
            int cy = screenH / 2 + 24;
            int age = 18 - hitBubbleTicks;
            for (int i = 0; i < 8; i++) {
                double phase = i * Math.PI / 4.0D + age * 0.08D;
                int radius = 8 + age * 2;
                int px = cx + (int) (Math.cos(phase) * radius);
                int py = cy - age * 2 + (int) (Math.sin(phase) * radius * 0.6D);
                context.fill(px, py, px + 3, py + 3, 0xD9FFC928);
            }
            if (lastHitDamage > 0.0F) {
                String damage = String.format(Locale.ROOT, "-%.1f", lastHitDamage);
                context.drawCenteredTextWithShadow(client.textRenderer, damage, cx, cy - 20 - age * 2, 0xFFFFD76A);
            }
        }

        if (RedlineConfig.notificationsHud && !NOTICES.isEmpty()) {
            long now = System.currentTimeMillis();
            int y = 30;
            Iterator<Notice> iterator = NOTICES.descendingIterator();
            while (iterator.hasNext()) {
                Notice notice = iterator.next();
                long elapsed = now - notice.createdAt();
                if (elapsed > 2600L) continue;
                int alpha = elapsed > 2200L ? (int) (255L * (2600L - elapsed) / 400L) : 230;
                alpha = Math.max(0, Math.min(230, alpha));
                String state = notice.enabled() ? "ON" : "OFF";
                String text = notice.text() + "  " + state;
                int w = client.textRenderer.getWidth(text) + 22;
                int x = screenW - w - 8;
                int bg = (alpha << 24) | 0x00100F0B;
                int accent = (alpha << 24) | (notice.enabled() ? 0x00FFC928 : 0x008B8170);
                context.fill(x, y, x + w, y + 22, bg);
                context.fill(x, y, x + 2, y + 22, accent);
                context.drawTextWithShadow(client.textRenderer, text, x + 8, y + 7, (alpha << 24) | 0x00F1F6FC);
                y += 26;
            }
        }
    }
}
