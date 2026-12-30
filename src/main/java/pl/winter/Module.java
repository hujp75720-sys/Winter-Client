package pl.winter;

public enum Module {
    HUD("❄", "Pasek HUD", "HUD bar", true),
    CPS("◎", "CPS", "CPS", false),
    COORDS("⌖", "Kordy", "Coordinates", false),
    DIRECTION("➤", "Kierunek", "Direction", false),
    SPRINT("»", "Auto sprint", "Toggle sprint", false),
    FULLBRIGHT("☀", "Jasność", "FullBright", false),
    SNOW_TRAIL("❅", "Śnieżny ślad", "Snow trail", true),
    STAR_TRAIL("✦", "Gwiezdny ślad", "Star trail", false),
    HEART_TRAIL("❤", "Ślad serc", "Heart trail", false),
    FLAME_TRAIL("♨", "Ognisty ślad", "Flame trail", false),
    HALO("○", "Aureola", "Halo", false),
    JUMP_RING("◉", "Krąg skoku", "Jump ring", false);

    public final String icon, pl, en;
    public boolean enabled;
    public int key = -1;
    private boolean wasDown;

    Module(String icon, String pl, String en, boolean enabled) {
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
