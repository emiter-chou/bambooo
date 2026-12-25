package ruby.bamboo.entity;

import java.util.function.BiConsumer;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityDimensions;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.Nullable;

/** 看不見的座位，沒人坐就消失。 */
public class ChairEntity extends Entity {
    private @Nullable BiConsumer<ServerLevel, ChairEntity> listener;

    public ChairEntity(EntityType<? extends ChairEntity> type, Level level) {
        super(type, level);
        this.noPhysics = true;
    }

    /** 有人坐著時，伺服器端每 tick 呼叫一次。 */
    public void setListener(BiConsumer<ServerLevel, ChairEntity> listener) {
        this.listener = listener;
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
    }

    @Override
    public void tick() {
        super.tick();
        if (this.level() instanceof ServerLevel level) {
            if (this.getPassengers().isEmpty()) {
                this.discard();
            } else if (this.listener != null) {
                this.listener.accept(level, this);
            }
        }
    }

    @Override
    protected boolean canAddPassenger(Entity passenger) {
        return this.getPassengers().isEmpty();
    }

    @Override
    protected Vec3 getPassengerAttachmentPoint(Entity passenger, EntityDimensions dimensions, float scale) {
        return new Vec3(0.0D, 0.25D, 0.0D);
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
