package ruby.bamboo.entity.arrow;

import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.arrow.AbstractArrow;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.EntityHitResult;
import org.jspecify.annotations.Nullable;
import ruby.bamboo.core.init.BambooEntities;
import ruby.bamboo.core.init.BambooItems;

public class ExplodeArrowEntity extends AbstractArrow {
    private boolean detonated;

    public ExplodeArrowEntity(EntityType<? extends ExplodeArrowEntity> type, Level level) {
        super(type, level);
    }

    public ExplodeArrowEntity(Level level, LivingEntity shooter, ItemStack pickup, @Nullable ItemStack weapon) {
        super(BambooEntities.EXPLODE_ARROW.get(), shooter, level, pickup, weapon);
    }

    private void detonate() {
        if (!detonated && !this.level().isClientSide()) {
            detonated = true;
            this.level().explode(this, this.getX(), this.getY(), this.getZ(), 2.0F, Level.ExplosionInteraction.TNT);
            this.discard();
        }
    }

    @Override
    protected void onHitBlock(BlockHitResult hit) {
        super.onHitBlock(hit);
        detonate();
    }

    @Override
    protected void onHitEntity(EntityHitResult hit) {
        super.onHitEntity(hit);
        detonate();
    }

    @Override
    protected ItemStack getDefaultPickupItem() {
        return new ItemStack(BambooItems.EXPLODE_ARROW.get());
    }
}
