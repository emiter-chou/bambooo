package ruby.bamboo.client.renderer;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import java.util.EnumMap;
import java.util.EnumSet;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.EntityRenderDispatcher;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.state.EntityRenderState;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.util.context.ContextKey;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntitySpawnRequest;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.Level;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.RenderLivingEvent;
import org.jspecify.annotations.Nullable;
import ruby.bamboo.BambooMod;
import ruby.bamboo.transform.TransformType;

@EventBusSubscriber(modid = BambooMod.MOD_ID, value = Dist.CLIENT)
public final class TransformRenderHandler {
    public static final ContextKey<TransformType> TRANSFORM_KEY =
            new ContextKey<>(Identifier.fromNamespaceAndPath(BambooMod.MOD_ID, "transform_type"));

    private static final Map<TransformType, Entity> DUMMY_CACHE = new EnumMap<>(TransformType.class);
    private static final Set<TransformType> FAILED_TYPES = EnumSet.noneOf(TransformType.class);
    private static int cachedLevelId = -1;

    private TransformRenderHandler() {
    }

    private static void syncLevelCache(Level level) {
        int lid = System.identityHashCode(level);
        if (lid != cachedLevelId) {
            DUMMY_CACHE.clear();
            FAILED_TYPES.clear();
            cachedLevelId = lid;
        }
    }

    private static void logFailureOnce(TransformType type, Throwable t) {
        if (FAILED_TYPES.add(type)) {
            BambooMod.LOGGER.error("TransformRenderHandler failed for {}", type, t);
        }
    }

    private static @Nullable Entity getDummy(Level level, TransformType type) {
        syncLevelCache(level);
        if (FAILED_TYPES.contains(type)) {
            return null;
        }
        Entity existing = DUMMY_CACHE.get(type);
        if (existing != null) {
            return existing;
        }
        String entityId = switch (type) {
            case SQUID -> "minecraft:squid";
            case BAT -> "minecraft:bat";
            case FOX -> "minecraft:fox";
            case DOLPHIN -> "minecraft:dolphin";
            default -> null;
        };
        if (entityId == null) {
            return null;
        }
        try {
            Optional<EntityType<?>> opt = BuiltInRegistries.ENTITY_TYPE.getOptional(Identifier.tryParse(entityId));
            if (opt.isEmpty()) {
                return null;
            }
            Entity created = opt.get().create(level, new EntitySpawnRequest(EntitySpawnReason.SPAWNER, true));
            if (created != null) {
                created.setId(-1);
                DUMMY_CACHE.put(type, created);
            }
            return created;
        } catch (Throwable t) {
            logFailureOnce(type, t);
            return null;
        }
    }

    @SubscribeEvent
    @SuppressWarnings("unchecked")
    public static void onRenderLivingPre(RenderLivingEvent.Pre<?, ?, ?> event) {
        LivingEntityRenderState state = event.getRenderState();
        TransformType tf = state.getRenderData(TRANSFORM_KEY);
        if (tf == null || tf == TransformType.NONE) {
            return;
        }
        Minecraft mc = Minecraft.getInstance();
        if (mc.level == null) {
            return;
        }
        syncLevelCache(mc.level);
        if (FAILED_TYPES.contains(tf)) {
            return;
        }
        Entity dummy = getDummy(mc.level, tf);
        if (dummy == null) {
            return;
        }
        try {
            dummy.setPos(state.x, state.y, state.z);
            dummy.xo = state.x;
            dummy.yo = state.y;
            dummy.zo = state.z;
            dummy.xOld = state.x;
            dummy.yOld = state.y;
            dummy.zOld = state.z;
            dummy.setYRot(state.bodyRot);
            dummy.yRotO = state.bodyRot;
            dummy.setXRot(state.xRot);
            dummy.xRotO = state.xRot;
            if (dummy instanceof LivingEntity le) {
                le.yBodyRot = state.bodyRot;
                le.yBodyRotO = state.bodyRot;
                le.yHeadRot = state.bodyRot + state.yRot;
                le.yHeadRotO = le.yHeadRot;
                le.hurtTime = 0;
                le.deathTime = 0;
            }
            EntityRenderDispatcher dispatcher = mc.getEntityRenderDispatcher();
            EntityRenderer<Entity, EntityRenderState> renderer =
                    (EntityRenderer<Entity, EntityRenderState>) dispatcher.getRenderer(dummy);
            if (renderer == null) {
                return;
            }
            EntityRenderState ds = renderer.createRenderState();
            renderer.extractRenderState(dummy, ds, state.partialTick);
            ds.lightCoords = state.lightCoords;
            ds.nameTag = null;
            ds.scoreText = null;
            ds.shadowRadius = 0.0F;
            ds.shadowPieces.clear();
            event.setCanceled(true);

            PoseStack poseStack = event.getPoseStack();
            SubmitNodeCollector collector = event.getSubmitNodeCollector();
            poseStack.pushPose();
            poseStack.rotateDegrees(Axis.YP, 0.0F);
            renderer.submit(ds, poseStack, collector, new CameraRenderState());
            poseStack.popPose();
        } catch (Throwable t) {
            logFailureOnce(tf, t);
        }
    }
}
