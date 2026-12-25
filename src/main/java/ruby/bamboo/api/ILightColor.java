package ruby.bamboo.api;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.state.BlockState;

public interface ILightColor {
    int getLightColor(BlockState state, BlockGetter level, BlockPos pos);
}
