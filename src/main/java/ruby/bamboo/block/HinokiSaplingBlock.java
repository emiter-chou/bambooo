package ruby.bamboo.block;

import net.minecraft.world.level.block.state.BlockBehaviour;
import ruby.bamboo.core.init.BambooBlocks;

public class HinokiSaplingBlock extends BambooSaplingBlock {
    public HinokiSaplingBlock(BlockBehaviour.Properties properties) {
        super(BambooBlocks.HINOKI_LOG, BambooBlocks.HINOKI_LEAVE, false, properties);
    }
}
