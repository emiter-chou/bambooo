package ruby.bamboo.block;

import net.minecraft.world.level.block.state.BlockBehaviour;
import ruby.bamboo.core.init.BambooBlocks;

public class MapleSaplingBlock extends BambooSaplingBlock {
    public MapleSaplingBlock(BlockBehaviour.Properties properties) {
        super(BambooBlocks.MAPLE_LOG, BambooBlocks.MAPLE_LEAVE, false, properties);
    }
}
