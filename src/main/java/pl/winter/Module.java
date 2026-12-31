package pl.winter;

import net.minecraft.item.Item;
import net.minecraft.item.Items;

public enum Module {
    HUD(Cat.HUD, Items.SNOWBALL, "Pasek Winter", "Winter Bar", true),
    FPS(Cat.HUD, Items.REDSTONE, "FPS", "FPS", false),
    FPS_SPOOF(Cat.HUD, Items.GLOWSTONE_DUST, "FPS Spoofer", "FPS Spoofer", false),
    PING(Cat.HUD, Items.ENDER_PEARL, "Ping", "Ping", false),
    CPS(Cat.HUD, Items.STONE_BUTTON, "CPS", "CPS", false),
    MOUSE(Cat.HUD, Items.LEVER, "Klawisze", "Keystrokes", false),
    MEMORY(Cat.HUD, Items.BOOK, "Pamięć", "Memory", false),
    CLOCK(Cat.HUD, Items.CLOCK, "Zegar", "Clock", false),
    DAY(Cat.HUD, Items.SUNFLOWER, "Licznik dni", "Day Counter", false),
    COORDS(Cat.HUD, Items.MAP, "Kordy", "Coordinates", false),
    CONVERTER(Cat.HUD, Items.OBSIDIAN, "Kordy Nether", "Coord Convert", false),
    DIRECTION(Cat.HUD, Items.COMPASS, "Kierunek", "Direction HUD", false),
    ARMOR(Cat.HUD, Items.DIAMOND_CHESTPLATE, "Stan zbroi", "Armor Status", false),
    BLOCK_INFO(Cat.HUD, Items.GRASS_BLOCK, "Info o bloku", "Block Info", false),
    BOW(Cat.HUD, Items.BOW, "Naciąg łuku", "Bow Charge", false),
    COMBO(Cat.HUD, Items.IRON_SWORD, "Licznik combo", "Combo Counter", false),
    PACKS(Cat.HUD, Items.PAINTING, "Paczki", "Pack Display", false),
    HEIGHT(Cat.HUD, Items.LADDER, "Limit wysokości", "Height Limit", false),

    SPRINT(Cat.GAME, Items.LEATHER_BOOTS, "Auto sprint", "Toggle Sprint", false),
    FULLBRIGHT(Cat.GAME, Items.TORCH, "Jasność", "FullBright", false),
    FOV(Cat.GAME, Items.SPYGLASS, "Szerokie FOV", "Fov Changer", false),
    HITBOXES(Cat.GAME, Items.ARMOR_STAND, "Hitboxy", "Hitboxes", false),
    CHUNKS(Cat.GAME, Items.IRON_BARS, "Granice chunków", "Chunk Borders", false),
    HURT_CAM(Cat.GAME, Items.ROTTEN_FLESH, "Bez trzęsienia", "No Hurt Cam", false),
    MENU_BLUR(Cat.GAME, Items.GLASS, "Rozmycie menu", "Menu Blur", true),

    HIT_SOUND(Cat.VISUAL, Items.NOTE_BLOCK, "Dźwięk trafień", "Hit Sound", false),
    HIT_PARTICLES(Cat.VISUAL, Items.BLAZE_POWDER, "Cząsteczki ciosu", "Hit Particles", false),
    SNOW_TRAIL(Cat.VISUAL, Items.SNOW_BLOCK, "Śnieżny ślad", "Snow Trail", true),
    STAR_TRAIL(Cat.VISUAL, Items.END_ROD, "Gwiezdny ślad", "Star Trail", false),
    HEART_TRAIL(Cat.VISUAL, Items.POPPY, "Ślad serc", "Heart Trail", false),
    FLAME_TRAIL(Cat.VISUAL, Items.FLINT_AND_STEEL, "Ognisty ślad", "Flame Trail", false),
    HALO(Cat.VISUAL, Items.GOLD_INGOT, "Aureola", "Halo", false),
    JUMP_RING(Cat.VISUAL, Items.SLIME_BALL, "Krąg skoku", "Jump Ring", false);

    public enum Cat { ALL, HUD, GAME, VISUAL }

    public final Cat cat;
    public final Item icon;
    public final String pl, en;
    public boolean enabled;
    public int key = -1;
    private boolean wasDown;

    Module(Cat cat, Item icon, String pl, String en, boolean enabled) {
        this.cat = cat;
        this.icon = icon;
        this.pl = pl;
        this.en = en;
        this.enabled = enabled;
    }

    public String label() { return WinterClient.polish ? pl : en; }

    boolean justPressed(boolean down) {
        boolean result = down && !wasDown;
        wasDown = down;
        return result;
    }
}
