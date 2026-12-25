package ruby.bamboo.gacha;

public enum GachaRarity {
    COMMON("common", 0xFFFFFF),
    RARE("rare", 0x55AAFF),
    SUPER_RARE("super_rare", 0xFFAA00);

    public final String id;
    public final int color;

    GachaRarity(String id, int color) {
        this.id = id;
        this.color = color;
    }
}
