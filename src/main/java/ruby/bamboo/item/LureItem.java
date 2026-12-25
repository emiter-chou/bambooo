package ruby.bamboo.item;

import net.minecraft.world.item.Item;

public class LureItem extends Item {
    private final int power;

    public LureItem(Item.Properties properties, int power) {
        super(properties);
        this.power = power;
    }

    public int getPower() {
        return power;
    }
}
