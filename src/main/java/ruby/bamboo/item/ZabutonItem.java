package ruby.bamboo.item;

import net.minecraft.core.BlockPos;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import ruby.bamboo.entity.ZabutonColor;
import ruby.bamboo.entity.ZabutonEntity;

public class ZabutonItem extends Item {
    private final ZabutonColor color;

    public ZabutonItem(ZabutonColor color, Item.Properties properties) {
        super(properties);
        this.color = color;
    }

    public ZabutonColor getColor() {
        return color;
    }

    @Override
    public InteractionResult useOn(UseOnContext context) {
        Level level = context.getLevel();
        if (!level.isClientSide()) {
            BlockPos pos = context.getClickedPos().relative(context.getClickedFace());
            ZabutonEntity entity = new ZabutonEntity(level, pos.getX() + 0.5D, pos.getY() + 0.05D, pos.getZ() + 0.5D, color);
            level.addFreshEntity(entity);
            Player p = context.getPlayer();
            if (p == null || !p.getAbilities().instabuild) {
                context.getItemInHand().shrink(1);
            }
        }
        return InteractionResult.SUCCESS;
    }
}
