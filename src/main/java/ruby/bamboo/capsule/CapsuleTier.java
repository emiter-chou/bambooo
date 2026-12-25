package ruby.bamboo.capsule;

public enum CapsuleTier {
    N("capsule_ball", 0.0F, 0xDDDDDD),
    R("capsule_ball_r", 0.05F, 0x55AAFF),
    SR("capsule_ball_sr", 0.10F, 0xFFCC33),
    UR("capsule_ball_ur", 1.00F, 0xFF55FF);

    public final String registryName;
    public final float bonusChance;
    public final int color;

    CapsuleTier(String registryName, float bonusChance, int color) {
        this.registryName = registryName;
        this.bonusChance = bonusChance;
        this.color = color;
    }

    public static CapsuleTier byOrdinal(int ord) {
        CapsuleTier[] vals = values();
        return (ord < 0 || ord >= vals.length) ? N : vals[ord];
    }
}
