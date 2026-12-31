package pl.winter;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.option.Perspective;

public enum Emote {
    WAVE("Machanie", "Wave"),
    LOSER("Weź L", "Take the L"),
    DAB("Dab", "Dab"),
    TPOSE("T-Pose", "T-Pose"),
    ZOMBIE("Zombie", "Zombie"),
    CLAP("Klaskanie", "Clap"),
    CHEER("Radość", "Cheer"),
    DANCE("Taniec", "Dance");

    public final String pl, en;
    public static Emote active;
    private static long started;
    private static Perspective before;

    Emote(String pl, String en) {
        this.pl = pl;
        this.en = en;
    }

    public static void play(Emote emote) {
        MinecraftClient mc = MinecraftClient.getInstance();
        if (active == null) before = mc.options.getPerspective();
        active = emote;
        started = System.currentTimeMillis();
        mc.options.setPerspective(Perspective.THIRD_PERSON_FRONT);
    }

    public static float time() { return (System.currentTimeMillis() - started) / 1000f; }

    public static void tick(MinecraftClient mc) {
        if (active == null) return;
        boolean moved = mc.options.forwardKey.isPressed() || mc.options.backKey.isPressed()
                || mc.options.leftKey.isPressed() || mc.options.rightKey.isPressed()
                || mc.options.jumpKey.isPressed() || mc.options.attackKey.isPressed();
        if (moved || time() > 6) {
            active = null;
            mc.options.setPerspective(before);
        }
    }
}
