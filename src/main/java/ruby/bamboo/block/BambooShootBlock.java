package ruby.bamboo.block;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.LightLayer;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.BonemealSource;
import net.minecraft.world.level.block.BonemealableBlock;
import net.minecraft.world.level.block.VegetationBlock;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;
import ruby.bamboo.core.init.BambooBlocks;

/**
 * 筍。附近有光源（方塊光 8 以上，陽光不算）且頭上是空的才會長成竹子；
 * 這是舊版刻意的條件，避免野生的筍自己長滿森林。
 */
public class BambooShootBlock extends VegetationBlock implements BonemealableBlock {
    private static final VoxelShape SHAPE = Block.box(5.0D, 0.0D, 5.0D, 11.0D, 8.0D, 11.0D);
    private static final float GROW_PROBABILITY = 0.125F;
    private static final float GROW_PROBABILITY_RAIN = 0.25F;
    private static final float GROW_PROBABILITY_BONEMEAL = 0.75F;

    public BambooShootBlock(BlockBehaviour.Properties properties) {
        super(properties);
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return SHAPE;
    }

    @Override
    protected void randomTick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
        tryGrow(level, pos, random, level.isRainingAt(pos.above()) ? GROW_PROBABILITY_RAIN : GROW_PROBABILITY);
    }

    private static void tryGrow(ServerLevel level, BlockPos pos, RandomSource random, float probability) {
        if (random.nextFloat() < probability && level.isEmptyBlock(pos.above())
                && level.getBrightness(LightLayer.BLOCK, pos) > 7) {
            level.setBlock(pos, BambooBlocks.BAMBOO.get().defaultBlockState(), 3);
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
        tryGrow(level, pos, random, GROW_PROBABILITY_BONEMEAL);
    }
}
