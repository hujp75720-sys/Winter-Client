package pl.winter;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.text.Text;

public class EmoteScreen extends Screen {
    private Emote selected;

    public EmoteScreen() { super(Text.literal("Emotes")); }

    @Override
    public void renderBackground(DrawContext ctx, int mouseX, int mouseY, float delta) {
        ctx.fill(0, 0, width, height, 0x50000000);
    }

    private static void circle(DrawContext ctx, int cx, int cy, int r, int color) {
        for (int y = -r; y <= r; y++) {
            int x = (int) Math.sqrt(r * r - y * y);
            ctx.fill(cx - x, cy + y, cx + x, cy + y + 1, color);
        }
    }

    @Override
    public void render(DrawContext ctx, int mouseX, int mouseY, float delta) {
        super.render(ctx, mouseX, mouseY, delta);
        int cx = width / 2, cy = height / 2;
        int radius = Math.min(110, height / 2 - 8);
        circle(ctx, cx, cy, radius, 0xD0101014);
        circle(ctx, cx, cy, 38, 0xF01C1F27);

        double dx = mouseX - cx, dy = mouseY - cy;
        selected = null;
        if (dx * dx + dy * dy > 38 * 38) {
            double angle = Math.atan2(dx, -dy);
            selected = Emote.values()[Math.floorMod((int) Math.round(angle / (Math.PI / 4)), 8)];
        }
        boolean pl = WinterClient.polish;
        for (Emote e : Emote.values()) {
            double a = e.ordinal() * Math.PI / 4;
            int x = cx + (int) (Math.sin(a) * radius * 0.7);
            int y = cy - (int) (Math.cos(a) * radius * 0.7);
            if (e == selected) Hud.rounded(ctx, x - 32, y - 9, 64, 18, 0xFFBFEAFF);
            String name = pl ? e.pl : e.en;
            ctx.drawText(textRenderer, name, x - textRenderer.getWidth(name) / 2, y - 4,
                    e == selected ? 0xFF000000 : 0xFFFFFFFF, false);
        }
        ctx.drawCenteredTextWithShadow(textRenderer, pl ? "Emotki" : "Emotes", cx, cy - 4, 0xFFFFFFFF);
    }

    private void choose() {
        if (selected != null) Emote.play(selected);
        close();
    }

    @Override
    public boolean mouseClicked(double mx, double my, int button) {
        choose();
        return true;
    }

    @Override
    public boolean keyReleased(int keyCode, int scanCode, int modifiers) {
        if (WinterClient.emoteKey.matchesKey(keyCode, scanCode) && selected != null) {
            choose();
            return true;
        }
        return super.keyReleased(keyCode, scanCode, modifiers);
    }

    @Override
    public boolean shouldPause() { return false; }
}
