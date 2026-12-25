package ruby.bamboo.item;

import net.minecraft.world.item.BowItem;
import net.minecraft.world.item.Item;

public class BambooBowItem extends BowItem {
    public BambooBowItem(Item.Properties properties) {
        super(properties.durability(400));
    }
}
