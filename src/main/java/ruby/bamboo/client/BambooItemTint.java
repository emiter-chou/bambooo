package ruby.bamboo.client;

import com.mojang.serialization.MapCodec;
import net.minecraft.client.color.item.ItemTintSource;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.core.component.DataComponents;
import net.minecraft.util.ARGB;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.BlockItemStateProperties;
import org.jspecify.annotations.Nullable;
import ruby.bamboo.block.LeafColor;
import ruby.bamboo.block.SakuraLeaveBlock;
import ruby.bamboo.capsule.CapsuleTier;
import ruby.bamboo.gacha.GachaCapsule;
import ruby.bamboo.item.CapsuleBallItem;
import ruby.bamboo.item.GachaCapsuleItem;

/** 依物品內容決定的圖示顏色：扭蛋膠囊、捕獲球（彩虹級會循環變色）、染色的櫻花葉，以及依設定變色的樹葉。 */
public record BambooItemTint() implements ItemTintSource {
    public static final MapCodec<BambooItemTint> MAP_CODEC = MapCodec.unit(new BambooItemTint());

    @Override
    public int calculate(ItemStack stack, @Nullable ClientLevel level, @Nullable LivingEntity owner) {
        if (stack.getItem() instanceof GachaCapsuleItem) {
            GachaCapsule capsule = GachaCapsuleItem.getCapsule(stack);
            return capsule == GachaCapsule.RAINBOW ? rainbow() : ARGB.opaque(capsule.tint);
        }
        if (stack.getItem() instanceof CapsuleBallItem ball) {
            return ball.getTier() == CapsuleTier.UR ? rainbow() : ARGB.opaque(ball.getTier().tint);
        }
        LeafColor leaf = stack.getItem() instanceof BlockItem item ? LeafColor.of(item.getBlock()) : null;
        if (leaf != null) {
            return ARGB.opaque(leaf.rgb());
        }
        var color = stack.getOrDefault(DataComponents.BLOCK_STATE, BlockItemStateProperties.EMPTY).get(SakuraLeaveBlock.COLOR);
        return color == null ? -1 : ARGB.opaque(color.color);
    }

    private static int rainbow() {
        return ARGB.opaque(net.minecraft.util.Mth.hsvToRgb(System.currentTimeMillis() % 3000L / 3000.0F, 0.85F, 1.0F));
    }

    @Override
    public MapCodec<BambooItemTint> type() {
        return MAP_CODEC;
    }
}
