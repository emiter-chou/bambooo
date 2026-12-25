package ruby.bamboo.entity;

public enum ZabutonColor {
    BLACK("black", 0x312935),
    RED("red", 0xA61920),
    GREEN("green", 0x669259),
    BROWN("brown", 0x6B4B41),
    BLUE("blue", 0x2A405D),
    PURPLE("purple", 0x534362),
    CYAN("cyan", 0x77B7B7),
    LIGHT_GRAY("light_gray", 0x8B8B99),
    GRAY("gray", 0x3F3F46),
    PINK("pink", 0xE18F8F),
    LIME("lime", 0x8D9734),
    YELLOW("yellow", 0xD8C90E),
    LIGHT_BLUE("light_blue", 0x17728D),
    MAGENTA("magenta", 0xA15275),
    ORANGE("orange", 0xC8870E),
    WHITE("white", 0xFFFFFF);

    private final String registryName;
    public final int rgb;

    ZabutonColor(String registryName, int rgb) {
        this.registryName = registryName;
        this.rgb = rgb;
    }

    public String registryName() {
        return registryName;
    }

    public float redF() {
        return ((rgb >> 16) & 0xFF) / 255.0F;
    }

    public float greenF() {
        return ((rgb >> 8) & 0xFF) / 255.0F;
    }

    public float blueF() {
        return (rgb & 0xFF) / 255.0F;
    }

    public static ZabutonColor byOrdinal(int ordinal) {
        ZabutonColor[] values = values();
        if (ordinal < 0 || ordinal >= values.length) {
            return WHITE;
        }
        return values[ordinal];
    }
}
