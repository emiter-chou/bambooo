package ruby.bamboo.block;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.FluidTags;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.ScheduledTickAccess;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.CropBlock;
import net.minecraft.world.level.block.FarmlandBlock;
import net.minecraft.world.level.block.SimpleWaterloggedBlock;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.level.material.Fluids;
import net.minecraft.world.level.redstone.Orientation;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.jspecify.annotations.Nullable;
import ruby.bamboo.core.init.BambooBlocks;

public class PaddyFieldBlock extends FarmlandBlock implements SimpleWaterloggedBlock {
    public static final BooleanProperty WATERLOGGED = BlockStateProperties.WATERLOGGED;
    public static final VoxelShape SHAPE = Block.box(0, 0, 0, 16, 10, 16);

    public PaddyFieldBlock(BlockBehaviour.Properties props) {
        super(Blocks.DIRT, props);
        this.registerDefaultState(this.stateDefinition.any()
                .setValue(MOISTURE, 0)
                .setValue(WATERLOGGED, false));
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext ctx) {
        return SHAPE;
    }

    @Override
    protected VoxelShape getCollisionShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext ctx) {
        return SHAPE;
    }

    @Override
    protected VoxelShape getVisualShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext ctx) {
        return SHAPE;
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        super.createBlockStateDefinition(builder);
        builder.add(WATERLOGGED);
    }

    @Override
    protected FluidState getFluidState(BlockState state) {
        return state.getValue(WATERLOGGED) ? Fluids.WATER.getSource() : super.getFluidState(state);
    }

    @Override
    protected BlockState updateShape(BlockState state, LevelReader level, ScheduledTickAccess ticks,
            BlockPos pos, Direction facing, BlockPos facingPos, BlockState facingState, RandomSource random) {
        if (state.getValue(WATERLOGGED)) {
            ticks.scheduleTick(pos, Fluids.WATER, Fluids.WATER.getTickDelay(level));
        }
        return super.updateShape(state, level, ticks, pos, facing, facingPos, facingState, random);
    }

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        BlockState superState = super.getStateForPlacement(context);
        if (superState == null) {
            superState = this.defaultBlockState();
        }
        return setHorizontalWater(superState, context.getLevel(), context.getClickedPos());
    }

    @Override
    protected void onPlace(BlockState state, Level level, BlockPos pos, BlockState oldState, boolean isMoving) {
        super.onPlace(state, level, pos, oldState, isMoving);
        if (oldState.getBlock() != this) {
            level.setBlock(pos, setHorizontalWater(state, level, pos), 3);
        }
    }

    public BlockState setHorizontalWater(BlockState state, Level level, BlockPos pos) {
        boolean waterlogged = level.getFluidState(pos).isSourceOfType(Fluids.WATER);
        if (!waterlogged) {
            for (Direction d : Direction.Plane.HORIZONTAL) {
                BlockPos npos = pos.relative(d);
                if (level.getBlockState(npos).getBlock() == this && level.getFluidState(npos).isSourceOfType(Fluids.WATER)) {
                    waterlogged = true;
                    break;
                }
            }
        }
        return state.setValue(WATERLOGGED, waterlogged).setValue(MOISTURE, waterlogged ? 7 : 0);
    }

    @Override
    protected void tick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
        BlockState cur = level.getBlockState(pos);
        if (cur.getBlock() == this && cur.getValue(WATERLOGGED) && cur.getValue(MOISTURE) != 7) {
            level.setBlock(pos, cur.setValue(MOISTURE, 7), 2);
        }
        BlockState target = level.getBlockState(pos);
        if (target.getBlock() == this) {
            tryAccelerate(target, level, pos, random);
        }
    }

    @Override
    protected void randomTick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
        BlockState cur = level.getBlockState(pos);
        if (cur.getBlock() != this) {
            return;
        }
        if (cur.getValue(WATERLOGGED)) {
            if (cur.getValue(MOISTURE) != 7) {
                level.setBlock(pos, cur.setValue(MOISTURE, 7), 2);
                cur = cur.setValue(MOISTURE, 7);
            }
        } else {
            int moisture = cur.getValue(MOISTURE);
            boolean nearWater = isNearWaterLocal(level, pos) || level.isRainingAt(pos.above());
            if (!nearWater) {
                if (moisture > 0) {
                    level.setBlock(pos, cur.setValue(MOISTURE, moisture - 1), 2);
                }
            } else if (moisture < 7) {
                level.setBlock(pos, cur.setValue(MOISTURE, 7), 2);
            }
        }
        BlockState target = level.getBlockState(pos);
        if (target.getBlock() == this) {
            tryAccelerate(target, level, pos, random);
        }
    }

    private void tryAccelerate(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
        if (state.getValue(MOISTURE) != 7) {
            return;
        }
        boolean waterlogged = state.getValue(WATERLOGGED);
        BlockPos upperPos = pos.above();
        BlockState upperState = level.getBlockState(upperPos);
        Block upperBlock = upperState.getBlock();
        if (!waterlogged) {
            if (upperBlock instanceof CropBlock && upperBlock != BambooBlocks.RICE_PLANT.get()) {
                if (random.nextFloat() < 0.75F) {
                    accelerateUpper(upperState, level, upperPos, random);
                }
            }
        } else {
            if (upperBlock == BambooBlocks.RICE_PLANT.get()) {
                if (random.nextFloat() < 0.75F) {
                    accelerateUpper(upperState, level, upperPos, random);
                }
            }
        }
    }

    private void accelerateUpper(BlockState upperState, ServerLevel level, BlockPos upperPos, RandomSource random) {
        if (upperState.isRandomlyTicking()) {
            upperState.randomTick(level, upperPos, random);
        } else {
            upperState.tick(level, upperPos, random);
        }
    }

    @Override
    public void fallOn(Level level, BlockState state, BlockPos pos, Entity entity, double fallDistance) {
        if (!state.getValue(WATERLOGGED)) {
            super.fallOn(level, state, pos, entity, fallDistance);
        }
    }

    @Override
    protected void neighborChanged(BlockState state, Level level, BlockPos pos, Block block,
            @Nullable Orientation orientation, boolean movedByPiston) {
        super.neighborChanged(state, level, pos, block, orientation, movedByPiston);
        if (!level.isClientSide() && !state.getValue(WATERLOGGED)) {
            for (Direction d : Direction.Plane.HORIZONTAL) {
                BlockState neighbor = level.getBlockState(pos.relative(d));
                if (neighbor.getBlock() == this && neighbor.getValue(WATERLOGGED)) {
                    level.setBlock(pos, state.setValue(WATERLOGGED, true).setValue(MOISTURE, 7), 3);
                    break;
                }
            }
        }
    }

    private static boolean isNearWaterLocal(LevelReader level, BlockPos pos) {
        for (BlockPos p : BlockPos.betweenClosed(pos.offset(-4, 0, -4), pos.offset(4, 1, 4))) {
            if (level.getFluidState(p).is(FluidTags.WATER)) {
                return true;
            }
        }
        return false;
    }
}
