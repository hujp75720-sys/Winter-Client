package pl.winter;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.network.PlayerListEntry;
import org.lwjgl.glfw.GLFW;

import java.util.ArrayDeque;

public class Hud {
    private static final ArrayDeque<Long> left = new ArrayDeque<>(), right = new ArrayDeque<>();
    private static boolean leftDown, rightDown;

    public static void render(DrawContext ctx) {
        MinecraftClient mc = MinecraftClient.getInstance();
        if (mc.player == null || mc.options.hudHidden) return;
        int y = 6;

        if (Module.HUD.enabled) {
            int ping = 0;
            if (mc.getNetworkHandler() != null) {
                PlayerListEntry entry = mc.getNetworkHandler().getPlayerListEntry(mc.player.getUuid());
                if (entry != null) ping = entry.getLatency();
            }
            pill(ctx, "§b❄ §fWinter Client §8| §f" + mc.getCurrentFps() + " FPS §8| §f" + ping + " ms", y);
            y += 20;
        }

        long window = mc.getWindow().getHandle();
        boolean playing = mc.currentScreen == null;
        boolean l = playing && GLFW.glfwGetMouseButton(window, 0) == GLFW.GLFW_PRESS;
        boolean r = playing && GLFW.glfwGetMouseButton(window, 1) == GLFW.GLFW_PRESS;
        long now = System.currentTimeMillis();
        if (l && !leftDown) left.add(now);
        if (r && !rightDown) right.add(now);
        leftDown = l;
        rightDown = r;
        left.removeIf(t -> now - t > 1000);
        right.removeIf(t -> now - t > 1000);

        if (Module.CPS.enabled) {
            pill(ctx, left.size() + " | " + right.size() + " CPS", y);
            y += 20;
        }
        if (Module.COORDS.enabled) {
            pill(ctx, "XYZ " + mc.player.getBlockX() + " " + mc.player.getBlockY() + " " + mc.player.getBlockZ(), y);
            y += 20;
        }
        if (Module.DIRECTION.enabled) {
            String dir = mc.player.getHorizontalFacing().asString();
            if (WinterClient.polish) {
                dir = switch (dir) {
                    case "north" -> "północ";
                    case "south" -> "południe";
                    case "east" -> "wschód";
                    default -> "zachód";
                };
            }
            pill(ctx, (WinterClient.polish ? "Kierunek: " : "Facing: ") + dir, y);
        }
    }

    private static void pill(DrawContext ctx, String text, int y) {
        MinecraftClient mc = MinecraftClient.getInstance();
        int w = mc.textRenderer.getWidth(text) + 16;
        int x = ctx.getScaledWindowWidth() - w - 6;
        rounded(ctx, x, y, w, 17, 0xD0101822);
        ctx.drawText(mc.textRenderer, text, x + 8, y + 5, 0xFFFFFFFF, false);
    }

    static void rounded(DrawContext ctx, int x, int y, int w, int h, int color) {
        ctx.fill(x + 3, y, x + w - 3, y + 1, color);
        ctx.fill(x + 1, y + 1, x + w - 1, y + 3, color);
        ctx.fill(x, y + 3, x + w, y + h - 3, color);
        ctx.fill(x + 1, y + h - 3, x + w - 1, y + h - 1, color);
        ctx.fill(x + 3, y + h - 1, x + w - 3, y + h, color);
    }
}
