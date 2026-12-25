package ruby.bamboo.block.entity;

import com.mojang.blaze3d.vertex.PoseStack;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.block.BlockAndTintGetter;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.blockentity.state.BlockEntityRenderState;
import net.minecraft.client.renderer.feature.ModelFeatureRenderer;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.Nullable;
import ruby.bamboo.client.renderer.CutModels;

public class CutBlockRenderer implements BlockEntityRenderer<CutBlockEntity, CutBlockRenderer.CutRenderState> {
    public static class CutRenderState extends BlockEntityRenderState {
        List<CutPart> parts = List.of();
        final List<int[]> tints = new ArrayList<>();
    }

    public CutBlockRenderer(BlockEntityRendererProvider.Context context) {
    }

    @Override
    public CutRenderState createRenderState() {
        return new CutRenderState();
    }

    @Override
    public void extractRenderState(CutBlockEntity be, CutRenderState state, float partialTick, Vec3 cameraPosition,
            ModelFeatureRenderer.@Nullable CrumblingOverlay breakProgress) {
        BlockEntityRenderer.super.extractRenderState(be, state, partialTick, cameraPosition, breakProgress);
        state.parts = be.getParts();
        state.tints.clear();
        for (CutPart part : state.parts) {
            state.tints.add(CutModels.tints(part, be.getLevel() instanceof BlockAndTintGetter level ? level : null, be.getBlockPos()));
        }
    }

    @Override
    public void submit(CutRenderState state, PoseStack pose, SubmitNodeCollector collector, CameraRenderState camera) {
        for (int i = 0; i < state.parts.size(); i++) {
            CutModels.submit(state.parts.get(i), state.tints.get(i), pose, collector, state.lightCoords, OverlayTexture.NO_OVERLAY, 0);
        }
    }
}
