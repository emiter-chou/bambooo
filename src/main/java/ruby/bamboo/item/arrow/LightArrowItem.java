package ruby.bamboo.item.arrow;

import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.arrow.AbstractArrow;
import net.minecraft.world.item.ArrowItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import org.jspecify.annotations.Nullable;
import ruby.bamboo.entity.arrow.LightArrowEntity;

public class LightArrowItem extends ArrowItem {
    public LightArrowItem(Item.Properties properties) {
        super(properties);
    }

    @Override
    public AbstractArrow createArrow(Level level, ItemStack ammo, LivingEntity shooter, @Nullable ItemStack weapon) {
        return new LightArrowEntity(level, shooter, ammo.copyWithCount(1), weapon);
    }
}
