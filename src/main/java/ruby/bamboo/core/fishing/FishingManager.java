package ruby.bamboo.core.fishing;

import net.minecraft.util.RandomSource;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import ruby.bamboo.core.init.BambooItems;

public final class FishingManager {
    private FishingManager() {
    }

    public static ItemStack rollCatch(RandomSource random, int bonusPower) {
        int roll = random.nextInt(100);
        int treasureChance = Math.min(25, 5 + bonusPower * 2);
        if (roll < treasureChance) {
            return switch (random.nextInt(5)) {
                case 0 -> new ItemStack(BambooItems.GACHA_COIN.get(), 1);
                case 1 -> new ItemStack(BambooItems.SAKURA_GEM.get(), 1);
                case 2 -> new ItemStack(BambooItems.MAPLE_GEM.get(), 1);
                case 3 -> new ItemStack(BambooItems.GINKGO_GEM.get(), 1);
                default -> new ItemStack(Items.NAME_TAG, 1);
            };
        }
        int fishRoll = random.nextInt(100);
        if (fishRoll < 42) {
            return new ItemStack(Items.COD);
        }
        if (fishRoll < 70) {
            return new ItemStack(Items.SALMON);
        }
        if (fishRoll < 83) {
            return new ItemStack(Items.TROPICAL_FISH);
        }
        if (fishRoll < 90) {
            return new ItemStack(Items.PUFFERFISH);
        }
        return new ItemStack(BambooItems.SEAWEED.get());
    }
}
