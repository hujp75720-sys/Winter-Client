package pl.winter;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.util.InputUtil;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.text.Text;
import org.lwjgl.glfw.GLFW;

import java.util.Arrays;
import java.util.List;

public class MenuScreen extends Screen {
    private static final int TILE_H = 54, GAP = 6, SIDE = 32;
    private static final Item[] TABS = {Items.CHEST, Items.MAP, Items.REDSTONE, Items.FIREWORK_ROCKET};
    private Module binding;
    private Module.Cat cat = Module.Cat.ALL;
    private String search = "";
    private boolean sorted, swallow;
    private int scroll, px, py, pw, ph;

    public MenuScreen() { super(Text.literal("Winter Client")); }

    @Override
    protected void init() {
        pw = Math.min(440, width - 12);
        ph = Math.min(270, height - 12);
        px = (width - pw) / 2;
        py = (height - ph) / 2;
    }

    private List<Module> visible() {
        var stream = Arrays.stream(Module.values())
                .filter(m -> cat == Module.Cat.ALL || m.cat == cat)
                .filter(m -> m.label().toLowerCase().contains(search.toLowerCase()));
        if (sorted) stream = stream.sorted((a, b) -> a.label().compareToIgnoreCase(b.label()));
        return stream.toList();
    }

    private int tileW() { return (pw - SIDE - GAP * 5) / 4; }
    private int tileX(int i) { return px + SIDE + GAP + (i % 4) * (tileW() + GAP); }
    private int tileY(int i) { return py + 36 + (i / 4) * (TILE_H + GAP) - scroll; }
    private boolean inList(double y) { return y >= py + 34 && y < py + ph - 6; }

    private static boolean inside(double mx, double my, int x, int y, int w, int h) {
        return mx >= x && mx < x + w && my >= y && my < y + h;
    }

    @Override
    public void renderBackground(DrawContext ctx, int mouseX, int mouseY, float delta) {
        if (Module.MENU_BLUR.enabled) applyBlur(delta);
        ctx.fill(0, 0, width, height, 0x60000000);
    }

    private void button(DrawContext ctx, int x, String text) {
        Hud.rounded(ctx, x, py + 8, 20, 20, 0xFF1B1B20);
        ctx.drawCenteredTextWithShadow(textRenderer, text, x + 10, py + 14, 0xFFFFFFFF);
    }

