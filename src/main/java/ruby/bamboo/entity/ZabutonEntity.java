package ruby.bamboo.entity;

import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MoverType;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.phys.Vec3;
import ruby.bamboo.core.init.BambooEntities;
import ruby.bamboo.core.init.BambooItems;

public class ZabutonEntity extends Entity {
    private static final EntityDataAccessor<Integer> DATA_COLOR = SynchedEntityData.defineId(
            ZabutonEntity.class, EntityDataSerializers.INT);

    public ZabutonEntity(EntityType<? extends ZabutonEntity> type, Level level) {
        super(type, level);
    }

    public ZabutonEntity(Level level, double x, double y, double z, ZabutonColor color) {
        this(BambooEntities.ZABUTON.get(), level);
        this.setPos(x, y, z);
        this.setColor(color);
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        builder.define(DATA_COLOR, ZabutonColor.WHITE.ordinal());
    }

    public ZabutonColor getColor() {
        return ZabutonColor.byOrdinal(this.entityData.get(DATA_COLOR));
    }

    public void setColor(ZabutonColor color) {
        this.entityData.set(DATA_COLOR, color.ordinal());
    }

    @Override
    public boolean isPickable() {
        return true;
    }

    @Override
    public void tick() {
        super.tick();
        if (!this.onGround()) {
            this.setDeltaMovement(this.getDeltaMovement().add(0.0D, -0.04D, 0.0D));
        } else {
            this.setDeltaMovement(this.getDeltaMovement().multiply(0.6D, 0.0D, 0.6D));
        }
        this.move(MoverType.SELF, this.getDeltaMovement());
    }

    @Override
    public InteractionResult interact(Player player, InteractionHand hand, Vec3 location) {
        if (!this.level().isClientSide() && !player.isPassenger()) {
            player.startRiding(this);
        }
        return InteractionResult.SUCCESS;
    }

    @Override
    public boolean hurtServer(ServerLevel level, DamageSource source, float amount) {
        if (!this.isRemoved()) {
            this.spawnAtLocation(level, new ItemStack(BambooItems.ZABUTONS.get(getColor().ordinal()).get()));
            this.discard();
        }
        return true;
    }

    @Override
    protected void readAdditionalSaveData(ValueInput input) {
        this.setColor(ZabutonColor.byOrdinal(input.getIntOr("color", ZabutonColor.WHITE.ordinal())));
    }

    @Override
    protected void addAdditionalSaveData(ValueOutput output) {
        output.putInt("color", this.getColor().ordinal());
    }
}
