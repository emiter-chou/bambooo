package ruby.bamboo.item;

import net.minecraft.world.food.FoodProperties;

public enum BambooFoods {
    MUGIMESI(0, "mugimesi", 3, 1.5f, 32),
    GYUMESI(1, "gyumesi", 10, 5.0f, 32),
    BUTAMESI(2, "butamesi", 12, 6.0f, 48),
    KINOKOMESI(3, "kinokomesi", 6, 3.0f, 32),
    BUTAKUSI(4, "butakusi", 10, 4.5f, 16),
    GYUKUSI(5, "gyukusi", 8, 3.5f, 8),
    TAKEMESI(6, "takemesi", 5, 5.0f, 32),
    TAMAKAKE(7, "tamakake", 5, 2.0f, 24),
    OYAKO(8, "oyako", 12, 6.0f, 64),
    TEKKA(9, "tekka", 7, 3.5f, 36),
    TORIKUSI(10, "torikusi", 9, 2.5f, 12),
    UMEONI(11, "umeoni", 4, 3.0f, 18),
    SAKEONI(12, "sakeoni", 7, 5.0f, 24),
    TUNAONI(13, "tunaoni", 8, 7.0f, 24),
    KINOONI(14, "kinooni", 5, 2.6f, 24),
    TAKEONI(15, "takeoni", 6, 6.0f, 24),
    WAKAMEONI(16, "wakameoni", 6, 5.0f, 24),
    DANANKO(17, "dananko", 7, 3.5f, 16),
    DANKINAKO(18, "dankinako", 7, 3.5f, 16),
    DANMITARASHI(19, "danmitarashi", 7, 3.5f, 16),
    DANSANSYOKU(20, "dansansyoku", 7, 5.5f, 16),
    DANZUNDA(21, "danzunda", 7, 4.5f, 16),
    MOCHI(22, "mochi", 6, 3.0f, 72),
    COOKEDMOCHI(23, "cookedmochi", 6, 5.0f, 36),
    OHAANKO(24, "ohaanko", 7, 4.0f, 36),
    OHAKINAKO(25, "ohakinako", 7, 4.0f, 36),
    OHAZUNDA(26, "ohazunda", 7, 4.0f, 36),
    NATTO(27, "natto", 2, 0.5f, 16),
    NATTOMESHI(28, "nattomeshi", 5, 2.5f, 16),
    TAMANATTOMESHI(29, "tamanattomeshi", 7, 5.5f, 16),
    SAKURAMOCHI(30, "sakuramochi", 7, 6.0f, 36),
    TAMAGYUMESHI(31, "tamagyumeshi", 11, 6.0f, 24),
    KATSUDON(32, "katsudon", 11, 6.0f, 24),
    SEKIHAN(33, "sekihan", 5, 4.0f, 36),
    ONISEKIHAN(34, "onisekihan", 7, 6.0f, 28),
    TOFU(35, "tofu", 1, 0.5f, 10),
    AGEDASHI(36, "agedashi", 3, 1.5f, 16),
    MEN(37, "men", 1, 0.5f, 32),
    UDON(38, "udon", 10, 3.0f, 64),
    SOBA(39, "soba", 12, 3.0f, 64),
    RAMEN(40, "ramen", 18, 8.0f, 128),
    PIZZA(41, "pizza", 10, 5.0f, 64),
    KAISENOYAKO(42, "kaisenoyako", 8, 4.0f, 36);

    public final int id;
    public final String texName;
    public final int hunger;
    public final float saturationMod;
    public final int duration;

    BambooFoods(int id, String texName, int hunger, float saturationMod, int duration) {
        this.id = id;
        this.texName = texName;
        this.hunger = hunger;
        this.saturationMod = saturationMod;
        this.duration = duration;
    }

    public String registryName() {
        return "bamboofood_" + texName;
    }

    public FoodProperties foodProperties() {
        return new FoodProperties.Builder()
                .nutrition(hunger)
                .saturationModifier(saturationMod)
                .build();
    }
}
