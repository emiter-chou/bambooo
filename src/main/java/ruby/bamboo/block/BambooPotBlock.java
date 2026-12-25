package ruby.bamboo.block;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.tags.BlockItemTags;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.Containers;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Mirror;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;
import ruby.bamboo.block.entity.BambooPotBlockEntity;

public class BambooPotBlock extends BaseEntityBlock {
    public static final VoxelShape SHAPE_NS = box(0.0D, 0.0D, 4.0D, 16.0D, 7.0D, 12.0D);
    public static final VoxelShape SHAPE_EW = box(4.0D, 0.0D, 0.0D, 12.0D, 7.0D, 16.0D);

    public static final BooleanProperty ATTACHED = BlockStateProperties.ATTACHED;
    public static final EnumProperty<Direction> FACING = BlockStateProperties.HORIZONTAL_FACING;
    public static final EnumProperty<BambooPotColor> COLOR = EnumProperty.create("color", BambooPotColor.class);

    public BambooPotBlock(BlockBehaviour.Properties props) {
        super(props);
        this.registerDefaultState(this.stateDefinition.any()
                .setValue(ATTACHED, false)
                .setValue(FACING, Direction.NORTH)
                .setValue(COLOR, BambooPotColor.BROWN));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        super.createBlockStateDefinition(builder);
        builder.add(ATTACHED, FACING, COLOR);
    }

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext ctx) {
        return this.defaultBlockState().setValue(FACING, ctx.getHorizontalDirection().getOpposite());
    }

    @Override
    protected BlockState rotate(BlockState state, Rotation rot) {
        return state.setValue(FACING, rot.rotate(state.getValue(FACING)));
    }

    @Override
    protected BlockState mirror(BlockState state, Mirror mirror) {
        return state.rotate(mirror.getRotation(state.getValue(FACING)));
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext ctx) {
        Direction f = state.getValue(FACING);
        return (f == Direction.EAST || f == Direction.WEST) ? SHAPE_EW : SHAPE_NS;
    }

    @Override
    protected RenderShape getRenderShape(BlockState state) {
        return RenderShape.MODEL;
    }

    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new BambooPotBlockEntity(pos, state);
    }

    @Override
    protected InteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos,
            Player player, InteractionHand hand, BlockHitResult hit) {
        if (!(level.getBlockEntity(pos) instanceof BambooPotBlockEntity pot)) {
            return InteractionResult.TRY_WITH_EMPTY_HAND;
        }
        if (hit.getDirection() == Direction.UP && isValidPlant(stack)) {
            if (level.isClientSide()) {
                return InteractionResult.SUCCESS;
            }
            float ox = Math.clamp((float) (hit.getLocation().x - pos.getX() - 0.5D), -0.38F, 0.38F);
            float oz = Math.clamp((float) (hit.getLocation().z - pos.getZ() - 0.5D), -0.18F, 0.18F);
            float scale = stack.is(Items.CACTUS) ? 0.30F : 0.62F;
            if (pot.addPlant(stack, ox, oz, scale, player.isShiftKeyDown())) {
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
        if (!(level.getBlockEntity(pos) instanceof BambooPotBlockEntity pot) || pot.getPlantCount() == 0) {
            return InteractionResult.PASS;
        }
        if (level.isClientSide()) {
            return InteractionResult.SUCCESS;
        }
        float tx = (float) (hit.getLocation().x - pos.getX() - 0.5D);
        float tz = (float) (hit.getLocation().z - pos.getZ() - 0.5D);
        ItemStack taken = pot.removeNearest(tx, tz);
        if (!taken.isEmpty() && !player.getInventory().add(taken)) {
            Containers.dropItemStack(level, pos.getX() + 0.5D, pos.getY() + 0.5D, pos.getZ() + 0.5D, taken);
        }
        boolean has = pot.getPlantCount() > 0;
        if (state.getValue(ATTACHED) != has) {
            level.setBlock(pos, state.setValue(ATTACHED, has), 3);
        }
        return InteractionResult.SUCCESS;
    }

    public static boolean isValidPlant(ItemStack stack) {
        if (stack.isEmpty()) {
            return false;
        }
        if (stack.is(BlockItemTags.SMALL_FLOWERS.item()) || stack.is(BlockItemTags.FLOWERS.item()) || stack.is(ItemTags.SAPLINGS)
                || stack.is(Items.CACTUS) || stack.is(Items.DEAD_BUSH) || stack.is(Items.BROWN_MUSHROOM)
                || stack.is(Items.RED_MUSHROOM) || stack.is(Items.BAMBOO) || stack.is(Items.FERN)) {
            return true;
        }
        if (stack.getItem() instanceof BlockItem bi) {
            var h = bi.getBlock().builtInRegistryHolder();
            return h.is(BlockTags.SMALL_FLOWERS) || h.is(BlockTags.SAPLINGS) || h.is(BlockTags.FLOWERS);
        }
        return false;
    }
}
