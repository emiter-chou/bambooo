package ruby.bamboo.block;

import net.minecraft.world.level.block.Block;
import org.jspecify.annotations.Nullable;
import ruby.bamboo.core.config.LeafColorConfig;
import ruby.bamboo.core.init.BambooBlocks;

/** 楓、銀杏、檜木的葉色。樹葉、葉地毯、落葉與物品圖示都從這裡取色。 */
public enum LeafColor {
    MAPLE(0xC80010, 0xB5452C),
    GINKGO(0xF5E600, 0xD9AE2E),
    HINOKI(0x3F9E55, 0x46693F);

    private final int original;
    private final int soft;

    LeafColor(int original, int soft) {
        this.original = original;
        this.soft = soft;
    }

    /** 依目前的顯示設定取色。 */
    public int rgb() {
        return this.rgb(LeafColorConfig.current());
    }

    public int rgb(LeafColorConfig.Style style) {
        return style == LeafColorConfig.Style.SOFT ? this.soft : this.original;
    }

    /** 樹葉或葉地毯所屬的樹種；其他方塊回傳 null。 */
    public static @Nullable LeafColor of(Block block) {
        if (block == BambooBlocks.MAPLE_LEAVE.get() || block == BambooBlocks.MAPLE_CARPET.get()) {
            return MAPLE;
        }
        if (block == BambooBlocks.GINKGO_LEAVE.get() || block == BambooBlocks.GINKGO_CARPET.get()) {
            return GINKGO;
        }
        if (block == BambooBlocks.HINOKI_LEAVE.get() || block == BambooBlocks.HINOKI_CARPET.get()) {
            return HINOKI;
        }
        return null;
    }
}
