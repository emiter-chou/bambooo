package ruby.bamboo.item;

import net.minecraft.network.chat.Component;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import ruby.bamboo.block.entity.MiniatureBlockEntity;
import ruby.bamboo.core.init.BambooDataComponents;

/** 名稱後面標出格數，例如「微縮模型 [8×8×8]」。 */
public class MiniatureItem extends BlockItem {
    public MiniatureItem(Block block, Properties props) {
        super(block, props);
    }

    @Override
    public Component getName(ItemStack stack) {
        int size = stack.getOrDefault(BambooDataComponents.MINIATURE_SIZE.get(), MiniatureBlockEntity.DEFAULT_SIZE);
        return Component.empty().append(super.getName(stack)).append(" [" + size + "×" + size + "×" + size + "]");
    }
}
