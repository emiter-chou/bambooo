package ruby.bamboo.block;

import java.util.Optional;
import net.minecraft.core.BlockPos;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.LeavesBlock;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import ruby.bamboo.core.init.BambooParticles;

public class SakuraLeaveBlock extends LeavesBlock {
    public static final EnumProperty<SakuraLeaveColor> COLOR = EnumProperty.create("color", SakuraLeaveColor.class);

    public SakuraLeaveBlock(BlockBehaviour.Properties properties) {
        super(Optional.empty(), properties);
        this.registerDefaultState(this.defaultBlockState().setValue(COLOR, SakuraLeaveColor.WHITE));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        super.createBlockStateDefinition(builder);
        builder.add(COLOR);
    }

    @Override
    public void animateTick(BlockState state, Level level, BlockPos pos, RandomSource rand) {
        super.animateTick(state, level, pos, rand);
        PetalEmitter.emitPetals(level, pos, rand, BambooParticles.PETAL_1.get(), state.getValue(COLOR).color, 100);
    }
}
