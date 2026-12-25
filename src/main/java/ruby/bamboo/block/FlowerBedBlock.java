package ruby.bamboo.block;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import ruby.bamboo.block.entity.FlowerBedBlockEntity;

/** 花壇：整格大小，蹲下時對齊 4×4 格線。 */
public class FlowerBedBlock extends PlantedBlock {
    public FlowerBedBlock(BlockBehaviour.Properties properties) {
        super(properties);
        this.registerDefaultState(this.stateDefinition.any().setValue(ATTACHED, false));
    }

    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new FlowerBedBlockEntity(pos, state);
    }

    private static float snap(float offset) {
        return Math.clamp((int) Math.floor((offset + 0.5F) * 4.0F), 0, 3) * 0.25F - 0.375F;
    }

    @Override
    protected float[] plantPosition(BlockState state, float x, float z, boolean grid) {
        return grid ? new float[] {snap(x), snap(z)} : new float[] {Math.clamp(x, -0.42F, 0.42F), Math.clamp(z, -0.42F, 0.42F)};
    }

    @Override
    public float plantHeight() {
        return 1.0F;
    }
}
