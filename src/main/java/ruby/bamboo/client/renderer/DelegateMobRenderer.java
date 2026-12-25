package ruby.bamboo.client.renderer;

import com.mojang.blaze3d.vertex.PoseStack;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.state.EntityRenderState;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntitySpawnRequest;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.Level;
import org.jspecify.annotations.Nullable;
import ruby.bamboo.BambooMod;

public class DelegateMobRenderer<T extends LivingEntity> extends EntityRenderer<T, DelegateMobRenderer.DelegateRenderState> {
    private static final int FAILED_MAX = 64;
    private static int cachedLevelId = -1;
    private static final Map<String, Entity> DUMMY_CACHE = new LinkedHashMap<>() {
        @Override
        protected boolean removeEldestEntry(Map.Entry<String, Entity> eldest) {
            return size() > 32;
        }
    };
    private static final Set<String> FAILED_KEYS = new HashSet<>();

    private final String targetEntityId;

    public static class DelegateRenderState extends EntityRenderState {
        public @Nullable EntityRenderState dummyState;
        public @Nullable EntityRenderer<Entity, EntityRenderState> dummyRenderer;
    }

    public DelegateMobRenderer(EntityRendererProvider.Context context, String targetEntityId) {
        super(context);
        this.targetEntityId = targetEntityId;
        this.shadowRadius = 0.5F;
    }

    @Override
    public DelegateRenderState createRenderState() {
        return new DelegateRenderState();
    }

    private static void syncLevelCache(Level level) {
        int lid = System.identityHashCode(level);
        if (lid != cachedLevelId) {
            DUMMY_CACHE.clear();
            FAILED_KEYS.clear();
            cachedLevelId = lid;
        }
    }

    private static void logFailureOnce(String key, Throwable t) {
        if (FAILED_KEYS.size() >= FAILED_MAX) {
            FAILED_KEYS.clear();
        }
        if (FAILED_KEYS.add(key)) {
            BambooMod.LOGGER.error("DelegateMobRenderer failed for {}", key, t);
        }
    }

    private @Nullable Entity getOrCreateDummy(Level level) {
        syncLevelCache(level);
        String key = System.identityHashCode(level) + ":" + this.targetEntityId;
        if (FAILED_KEYS.contains(key)) {
            return null;
        }
        Entity cached = DUMMY_CACHE.get(key);
        if (cached != null) {
            return cached;
        }
        try {
            Identifier id = Identifier.tryParse(this.targetEntityId);
            Optional<EntityType<?>> opt = id != null ? BuiltInRegistries.ENTITY_TYPE.getOptional(id) : Optional.empty();
            if (opt.isEmpty()) {
                return null;
            }
            Entity dummy = opt.get().create(level, new EntitySpawnRequest(EntitySpawnReason.SPAWNER, true));
            if (dummy != null) {
                dummy.setId(-1);
                DUMMY_CACHE.put(key, dummy);
            }
            return dummy;
        } catch (Throwable t) {
            logFailureOnce(key, t);
            return null;
        }
    }

    @Override
    @SuppressWarnings("unchecked")
    public void extractRenderState(T entity, DelegateRenderState state, float partialTick) {
        super.extractRenderState(entity, state, partialTick);
        state.dummyState = null;
        state.dummyRenderer = null;
        Level level = entity.level();
        syncLevelCache(level);
        String key = System.identityHashCode(level) + ":" + this.targetEntityId;
        if (FAILED_KEYS.contains(key)) {
            return;
        }
        Entity dummy = getOrCreateDummy(level);
        if (dummy == null) {
            return;
        }
        try {
            double ex = entity.getX();
            double ey = entity.getY();
            double ez = entity.getZ();
            dummy.setPos(ex, ey, ez);
            dummy.xo = ex;
            dummy.yo = ey;
            dummy.zo = ez;
            dummy.xOld = ex;
            dummy.yOld = ey;
            dummy.zOld = ez;
            dummy.setYRot(entity.getYRot());
            dummy.yRotO = entity.yRotO;
            dummy.setXRot(entity.getXRot());
            dummy.xRotO = entity.xRotO;
            dummy.tickCount = entity.tickCount;
            if (dummy instanceof LivingEntity le) {
                le.yBodyRot = entity.yBodyRot;
                le.yBodyRotO = entity.yBodyRotO;
                le.yHeadRot = entity.yHeadRot;
                le.yHeadRotO = entity.yHeadRotO;
                le.hurtTime = entity.hurtTime;
                le.deathTime = entity.deathTime;
            }
            EntityRenderer<Entity, EntityRenderState> renderer =
                    (EntityRenderer<Entity, EntityRenderState>) this.entityRenderDispatcher.getRenderer(dummy);
            if (renderer == null || renderer == (EntityRenderer<?, ?>) this) {
                return;
            }
            EntityRenderState ds = renderer.createRenderState();
            renderer.extractRenderState(dummy, ds, partialTick);
            ds.lightCoords = state.lightCoords;
            ds.nameTag = null;
            ds.scoreText = null;
            ds.shadowRadius = 0.0F;
            ds.shadowPieces.clear();
            state.dummyState = ds;
            state.dummyRenderer = renderer;
        } catch (Throwable t) {
            logFailureOnce(key, t);
            state.dummyState = null;
            state.dummyRenderer = null;
        }
    }

    @Override
    public void submit(DelegateRenderState state, PoseStack poseStack, SubmitNodeCollector collector, CameraRenderState camera) {
        if (state.dummyState != null && state.dummyRenderer != null) {
            try {
                state.dummyRenderer.submit(state.dummyState, poseStack, collector, camera);
            } catch (Throwable t) {
                logFailureOnce("submit:" + this.targetEntityId, t);
            }
        }
    }
}
