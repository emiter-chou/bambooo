package ruby.bamboo.gacha;

import net.minecraft.util.RandomSource;

public enum GachaCapsule {
    RED("red", 60, 0xE23B3B, 90, 9, 1),
    BLUE("blue", 30, 0x3F8FF5, 70, 27, 3),
    YELLOW("yellow", 9, 0xF2C41E, 50, 45, 5),
    RAINBOW("rainbow", 1, -1, 30, 60, 10);

    public final String id;
    public final int machineWeight;
    public final int tint;
    public final int wCommon;
    public final int wRare;
    public final int wSuperRare;

    GachaCapsule(String id, int machineWeight, int tint, int wCommon, int wRare, int wSuperRare) {
        this.id = id;
        this.machineWeight = machineWeight;
        this.tint = tint;
        this.wCommon = wCommon;
        this.wRare = wRare;
        this.wSuperRare = wSuperRare;
    }

    public static GachaCapsule byId(String id) {
        if (id != null) {
            for (GachaCapsule c : values()) {
                if (c.id.equals(id)) {
                    return c;
                }
            }
        }
        return RED;
    }

    public static GachaCapsule rollCapsule(RandomSource random) {
        int total = 0;
        for (GachaCapsule c : values()) {
            total += c.machineWeight;
        }
        int t = random.nextInt(total);
        for (GachaCapsule c : values()) {
            t -= c.machineWeight;
            if (t < 0) {
                return c;
            }
        }
        return RED;
    }

    public GachaRarity rollContent(RandomSource random) {
        int total = this.wCommon + this.wRare + this.wSuperRare;
        int t = random.nextInt(total);
        if (t < this.wSuperRare) {
            return GachaRarity.SUPER_RARE;
        }
        if (t < this.wSuperRare + this.wRare) {
            return GachaRarity.RARE;
        }
        return GachaRarity.COMMON;
    }
}
