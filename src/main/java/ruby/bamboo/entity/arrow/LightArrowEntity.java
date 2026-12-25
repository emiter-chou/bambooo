package ruby.bamboo.entity.arrow;

import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.arrow.AbstractArrow;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import org.jspecify.annotations.Nullable;
import ruby.bamboo.core.init.BambooEntities;
import ruby.bamboo.core.init.BambooItems;

public class LightArrowEntity extends AbstractArrow {
    public LightArrowEntity(EntityType<? extends LightArrowEntity> type, Level level) {
        super(type, level);
    }

    public LightArrowEntity(Level level, LivingEntity shooter, ItemStack pickup, @Nullable ItemStack weapon) {
        super(BambooEntities.LIGHT_ARROW.get(), shooter, level, pickup, weapon);
    }

    @Override
    protected double getDefaultGravity() {
        return 0.025D;
    }

    @Override
    protected ItemStack getDefaultPickupItem() {
        return new ItemStack(BambooItems.LIGHT_ARROW.get());
    }
}
