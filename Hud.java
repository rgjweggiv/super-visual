package ro.supervisual;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.network.PlayerListEntry;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.render.RenderTickCounter;
import net.minecraft.entity.LivingEntity;

public class Hud {
    private static final int BG = 0xB0101018, WHITE = 0xFFFFFFFF, GRAY = 0xFFA0A0B0;

    static void render(DrawContext ctx, RenderTickCounter counter) {
        MinecraftClient mc = MinecraftClient.getInstance();
        if (mc.player == null || mc.options.hudHidden) return;

        Config c = SuperVisual.config;
        int accent = 0xFF000000 | c.rgb();

        if (c.watermark) {
            PlayerListEntry entry = mc.getNetworkHandler() == null ? null
                    : mc.getNetworkHandler().getPlayerListEntry(mc.player.getUuid());
            int ping = entry == null ? 0 : entry.getLatency();
            String text = "Super Visual | " + mc.getCurrentFps() + " FPS | " + ping + " ms";
            panel(ctx, 6, 6, mc.textRenderer.getWidth(text) + 12, 16, accent);
            ctx.drawTextWithShadow(mc.textRenderer, text, 12, 11, WHITE);
        }

        if (c.info) {
            String pos = String.format("XYZ %.1f / %.1f / %.1f", mc.player.getX(), mc.player.getY(), mc.player.getZ());
            int y = ctx.getScaledWindowHeight() - 22;
            panel(ctx, 6, y, mc.textRenderer.getWidth(pos) + 12, 16, accent);
            ctx.drawTextWithShadow(mc.textRenderer, pos, 12, y + 5, WHITE);
        }

        if (c.keys) {
            key(ctx, mc, mc.options.forwardKey, "W", 28, 28, 20, accent);
            key(ctx, mc, mc.options.leftKey, "A", 6, 50, 20, accent);
            key(ctx, mc, mc.options.backKey, "S", 28, 50, 20, accent);
            key(ctx, mc, mc.options.rightKey, "D", 50, 50, 20, accent);
            key(ctx, mc, mc.options.jumpKey, "SPACE", 6, 72, 64, accent);
        }

        LivingEntity t = Effects.target;
        if (c.targetHud && t != null) {
            int x = ctx.getScaledWindowWidth() / 2 + 20;
            int y = ctx.getScaledWindowHeight() / 2 + 20;
            float max = Math.max(1f, t.getMaxHealth());
            float ratio = Math.max(0f, Math.min(1f, t.getHealth() / max));
            String name = mc.textRenderer.trimToWidth(t.getName().getString(), 120);

            panel(ctx, x, y, 140, 42, accent);
            ctx.drawTextWithShadow(mc.textRenderer, name, x + 8, y + 7, WHITE);
            String hp = String.format("%.1f HP  %.1f m", t.getHealth(), mc.player.distanceTo(t));
            ctx.drawTextWithShadow(mc.textRenderer, hp, x + 8, y + 19, GRAY);
            ctx.fill(x + 8, y + 32, x + 132, y + 36, 0xFF303040);
            ctx.fill(x + 8, y + 32, x + 8 + (int) (124 * ratio), y + 36, accent);
        }
    }

    private static void panel(DrawContext ctx, int x, int y, int w, int h, int accent) {
        ctx.fill(x, y, x + w, y + h, BG);
        ctx.fill(x, y, x + 2, y + h, accent);
    }

    private static void key(DrawContext ctx, MinecraftClient mc, KeyBinding bind, String label,
                            int x, int y, int w, int accent) {
        ctx.fill(x, y, x + w, y + 20, bind.isPressed() ? accent : BG);
        ctx.drawCenteredTextWithShadow(mc.textRenderer, label, x + w / 2, y + 6, WHITE);
    }
}
