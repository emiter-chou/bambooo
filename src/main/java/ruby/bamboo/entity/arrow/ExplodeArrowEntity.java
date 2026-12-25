package ruby.bamboo.entity.arrow;

import org.jspecify.annotations.Nullable;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.arrow.AbstractArrow;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.EntityHitResult;
import ruby.bamboo.core.init.BambooEntities;
import ruby.bamboo.core.init.BambooItems;

/**
 * 爆発矢 (旧 EntityExplodeArrow)。
 * <p>
 * 命中したモブに TimerBomb を取り付ける (旧 onEntityHited 相当)。
 * timer = 200 × power、威力は「命中時から爆発までに減った HP 量」。
 */
public class ExplodeArrowEntity extends AbstractArrow {

    public ExplodeArrowEntity(EntityType<? extends ExplodeArrowEntity> type, Level level) {
        super(type, level);
    }

    public ExplodeArrowEntity(Level level, LivingEntity shooter, @Nullable ItemStack weapon) {
        super(BambooEntities.EXPLODE_ARROW.get(), shooter, level, new ItemStack(BambooItems.EXPLODE_ARROW.get()), weapon);
    }

    @Override
    protected void onHitEntity(EntityHitResult result) {
        super.onHitEntity(result);

        // TimerBomb 取り付け (旧 onEntityHited 相当)
        if (!this.level().isClientSide() && result.getEntity() instanceof LivingEntity living
                && this.level() instanceof ServerLevel serverLevel) {
            float power = (float) (this.getDeltaMovement().length() / 3.0D); // 初速からの概算 power
            TimerBomb.attach(serverLevel, living, (int) (200.0F * Math.min(1.0F, power)));
        }
    }

    @Override
    protected ItemStack getDefaultPickupItem() {
        return new ItemStack(BambooItems.EXPLODE_ARROW.get());
    }
}
