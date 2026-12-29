package ro.supervisual;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.text.Text;

import java.util.function.BooleanSupplier;

public class MenuScreen extends Screen {
    public MenuScreen() {
        super(Text.literal("Super Visual"));
    }

    @Override
    protected void init() {
        Config c = SuperVisual.config;
        int y = height / 2 - 90;
        toggle("Watermark", () -> c.watermark, () -> c.watermark = !c.watermark, y);
        toggle("Coordonate", () -> c.info, () -> c.info = !c.info, y += 22);
        toggle("Keystrokes", () -> c.keys, () -> c.keys = !c.keys, y += 22);
        toggle("Target HUD", () -> c.targetHud, () -> c.targetHud = !c.targetHud, y += 22);
        toggle("Hit particles", () -> c.hitParticles, () -> c.hitParticles = !c.hitParticles, y += 22);
        toggle("Jump circle", () -> c.jumpCircle, () -> c.jumpCircle = !c.jumpCircle, y += 22);
        toggle("Trail", () -> c.trail, () -> c.trail = !c.trail, y += 22);

        addDrawableChild(ButtonWidget.builder(colorText(), b -> {
            c.color = (c.color + 1) % Config.COLORS.length;
            b.setMessage(colorText());
        }).dimensions(width / 2 - 80, y + 22, 160, 20).build());
    }

    private void toggle(String name, BooleanSupplier value, Runnable flip, int y) {
        addDrawableChild(ButtonWidget.builder(label(name, value), b -> {
            flip.run();
            b.setMessage(label(name, value));
        }).dimensions(width / 2 - 80, y, 160, 20).build());
    }

    private static Text label(String name, BooleanSupplier value) {
        return Text.literal(name + ": " + (value.getAsBoolean() ? "§aON" : "§cOFF"));
    }

    private static Text colorText() {
        Config c = SuperVisual.config;
        return Text.literal("Culoare: " + Config.COLOR_NAMES[Math.floorMod(c.color, Config.COLORS.length)]);
    }

    @Override
    public void render(DrawContext ctx, int mouseX, int mouseY, float delta) {
        super.render(ctx, mouseX, mouseY, delta);
        ctx.drawCenteredTextWithShadow(textRenderer, title, width / 2, height / 2 - 108,
                0xFF000000 | SuperVisual.config.rgb());
    }

    @Override
    public void close() {
        SuperVisual.config.save();
        super.close();
    }

    @Override
    public boolean shouldPause() {
        return false;
    }
}
