package ruby.bamboo.item;

import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.stats.Stats;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import ruby.bamboo.entity.FirecrackerEntity;

public class FirecrackerItem extends Item {
    public enum Type {
        S(0, 20, 2.0F, false, false),
        M(1, 80, 4.0F, true, false),
        L(2, 80, 5.0F, true, false),
        M_STICKY(3, 80, 4.0F, true, true),
        L_STICKY(4, 80, 5.0F, true, true);

        public final int id;
        public final int fuseTicks;
        public final float power;
        public final boolean breaksBlocks;
        public final boolean sticky;

        Type(int id, int fuseTicks, float power, boolean breaksBlocks, boolean sticky) {
            this.id = id;
            this.fuseTicks = fuseTicks;
            this.power = power;
            this.breaksBlocks = breaksBlocks;
            this.sticky = sticky;
        }

        public static Type fromId(int id) {
            for (Type t : values()) {
                if (t.id == id) {
                    return t;
                }
            }
            return S;
        }
    }

    private final Type type;

    public FirecrackerItem(Type type, Item.Properties properties) {
        super(properties);
        this.type = type;
    }

    public Type getType() {
        return type;
    }

    @Override
    public InteractionResult use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        level.playSound(null, player.getX(), player.getY(), player.getZ(),
                SoundEvents.SNOWBALL_THROW, SoundSource.PLAYERS, 0.5F, 0.6F);
        if (!level.isClientSide()) {
            FirecrackerEntity entity = new FirecrackerEntity(level, player, stack, type);
            entity.shootFromRotation(player, player.getXRot(), player.getYRot(), 0.0F, 1.5F, 1.0F);
            level.addFreshEntity(entity);
            level.playSound(null, player.getX(), player.getY(), player.getZ(),
                    SoundEvents.TNT_PRIMED, SoundSource.PLAYERS, 0.6F, 1.2F);
        }
        if (!player.getAbilities().instabuild) {
            stack.shrink(1);
        }
        player.awardStat(Stats.ITEM_USED.get(this));
        return InteractionResult.SUCCESS;
    }
}
