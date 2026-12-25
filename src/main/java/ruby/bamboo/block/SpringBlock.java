package ruby.bamboo.block;

import net.minecraft.core.BlockPos;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.DyeItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.phys.BlockHitResult;

public class SpringBlock extends Block {
    public static final EnumProperty<SpringColor> COLOR = EnumProperty.create("color", SpringColor.class);

    public SpringBlock(BlockBehaviour.Properties props) {
        super(props);
        this.registerDefaultState(this.stateDefinition.any().setValue(COLOR, SpringColor.DEFAULT));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        super.createBlockStateDefinition(builder);
        builder.add(COLOR);
    }

    @Override
    protected InteractionResult useItemOn(ItemStack held, BlockState state, Level level, BlockPos pos,
            Player player, InteractionHand hand, BlockHitResult hit) {
        if (held.getItem() instanceof DyeItem dye) {
            if (!level.isClientSide()) {
                DyeColor dc = held.get(DataComponents.DYE);
                if (dc == null) {
                    return InteractionResult.SUCCESS;
                }
                SpringColor mapped = SpringColor.DEFAULT;
                for (SpringColor sc : SpringColor.values()) {
                    if (sc.getSerializedName().equals(dc.getSerializedName())) {
                        mapped = sc;
                        break;
                    }
                }
                level.setBlock(pos, state.setValue(COLOR, mapped), 3);
                if (!player.getAbilities().instabuild) {
                    held.shrink(1);
                }
                level.playSound(null, pos, SoundEvents.DYE_USE, SoundSource.BLOCKS, 0.8F, 1.0F);
            }
            return InteractionResult.SUCCESS;
        }
        return InteractionResult.TRY_WITH_EMPTY_HAND;
    }

    @Override
    public void animateTick(BlockState state, Level level, BlockPos pos, RandomSource rand) {
        if (rand.nextInt(3) == 0) {
            double x = pos.getX() + 0.2D + rand.nextDouble() * 0.6D;
            double y = pos.getY() + 1.05D;
            double z = pos.getZ() + 0.2D + rand.nextDouble() * 0.6D;
            level.addParticle(ParticleTypes.CLOUD, x, y, z, 0.0D, 0.05D, 0.0D);
        }
    }
}
