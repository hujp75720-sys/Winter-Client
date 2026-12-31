package pl.winter;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.network.PlayerListEntry;
import net.minecraft.item.BowItem;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.hit.HitResult;
import net.minecraft.world.World;
import org.lwjgl.glfw.GLFW;

import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayDeque;

public class Hud {
    private static final ArrayDeque<Long> left = new ArrayDeque<>(), right = new ArrayDeque<>();
    private static boolean leftDown, rightDown;
    private static int y;

    public static void render(DrawContext ctx) {
        MinecraftClient mc = MinecraftClient.getInstance();
        if (mc.player == null || mc.world == null || mc.options.hudHidden) return;
        y = 6;
        boolean pl = WinterClient.polish;

        int ping = 0;
        if (mc.getNetworkHandler() != null) {
            PlayerListEntry entry = mc.getNetworkHandler().getPlayerListEntry(mc.player.getUuid());
            if (entry != null) ping = entry.getLatency();
        }
        int fps = Module.FPS_SPOOF.enabled ? mc.getCurrentFps() * 10 : mc.getCurrentFps();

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

        if (Module.HUD.enabled) pill(ctx, "§b❄ §fWinter Client §8| §f" + fps + " FPS §8| §f" + ping + " ms");
        if (Module.FPS.enabled) pill(ctx, fps + " FPS");
        if (Module.PING.enabled) pill(ctx, ping + " ms");
        if (Module.CPS.enabled) pill(ctx, left.size() + " | " + right.size() + " CPS");
        if (Module.MOUSE.enabled) {
            pill(ctx, key(mc.options.forwardKey.isPressed(), "W") + " " + key(mc.options.leftKey.isPressed(), "A") + " "
                    + key(mc.options.backKey.isPressed(), "S") + " " + key(mc.options.rightKey.isPressed(), "D") + " "
                    + key(l, "LPM") + " " + key(r, "PPM"));
        }
        if (Module.MEMORY.enabled) {
            Runtime rt = Runtime.getRuntime();
            pill(ctx, "RAM " + (rt.totalMemory() - rt.freeMemory()) / 1048576 + " / " + rt.maxMemory() / 1048576 + " MB");
        }
        if (Module.CLOCK.enabled) pill(ctx, LocalTime.now().format(DateTimeFormatter.ofPattern("HH:mm")));
        if (Module.DAY.enabled) pill(ctx, (pl ? "Dzień " : "Day ") + mc.world.getTimeOfDay() / 24000);
        int bx = mc.player.getBlockX(), by = mc.player.getBlockY(), bz = mc.player.getBlockZ();
        if (Module.COORDS.enabled) pill(ctx, "XYZ " + bx + " " + by + " " + bz);
        if (Module.CONVERTER.enabled) {
            boolean nether = mc.world.getRegistryKey() == World.NETHER;
            pill(ctx, (nether ? "Overworld " : "Nether ") + (nether ? bx * 8 : Math.floorDiv(bx, 8)) + " "
                    + (nether ? bz * 8 : Math.floorDiv(bz, 8)));
        }
        if (Module.DIRECTION.enabled) {
            String dir = mc.player.getHorizontalFacing().asString();
            if (pl) {
                dir = switch (dir) {
                    case "north" -> "północ";
                    case "south" -> "południe";
                    case "east" -> "wschód";
                    default -> "zachód";
                };
            }
            pill(ctx, (pl ? "Kierunek: " : "Facing: ") + dir);
        }
        if (Module.HEIGHT.enabled) pill(ctx, (pl ? "Do limitu: " : "To limit: ") + (mc.world.getTopY() - by));
        if (Module.BLOCK_INFO.enabled && mc.crosshairTarget instanceof BlockHitResult hit
                && hit.getType() == HitResult.Type.BLOCK) {
            pill(ctx, mc.world.getBlockState(hit.getBlockPos()).getBlock().getName().getString());
        }
        if (Module.BOW.enabled && mc.player.isUsingItem() && mc.player.getActiveItem().isOf(Items.BOW)) {
            pill(ctx, (pl ? "Łuk: " : "Bow: ") + (int) (BowItem.getPullProgress(mc.player.getItemUseTime()) * 100) + "%");
        }
        if (Module.COMBO.enabled) pill(ctx, "Combo: " + WinterClient.combo);
        if (Module.PACKS.enabled) {
            mc.getResourcePackManager().getEnabledProfiles()
                    .forEach(p -> pill(ctx, p.getDisplayName().getString()));
        }
        if (Module.ARMOR.enabled) {
            for (int i = 3; i >= 0; i--) {
                ItemStack stack = mc.player.getInventory().armor.get(i);
                if (stack.isEmpty()) continue;
                ctx.drawItem(stack, 8, y);
                if (stack.isDamageable()) {
                    ctx.drawTextWithShadow(mc.textRenderer, String.valueOf(stack.getMaxDamage() - stack.getDamage()),
                            28, y + 5, 0xFFFFFFFF);
                }
                y += 18;
            }
        }
    }

    private static String key(boolean down, String name) { return (down ? "§b" : "§7") + name; }

    private static void pill(DrawContext ctx, String text) {
        MinecraftClient mc = MinecraftClient.getInstance();
        rounded(ctx, 6, y, mc.textRenderer.getWidth(text) + 16, 17, 0xD0101014);
        ctx.drawText(mc.textRenderer, text, 14, y + 5, 0xFFFFFFFF, false);
        y += 19;
    }

    static void rounded(DrawContext ctx, int x, int y, int w, int h, int color) {
        ctx.fill(x + 3, y, x + w - 3, y + 1, color);
        ctx.fill(x + 1, y + 1, x + w - 1, y + 3, color);
        ctx.fill(x, y + 3, x + w, y + h - 3, color);
        ctx.fill(x + 1, y + h - 3, x + w - 1, y + h - 1, color);
        ctx.fill(x + 3, y + h - 1, x + w - 3, y + h, color);
    }
}
