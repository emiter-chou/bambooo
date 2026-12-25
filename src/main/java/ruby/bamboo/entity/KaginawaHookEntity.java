package ruby.bamboo.entity;

import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.Nullable;
import ruby.bamboo.core.init.BambooEntities;

public class KaginawaHookEntity extends Entity {
    private static final EntityDataAccessor<Boolean> DATA_LATCHED = SynchedEntityData.defineId(
            KaginawaHookEntity.class, EntityDataSerializers.BOOLEAN);

    private @Nullable UUID ownerUuid;
    private int life = 160;

    public KaginawaHookEntity(EntityType<? extends KaginawaHookEntity> type, Level level) {
        super(type, level);
    }

    public KaginawaHookEntity(Level level, Player owner) {
        this(BambooEntities.KAGINAWA_HOOK.get(), level);
        this.ownerUuid = owner.getUUID();
        this.setPos(owner.getX(), owner.getEyeY() - 0.1D, owner.getZ());
        Vec3 look = owner.getLookAngle().scale(1.8D);
        this.setDeltaMovement(look);
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        builder.define(DATA_LATCHED, false);
    }

    public boolean isLatched() {
        return this.entityData.get(DATA_LATCHED);
    }

    public @Nullable Player getOwnerPlayer() {
        if (ownerUuid == null) {
            return null;
        }
        return this.level().getPlayerByUUID(ownerUuid);
    }

    @Override
    public void tick() {
        super.tick();
        if (--life <= 0) {
            this.discard();
            return;
        }
        if (!isLatched()) {
            Vec3 vel = this.getDeltaMovement().add(0.0D, -0.04D, 0.0D);
            Vec3 next = this.position().add(vel);
            BlockPos bp = BlockPos.containing(next);
            if (!this.level().getBlockState(bp).isAir()) {
                this.setDeltaMovement(Vec3.ZERO);
                this.entityData.set(DATA_LATCHED, true);
            } else {
                this.setDeltaMovement(vel);
                this.setPos(next.x, next.y, next.z);
            }
        } else {
            Player owner = getOwnerPlayer();
            if (owner != null) {
                Vec3 dir = this.position().subtract(owner.position());
                double dist = dir.length();
                if (dist > 2.5D && dist < 48.0D) {
                    Vec3 pull = dir.normalize().scale(0.18D);
                    owner.push(pull.x, pull.y + 0.04D, pull.z);
                    owner.fallDistance = 0.0F;
                }
            }
        }
    }

    @Override
    public boolean hurtServer(ServerLevel level, DamageSource source, float amount) {
        return false;
    }

    @Override
    protected void readAdditionalSaveData(ValueInput input) {
        this.life = input.getIntOr("life", 160);
    }

    @Override
    protected void addAdditionalSaveData(ValueOutput output) {
        output.putInt("life", this.life);
    }
}
