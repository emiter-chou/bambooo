package ruby.bamboo.client.renderer;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.state.EntityRenderState;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.Identifier;
import ruby.bamboo.BambooMod;
import ruby.bamboo.entity.FishingBobberEntity;

public class FishingBobberRenderer extends EntityRenderer<FishingBobberEntity, FishingBobberRenderer.BobberState> {
    private static final Identifier WHITE = Identifier.fromNamespaceAndPath(BambooMod.MOD_ID, "textures/entity/white.png");

    public static class BobberState extends EntityRenderState {
        public boolean biting;
    }

    public FishingBobberRenderer(EntityRendererProvider.Context context) {
        super(context);
    }

    @Override
    public BobberState createRenderState() {
        return new BobberState();
    }

    @Override
    public void extractRenderState(FishingBobberEntity entity, BobberState state, float partialTick) {
        super.extractRenderState(entity, state, partialTick);
        state.biting = entity.isBiting();
    }

    @Override
    public void submit(BobberState state, PoseStack poseStack, SubmitNodeCollector collector, CameraRenderState camera) {
        float r = 0.09F;
        float cr = state.biting ? 1.0F : 0.9F;
        float cg = state.biting ? 0.85F : 0.2F;
        float cb = 0.2F;
        collector.submitCustomGeometry(poseStack, RenderTypes.entityCutout(WHITE), (pose, buf) -> {
            buf.addVertex(pose, -r, -r, r).setColor(cr, cg, cb, 1.0F).setUv(0, 0).setOverlay(OverlayTexture.NO_OVERLAY).setLight(state.lightCoords).setNormal(pose, 0, 1, 0);
            buf.addVertex(pose, r, -r, r).setColor(cr, cg, cb, 1.0F).setUv(1, 0).setOverlay(OverlayTexture.NO_OVERLAY).setLight(state.lightCoords).setNormal(pose, 0, 1, 0);
            buf.addVertex(pose, r, r, r).setColor(cr, cg, cb, 1.0F).setUv(1, 1).setOverlay(OverlayTexture.NO_OVERLAY).setLight(state.lightCoords).setNormal(pose, 0, 1, 0);
            buf.addVertex(pose, -r, r, r).setColor(cr, cg, cb, 1.0F).setUv(0, 1).setOverlay(OverlayTexture.NO_OVERLAY).setLight(state.lightCoords).setNormal(pose, 0, 1, 0);
        });
    }
}
