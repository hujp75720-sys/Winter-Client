package pl.winter;

import net.minecraft.util.Identifier;

public enum Module {
    HUD(Cat.HUD, "snowflake", "Pasek Winter", "Winter Bar", true),
    FPS(Cat.HUD, "gauge", "FPS", "FPS", false),
    FPS_SPOOF(Cat.HUD, "rocket", "FPS Spoofer", "FPS Spoofer", false),
    PING(Cat.HUD, "wifi", "Ping", "Ping", false),
    CPS(Cat.HUD, "mouse-pointer-click", "CPS", "CPS", false),
    MOUSE(Cat.HUD, "keyboard", "Klawisze", "Keystrokes", false),
    MEMORY(Cat.HUD, "memory-stick", "Pamięć", "Memory", false),
    CLOCK(Cat.HUD, "clock", "Zegar", "Clock", false),
    DAY(Cat.HUD, "calendar-days", "Licznik dni", "Day Counter", false),
    SESSION(Cat.HUD, "timer", "Czas gry", "Play Time", false),
    COORDS(Cat.HUD, "map-pin", "Kordy", "Coordinates", false),
    CONVERTER(Cat.HUD, "arrow-left-right", "Kordy Nether", "Coord Convert", false),
    DIRECTION(Cat.HUD, "compass", "Kierunek", "Direction HUD", false),
    SPEED(Cat.HUD, "zap", "Prędkość", "Speed", false),
    ARMOR(Cat.HUD, "shield", "Stan zbroi", "Armor Status", false),
    EFFECTS(Cat.HUD, "flask-conical", "Efekty", "Potion Effects", false),
    FOOD(Cat.HUD, "utensils", "Jedzenie", "Food", false),
    TARGET(Cat.HUD, "user-round-search", "Info o celu", "Target HUD", false),
    REACH(Cat.HUD, "ruler", "Zasięg ciosu", "Reach", false),
    BLOCK_INFO(Cat.HUD, "box", "Info o bloku", "Block Info", false),
    BOW(Cat.HUD, "target", "Naciąg łuku", "Bow Charge", false),
    COMBO(Cat.HUD, "swords", "Licznik combo", "Combo Counter", false),
    PACKS(Cat.HUD, "package", "Paczki", "Pack Display", false),
    HEIGHT(Cat.HUD, "arrow-up-to-line", "Limit wysokości", "Height Limit", false),
    SERVER(Cat.HUD, "server", "Adres serwera", "Server IP", false),
    SPRINT(Cat.GAME, "footprints", "Auto sprint", "Toggle Sprint", false),
    FULLBRIGHT(Cat.GAME, "sun", "Jasność", "FullBright", false),
    ZOOM(Cat.GAME, "zoom-in", "Zoom (C)", "Zoom (C)", true),
    FOV(Cat.GAME, "scan-eye", "Szerokie FOV", "Fov Changer", false),
    HITBOXES(Cat.GAME, "scan", "Hitboxy", "Hitboxes", false),
    CHUNKS(Cat.GAME, "grid-3x3", "Granice chunków", "Chunk Borders", false),
    HURT_CAM(Cat.GAME, "shield-off", "Bez trzęsienia", "No Hurt Cam", false),
    MENU_BLUR(Cat.GAME, "droplet", "Rozmycie menu", "Menu Blur", true),
    CROSSHAIR(Cat.VISUAL, "crosshair", "Celownik", "Crosshair", false),
    FROST(Cat.VISUAL, "thermometer-snowflake", "Mróz na ekranie", "Frost Overlay", false),
    SCREEN_SNOW(Cat.VISUAL, "cloud-snow", "Śnieg na ekranie", "Screen Snow", false),
    DAMAGE_TINT(Cat.VISUAL, "heart-crack", "Czerwień obrażeń", "Damage Tint", false),
    NIGHT(Cat.VISUAL, "moon", "Nocne niebo", "Night Sky", false),
    SUNSET(Cat.VISUAL, "sunset", "Zachód słońca", "Sunset", false),
    CLEAR(Cat.VISUAL, "cloud-off", "Bez deszczu", "No Rain", false),
    HIT_SOUND(Cat.VISUAL, "volume-2", "Dźwięk trafień", "Hit Sound", false),
    HIT_PARTICLES(Cat.VISUAL, "sparkles", "Cząsteczki ciosu", "Hit Particles", false),
    SNOW_TRAIL(Cat.VISUAL, "snowflake", "Śnieżny ślad", "Snow Trail", true),
    STAR_TRAIL(Cat.VISUAL, "star", "Gwiezdny ślad", "Star Trail", false),
    HEART_TRAIL(Cat.VISUAL, "heart", "Ślad serc", "Heart Trail", false),
    FLAME_TRAIL(Cat.VISUAL, "flame", "Ognisty ślad", "Flame Trail", false),
    SOUL_TRAIL(Cat.VISUAL, "ghost", "Ślad dusz", "Soul Trail", false),
    PETAL_TRAIL(Cat.VISUAL, "flower-2", "Płatki wiśni", "Cherry Petals", false),
    NOTE_TRAIL(Cat.VISUAL, "music", "Ślad nutek", "Note Trail", false),
    HALO(Cat.VISUAL, "circle-dashed", "Aureola", "Halo", false),
    CHINA_HAT(Cat.VISUAL, "triangle", "Stożek", "China Hat", false),
    WINGS(Cat.VISUAL, "bird", "Skrzydła", "Wings", false),
    AURA(Cat.VISUAL, "orbit", "Aura", "Aura", false),
    ENCHANT(Cat.VISUAL, "wand-sparkles", "Magiczna aura", "Enchant Aura", false),
    JUMP_RING(Cat.VISUAL, "circle-dot", "Krąg skoku", "Jump Ring", false);

    public enum Cat { ALL, HUD, GAME, VISUAL }

    public final Cat cat;
    public final Identifier icon;
    public final String pl, en;
    public boolean enabled;
    public int key = -1;
    private boolean wasDown;

    Module(Cat cat, String icon, String pl, String en, boolean enabled) {
        this.cat = cat;
        this.icon = new Identifier("winterclient", "textures/icons/" + icon.replace('-', '_') + ".png");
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
