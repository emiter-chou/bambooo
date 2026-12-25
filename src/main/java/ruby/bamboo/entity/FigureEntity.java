package ruby.bamboo.entity;

import net.minecraft.world.entity.Pose;
import net.minecraft.world.entity.MoverType;
import net.minecraft.world.entity.EntityDimensions;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.nbt.CompoundTag;
import ruby.bamboo.util.NbtUtil;
import ruby.bamboo.network.FigureOpenPacket;
import ruby.bamboo.network.BambooNetwork;
import ruby.bamboo.item.MonsterFigureItem;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.CustomData;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.phys.Vec3;
import ruby.bamboo.core.init.BambooEntities;

public class FigureEntity extends Entity {
    private static final EntityDataAccessor<String> DATA_ENTITY_ID = SynchedEntityData.defineId(
            FigureEntity.class, EntityDataSerializers.STRING);
    private static final EntityDataAccessor<Float> DATA_YAW = SynchedEntityData.defineId(
            FigureEntity.class, EntityDataSerializers.FLOAT);
    private static final EntityDataAccessor<Float> DATA_SCALE = SynchedEntityData.defineId(
            FigureEntity.class, EntityDataSerializers.FLOAT);

    private static final EntityDataAccessor<CustomData> DATA_CAPTURED = SynchedEntityData.defineId(
            FigureEntity.class, BambooEntities.CUSTOM_DATA_SERIALIZER.get());

    /** 關節角度 {部位: [x, y, z]}（度）。 */
    private static final EntityDataAccessor<CustomData> DATA_POSE = SynchedEntityData.defineId(
            FigureEntity.class, BambooEntities.CUSTOM_DATA_SERIALIZER.get());

    public FigureEntity(EntityType<? extends FigureEntity> type, Level level) {
        super(type, level);
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        builder.define(DATA_ENTITY_ID, "minecraft:pig");
        builder.define(DATA_YAW, 0.0F);
        builder.define(DATA_SCALE, -1.0F);
        builder.define(DATA_CAPTURED, CustomData.EMPTY);
        builder.define(DATA_POSE, CustomData.EMPTY);
    }

    @Override
    public void onSyncedDataUpdated(EntityDataAccessor<?> accessor) {
        super.onSyncedDataUpdated(accessor);
        this.refreshDimensions();
    }

    /** 擺設要落地，不會浮在空中。 */
    @Override
    public void tick() {
        super.tick();
        if (this.level().isClientSide() || this.isNoGravity()) {
            return;
        }
        Vec3 delta = this.getDeltaMovement();
        this.setDeltaMovement(delta.x * 0.9D, this.onGround() ? 0.0D : Math.max(delta.y - 0.08D, -3.0D), delta.z * 0.9D);
        this.move(MoverType.SELF, this.getDeltaMovement());
    }

    public void setFigure(MonsterFigureItem.FigureData figure) {
        this.setStoredEntityId(figure.entityId());
        this.setStoredData(figure.data());
        this.setFigureScale(figure.scale());
        this.entityData.set(DATA_POSE, figure.pose());
        this.refreshDimensions();
    }

    /** 收回成物品，大小與姿勢都保留。 */
    public ItemStack toStack() {
        return MonsterFigureItem.create(this.getStoredEntityId(), this.getStoredData(), this.getFigureScale(), this.entityData.get(DATA_POSE));
    }

    public CompoundTag getFigurePose() {
        return this.entityData.get(DATA_POSE).copyTag();
    }

    public void setFigurePose(CompoundTag pose) {
        this.entityData.set(DATA_POSE, CustomData.of(pose));
    }

    @Override
    public EntityDimensions getDimensions(Pose pose) {
        return NbtUtil.entityType(this.getStoredEntityId()).map(EntityType::getDimensions)
                .orElse(EntityDimensions.fixed(0.5F, 0.5F)).scale(this.getFigureScale());
    }

    @Override
    public boolean isPushable() {
        return false;
    }

    @Override
    public ItemStack getPickResult() {
        return this.toStack();
    }

    public CustomData getStoredData() {
        return this.entityData.get(DATA_CAPTURED);
    }

    public void setStoredData(CustomData data) {
        this.entityData.set(DATA_CAPTURED, data);
    }

    public String getStoredEntityId() {
        return this.entityData.get(DATA_ENTITY_ID);
    }

    public void setStoredEntityId(String id) {
        this.entityData.set(DATA_ENTITY_ID, id == null ? "minecraft:pig" : id);
    }

    public float getFigureYaw() {
        return this.entityData.get(DATA_YAW);
    }

    public void setFigureYaw(float yaw) {
        this.entityData.set(DATA_YAW, yaw);
    }

    public float getFigureScale() {
        float scale = this.entityData.get(DATA_SCALE);
        return scale > 0.0F ? scale : MonsterFigureItem.defaultScale(this.getStoredEntityId());
    }

    public void setFigureScale(float scale) {
        this.entityData.set(DATA_SCALE, scale);
    }

    @Override
    public boolean isPickable() {
        return true;
    }

    @Override
    public InteractionResult interact(Player player, InteractionHand hand, Vec3 location) {
        if (player instanceof ServerPlayer serverPlayer) {
            BambooNetwork.send(serverPlayer, new FigureOpenPacket(this.getId()));
        }
        return InteractionResult.SUCCESS;
    }

    @Override
    public boolean hurtServer(ServerLevel level, DamageSource source, float amount) {
        if (!this.isRemoved()) {
            this.spawnAtLocation(level, this.toStack());
            this.discard();
        }
        return true;
    }

    @Override
    protected void readAdditionalSaveData(ValueInput input) {
        setStoredEntityId(input.getStringOr("entityId", "minecraft:pig"));
        setStoredData(input.read("capturedData", CustomData.CODEC).orElse(CustomData.EMPTY));
        setFigureYaw(input.getFloatOr("figureYaw", 0.0F));
        setFigureScale(input.getFloatOr("figureScale", -1.0F));
        this.entityData.set(DATA_POSE, input.read("figurePose", CustomData.CODEC).orElse(CustomData.EMPTY));
    }

    @Override
    protected void addAdditionalSaveData(ValueOutput output) {
        output.putString("entityId", getStoredEntityId());
        if (!getStoredData().isEmpty()) {
            output.store("capturedData", CustomData.CODEC, getStoredData());
        }
        output.putFloat("figureYaw", getFigureYaw());
        output.putFloat("figureScale", getFigureScale());
        if (!this.entityData.get(DATA_POSE).isEmpty()) {
            output.store("figurePose", CustomData.CODEC, this.entityData.get(DATA_POSE));
        }
    }
}
