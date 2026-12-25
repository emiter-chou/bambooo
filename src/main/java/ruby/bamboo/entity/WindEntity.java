package ruby.bamboo.entity;

import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import ruby.bamboo.core.init.BambooEntities;

public class WindEntity extends Entity {
    private int life = 5;

    public WindEntity(EntityType<? extends WindEntity> type, Level level) {
        super(type, level);
        this.noPhysics = true;
    }

    public WindEntity(Level level, Entity owner) {
        this(BambooEntities.WIND.get(), level);
        Vec3 look = owner.getLookAngle();
        this.setPos(owner.getX() + look.x * 1.5D, owner.getEyeY() - 0.3D + look.y * 1.5D, owner.getZ() + look.z * 1.5D);
        this.setDeltaMovement(look.scale(1.1D));
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
    }

    @Override
    public void tick() {
        super.tick();
        Vec3 vel = this.getDeltaMovement();
        this.setPos(this.getX() + vel.x, this.getY() + vel.y, this.getZ() + vel.z);

        if (this.level().isClientSide()) {
            for (int i = 0; i < 6; i++) {
                this.level().addParticle(ParticleTypes.CLOUD,
                        this.getX() + (this.random.nextDouble() - 0.5D) * 2.5D,
                        this.getY() + (this.random.nextDouble() - 0.5D) * 2.0D,
                        this.getZ() + (this.random.nextDouble() - 0.5D) * 2.5D,
                        vel.x * 0.2D, vel.y * 0.2D, vel.z * 0.2D);
            }
        } else {
            AABB box = this.getBoundingBox();
            int minX = (int) Math.floor(box.minX);
            int minY = (int) Math.floor(box.minY);
            int minZ = (int) Math.floor(box.minZ);
            int maxX = (int) Math.floor(box.maxX);
            int maxY = (int) Math.floor(box.maxY);
            int maxZ = (int) Math.floor(box.maxZ);
            for (int x = minX; x <= maxX; x++) {
                for (int y = minY; y <= maxY; y++) {
                    for (int z = minZ; z <= maxZ; z++) {
                        BlockPos pos = new BlockPos(x, y, z);
                        BlockState bs = this.level().getBlockState(pos);
                        if (bs.is(BlockTags.LEAVES)) {
                            this.level().destroyBlock(pos, true);
                        }
                    }
                }
            }
            List<Entity> targets = this.level().getEntities(this, box);
            for (Entity e : targets) {
                e.push(vel.x * 0.6D, 0.15D, vel.z * 0.6D);
            }
        }

        if (--life <= 0) {
            this.discard();
        }
    }

    @Override
    public boolean hurtServer(ServerLevel level, DamageSource source, float amount) {
        return false;
    }

    @Override
    protected void readAdditionalSaveData(ValueInput input) {
        this.life = input.getIntOr("life", 5);
    }

    @Override
    protected void addAdditionalSaveData(ValueOutput output) {
        output.putInt("life", this.life);
    }
}
