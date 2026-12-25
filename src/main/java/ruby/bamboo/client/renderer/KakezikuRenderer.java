package ruby.bamboo.client.renderer;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.state.EntityRenderState;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.core.Direction;
import net.minecraft.resources.Identifier;
import ruby.bamboo.BambooMod;
import ruby.bamboo.entity.KakezikuEntity;
import ruby.bamboo.entity.KakezikuMotive;

public class KakezikuRenderer extends EntityRenderer<KakezikuEntity, KakezikuRenderer.KakezikuRenderState> {

    private static final Identifier TEXTURE = Identifier.fromNamespaceAndPath(BambooMod.MOD_ID, "textures/entity/kakeziku.png");
    private static final Identifier WHITE = Identifier.fromNamespaceAndPath(BambooMod.MOD_ID, "textures/entity/white.png");

    private static final float HALF_THICK = 0.03125F;
    private static final float FRAME_R = 0.30F;
    private static final float FRAME_G = 0.20F;
    private static final float FRAME_B = 0.14F;

    public static class KakezikuRenderState extends EntityRenderState {
        public Direction direction = Direction.SOUTH;
        public KakezikuMotive motive = KakezikuMotive.TATU;
    }

    public KakezikuRenderer(EntityRendererProvider.Context ctx) {
        super(ctx);
        this.shadowRadius = 0.0F;
    }

    @Override
    public KakezikuRenderState createRenderState() {
        return new KakezikuRenderState();
    }

    @Override
    public void extractRenderState(KakezikuEntity entity, KakezikuRenderState state, float partialTick) {
        super.extractRenderState(entity, state, partialTick);
        state.direction = entity.getDirection();
        state.motive = entity.getMotive();
    }

    @Override
    public void submit(KakezikuRenderState state, PoseStack poseStack, SubmitNodeCollector collector, CameraRenderState camera) {
        poseStack.pushPose();
        poseStack.rotateDegrees(Axis.YP, -state.direction.toYRot());

        KakezikuMotive m = state.motive;
        float hw = m.sizeX / 32.0F;
        float hh = m.sizeY / 32.0F;
        float u0 = m.offsetX / 256.0F;
        float u1 = (m.offsetX + m.sizeX) / 256.0F;
        float v0 = m.offsetY / 256.0F;
        float v1 = (m.offsetY + m.sizeY) / 256.0F;
        int light = state.lightCoords;

        collector.submitCustomGeometry(poseStack, RenderTypes.entityCutout(TEXTURE), (pose, buffer) -> {
            quad(buffer, pose, light, 1.0F, 1.0F, 1.0F,
                    -hw, -hh, HALF_THICK, u0, v1,
                    hw, -hh, HALF_THICK, u1, v1,
                    hw, hh, HALF_THICK, u1, v0,
                    -hw, hh, HALF_THICK, u0, v0,
                    0.0F, 0.0F, 1.0F);
        });

        collector.submitCustomGeometry(poseStack, RenderTypes.entityCutout(WHITE), (pose, buffer) -> {
            quad(buffer, pose, light, FRAME_R, FRAME_G, FRAME_B,
                    hw, -hh, -HALF_THICK, 0.0F, 1.0F,
                    -hw, -hh, -HALF_THICK, 1.0F, 1.0F,
                    -hw, hh, -HALF_THICK, 1.0F, 0.0F,
                    hw, hh, -HALF_THICK, 0.0F, 0.0F,
                    0.0F, 0.0F, -1.0F);
            quad(buffer, pose, light, FRAME_R, FRAME_G, FRAME_B,
                    -hw, hh, HALF_THICK, 0.0F, 0.0F,
                    hw, hh, HALF_THICK, 1.0F, 0.0F,
                    hw, hh, -HALF_THICK, 1.0F, 1.0F,
                    -hw, hh, -HALF_THICK, 0.0F, 1.0F,
                    0.0F, 1.0F, 0.0F);
            quad(buffer, pose, light, FRAME_R, FRAME_G, FRAME_B,
                    -hw, -hh, -HALF_THICK, 0.0F, 0.0F,
                    hw, -hh, -HALF_THICK, 1.0F, 0.0F,
                    hw, -hh, HALF_THICK, 1.0F, 1.0F,
                    -hw, -hh, HALF_THICK, 0.0F, 1.0F,
                    0.0F, -1.0F, 0.0F);
            quad(buffer, pose, light, FRAME_R, FRAME_G, FRAME_B,
                    -hw, -hh, -HALF_THICK, 0.0F, 0.0F,
                    -hw, -hh, HALF_THICK, 1.0F, 0.0F,
                    -hw, hh, HALF_THICK, 1.0F, 1.0F,
                    -hw, hh, -HALF_THICK, 0.0F, 1.0F,
                    -1.0F, 0.0F, 0.0F);
            quad(buffer, pose, light, FRAME_R, FRAME_G, FRAME_B,
                    hw, -hh, HALF_THICK, 0.0F, 0.0F,
                    hw, -hh, -HALF_THICK, 1.0F, 0.0F,
                    hw, hh, -HALF_THICK, 1.0F, 1.0F,
                    hw, hh, HALF_THICK, 0.0F, 1.0F,
                    1.0F, 0.0F, 0.0F);
        });

        poseStack.popPose();
        super.submit(state, poseStack, collector, camera);
    }

    private static void quad(VertexConsumer buf, PoseStack.Pose pose, int light,
            float r, float g, float b,
            float x0, float y0, float z0, float u0, float v0,
            float x1, float y1, float z1, float u1, float v1,
            float x2, float y2, float z2, float u2, float v2,
            float x3, float y3, float z3, float u3, float v3,
            float nx, float ny, float nz) {
        vertex(buf, pose, light, r, g, b, x0, y0, z0, u0, v0, nx, ny, nz);
        vertex(buf, pose, light, r, g, b, x1, y1, z1, u1, v1, nx, ny, nz);
        vertex(buf, pose, light, r, g, b, x2, y2, z2, u2, v2, nx, ny, nz);
        vertex(buf, pose, light, r, g, b, x3, y3, z3, u3, v3, nx, ny, nz);
    }

    private static void vertex(VertexConsumer buf, PoseStack.Pose pose, int light,
            float r, float g, float b, float x, float y, float z, float u, float v,
            float nx, float ny, float nz) {
        buf.addVertex(pose, x, y, z)
                .setColor(r, g, b, 1.0F)
                .setUv(u, v)
                .setOverlay(OverlayTexture.NO_OVERLAY)
                .setLight(light)
                .setNormal(pose, nx, ny, nz);
    }
}
