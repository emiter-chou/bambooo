package ruby.bamboo.block.entity;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.blockentity.state.BlockEntityRenderState;
import net.minecraft.client.renderer.feature.ModelFeatureRenderer;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.Identifier;
import net.minecraft.world.phys.Vec3;
import ruby.bamboo.BambooMod;
import org.jspecify.annotations.Nullable;

public class FireflyBottleRenderer implements BlockEntityRenderer<FireflyBottleBlockEntity, FireflyBottleRenderer.FireflyBottleRenderState> {
    private static final Identifier WHITE = Identifier.fromNamespaceAndPath(BambooMod.MOD_ID, "textures/entity/white.png");

    public static class FireflyBottleRenderState extends BlockEntityRenderState {
        public float time;
    }

    public FireflyBottleRenderer(BlockEntityRendererProvider.Context context) {
    }

    @Override
    public FireflyBottleRenderState createRenderState() {
        return new FireflyBottleRenderState();
    }

    @Override
    public void extractRenderState(FireflyBottleBlockEntity be, FireflyBottleRenderState state, float partialTick,
            Vec3 cameraPosition, ModelFeatureRenderer.@Nullable CrumblingOverlay breakProgress) {
        BlockEntityRenderer.super.extractRenderState(be, state, partialTick, cameraPosition, breakProgress);
        long t = be.getLevel() != null ? be.getLevel().getGameTime() : 0L;
        state.time = (t + partialTick) * 0.08F + (be.getBlockPos().asLong() & 0xFF);
    }

    @Override
    public void submit(FireflyBottleRenderState state, PoseStack poseStack, SubmitNodeCollector collector, CameraRenderState camera) {
        float fx = (float) Math.sin(state.time) * 0.12F;
        float fy = 0.42F + (float) Math.sin(state.time * 1.4F) * 0.12F;
        float fz = (float) Math.cos(state.time * 0.85F) * 0.12F;
        float r = 0.045F;

        poseStack.pushPose();
        poseStack.translate(0.5D + fx, fy, 0.5D + fz);
        collector.submitCustomGeometry(poseStack, RenderTypes.entityCutout(WHITE), (pose, buf) -> {
            // Simple glowing yellow-green cube
            float cr = 0.90F, cg = 1.0F, cb = 0.45F;
            quad(buf, pose, -r, -r, r, r, -r, r, r, r, r, -r, r, r, cr, cg, cb);
            quad(buf, pose, r, -r, -r, -r, -r, -r, -r, r, -r, r, r, -r, cr, cg, cb);
            quad(buf, pose, -r, r, r, r, r, r, r, r, -r, -r, r, -r, cr, cg, cb);
            quad(buf, pose, -r, -r, -r, r, -r, -r, r, -r, r, -r, -r, r, cr, cg, cb);
            quad(buf, pose, -r, -r, -r, -r, -r, r, -r, r, r, -r, r, -r, cr, cg, cb);
            quad(buf, pose, r, -r, r, r, -r, -r, r, r, -r, r, r, r, cr, cg, cb);
        });
        poseStack.popPose();
    }

    private static void quad(com.mojang.blaze3d.vertex.VertexConsumer buf, PoseStack.Pose pose,
            float x0, float y0, float z0, float x1, float y1, float z1,
            float x2, float y2, float z2, float x3, float y3, float z3,
            float r, float g, float b) {
        buf.addVertex(pose, x0, y0, z0).setColor(r, g, b, 1.0F).setUv(0, 0).setOverlay(OverlayTexture.NO_OVERLAY).setLight(0x00F000F0).setNormal(pose, 0, 1, 0);
        buf.addVertex(pose, x1, y1, z1).setColor(r, g, b, 1.0F).setUv(1, 0).setOverlay(OverlayTexture.NO_OVERLAY).setLight(0x00F000F0).setNormal(pose, 0, 1, 0);
        buf.addVertex(pose, x2, y2, z2).setColor(r, g, b, 1.0F).setUv(1, 1).setOverlay(OverlayTexture.NO_OVERLAY).setLight(0x00F000F0).setNormal(pose, 0, 1, 0);
        buf.addVertex(pose, x3, y3, z3).setColor(r, g, b, 1.0F).setUv(0, 1).setOverlay(OverlayTexture.NO_OVERLAY).setLight(0x00F000F0).setNormal(pose, 0, 1, 0);
    }
}
