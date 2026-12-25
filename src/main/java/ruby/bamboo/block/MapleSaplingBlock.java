package ruby.bamboo.block;

import net.minecraft.world.level.block.state.BlockBehaviour;
import ruby.bamboo.core.init.BambooBlocks;

public class MapleSaplingBlock extends BambooSaplingBlock {
    public MapleSaplingBlock(BlockBehaviour.Properties properties) {
        super("maple", BambooBlocks.MAPLE_LOG, BambooBlocks.MAPLE_LEAVE, properties);
    }
}
