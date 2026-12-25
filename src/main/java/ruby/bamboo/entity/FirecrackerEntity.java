package ruby.bamboo.entity;

import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.throwableitemprojectile.ThrowableItemProjectile;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import ruby.bamboo.core.init.BambooEntities;
import ruby.bamboo.core.init.BambooItems;
import ruby.bamboo.item.FirecrackerItem;

public class FirecrackerEntity extends ThrowableItemProjectile {
    private int fuse = 20;
    private FirecrackerItem.Type fcType = FirecrackerItem.Type.S;
    private boolean stuck;

    public FirecrackerEntity(EntityType<? extends FirecrackerEntity> type, Level level) {
        super(type, level);
    }

    public FirecrackerEntity(Level level, LivingEntity owner, ItemStack stack, FirecrackerItem.Type fcType) {
        super(BambooEntities.FIRECRACKER.get(), owner, level, stack);
        this.fcType = fcType;
        this.fuse = fcType.fuseTicks;
    }

    @Override
    protected Item getDefaultItem() {
        return BambooItems.FIRECRACKER_S.get();
    }

    @Override
    public void tick() {
        if (!stuck) {
            super.tick();
        }
        if (this.level().isClientSide()) {
            this.level().addParticle(ParticleTypes.SMOKE, this.getX(), this.getY() + 0.1D, this.getZ(), 0.0D, 0.03D, 0.0D);
        } else if (--fuse <= 0) {
            Level.ExplosionInteraction mode = fcType.breaksBlocks ? Level.ExplosionInteraction.TNT : Level.ExplosionInteraction.NONE;
            this.level().explode(this, this.getX(), this.getY(), this.getZ(), fcType.power, mode);
            this.discard();
        }
    }

    @Override
    protected void onHitBlock(BlockHitResult result) {
        if (fcType.sticky) {
            this.setDeltaMovement(Vec3.ZERO);
            this.stuck = true;
        } else {
            Vec3 v = this.getDeltaMovement();
            this.setDeltaMovement(v.x * 0.4D, -v.y * 0.35D, v.z * 0.4D);
        }
    }

    @Override
    protected void addAdditionalSaveData(ValueOutput output) {
        super.addAdditionalSaveData(output);
        output.putInt("fuse", this.fuse);
        output.putInt("fcType", this.fcType.id);
        output.putBoolean("stuck", this.stuck);
    }

    @Override
    protected void readAdditionalSaveData(ValueInput input) {
        super.readAdditionalSaveData(input);
        this.fuse = input.getIntOr("fuse", 20);
        this.fcType = FirecrackerItem.Type.fromId(input.getIntOr("fcType", 0));
        this.stuck = input.getBooleanOr("stuck", false);
    }
}