    @Override
    public void render(DrawContext ctx, int mouseX, int mouseY, float delta) {
        super.render(ctx, mouseX, mouseY, delta);
        boolean pl = WinterClient.polish;
        Hud.rounded(ctx, px, py, pw, ph, 0xFA0F0F12);
        ctx.drawCenteredTextWithShadow(textRenderer, "§b❄", px + SIDE / 2 + 2, py + 14, 0xFFFFFFFF);
        ctx.drawText(textRenderer, pl ? "Moduły" : "Modules", px + SIDE + 8, py + 14, 0xFFFFFFFF, false);

        int sx = px + SIDE + 66, sw = pw - SIDE - 66 - 82;
        Hud.rounded(ctx, sx, py + 8, sw, 20, 0xFF1C1F27);
        String shown = search.isEmpty() ? (pl ? "Szukaj..." : "Search...") : search + "_";
        ctx.drawText(textRenderer, textRenderer.trimToWidth(shown, sw - 12), sx + 8, py + 14,
                search.isEmpty() ? 0xFF6E7280 : 0xFFFFFFFF, false);
        button(ctx, px + pw - 76, pl ? "PL" : "EN");
        button(ctx, px + pw - 52, sorted ? "§bAZ" : "AZ");
        button(ctx, px + pw - 28, "X");

        for (int i = 0; i < TABS.length; i++) {
            int y = py + 60 + i * 26;
            Hud.rounded(ctx, px + 6, y, 22, 22, cat.ordinal() == i ? 0xFF35353D : 0xFF1B1B20);
            ctx.drawItem(new ItemStack(TABS[i]), px + 9, y + 3);
        }

        ctx.enableScissor(px + SIDE, py + 34, px + pw, py + ph - 6);
        List<Module> list = visible();
        for (int i = 0; i < list.size(); i++) {
            Module m = list.get(i);
            int x = tileX(i), y = tileY(i), w = tileW();
            boolean hover = inList(mouseY) && inside(mouseX, mouseY, x, y, w, TILE_H);
            Hud.rounded(ctx, x, y, w, TILE_H, hover ? 0xFF222228 : 0xFF17171B);
            ctx.drawItem(new ItemStack(m.icon), x + w / 2 - 8, y + 5);
            ctx.drawCenteredTextWithShadow(textRenderer, textRenderer.trimToWidth(m.label(), w - 4),
                    x + w / 2, y + 25, 0xFFFFFFFF);
            String bind = binding == m ? "..." : m.key > 0
                    ? InputUtil.fromKeyCode(m.key, 0).getLocalizedText().getString() : "";
            if (!bind.isEmpty()) ctx.drawText(textRenderer, "[" + bind + "]", x + 3, y + 3, 0xFF888893, false);
            Hud.rounded(ctx, x + 5, y + 37, w - 10, 13, m.enabled ? 0xFFFFFFFF : 0xFF111114);
            String state = m.enabled ? (pl ? "Włączone" : "Enabled") : (pl ? "Wyłączone" : "Disabled");
            ctx.drawText(textRenderer, state, x + (w - textRenderer.getWidth(state)) / 2, y + 40,
                    m.enabled ? 0xFF000000 : 0xFF777780, false);
        }
        ctx.disableScissor();
    }

    @Override
    public boolean mouseClicked(double mx, double my, int button) {
        if (inside(mx, my, px + pw - 76, py + 8, 20, 20)) {
            WinterClient.polish = !WinterClient.polish;
            WinterClient.save();
            return true;
        }
        if (inside(mx, my, px + pw - 52, py + 8, 20, 20)) {
            sorted = !sorted;
            return true;
        }
        if (inside(mx, my, px + pw - 28, py + 8, 20, 20)) {
            close();
            return true;
        }
        for (int i = 0; i < TABS.length; i++) {
            if (inside(mx, my, px + 6, py + 60 + i * 26, 22, 22)) {
                cat = Module.Cat.values()[i];
                scroll = 0;
                return true;
            }
        }
        List<Module> list = visible();
        for (int i = 0; i < list.size(); i++) {
            if (inList(my) && inside(mx, my, tileX(i), tileY(i), tileW(), TILE_H)) {
                Module m = list.get(i);
                if (button == 1) {
                    binding = m;
                } else if (button == 0) {
                    m.enabled = !m.enabled;
                    WinterClient.save();
                }
                return true;
            }
        }
        return super.mouseClicked(mx, my, button);
    }

    @Override
    public boolean mouseScrolled(double mx, double my, double horizontal, double vertical) {
        int rows = (visible().size() + 3) / 4;
        int max = Math.max(0, rows * (TILE_H + GAP) - (ph - 42));
        scroll = Math.max(0, Math.min(max, scroll - (int) (vertical * 24)));
        return true;
    }

    @Override
    public boolean charTyped(char chr, int modifiers) {
        if (!swallow && binding == null && search.length() < 24) {
            search += chr;
            scroll = 0;
        }
        return true;
    }

    @Override
    public boolean keyPressed(int keyCode, int scanCode, int modifiers) {
        swallow = false;
        if (binding != null) {
            swallow = true;
            boolean clear = keyCode == GLFW.GLFW_KEY_ESCAPE || WinterClient.menuKey.matchesKey(keyCode, scanCode);
            binding.key = clear ? -1 : keyCode;
            binding = null;
            WinterClient.save();
            return true;
        }
        if (keyCode == GLFW.GLFW_KEY_BACKSPACE && !search.isEmpty()) {
            search = search.substring(0, search.length() - 1);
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
