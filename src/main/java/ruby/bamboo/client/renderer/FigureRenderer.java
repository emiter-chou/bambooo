package ruby.bamboo.client.renderer;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.state.EntityRenderState;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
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
import ruby.bamboo.entity.FigureEntity;

public class FigureRenderer extends EntityRenderer<FigureEntity, FigureRenderer.FigureRenderState> {
    private static final Identifier WHITE = Identifier.fromNamespaceAndPath(BambooMod.MOD_ID, "textures/entity/white.png");
    private static final int CACHE_MAX = 64;
    private static final int FAILED_MAX = 128;
    private static int cachedLevelId = -1;
    private static final Map<String, Entity> DUMMY_CACHE = new LinkedHashMap<>() {
        @Override
        protected boolean removeEldestEntry(Map.Entry<String, Entity> eldest) {
            return size() > CACHE_MAX;
        }
    };
    private static final Set<String> FAILED_KEYS = new HashSet<>();

    public static class FigureRenderState extends EntityRenderState {
        public @Nullable EntityRenderState dummyState;
        public @Nullable EntityRenderer<Entity, EntityRenderState> dummyRenderer;
        public String entityId = "";
        public float figureYaw;
        public float figureScale = 0.5F;
    }

    public FigureRenderer(EntityRendererProvider.Context context) {
        super(context);
        this.shadowRadius = 0.25F;
    }

