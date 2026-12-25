package ruby.bamboo.block;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.Containers;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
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
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;
import ruby.bamboo.block.entity.WallShelfBlockEntity;

public class WallShelfBlock extends BaseEntityBlock {
    public static final EnumProperty<Direction> FACING = BlockStateProperties.HORIZONTAL_FACING;

    private static final VoxelShape AABB_EAST = Block.box(8.0D, 5.0D, 0.0D, 16.0D, 6.0D, 16.0D);
    private static final VoxelShape AABB_WEST = Block.box(0.0D, 5.0D, 0.0D, 8.0D, 6.0D, 16.0D);
    private static final VoxelShape AABB_NORTH = Block.box(0.0D, 5.0D, 0.0D, 16.0D, 6.0D, 8.0D);
    private static final VoxelShape AABB_SOUTH = Block.box(0.0D, 5.0D, 8.0D, 16.0D, 6.0D, 16.0D);

    public WallShelfBlock(BlockBehaviour.Properties props) {
        super(props);
        this.registerDefaultState(this.stateDefinition.any().setValue(FACING, Direction.NORTH));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        super.createBlockStateDefinition(builder);
        builder.add(FACING);
    }

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        return this.defaultBlockState().setValue(FACING, context.getHorizontalDirection());
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext ctx) {
        return switch (state.getValue(FACING)) {
            case EAST -> AABB_EAST;
            case WEST -> AABB_WEST;
            case SOUTH -> AABB_SOUTH;
            default -> AABB_NORTH;
        };
    }

    @Override
    protected RenderShape getRenderShape(BlockState state) {
        return RenderShape.MODEL;
    }

    @Override
    protected BlockState rotate(BlockState state, Rotation rotation) {
        return state.setValue(FACING, rotation.rotate(state.getValue(FACING)));
    }

    @Override
    protected BlockState mirror(BlockState state, Mirror mirror) {
        return state.setValue(FACING, mirror.mirror(state.getValue(FACING)));
    }

    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new WallShelfBlockEntity(pos, state);
    }

    private static int resolveSlot(BlockState state, BlockPos pos, BlockHitResult hit) {
        Vec3 hitVec = hit.getLocation();
        double hitX = Math.abs(hitVec.x - pos.getX());
        double hitZ = Math.abs(hitVec.z - pos.getZ());
        Direction dir = state.getValue(FACING);
        if (hitX < 0.5D) {
            return hitZ < 0.5D
                    ? (dir == Direction.NORTH ? WallShelfBlockEntity.SLOT_LEFT : WallShelfBlockEntity.SLOT_RIGHT)
                    : (dir == Direction.SOUTH ? WallShelfBlockEntity.SLOT_RIGHT : WallShelfBlockEntity.SLOT_LEFT);
        }
        return hitZ < 0.5D
                ? (dir == Direction.NORTH ? WallShelfBlockEntity.SLOT_RIGHT : WallShelfBlockEntity.SLOT_LEFT)
                : (dir == Direction.SOUTH ? WallShelfBlockEntity.SLOT_LEFT : WallShelfBlockEntity.SLOT_RIGHT);
    }

    @Override
    protected InteractionResult useItemOn(ItemStack held, BlockState state, Level level, BlockPos pos,
            Player player, InteractionHand hand, BlockHitResult hit) {
        if (!(level.getBlockEntity(pos) instanceof WallShelfBlockEntity shelf)) {
            return InteractionResult.TRY_WITH_EMPTY_HAND;
        }
        int slot = resolveSlot(state, pos, hit);
        if (shelf.getItem(slot).isEmpty() && !held.isEmpty()) {
            if (level.isClientSide()) {
                return InteractionResult.SUCCESS;
            }
            ItemStack one = player.isCreative() ? held.copyWithCount(1) : held.split(1);
            shelf.setItem(slot, one);
            return InteractionResult.SUCCESS;
        }
        return InteractionResult.TRY_WITH_EMPTY_HAND;
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
        if (!(level.getBlockEntity(pos) instanceof WallShelfBlockEntity shelf)) {
            return InteractionResult.PASS;
        }
        int slot = resolveSlot(state, pos, hit);
        if (!shelf.getItem(slot).isEmpty()) {
            if (level.isClientSide()) {
                return InteractionResult.SUCCESS;
            }
            ItemStack taken = shelf.takeItem(slot);
            if (!taken.isEmpty() && !player.getInventory().add(taken)) {
                Containers.dropItemStack(level, pos.getX() + 0.5D, pos.getY() + 0.5D, pos.getZ() + 0.5D, taken);
            }
            return InteractionResult.SUCCESS;
        }
        return InteractionResult.PASS;
    }
}
