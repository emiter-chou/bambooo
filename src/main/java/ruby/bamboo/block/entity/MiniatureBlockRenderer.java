package ruby.bamboo.block.entity;

import com.mojang.blaze3d.vertex.PoseStack;
import java.util.ArrayList;
import java.util.List;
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

public class MiniatureBlockRenderer implements BlockEntityRenderer<MiniatureBlockEntity, MiniatureBlockRenderer.MiniatureRenderState> {
    private static final BlockDisplayContext DISPLAY_CONTEXT = BlockDisplayContext.create();
    private final BlockModelResolver blockModelResolver;

    public static class CellEntry {
        public final int x;
        public final int y;
        public final int z;
        public final BlockModelRenderState model = new BlockModelRenderState();

        public CellEntry(int x, int y, int z) {
            this.x = x;
            this.y = y;
            this.z = z;
        }
    }

    public static class MiniatureRenderState extends BlockEntityRenderState {
        public int size = 8;
        public final List<CellEntry> cells = new ArrayList<>();
    }

    public MiniatureBlockRenderer(BlockEntityRendererProvider.Context context) {
        this.blockModelResolver = context.blockModelResolver();
    }

    @Override
    public MiniatureRenderState createRenderState() {
        return new MiniatureRenderState();
    }

    @Override
    public void extractRenderState(MiniatureBlockEntity be, MiniatureRenderState state, float partialTick,
            Vec3 cameraPosition, ModelFeatureRenderer.@Nullable CrumblingOverlay breakProgress) {
        BlockEntityRenderer.super.extractRenderState(be, state, partialTick, cameraPosition, breakProgress);
        state.size = be.getSize();
        state.cells.clear();
        for (MiniatureCell cell : be.toCellList()) {
            CellEntry entry = new CellEntry(cell.x(), cell.y(), cell.z());
            this.blockModelResolver.update(entry.model, cell.state(), DISPLAY_CONTEXT);
            if (!entry.model.isEmpty()) {
                state.cells.add(entry);
            }
        }
    }

    @Override
    public void submit(MiniatureRenderState state, PoseStack poseStack, SubmitNodeCollector collector, CameraRenderState camera) {
        if (state.cells.isEmpty()) {
            return;
        }
        float sc = 1.0F / state.size;
        poseStack.pushPose();
        poseStack.scale(sc, sc, sc);
        for (CellEntry e : state.cells) {
            poseStack.pushPose();
            poseStack.translate(e.x, e.y, e.z);
            e.model.submit(poseStack, collector, state.lightCoords, OverlayTexture.NO_OVERLAY, 0);
            poseStack.popPose();
        }
        poseStack.popPose();
    }
}
