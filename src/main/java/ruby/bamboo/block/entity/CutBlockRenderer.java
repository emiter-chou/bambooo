package ruby.bamboo.block.entity;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.block.BlockModelRenderState;
import net.minecraft.client.renderer.block.BlockModelResolver;
import net.minecraft.client.renderer.block.model.BlockDisplayContext;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.blockentity.state.BlockEntityRenderState;
import net.minecraft.client.renderer.feature.ModelFeatureRenderer;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.Nullable;

public class CutBlockRenderer implements BlockEntityRenderer<CutBlockEntity, CutBlockRenderer.CutRenderState> {
    private static final BlockDisplayContext DISPLAY_CONTEXT = BlockDisplayContext.create();
    private final BlockModelResolver blockModelResolver;

    public static class CutRenderState extends BlockEntityRenderState {
        public final BlockModelRenderState model = new BlockModelRenderState();
        public int xMin, yMin, zMin, xMax = 16, yMax = 16, zMax = 16;
    }

    public CutBlockRenderer(BlockEntityRendererProvider.Context context) {
        this.blockModelResolver = context.blockModelResolver();
    }

    @Override
    public CutRenderState createRenderState() {
        return new CutRenderState();
    }

    @Override
    public void extractRenderState(CutBlockEntity be, CutRenderState state, float partialTick,
            Vec3 cameraPosition, ModelFeatureRenderer.@Nullable CrumblingOverlay breakProgress) {
        BlockEntityRenderer.super.extractRenderState(be, state, partialTick, cameraPosition, breakProgress);
        state.xMin = be.getXMin();
        state.yMin = be.getYMin();
        state.zMin = be.getZMin();
        state.xMax = be.getXMax();
        state.yMax = be.getYMax();
        state.zMax = be.getZMax();
        this.blockModelResolver.update(state.model, be.getMaterial(), DISPLAY_CONTEXT);
    }

    @Override
    public void submit(CutRenderState state, PoseStack poseStack, SubmitNodeCollector collector, CameraRenderState camera) {
        if (state.model.isEmpty()) {
            return;
        }
        float sx = Math.max(0.0625F, (state.xMax - state.xMin) / 16.0F);
        float sy = Math.max(0.0625F, (state.yMax - state.yMin) / 16.0F);
        float sz = Math.max(0.0625F, (state.zMax - state.zMin) / 16.0F);
        poseStack.pushPose();
        poseStack.translate(state.xMin / 16.0F, state.yMin / 16.0F, state.zMin / 16.0F);
        poseStack.scale(sx, sy, sz);
        state.model.submit(poseStack, collector, state.lightCoords, OverlayTexture.NO_OVERLAY, 0);
        poseStack.popPose();
    }
}
