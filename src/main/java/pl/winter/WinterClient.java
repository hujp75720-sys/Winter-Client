package pl.winter;

import com.google.gson.Gson;
import com.google.gson.JsonObject;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientLifecycleEvents;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback;
import net.fabricmc.loader.api.FabricLoader;
import net.fabricmc.fabric.api.event.player.AttackEntityCallback;
import net.minecraft.client.MinecraftClient;
import net.minecraft.sound.SoundEvents;
import net.minecraft.util.ActionResult;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.particle.ParticleEffect;
import net.minecraft.particle.ParticleTypes;
import org.lwjgl.glfw.GLFW;

import java.nio.file.Files;
import java.nio.file.Path;

public class WinterClient implements ClientModInitializer {
    public static boolean polish = true;
    public static KeyBinding menuKey, emoteKey;
    public static int combo;
    private long lastHit;
    private Integer oldFov;
    private boolean hitboxes, chunks;
    private boolean sprinting, bright, wasOnGround = true;
    private int age;

    @Override
    public void onInitializeClient() {
        load();
        DiscordManager.start();
        ClientLifecycleEvents.CLIENT_STOPPING.register(mc -> DiscordManager.stop());
        menuKey = KeyBindingHelper.registerKeyBinding(new KeyBinding(
                "Winter Client Menu", InputUtil.Type.KEYSYM, GLFW.GLFW_KEY_RIGHT_SHIFT, "Winter Client"));
        emoteKey = KeyBindingHelper.registerKeyBinding(new KeyBinding(
                "Winter Client Emotes", InputUtil.Type.KEYSYM, GLFW.GLFW_KEY_B, "Winter Client"));
        AttackEntityCallback.EVENT.register((player, world, hand, entity, hit) -> {
            if (!world.isClient) return ActionResult.PASS;
            combo++;
            lastHit = System.currentTimeMillis();
            if (Module.HIT_SOUND.enabled) player.playSound(SoundEvents.ENTITY_EXPERIENCE_ORB_PICKUP, 0.5f, 1.6f);
            if (Module.HIT_PARTICLES.enabled) {
                for (int i = 0; i < 12; i++) {
                    world.addParticle(ParticleTypes.SNOWFLAKE, entity.getX(), entity.getBodyY(0.6), entity.getZ(),
                            (Math.random() - 0.5) * 0.3, Math.random() * 0.2, (Math.random() - 0.5) * 0.3);
                }
            }
            return ActionResult.PASS;
        });
        HudRenderCallback.EVENT.register((context, tickDelta) -> Hud.render(context));
        ClientTickEvents.END_CLIENT_TICK.register(this::tick);
    }

    private void tick(MinecraftClient mc) {
        while (menuKey.wasPressed()) {
            if (mc.currentScreen == null) mc.setScreen(new MenuScreen());
        }
        while (emoteKey.wasPressed()) {
            if (mc.currentScreen == null && mc.player != null) mc.setScreen(new EmoteScreen());
        }
        long window = mc.getWindow().getHandle();
        for (Module m : Module.values()) {
            boolean down = m.key > 0 && InputUtil.isKeyPressed(window, m.key);
            if (m.justPressed(down) && mc.currentScreen == null) {
                m.enabled = !m.enabled;
                save();
            }
        }
        if (mc.player == null || mc.world == null) return;
        age++;
        Emote.tick(mc);
        if (mc.player.hurtTime > 0 || System.currentTimeMillis() - lastHit > 3000) combo = 0;

        if (Module.FOV.enabled && oldFov == null) {
            oldFov = mc.options.getFov().getValue();
            mc.options.getFov().setValue(110);
        } else if (!Module.FOV.enabled && oldFov != null) {
            mc.options.getFov().setValue(oldFov);
            oldFov = null;
        }
        if (Module.HITBOXES.enabled != hitboxes) {
            hitboxes = Module.HITBOXES.enabled;
            mc.getEntityRenderDispatcher().setRenderHitboxes(hitboxes);
        }
        if (Module.CHUNKS.enabled != chunks) {
            chunks = mc.debugRenderer.toggleShowChunkBorder();
        }

        if (Module.SPRINT.enabled) {
            mc.options.sprintKey.setPressed(true);
            sprinting = true;
        } else if (sprinting) {
            mc.options.sprintKey.setPressed(false);
            sprinting = false;
        }

        if (Module.FULLBRIGHT.enabled) {
            mc.player.addStatusEffect(new StatusEffectInstance(StatusEffects.NIGHT_VISION, 400, 0, false, false, false));
            bright = true;
        } else if (bright) {
            mc.player.removeStatusEffect(StatusEffects.NIGHT_VISION);
            bright = false;
        }

        double dx = mc.player.getX() - mc.player.prevX;
        double dz = mc.player.getZ() - mc.player.prevZ;
        if (dx * dx + dz * dz > 0.001) {
            if (Module.SNOW_TRAIL.enabled) trail(mc, ParticleTypes.SNOWFLAKE);
            if (Module.STAR_TRAIL.enabled) trail(mc, ParticleTypes.END_ROD);
            if (Module.HEART_TRAIL.enabled && age % 4 == 0) trail(mc, ParticleTypes.HEART);
            if (Module.FLAME_TRAIL.enabled) trail(mc, ParticleTypes.FLAME);
        }
        if (Module.HALO.enabled && age % 2 == 0) ring(mc, ParticleTypes.END_ROD, 0.4, 2.25, 6);

        boolean onGround = mc.player.isOnGround();
        if (Module.JUMP_RING.enabled && wasOnGround && !onGround && mc.player.getVelocity().y > 0) {
            ring(mc, ParticleTypes.SNOWFLAKE, 0.8, 0.1, 24);
        }
        wasOnGround = onGround;
    }

    private void trail(MinecraftClient mc, ParticleEffect type) {
        double ox = (Math.random() - 0.5) * 0.5, oz = (Math.random() - 0.5) * 0.5;
        mc.world.addParticle(type, mc.player.getX() + ox, mc.player.getY() + 0.15, mc.player.getZ() + oz, 0, 0.01, 0);
    }

    private void ring(MinecraftClient mc, ParticleEffect type, double radius, double height, int points) {
        for (int i = 0; i < points; i++) {
            double a = Math.PI * 2 * i / points + age * 0.1;
            mc.world.addParticle(type, mc.player.getX() + Math.cos(a) * radius, mc.player.getY() + height,
                    mc.player.getZ() + Math.sin(a) * radius, 0, 0, 0);
        }
    }

    private static Path file() { return FabricLoader.getInstance().getConfigDir().resolve("winterclient.json"); }

    public static void save() {
        JsonObject json = new JsonObject();
        json.addProperty("polish", polish);
        for (Module m : Module.values()) {
            json.addProperty(m.name(), m.enabled);
            json.addProperty(m.name() + "_key", m.key);
        }
        try {
            Files.writeString(file(), new Gson().toJson(json));
        } catch (Exception e) {
            System.err.println("Winter Client: nie zapisano configu: " + e);
        }
    }

    private static void load() {
        if (!Files.exists(file())) return;
        try {
            JsonObject json = new Gson().fromJson(Files.readString(file()), JsonObject.class);
            if (json.has("polish")) polish = json.get("polish").getAsBoolean();
            for (Module m : Module.values()) {
                if (json.has(m.name())) m.enabled = json.get(m.name()).getAsBoolean();
                if (json.has(m.name() + "_key")) m.key = json.get(m.name() + "_key").getAsInt();
            }
        } catch (Exception e) {
            System.err.println("Winter Client: błąd configu: " + e);
        }
    }
}
