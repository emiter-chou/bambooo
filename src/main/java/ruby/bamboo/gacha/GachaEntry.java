package ruby.bamboo.gacha;

import ruby.bamboo.util.Regs;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.util.RandomSource;
import net.minecraft.world.item.ItemStack;

/**
 * 抽選テーブルの1エントリ。JSON: {@code {"id":"minecraft:stone","count":[8,16],"weight":10}}。
 * <p>
 * count は [min,max] または単数。解決失敗 (未登録ID) 時は null を返し、呼び出し側で代替する。
 */
public final class GachaEntry {
    public final Identifier id;
    public final int min;
    public final int max;
    public final int weight;

    public GachaEntry(Identifier id, int min, int max, int weight) {
        this.id = id;
        this.min = Math.max(1, min);
        this.max = Math.max(this.min, max);
        this.weight = Math.max(1, weight);
    }

    /** 個数を決めて ItemStack 化。ID不正なら null。 */
    public ItemStack roll(RandomSource random) {
        var item = Regs.get(BuiltInRegistries.ITEM, id);
        if (item == null) {
            return null;
        }
        int n = min >= max ? min : min + random.nextInt(max - min + 1);
        n = Math.min(n, item.getDefaultMaxStackSize());
        if (n <= 0) {
            return null;
        }
        return new ItemStack(item, n);
    }
}
