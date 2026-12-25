package ruby.bamboo.item;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import ruby.bamboo.core.init.BambooEntities;
import ruby.bamboo.entity.KakezikuEntity;
import ruby.bamboo.entity.KakezikuMotive;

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
            KakezikuMotive[] motives = KakezikuMotive.values();
            KakezikuMotive picked = motives[level.getRandom().nextInt(motives.length)];
            KakezikuEntity entity = new KakezikuEntity(BambooEntities.KAKEZIKU.get(), level, pos, face, picked);
            entity.playPlacementSound();
            level.addFreshEntity(entity);
            if (player == null || !player.getAbilities().instabuild) {
                context.getItemInHand().shrink(1);
            }
        }
        return InteractionResult.SUCCESS;
    }
}
