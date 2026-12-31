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
        int radius = Math.min(125, height / 2 - 6);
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
            int x = cx + (int) (Math.sin(a) * radius * 0.72);
            int y = cy - (int) (Math.cos(a) * radius * 0.72);
            if (e == selected) Hud.rounded(ctx, x - 26, y - 19, 52, 38, 0xFF2A4A66);
            figure(ctx, e, x, y - 16);
            String name = pl ? e.pl : e.en;
            ctx.drawText(textRenderer, name, x - textRenderer.getWidth(name) / 2, y + 10, 0xFFFFFFFF, false);
        }
        ctx.drawCenteredTextWithShadow(textRenderer, pl ? "Emotki" : "Emotes", cx, cy - 4, 0xFFFFFFFF);
    }

    // ludzik w pozie danej emotki: ręce i nogi jako linie
    private static void figure(DrawContext ctx, Emote e, int x, int y) {
        int c = 0xFFBFEAFF;
        ctx.fill(x - 3, y, x + 3, y + 6, c);
        line(ctx, x, y + 6, x, y + 16, c);
        int[] p = switch (e) { // lewa dłoń x,y, prawa dłoń x,y, lewa stopa x, prawa stopa x
            case WAVE -> new int[]{-6, 15, 9, 0, -4, 4};
            case LOSER -> new int[]{-7, 14, 4, 2, -10, 3};
            case DAB -> new int[]{-11, 1, -5, 5, -5, 5};
            case TPOSE -> new int[]{-12, 8, 12, 8, -3, 3};
            case ZOMBIE -> new int[]{11, 7, 11, 11, -3, 4};
            case CLAP -> new int[]{-1, 10, 1, 10, -4, 4};
            case CHEER -> new int[]{-8, -2, 8, -2, -5, 5};
            case DANCE -> new int[]{-10, 2, 10, 13, -8, 6};
        };
        line(ctx, x, y + 8, x + p[0], y + p[1], c);
        line(ctx, x, y + 8, x + p[2], y + p[3], c);
        line(ctx, x, y + 16, x + p[4], y + 24, c);
        line(ctx, x, y + 16, x + p[5], y + 24, c);
    }

    private static void line(DrawContext ctx, int x1, int y1, int x2, int y2, int color) {
        int steps = Math.max(1, Math.max(Math.abs(x2 - x1), Math.abs(y2 - y1)));
        for (int i = 0; i <= steps; i++) {
            int x = x1 + (x2 - x1) * i / steps, y = y1 + (y2 - y1) * i / steps;
            ctx.fill(x, y, x + 2, y + 2, color);
        }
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
