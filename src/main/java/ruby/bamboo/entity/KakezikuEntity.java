package ruby.bamboo.entity;

import ruby.bamboo.core.init.BambooEntities;
import java.util.Optional;
import java.util.List;
import java.util.ArrayList;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.decoration.HangingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.Nullable;
import ruby.bamboo.core.init.BambooItems;

public class KakezikuEntity extends HangingEntity {
    private static final EntityDataAccessor<Integer> DATA_MOTIVE = SynchedEntityData.defineId(
            KakezikuEntity.class, EntityDataSerializers.INT);

    public KakezikuEntity(EntityType<? extends KakezikuEntity> type, Level level) {
        super(type, level);
    }

    public KakezikuEntity(EntityType<? extends KakezikuEntity> type, Level level, BlockPos pos, Direction direction, KakezikuMotive motive) {
        super(type, level, pos);
        this.setMotive(motive);
        this.setDirection(direction);
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(DATA_MOTIVE, KakezikuMotive.TATU.ordinal());
    }

    public KakezikuMotive getMotive() {
        return KakezikuMotive.byOrdinal(this.entityData.get(DATA_MOTIVE));
    }

    public void setMotive(KakezikuMotive motive) {
        this.entityData.set(DATA_MOTIVE, motive.ordinal());
    }

    @Override
    protected AABB calculateBoundingBox(BlockPos pos, Direction direction) {
        KakezikuMotive motive = this.getMotive();
        double width = motive.sizeX / 16.0D;
        double height = motive.sizeY / 16.0D;
        Vec3 attached = Vec3.atCenterOf(pos).relative(direction, -0.46875D);
        double vOff = (motive.sizeY % 32 == 0) ? 0.5D : 0.0D;
        Vec3 center = attached.relative(Direction.UP, vOff);
        Direction.Axis axis = direction.getAxis();
        double xSize = axis == Direction.Axis.X ? 0.0625D : width;
        double zSize = axis == Direction.Axis.Z ? 0.0625D : width;
        return AABB.ofSize(center, xSize, height, zSize);
    }

    /**
     * 以點擊的方塊為頂端往下數牆面：三格高的掛軸需要三格牆，兩格的需要兩格。
     * 從放得下而且不與其他掛飾重疊的圖案中隨機挑一張。
     */
    public static Optional<KakezikuEntity> create(Level level, BlockPos clicked, Direction face) {
        int depth = 0;
        while (depth < 3 && level.getBlockState(clicked.below(depth)).isFaceSturdy(level, clicked.below(depth), face)) {
            depth++;
        }
        // 兩種高度的上緣都在錨點上方一格
        BlockPos anchor = clicked.relative(face).below();
        List<KakezikuEntity> fitting = new ArrayList<>();
        for (KakezikuMotive motive : KakezikuMotive.values()) {
            if (motive.sizeY / 16 <= depth) {
                KakezikuEntity entity = new KakezikuEntity(BambooEntities.KAKEZIKU.get(), level, anchor, face, motive);
                if (entity.survives() && level.noCollision(entity)) {
                    fitting.add(entity);
                }
            }
        }
        return fitting.isEmpty() ? Optional.empty() : Optional.of(fitting.get(level.getRandom().nextInt(fitting.size())));
    }

    /** 牆被拆掉也不會掉落，只檢查有沒有和其他掛飾重疊。 */
    @Override
    public boolean survives() {
        return !this.isRemoved() && this.canCoexist(false);
    }

    @Override
    public void dropItem(ServerLevel level, @Nullable Entity causedBy) {
        this.spawnAtLocation(level, new ItemStack(BambooItems.KAKEZIKU.get()));
    }

    @Override
    public void playPlacementSound() {
        this.level().playSound(null, this.getPos(), SoundEvents.PAINTING_PLACE, SoundSource.BLOCKS, 1.0F, 1.0F);
    }

    @Override
    protected void addAdditionalSaveData(ValueOutput output) {
        super.addAdditionalSaveData(output);
        output.putByte("Facing", (byte) this.getDirection().get2DDataValue());
        output.putString("Motive", this.getMotive().title);
        output.putInt("TileX", this.getPos().getX());
        output.putInt("TileY", this.getPos().getY());
        output.putInt("TileZ", this.getPos().getZ());
    }

    @Override
    protected void readAdditionalSaveData(ValueInput input) {
        BlockPos storedPos = input.read("block_pos", BlockPos.CODEC).orElse(null);
        if (storedPos != null && storedPos.closerThan(this.blockPosition(), 16.0)) {
            this.pos = storedPos;
        } else {
            BlockPos fallback = this.pos != null ? this.pos : this.blockPosition();
            int tx = input.getIntOr("TileX", fallback.getX());
            int ty = input.getIntOr("TileY", fallback.getY());
            int tz = input.getIntOr("TileZ", fallback.getZ());
            this.pos = new BlockPos(tx, ty, tz);
        }
        String motiveTitle = input.getStringOr("Motive", KakezikuMotive.TATU.title);
        this.setMotive(KakezikuMotive.byTitle(motiveTitle));
        byte facing = input.getByteOr("Facing", (byte) Direction.SOUTH.get2DDataValue());
        this.setDirection(Direction.from2DDataValue(facing));
    }

    @Override
    public void onSyncedDataUpdated(EntityDataAccessor<?> key) {
        super.onSyncedDataUpdated(key);
        if (key.equals(DATA_MOTIVE)) {
            this.recalculateBoundingBox();
        }
    }

    @Override
    public ItemStack getPickResult() {
        return new ItemStack(BambooItems.KAKEZIKU.get());
    }
}
