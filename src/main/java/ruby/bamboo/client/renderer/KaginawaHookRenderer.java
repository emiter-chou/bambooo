package ruby.bamboo.client.renderer;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.state.EntityRenderState;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.Identifier;
import ruby.bamboo.BambooMod;
import ruby.bamboo.entity.KaginawaHookEntity;

public class KaginawaHookRenderer extends EntityRenderer<KaginawaHookEntity, EntityRenderState> {
    private static final Identifier WHITE = Identifier.fromNamespaceAndPath(BambooMod.MOD_ID, "textures/entity/white.png");

    public KaginawaHookRenderer(EntityRendererProvider.Context context) {
        super(context);
    }

    @Override
    public EntityRenderState createRenderState() {
        return new EntityRenderState();
    }

    @Override
    public void submit(EntityRenderState state, PoseStack poseStack, SubmitNodeCollector collector, CameraRenderState camera) {
        float r = 0.08F;
        collector.submitCustomGeometry(poseStack, RenderTypes.entityCutout(WHITE), (pose, buf) -> {
            quad(buf, pose, state.lightCoords, -r, -r, r, r, -r, r, r, r, r, -r, r, r);
            quad(buf, pose, state.lightCoords, r, -r, -r, -r, -r, -r, -r, r, -r, r, r, -r);
            quad(buf, pose, state.lightCoords, -r, r, r, r, r, r, r, r, -r, -r, r, -r);
            quad(buf, pose, state.lightCoords, -r, -r, -r, r, -r, -r, r, -r, r, -r, -r, r);
            quad(buf, pose, state.lightCoords, -r, -r, -r, -r, -r, r, -r, r, r, -r, r, -r);
            quad(buf, pose, state.lightCoords, r, -r, r, r, -r, -r, r, r, -r, r, r, r);
        });
    }

    private static void quad(VertexConsumer buf, PoseStack.Pose pose, int light,
            float x0, float y0, float z0, float x1, float y1, float z1,
            float x2, float y2, float z2, float x3, float y3, float z3) {
        buf.addVertex(pose, x0, y0, z0).setColor(0.25F, 0.25F, 0.28F, 1.0F).setUv(0, 0).setOverlay(OverlayTexture.NO_OVERLAY).setLight(light).setNormal(pose, 0, 1, 0);
        buf.addVertex(pose, x1, y1, z1).setColor(0.25F, 0.25F, 0.28F, 1.0F).setUv(1, 0).setOverlay(OverlayTexture.NO_OVERLAY).setLight(light).setNormal(pose, 0, 1, 0);
        buf.addVertex(pose, x2, y2, z2).setColor(0.25F, 0.25F, 0.28F, 1.0F).setUv(1, 1).setOverlay(OverlayTexture.NO_OVERLAY).setLight(light).setNormal(pose, 0, 1, 0);
        buf.addVertex(pose, x3, y3, z3).setColor(0.25F, 0.25F, 0.28F, 1.0F).setUv(0, 1).setOverlay(OverlayTexture.NO_OVERLAY).setLight(light).setNormal(pose, 0, 1, 0);
    }
}