    @Override
    public FigureRenderState createRenderState() {
        return new FigureRenderState();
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
            BambooMod.LOGGER.error("FigureRenderer failed for {}", key, t);
        }
    }

    private static @Nullable Entity getOrCreateDummy(Level level, String entityId) {
        if (entityId == null || entityId.isEmpty() || "bamboomod:figure".equals(entityId)) {
            return null;
        }
        syncLevelCache(level);
        String key = System.identityHashCode(level) + ":" + entityId;
        if (FAILED_KEYS.contains(key)) {
            return null;
        }
        Entity cached = DUMMY_CACHE.get(key);
        if (cached != null) {
            return cached;
        }
        try {
            Identifier parsed = Identifier.tryParse(entityId);
            Optional<EntityType<?>> opt = parsed != null ? BuiltInRegistries.ENTITY_TYPE.getOptional(parsed) : Optional.empty();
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
    public void extractRenderState(FigureEntity entity, FigureRenderState state, float partialTick) {
        super.extractRenderState(entity, state, partialTick);
        state.figureYaw = entity.getFigureYaw();
        state.dummyState = null;
        state.dummyRenderer = null;
        state.entityId = entity.getStoredEntityId();

        Level level = entity.level();
        syncLevelCache(level);
        String key = System.identityHashCode(level) + ":" + state.entityId;
        if (FAILED_KEYS.contains(key)) {
            state.figureScale = 0.5F;
            return;
        }
        Entity dummy = getOrCreateDummy(level, state.entityId);
        if (dummy == null) {
            state.figureScale = 0.5F;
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
            dummy.setYRot(0.0F);
            dummy.yRotO = 0.0F;
            dummy.setXRot(0.0F);
            dummy.xRotO = 0.0F;
            dummy.tickCount = 4;
            if (dummy instanceof LivingEntity le) {
                le.yBodyRot = 0.0F;
                le.yBodyRotO = 0.0F;
                le.yHeadRot = 0.0F;
                le.yHeadRotO = 0.0F;
                le.hurtTime = 0;
                le.deathTime = 0;
            }
            EntityRenderer<Entity, EntityRenderState> renderer =
                    (EntityRenderer<Entity, EntityRenderState>) this.entityRenderDispatcher.getRenderer(dummy);
            if (renderer == null || renderer == (EntityRenderer<?, ?>) this) {
                state.figureScale = 0.5F;
                return;
            }
            EntityRenderState ds = renderer.createRenderState();
            renderer.extractRenderState(dummy, ds, 0.0F);
            ds.lightCoords = state.lightCoords;
            ds.nameTag = null;
            ds.scoreText = null;
            ds.shadowRadius = 0.0F;
            ds.shadowPieces.clear();
            ds.displayFireAnimation = false;
            ds.outlineColor = 0;
            state.dummyState = ds;
            state.dummyRenderer = renderer;
            float rawScale = entity.getFigureScale();
            state.figureScale = rawScale > 0.0F
                    ? rawScale
                    : Math.min(1.0F, 0.5F / Math.max(0.25F, dummy.getBbHeight()));
        } catch (Throwable t) {
            logFailureOnce(key, t);
            state.dummyState = null;
            state.dummyRenderer = null;
            state.figureScale = 0.5F;
        }
    }

    @Override
    public void submit(FigureRenderState state, PoseStack poseStack, SubmitNodeCollector collector, CameraRenderState camera) {
        int l = state.lightCoords;
        boolean hasDummy = state.dummyState != null && state.dummyRenderer != null;
        collector.submitCustomGeometry(poseStack, RenderTypes.entityCutout(WHITE), (pose, buf) -> {
            // Thin pedestal base
            box(buf, pose, l, -0.25F, 0.0F, -0.25F, 0.25F, 0.04F, 0.25F, 0.35F, 0.30F, 0.25F);
            if (!hasDummy) {
                // Fallback statue body when mob type cannot be created
                box(buf, pose, l, -0.14F, 0.04F, -0.14F, 0.14F, 0.45F, 0.14F, 0.85F, 0.78F, 0.65F);
            }
        });
        if (hasDummy) {
            poseStack.pushPose();
            poseStack.translate(0.0D, 0.04D, 0.0D);
            poseStack.rotateDegrees(Axis.YP, -state.figureYaw);
            poseStack.scale(state.figureScale, state.figureScale, state.figureScale);
            try {
                state.dummyRenderer.submit(state.dummyState, poseStack, collector, camera);
            } catch (Throwable t) {
                logFailureOnce("submit:" + state.entityId, t);
            }
            poseStack.popPose();
        }
    }

    private static void box(com.mojang.blaze3d.vertex.VertexConsumer buf, PoseStack.Pose pose, int l,
            float x0, float y0, float z0, float x1, float y1, float z1, float r, float g, float b) {
        quad(buf, pose, l, r, g, b, x0, y1, z1, x1, y1, z1, x1, y1, z0, x0, y1, z0);
        quad(buf, pose, l, r, g, b, x0, y0, z0, x1, y0, z0, x1, y0, z1, x0, y0, z1);
        quad(buf, pose, l, r, g, b, x0, y0, z1, x1, y0, z1, x1, y1, z1, x0, y1, z1);
        quad(buf, pose, l, r, g, b, x1, y0, z0, x0, y0, z0, x0, y1, z0, x1, y1, z0);
        quad(buf, pose, l, r, g, b, x0, y0, z0, x0, y0, z1, x0, y1, z1, x0, y1, z0);
        quad(buf, pose, l, r, g, b, x1, y0, z1, x1, y0, z0, x1, y1, z0, x1, y1, z1);
    }

    private static void quad(com.mojang.blaze3d.vertex.VertexConsumer buf, PoseStack.Pose pose, int l,
            float r, float g, float b,
            float x0, float y0, float z0, float x1, float y1, float z1,
            float x2, float y2, float z2, float x3, float y3, float z3) {
        buf.addVertex(pose, x0, y0, z0).setColor(r, g, b, 1.0F).setUv(0, 0).setOverlay(OverlayTexture.NO_OVERLAY).setLight(l).setNormal(pose, 0, 1, 0);
        buf.addVertex(pose, x1, y1, z1).setColor(r, g, b, 1.0F).setUv(1, 0).setOverlay(OverlayTexture.NO_OVERLAY).setLight(l).setNormal(pose, 0, 1, 0);
        buf.addVertex(pose, x2, y2, z2).setColor(r, g, b, 1.0F).setUv(1, 1).setOverlay(OverlayTexture.NO_OVERLAY).setLight(l).setNormal(pose, 0, 1, 0);
        buf.addVertex(pose, x3, y3, z3).setColor(r, g, b, 1.0F).setUv(0, 1).setOverlay(OverlayTexture.NO_OVERLAY).setLight(l).setNormal(pose, 0, 1, 0);
    }
}
