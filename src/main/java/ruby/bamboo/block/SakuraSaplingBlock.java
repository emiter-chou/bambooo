package ruby.bamboo.block;

import net.minecraft.world.level.block.state.BlockBehaviour;
import ruby.bamboo.core.init.BambooBlocks;

public class SakuraSaplingBlock extends BambooSaplingBlock {
    public SakuraSaplingBlock(BlockBehaviour.Properties properties) {
        super(BambooBlocks.SAKURA_LOG, BambooBlocks.SAKURA_LEAVE, true, properties);
    }
}
