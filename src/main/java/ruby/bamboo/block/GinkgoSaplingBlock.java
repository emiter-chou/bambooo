package ruby.bamboo.block;

import net.minecraft.world.level.block.state.BlockBehaviour;
import ruby.bamboo.core.init.BambooBlocks;

public class GinkgoSaplingBlock extends BambooSaplingBlock {
    public GinkgoSaplingBlock(BlockBehaviour.Properties properties) {
        super("ginkgo", BambooBlocks.GINKGO_LOG, BambooBlocks.GINKGO_LEAVE, properties);
    }
}
