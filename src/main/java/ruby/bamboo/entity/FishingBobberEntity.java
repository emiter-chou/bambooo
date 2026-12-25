package ruby.bamboo.entity;

import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.FluidTags;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.Nullable;
import ruby.bamboo.core.fishing.FishingManager;
import ruby.bamboo.core.init.BambooEntities;

public class FishingBobberEntity extends Entity {
    private static final EntityDataAccessor<Boolean> DATA_BITING = SynchedEntityData.defineId(
            FishingBobberEntity.class, EntityDataSerializers.BOOLEAN);

    private @Nullable Player owner;
    private int waitTicks = 120;
    private int biteTicks;
    private int bonusPower;

    public FishingBobberEntity(EntityType<? extends FishingBobberEntity> type, Level level) {
        super(type, level);
    }

    public FishingBobberEntity(Level level, Player owner, int bonusPower) {
        this(BambooEntities.FISHING_BOBBER.get(), level);
        this.owner = owner;
        this.bonusPower = bonusPower;
        this.waitTicks = Math.max(30, 140 - bonusPower * 12 + level.getRandom().nextInt(60));
        this.setPos(owner.getX(), owner.getEyeY() - 0.1D, owner.getZ());
        this.setDeltaMovement(owner.getLookAngle().scale(0.85D));
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        builder.define(DATA_BITING, false);
    }

    public boolean isBiting() {
        return this.entityData.get(DATA_BITING);
    }

    @Override
    public void tick() {
        super.tick();
        if (!this.level().isClientSide() && (owner == null || !owner.isAlive() || this.distanceToSqr(owner) > 1024.0D)) {
            this.discard();
            return;
        }
        boolean inWater = this.level().getFluidState(this.blockPosition()).is(FluidTags.WATER);
        Vec3 v = this.getDeltaMovement();
        if (inWater) {
            this.setDeltaMovement(v.x * 0.6D, 0.04D, v.z * 0.6D);
        } else {
            this.setDeltaMovement(v.x * 0.96D, v.y - 0.04D, v.z * 0.96D);
        }
        this.setPos(this.getX() + this.getDeltaMovement().x, this.getY() + this.getDeltaMovement().y, this.getZ() + this.getDeltaMovement().z);

        if (!this.level().isClientSide() && inWater) {
            if (biteTicks > 0) {
                biteTicks--;
                if (biteTicks == 0) {
                    this.entityData.set(DATA_BITING, false);
                    this.waitTicks = 80 + this.random.nextInt(60);
                }
            } else if (--waitTicks <= 0) {
                this.entityData.set(DATA_BITING, true);
                this.biteTicks = 50;
                this.level().playSound(null, this.blockPosition(), SoundEvents.FISHING_BOBBER_SPLASH, SoundSource.PLAYERS, 0.9F, 1.0F);
                ((ServerLevel) this.level()).sendParticles(ParticleTypes.SPLASH, this.getX(), this.getY() + 0.1D, this.getZ(), 10, 0.2D, 0.1D, 0.2D, 0.1D);
            }
        }
    }

    public void reelIn(Player player) {
        if (!this.level().isClientSide() && isBiting()) {
            ItemStack catchItem = FishingManager.rollCatch(this.random, this.bonusPower);
            if (!player.getInventory().add(catchItem)) {
                player.spawnAtLocation((ServerLevel) this.level(), catchItem);
            }
            this.level().playSound(null, player.blockPosition(), SoundEvents.ITEM_PICKUP, SoundSource.PLAYERS, 0.7F, 1.2F);
        }
        this.discard();
    }

    @Override
    public boolean hurtServer(ServerLevel level, DamageSource source, float amount) {
        return false;
    }

    @Override
    protected void readAdditionalSaveData(ValueInput input) {
    }

    @Override
    protected void addAdditionalSaveData(ValueOutput output) {
    }
}
