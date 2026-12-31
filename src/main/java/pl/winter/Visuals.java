package pl.winter;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.particle.DustParticleEffect;
import net.minecraft.particle.ParticleEffect;
import net.minecraft.particle.ParticleTypes;
import org.joml.Vector3f;

public class Visuals {
    private static final DustParticleEffect ICE = new DustParticleEffect(new Vector3f(0.55f, 0.85f, 1f), 0.8f);
    private static final DustParticleEffect GOLD = new DustParticleEffect(new Vector3f(1f, 0.85f, 0.2f), 0.7f);
    private static boolean wasOnGround = true;
    private static int age;

    public static void tick(MinecraftClient mc) {
        age++;
        double x = mc.player.getX(), y = mc.player.getY(), z = mc.player.getZ();
        double dx = x - mc.player.prevX, dz = z - mc.player.prevZ;
        if (dx * dx + dz * dz > 0.0004) {
            if (Module.SNOW_TRAIL.enabled) trail(mc, ParticleTypes.SNOWFLAKE, 4);
            if (Module.STAR_TRAIL.enabled) trail(mc, ParticleTypes.END_ROD, 2);
            if (Module.HEART_TRAIL.enabled && age % 3 == 0) trail(mc, ParticleTypes.HEART, 1);
            if (Module.FLAME_TRAIL.enabled) trail(mc, ParticleTypes.FLAME, 3);
            if (Module.SOUL_TRAIL.enabled) trail(mc, ParticleTypes.SOUL_FIRE_FLAME, 3);
            if (Module.PETAL_TRAIL.enabled) trail(mc, ParticleTypes.CHERRY_LEAVES, 3);
            if (Module.NOTE_TRAIL.enabled && age % 3 == 0) trail(mc, ParticleTypes.NOTE, 1);
        }
        if (Module.HALO.enabled) ring(mc, GOLD, 0.35, 2.15, 14);
        if (Module.CHINA_HAT.enabled) {
            for (int i = 0; i < 4; i++) ring(mc, ICE, 0.65 - i * 0.18, 1.9 + i * 0.1, 18 - i * 4);
        }
        if (Module.AURA.enabled) {
            for (int i = 0; i < 3; i++) {
                double a = age * 0.3 + i * Math.PI * 2 / 3;
                add(mc, ICE, x + Math.cos(a) * 0.8, y + 1 + Math.sin(age * 0.15 + i) * 0.8, z + Math.sin(a) * 0.8, 0);
            }
        }
        if (Module.ENCHANT.enabled) trail(mc, ParticleTypes.ENCHANT, 3);
        if (Module.WINGS.enabled && age % 2 == 0) {
            double yaw = Math.toRadians(mc.player.bodyYaw);
            double flap = 0.25 + Math.sin(age * 0.2) * 0.15;
            for (int side = -1; side <= 1; side += 2) {
                for (int i = 1; i <= 8; i++) {
                    double out = i * 0.14 * side;
                    double back = 0.3 + i * 0.14 * flap;
                    double top = 1.3 + Math.sin(i / 8.0 * Math.PI) * 0.6;
                    double px = x - Math.cos(yaw) * out + Math.sin(yaw) * back;
                    double pz = z - Math.sin(yaw) * out - Math.cos(yaw) * back;
                    add(mc, ICE, px, y + top, pz, 0);
                    add(mc, ICE, px, y + top - 0.6 + i * 0.05, pz, 0);
                }
            }
        }
        boolean onGround = mc.player.isOnGround();
        if (Module.JUMP_RING.enabled && wasOnGround && !onGround && mc.player.getVelocity().y > 0) {
            ring(mc, ParticleTypes.SNOWFLAKE, 0.9, 0.1, 32);
        }
        wasOnGround = onGround;

        if (Module.NIGHT.enabled) mc.world.setTimeOfDay(18000);
        else if (Module.SUNSET.enabled) mc.world.setTimeOfDay(12500);
        if (Module.CLEAR.enabled) mc.world.setRainGradient(0);
    }

    public static void overlay(DrawContext ctx) {
        MinecraftClient mc = MinecraftClient.getInstance();
        int w = ctx.getScaledWindowWidth(), h = ctx.getScaledWindowHeight();
        if (Module.FROST.enabled) {
            for (int i = 0; i < 24; i++) {
                int color = ((70 - i * 70 / 24) << 24) | 0xBFEAFF;
                ctx.fill(i, i, w - i, i + 1, color);
                ctx.fill(i, h - i - 1, w - i, h - i, color);
                ctx.fill(i, i + 1, i + 1, h - i - 1, color);
                ctx.fill(w - i - 1, i + 1, w - i, h - i - 1, color);
            }
        }
        if (Module.SCREEN_SNOW.enabled) snow(ctx, w, h, 80);
        if (Module.DAMAGE_TINT.enabled && mc.player.hurtTime > 0) {
            ctx.fill(0, 0, w, h, (mc.player.hurtTime * 8 << 24) | 0xFF0000);
        }
        if (Module.CROSSHAIR.enabled) {
            int cx = w / 2, cy = h / 2, c = 0xFF55DDFF;
            ctx.fill(cx - 8, cy, cx - 3, cy + 1, c);
            ctx.fill(cx + 4, cy, cx + 9, cy + 1, c);
            ctx.fill(cx, cy - 8, cx + 1, cy - 3, c);
            ctx.fill(cx, cy + 4, cx + 1, cy + 9, c);
        }
    }

    static void snow(DrawContext ctx, int w, int h, int count) {
        long time = System.currentTimeMillis();
        for (int i = 0; i < count; i++) {
            int x = (int) ((i * 97 + Math.sin(time / 900.0 + i) * 8 + w) % w);
            int y = (int) ((i * 53 + time / (25 + i % 20)) % h);
            int size = i % 7 == 0 ? 2 : 1;
            ctx.fill(x, y, x + size, y + size, 0xB0FFFFFF);
        }
    }

    private static void add(MinecraftClient mc, ParticleEffect type, double x, double y, double z, double vy) {
        // true = pokazuj także przy minimalnych cząsteczkach w ustawieniach
        mc.world.addParticle(type, true, x, y, z, 0, vy, 0);
    }

    private static void trail(MinecraftClient mc, ParticleEffect type, int count) {
        for (int i = 0; i < count; i++) {
            add(mc, type, mc.player.getX() + (Math.random() - 0.5) * 0.8, mc.player.getY() + 0.1 + Math.random() * 0.5,
                    mc.player.getZ() + (Math.random() - 0.5) * 0.8, 0.01);
        }
    }

    private static void ring(MinecraftClient mc, ParticleEffect type, double radius, double height, int points) {
        for (int i = 0; i < points; i++) {
            double a = Math.PI * 2 * i / points + age * 0.1;
            add(mc, type, mc.player.getX() + Math.cos(a) * radius, mc.player.getY() + height,
                    mc.player.getZ() + Math.sin(a) * radius, 0);
        }
    }
}
