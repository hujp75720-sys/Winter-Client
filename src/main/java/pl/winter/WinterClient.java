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
import net.minecraft.particle.ParticleTypes;
import org.lwjgl.glfw.GLFW;

import java.nio.file.Files;
import java.nio.file.Path;

public class WinterClient implements ClientModInitializer {
    public static boolean polish = true;
    public static KeyBinding menuKey, emoteKey;
    public static int combo;
    private long lastHit;
    private Integer oldFov, zoomFov;
    public static double reach;
    public static final long START = System.currentTimeMillis();
    private boolean hitboxes, chunks;
    private boolean sprinting, bright;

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
            reach = player.getEyePos().distanceTo(hit != null ? hit.getPos() : entity.getBoundingBox().getCenter());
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

        Visuals.tick(mc);

        boolean zoom = Module.ZOOM.enabled && mc.currentScreen == null
                && InputUtil.isKeyPressed(window, GLFW.GLFW_KEY_C);
        if (zoom && zoomFov == null) {
            zoomFov = mc.options.getFov().getValue();
            mc.options.getFov().setValue(30);
        } else if (!zoom && zoomFov != null) {
            mc.options.getFov().setValue(zoomFov);
            zoomFov = null;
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
