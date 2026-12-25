package ruby.bamboo.block;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.Containers;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.phys.BlockHitResult;
import ruby.bamboo.block.entity.FlowerBedBlockEntity;

public class FlowerBedBlock extends BaseEntityBlock {
    public static final BooleanProperty ATTACHED = BlockStateProperties.ATTACHED;

    public FlowerBedBlock(BlockBehaviour.Properties props) {
        super(props);
        this.registerDefaultState(this.stateDefinition.any().setValue(ATTACHED, false));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        super.createBlockStateDefinition(builder);
        builder.add(ATTACHED);
    }

    @Override
    protected RenderShape getRenderShape(BlockState state) {
        return RenderShape.MODEL;
    }

    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new FlowerBedBlockEntity(pos, state);
    }

    @Override
    protected InteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos,
            Player player, InteractionHand hand, BlockHitResult hit) {
        if (!(level.getBlockEntity(pos) instanceof FlowerBedBlockEntity bed) || hit.getDirection() != Direction.UP) {
            return InteractionResult.TRY_WITH_EMPTY_HAND;
        }
        if (BambooPotBlock.isValidPlant(stack)) {
            if (level.isClientSide()) {
                return InteractionResult.SUCCESS;
            }
            float ox = Math.clamp((float) (hit.getLocation().x - pos.getX() - 0.5D), -0.42F, 0.42F);
            float oz = Math.clamp((float) (hit.getLocation().z - pos.getZ() - 0.5D), -0.42F, 0.42F);
            float scale = stack.is(Items.CACTUS) ? 0.30F : 0.62F;
            if (bed.addPlant(stack, ox, oz, scale, player.isShiftKeyDown())) {
                if (!player.isCreative()) {
                    stack.shrink(1);
                }
                if (!state.getValue(ATTACHED)) {
                    level.setBlock(pos, state.setValue(ATTACHED, true), 3);
                }
                return InteractionResult.SUCCESS;
            }
        }
        return InteractionResult.TRY_WITH_EMPTY_HAND;
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
        if (!(level.getBlockEntity(pos) instanceof FlowerBedBlockEntity bed) || bed.getPlantCount() == 0) {
            return InteractionResult.PASS;
        }
        if (level.isClientSide()) {
            return InteractionResult.SUCCESS;
        }
        float tx = (float) (hit.getLocation().x - pos.getX() - 0.5D);
        float tz = (float) (hit.getLocation().z - pos.getZ() - 0.5D);
        ItemStack taken = bed.removeNearest(tx, tz);
        if (!taken.isEmpty() && !player.getInventory().add(taken)) {
            Containers.dropItemStack(level, pos.getX() + 0.5D, pos.getY() + 1.0D, pos.getZ() + 0.5D, taken);
        }
        boolean has = bed.getPlantCount() > 0;
        if (state.getValue(ATTACHED) != has) {
            level.setBlock(pos, state.setValue(ATTACHED, has), 3);
        }
        return InteractionResult.SUCCESS;
    }
}
