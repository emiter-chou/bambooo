package ruby.bamboo.block.entity;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.state.BlockState;
import ruby.bamboo.core.init.BambooBlockEntities;

public class BambooPotBlockEntity extends PlantedBlockEntity {
    public static final int MAX_GRID = 9;

    public BambooPotBlockEntity(BlockPos pos, BlockState state) {
        super(BambooBlockEntities.BAMBOO_POT_BE.get(), pos, state, MAX_GRID);
    }
}
