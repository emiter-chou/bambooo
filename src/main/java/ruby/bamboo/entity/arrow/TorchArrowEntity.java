package ruby.bamboo.entity.arrow;

import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.arrow.AbstractArrow;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.BlockHitResult;
import org.jspecify.annotations.Nullable;
import ruby.bamboo.core.init.BambooEntities;
import ruby.bamboo.core.init.BambooItems;

public class TorchArrowEntity extends AbstractArrow {
    public TorchArrowEntity(EntityType<? extends TorchArrowEntity> type, Level level) {
        super(type, level);
    }

    public TorchArrowEntity(Level level, LivingEntity shooter, ItemStack pickup, @Nullable ItemStack weapon) {
        super(BambooEntities.TORCH_ARROW.get(), shooter, level, pickup, weapon);
    }

    @Override
    protected void onHitBlock(BlockHitResult hit) {
        super.onHitBlock(hit);
        if (!this.level().isClientSide()) {
            BlockPos place = hit.getBlockPos().relative(hit.getDirection());
            if (this.level().isEmptyBlock(place) && Blocks.TORCH.defaultBlockState().canSurvive(this.level(), place)) {
                this.level().setBlock(place, Blocks.TORCH.defaultBlockState(), 3);
                this.discard();
            }
        }
    }

    @Override
    protected ItemStack getDefaultPickupItem() {
        return new ItemStack(BambooItems.TORCH_ARROW.get());
    }
}
