package ruby.bamboo.block.entity;

import com.mojang.blaze3d.vertex.PoseStack;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderDispatcher;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.blockentity.state.BlockEntityRenderState;
import net.minecraft.client.renderer.feature.ModelFeatureRenderer;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.core.BlockPos;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.Shapes;
import org.jspecify.annotations.Nullable;
import ruby.bamboo.client.renderer.MiniatureMesh;
import ruby.bamboo.core.config.MiniatureConfig;

public class MiniatureBlockRenderer implements BlockEntityRenderer<MiniatureBlockEntity, MiniatureBlockRenderer.MiniatureRenderState> {
    private static final int FRAME_COLOR = 0xFF99CCFF;
    private final BlockEntityRenderDispatcher dispatcher;

    private record SpecialState(BlockPos pos, BlockEntityRenderState state) {
    }

    public static class MiniatureRenderState extends BlockEntityRenderState {
        @Nullable MiniatureMesh mesh;
        boolean frame;
        final List<SpecialState> specials = new ArrayList<>();
    }

    public MiniatureBlockRenderer(BlockEntityRendererProvider.Context context) {
        this.dispatcher = context.blockEntityRenderDispatcher();
    }

    @Override
    public MiniatureRenderState createRenderState() {
        return new MiniatureRenderState();
    }

    @Override
    public void extractRenderState(MiniatureBlockEntity be, MiniatureRenderState state, float partialTick,
            Vec3 cameraPosition, ModelFeatureRenderer.@Nullable CrumblingOverlay breakProgress) {
        BlockEntityRenderer.super.extractRenderState(be, state, partialTick, cameraPosition, breakProgress);
        state.mesh = null;
        state.frame = false;
        state.specials.clear();
        if (be.isEmpty() || be.getLevel() == null) {
            return;
        }
        double max = MiniatureConfig.CLIENT.maxRenderDistance.get();
        if (Vec3.atCenterOf(be.getBlockPos()).distanceToSqr(cameraPosition) > max * max) {
            state.frame = MiniatureConfig.CLIENT.placeholderMode.get() == MiniatureConfig.PlaceholderMode.WIREFRAME;
            return;
        }
        state.mesh = MiniatureMesh.of(be);
        for (MiniatureMesh.Special special : state.mesh.specials) {
            BlockEntityRenderState inner = this.dispatcher.tryExtractRenderState(special.entity(), partialTick, null, true);
            if (inner != null) {
                state.specials.add(new SpecialState(special.pos(), inner));
            }
        }
    }

    @Override
    public void submit(MiniatureRenderState state, PoseStack pose, SubmitNodeCollector collector, CameraRenderState camera) {
        if (state.frame) {
            collector.submitShapeOutline(pose, Shapes.block(), RenderTypes.lines(), FRAME_COLOR, 1.0F, false);
        }
        if (state.mesh == null) {
            return;
        }
        state.mesh.submit(pose, collector, state.lightCoords);
        float scale = 1.0F / state.mesh.size;
        for (SpecialState special : state.specials) {
            pose.pushPose();
            pose.scale(scale, scale, scale);
            pose.translate(special.pos().getX(), special.pos().getY(), special.pos().getZ());
            this.dispatcher.submit(special.state(), pose, collector, camera);
            pose.popPose();
        }
    }

    @Override
    public int getViewDistance() {
        return 128;
    }
}
