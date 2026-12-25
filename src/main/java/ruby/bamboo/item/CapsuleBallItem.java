package ruby.bamboo.item;

import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import ruby.bamboo.capsule.CapsuleTier;
import ruby.bamboo.entity.CapsuleBallEntity;

public class CapsuleBallItem extends Item {
    private final CapsuleTier tier;

    public CapsuleBallItem(CapsuleTier tier, Item.Properties properties) {
        super(properties.stacksTo(16));
        this.tier = tier;
    }

    public CapsuleTier getTier() {
        return tier;
    }

    @Override
    public InteractionResult use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        level.playSound(null, player.getX(), player.getY(), player.getZ(),
                SoundEvents.SNOWBALL_THROW, SoundSource.PLAYERS, 0.5F, 1.0F);
        if (!level.isClientSide()) {
            CapsuleBallEntity e = new CapsuleBallEntity(level, player, stack, tier);
            e.shootFromRotation(player, player.getXRot(), player.getYRot(), 0.0F, 1.5F, 1.0F);
            level.addFreshEntity(e);
        }
        if (!player.getAbilities().instabuild) {
            stack.shrink(1);
        }
        return InteractionResult.SUCCESS;
    }
}
