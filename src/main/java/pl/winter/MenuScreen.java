package pl.winter;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.util.InputUtil;
import net.minecraft.text.Text;
import org.lwjgl.glfw.GLFW;

public class MenuScreen extends Screen {
    private static final int TILE_H = 50, GAP = 5;
    private Module binding;
    private int scroll, px, py, pw, ph;

    public MenuScreen() { super(Text.literal("Winter Client")); }

    @Override
    protected void init() {
        pw = Math.min(400, width - 16);
        ph = Math.min(250, height - 16);
        px = (width - pw) / 2;
        py = (height - ph) / 2;
    }

    private int tileW() { return (pw - GAP * 5) / 4; }
    private int tileX(int i) { return px + GAP + (i % 4) * (tileW() + GAP); }
    private int tileY(int i) { return py + 30 + (i / 4) * (TILE_H + GAP) - scroll; }
    private boolean inList(double y) { return y >= py + 28 && y < py + ph - 16; }

    private static boolean inside(double mx, double my, int x, int y, int w, int h) {
        return mx >= x && mx < x + w && my >= y && my < y + h;
    }

    @Override
    public void renderBackground(DrawContext ctx, int mouseX, int mouseY, float delta) {
        ctx.fill(0, 0, width, height, 0x80081020);
        long time = System.currentTimeMillis();
        for (int i = 0; i < 90; i++) {
            int x = (int) ((i * 97 + Math.sin(time / 900.0 + i) * 8 + width) % width);
            int y = (int) ((i * 53 + time / (25 + i % 20)) % height);
            int size = i % 7 == 0 ? 2 : 1;
            ctx.fill(x, y, x + size, y + size, 0xB0FFFFFF);
        }
    }

    @Override
    public void render(DrawContext ctx, int mouseX, int mouseY, float delta) {
        super.render(ctx, mouseX, mouseY, delta);
        boolean pl = WinterClient.polish;
        Hud.rounded(ctx, px, py, pw, ph, 0xF00D141E);
        ctx.drawText(textRenderer, "§b❄ §fWinter Client", px + 10, py + 11, 0xFFFFFFFF, false);
        Hud.rounded(ctx, px + pw - 46, py + 6, 38, 18, 0xFF1E3A52);
        ctx.drawCenteredTextWithShadow(textRenderer, pl ? "PL" : "EN", px + pw - 27, py + 11, 0xFFFFFFFF);

        ctx.enableScissor(px, py + 28, px + pw, py + ph - 16);
        Module[] all = Module.values();
        for (int i = 0; i < all.length; i++) {
            Module m = all[i];
            int x = tileX(i), y = tileY(i), w = tileW();
            boolean hover = inList(mouseY) && inside(mouseX, mouseY, x, y, w, TILE_H);
            Hud.rounded(ctx, x, y, w, TILE_H, hover ? 0xFF223246 : 0xFF151F2D);
            ctx.drawCenteredTextWithShadow(textRenderer, m.icon, x + w / 2, y + 5, 0xFF8FDcFF);
            ctx.drawCenteredTextWithShadow(textRenderer, m.label(), x + w / 2, y + 17, 0xFFFFFFFF);
            String bind = binding == m ? "..." : m.key > 0
                    ? InputUtil.fromKeyCode(m.key, 0).getLocalizedText().getString() : "";
            if (!bind.isEmpty()) ctx.drawText(textRenderer, "[" + bind + "]", x + 3, y + 3, 0xFF8899AA, false);
            Hud.rounded(ctx, x + 5, y + 31, w - 10, 14, m.enabled ? 0xFFBFEAFF : 0xFF0B111A);
            String state = m.enabled ? (pl ? "Włączone" : "Enabled") : (pl ? "Wyłączone" : "Disabled");
            ctx.drawText(textRenderer, state, x + (w - textRenderer.getWidth(state)) / 2, y + 34,
                    m.enabled ? 0xFF08121C : 0xFF77889A, false);
        }
        ctx.disableScissor();

        String help = binding != null
                ? (pl ? "Naciśnij klawisz (ESC = usuń bind)" : "Press a key (ESC = clear bind)")
                : (pl ? "LPM: włącz/wyłącz   PPM: ustaw bind" : "Left click: toggle   Right click: set bind");
        ctx.drawCenteredTextWithShadow(textRenderer, help, px + pw / 2, py + ph - 12, 0xFF8899AA);
    }

    @Override
    public boolean mouseClicked(double mx, double my, int button) {
        if (inside(mx, my, px + pw - 46, py + 6, 38, 18)) {
            WinterClient.polish = !WinterClient.polish;
            WinterClient.save();
            return true;
        }
        Module[] all = Module.values();
        for (int i = 0; i < all.length; i++) {
            if (inList(my) && inside(mx, my, tileX(i), tileY(i), tileW(), TILE_H)) {
                if (button == 1) {
                    binding = all[i];
                } else if (button == 0) {
                    all[i].enabled = !all[i].enabled;
                    WinterClient.save();
                }
                return true;
            }
        }
        return super.mouseClicked(mx, my, button);
    }

    @Override
    public boolean mouseScrolled(double mx, double my, double horizontal, double vertical) {
        int rows = (Module.values().length + 3) / 4;
        int max = Math.max(0, rows * (TILE_H + GAP) - (ph - 46));
        scroll = Math.max(0, Math.min(max, scroll - (int) (vertical * 20)));
        return true;
    }

    @Override
    public boolean keyPressed(int keyCode, int scanCode, int modifiers) {
        if (binding != null) {
            boolean clear = keyCode == GLFW.GLFW_KEY_ESCAPE || WinterClient.menuKey.matchesKey(keyCode, scanCode);
            binding.key = clear ? -1 : keyCode;
            binding = null;
            WinterClient.save();
            return true;
        }
        if (WinterClient.menuKey.matchesKey(keyCode, scanCode)) {
            close();
            return true;
        }
        return super.keyPressed(keyCode, scanCode, modifiers);
    }

    @Override
    public boolean shouldPause() { return false; }
}
