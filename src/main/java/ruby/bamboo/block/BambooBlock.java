package ruby.bamboo.block;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.BonemealSource;
import net.minecraft.world.level.block.BonemealableBlock;
import net.minecraft.world.level.block.VegetationBlock;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;
import ruby.bamboo.core.init.BambooBlocks;
import ruby.bamboo.core.init.BambooItems;

/**
 * 竹。AGE 是還能往上長的段數：每長一段減 1，最上段歸 0 後改為在根部周圍長筍。
 * 砍斷任何一段，整株都會掉落。
 */
public class BambooBlock extends VegetationBlock implements BonemealableBlock {
    public static final IntegerProperty AGE = IntegerProperty.create("age", 0, 15);
    private static final VoxelShape SHAPE = Block.box(2.0D, 0.0D, 2.0D, 14.0D, 16.0D, 14.0D);
    private static final float GROW_PROBABILITY = 0.125F;
    private static final float GROW_PROBABILITY_RAIN = 0.25F;
    private static final float GROW_PROBABILITY_BONEMEAL = 0.65F;

    public BambooBlock(BlockBehaviour.Properties properties) {
        super(properties);
        this.registerDefaultState(this.stateDefinition.any().setValue(AGE, 10));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(AGE);
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return SHAPE.move(state.getOffset(pos));
    }

    @Override
    protected boolean mayPlaceOn(BlockState state, BlockGetter level, BlockPos pos) {
        return state.is(this) || super.mayPlaceOn(state, level, pos);
    }

    @Override
    protected void randomTick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
        tryGrow(level, pos, state, random, level.isRainingAt(pos.above()) ? GROW_PROBABILITY_RAIN : GROW_PROBABILITY);
    }

    private void tryGrow(ServerLevel level, BlockPos pos, BlockState state, RandomSource random, float probability) {
        BlockPos above = pos.above();
        if (!level.isInsideBuildHeight(above) || !level.isEmptyBlock(above) || random.nextFloat() >= probability) {
            return;
        }
        int age = state.getValue(AGE);
        if (age > 0) {
            level.setBlock(above, state.setValue(AGE, age - 1), 3);
        } else if (level.isRainingAt(above) || random.nextFloat() < probability) {
            spawnShoots(level, pos, random);
        }
    }

    /** 在根部土壤周圍 3×3×3 內長筍。 */
    private void spawnShoots(ServerLevel level, BlockPos pos, RandomSource random) {
        BlockPos soil = pos.below();
        while (level.getBlockState(soil).is(this)) {
            soil = soil.below();
        }
        BlockState shoot = BambooBlocks.BAMBOO_SHOOT.get().defaultBlockState();
        for (BlockPos p : BlockPos.betweenClosed(soil.offset(-1, -1, -1), soil.offset(1, 1, 1))) {
            if (!level.isLoaded(p) || !level.isEmptyBlock(p) || !shoot.canSurvive(level, p)) {
                continue;
            }
            float chance = level.isRainingAt(p) ? 0.4F : level.getBlockState(p.below()).is(Blocks.FARMLAND) ? 0.25F : 0.1F;
            if (random.nextFloat() < chance) {
                level.setBlock(p, shoot, 3);
            }
        }
    }

    /** 直接種在土上的第一段：抽選整株高度。 */
    @Override
    protected void onPlace(BlockState state, Level level, BlockPos pos, BlockState oldState, boolean movedByPiston) {
        super.onPlace(state, level, pos, oldState, movedByPiston);
        if (!level.isClientSide() && !oldState.is(this) && !level.getBlockState(pos.below()).is(this)) {
            level.setBlock(pos, state.setValue(AGE, 8 + level.getRandom().nextInt(5)), 3);
        }
    }

    /** 往下連鎖砍倒；上方各段由 canSurvive 處理。 */
    @Override
    protected void affectNeighborsAfterRemoval(BlockState state, ServerLevel level, BlockPos pos, boolean movedByPiston) {
        super.affectNeighborsAfterRemoval(state, level, pos, movedByPiston);
        BlockPos below = pos.below();
        if (level.getBlockState(below).is(this)) {
            popResource(level, below, new ItemStack(BambooItems.BAMBOO.get()));
            level.setBlock(below, Blocks.AIR.defaultBlockState(), 3);
        }
    }

    @Override
    public boolean isValidBonemealTarget(LevelReader level, BlockPos pos, BlockState state, BonemealSource source) {
        return true;
    }

    @Override
    public boolean isBonemealSuccess(Level level, RandomSource random, BlockPos pos, BlockState state, BonemealSource source) {
        return true;
    }

    @Override
    public void performBonemeal(ServerLevel level, RandomSource random, BlockPos pos, BlockState state, BonemealSource source) {
        BlockPos top = pos;
        while (level.getBlockState(top.above()).is(this)) {
            top = top.above();
        }
        tryGrow(level, top, level.getBlockState(top), random, GROW_PROBABILITY_BONEMEAL);
    }
}
