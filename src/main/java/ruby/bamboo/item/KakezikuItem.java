package ruby.bamboo.item;

import net.minecraft.stats.Stats;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import ruby.bamboo.entity.KakezikuEntity;

public class KakezikuItem extends Item {
    public KakezikuItem(Item.Properties properties) {
        super(properties);
    }

    @Override
    public InteractionResult useOn(UseOnContext context) {
        Direction face = context.getClickedFace();
        if (face.getAxis().isVertical()) {
            return InteractionResult.FAIL;
        }
        Level level = context.getLevel();
        Player player = context.getPlayer();
        BlockPos pos = context.getClickedPos().relative(face);
        if (player != null && !player.mayUseItemAt(pos, face, context.getItemInHand())) {
            return InteractionResult.FAIL;
        }
        if (!level.isClientSide()) {
            KakezikuEntity entity = KakezikuEntity.create(level, context.getClickedPos(), face).orElse(null);
            if (entity == null) {
                return InteractionResult.CONSUME;
            }
            entity.playPlacementSound();
            level.addFreshEntity(entity);
            context.getItemInHand().consume(1, player);
            if (player != null) {
                player.awardStat(Stats.ITEM_USED.get(this));
            }
        }
        return InteractionResult.SUCCESS;
    }
}
