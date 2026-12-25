package ruby.bamboo.block;

import net.minecraft.util.valueproviders.UniformInt;
import net.minecraft.world.level.block.DropExperienceBlock;
import net.minecraft.world.level.block.state.BlockBehaviour;

public class HiganOreBlock extends DropExperienceBlock {
    public HiganOreBlock(BlockBehaviour.Properties props) {
        super(UniformInt.of(3, 7), props);
    }
}
