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
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.phys.Vec3;
import ruby.bamboo.core.init.BambooDataComponents;
import ruby.bamboo.core.init.BambooItems;

public class FigureEntity extends Entity {
    private static final EntityDataAccessor<String> DATA_ENTITY_ID = SynchedEntityData.defineId(
            FigureEntity.class, EntityDataSerializers.STRING);
    private static final EntityDataAccessor<Float> DATA_YAW = SynchedEntityData.defineId(
            FigureEntity.class, EntityDataSerializers.FLOAT);
    private static final EntityDataAccessor<Float> DATA_SCALE = SynchedEntityData.defineId(
            FigureEntity.class, EntityDataSerializers.FLOAT);

    private static final float[] SCALE_STEPS = {-1.0F, 0.35F, 0.5F, 0.75F, 1.0F};

    public FigureEntity(EntityType<? extends FigureEntity> type, Level level) {
        super(type, level);
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        builder.define(DATA_ENTITY_ID, "minecraft:pig");
        builder.define(DATA_YAW, 0.0F);
        builder.define(DATA_SCALE, -1.0F);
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
        return this.entityData.get(DATA_SCALE);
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
        if (!this.level().isClientSide()) {
            if (player.isShiftKeyDown()) {
                float cur = getFigureScale();
                int nextIdx = 0;
                for (int i = 0; i < SCALE_STEPS.length; i++) {
                    if (Math.abs(SCALE_STEPS[i] - cur) < 0.01F) {
                        nextIdx = (i + 1) % SCALE_STEPS.length;
                        break;
                    }
                }
                setFigureScale(SCALE_STEPS[nextIdx]);
            } else {
                setFigureYaw((getFigureYaw() + 45.0F) % 360.0F);
            }
        }
        return InteractionResult.SUCCESS;
    }

    @Override
    public boolean hurtServer(ServerLevel level, DamageSource source, float amount) {
        if (!this.isRemoved()) {
            ItemStack fig = new ItemStack(BambooItems.MONSTER_FIGURE.get());
            fig.set(BambooDataComponents.FIGURE_ENTITY_ID.get(), getStoredEntityId());
            this.spawnAtLocation(level, fig);
            this.discard();
        }
        return true;
    }

    @Override
    protected void readAdditionalSaveData(ValueInput input) {
        setStoredEntityId(input.getStringOr("entityId", "minecraft:pig"));
        setFigureYaw(input.getFloatOr("figureYaw", 0.0F));
        setFigureScale(input.getFloatOr("figureScale", -1.0F));
    }

    @Override
    protected void addAdditionalSaveData(ValueOutput output) {
        output.putString("entityId", getStoredEntityId());
        output.putFloat("figureYaw", getFigureYaw());
        output.putFloat("figureScale", getFigureScale());
    }
}
