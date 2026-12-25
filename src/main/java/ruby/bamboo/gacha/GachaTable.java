package ruby.bamboo.gacha;

import net.minecraft.util.RandomSource;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import ruby.bamboo.core.init.BambooItems;
import ruby.bamboo.item.BambooFoods;

public final class GachaTable {
    private GachaTable() {
    }

    public static ItemStack rollReward(GachaRarity rarity, RandomSource random) {
        return switch (rarity) {
            case COMMON -> switch (random.nextInt(6)) {
                case 0 -> new ItemStack(BambooItems.SHURIKEN_STONE.get(), 8);
                case 1 -> new ItemStack(BambooItems.FISHING_BAIT.get(), 4);
                case 2 -> new ItemStack(BambooItems.FIRECRACKER_S.get(), 4);
                case 3 -> new ItemStack(BambooItems.BAMBOO_FOODS.get(BambooFoods.DANANKO.ordinal()).get(), 2);
                case 4 -> new ItemStack(BambooItems.BAMBOO_FOODS.get(BambooFoods.SAKURAMOCHI.ordinal()).get(), 2);
                default -> new ItemStack(Items.GOLD_INGOT, 3);
            };
            case RARE -> switch (random.nextInt(5)) {
                case 0 -> new ItemStack(BambooItems.SHURIKEN_IRON.get(), 8);
                case 1 -> new ItemStack(BambooItems.CAPSULE_BALL_R.get(), 2);
                case 2 -> new ItemStack(BambooItems.MAPLE_GEM.get(), 1);
                case 3 -> new ItemStack(BambooItems.GINKGO_GEM.get(), 1);
                default -> new ItemStack(BambooItems.BAMBOO_EXTRACT.get(), 2);
            };
            case SUPER_RARE -> switch (random.nextInt(4)) {
                case 0 -> new ItemStack(BambooItems.CAPSULE_BALL_UR.get(), 1);
                case 1 -> new ItemStack(BambooItems.SAKURA_GEM.get(), 2);
                case 2 -> new ItemStack(BambooItems.WISH_WAND.get(), 1);
                default -> new ItemStack(Items.DIAMOND, 4);
            };
        };
    }
}
