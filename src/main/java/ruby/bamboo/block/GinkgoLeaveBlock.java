package ruby.bamboo.block;

import java.util.Optional;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.LeavesBlock;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import ruby.bamboo.core.init.BambooParticles;

public class GinkgoLeaveBlock extends LeavesBlock {
    public static final int PETAL_COLOR = 0xF5E600;

    public GinkgoLeaveBlock(BlockBehaviour.Properties props) {
        super(Optional.empty(), props);
    }

    @Override
    protected boolean skipRendering(BlockState state, BlockState adjacentState, Direction dir) {
        if (adjacentState.is(this)) {
            return (state.getValue(DISTANCE) & 1) == 1;
        }
        return super.skipRendering(state, adjacentState, dir);
    }

    @Override
    public void animateTick(BlockState state, Level level, BlockPos pos, RandomSource rand) {
        super.animateTick(state, level, pos, rand);
        PetalEmitter.emitPetals(level, pos, rand, BambooParticles.PETAL_3.get(), PETAL_COLOR, 100);
    }
}
