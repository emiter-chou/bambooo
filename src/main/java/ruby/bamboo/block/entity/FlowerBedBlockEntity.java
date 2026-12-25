package ruby.bamboo.block.entity;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.state.BlockState;
import ruby.bamboo.core.init.BambooBlockEntities;

public class FlowerBedBlockEntity extends PlantedBlockEntity {
    public static final int MAX_GRID = 16;

    public FlowerBedBlockEntity(BlockPos pos, BlockState state) {
        super(BambooBlockEntities.FLOWER_BED_BE.get(), pos, state, MAX_GRID);
    }
}
