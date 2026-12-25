package ruby.bamboo.block;

import java.util.Optional;
import net.minecraft.core.BlockPos;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.LeavesBlock;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import ruby.bamboo.core.init.BambooParticles;

public class HinokiLeaveBlock extends LeavesBlock {
    public static final int PETAL_COLOR = 0x3F9E55;

    public HinokiLeaveBlock(BlockBehaviour.Properties props) {
        super(Optional.empty(), props);
    }

    @Override
    public void animateTick(BlockState state, Level level, BlockPos pos, RandomSource rand) {
        super.animateTick(state, level, pos, rand);
        PetalEmitter.emitPetals(level, pos, rand, BambooParticles.PETAL_1.get(), PETAL_COLOR, 200);
    }
}
