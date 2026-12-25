package ruby.bamboo.block.entity;

import com.mojang.blaze3d.vertex.PoseStack;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.blockentity.state.BlockEntityRenderState;
import net.minecraft.client.renderer.feature.ModelFeatureRenderer;
import net.minecraft.client.renderer.item.ItemModelResolver;
import net.minecraft.client.renderer.item.ItemStackRenderState;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.Nullable;

public class FlowerBedBlockRenderer implements BlockEntityRenderer<FlowerBedBlockEntity, FlowerBedBlockRenderer.FlowerBedRenderState> {
    private final ItemModelResolver itemModelResolver;

    public static class FlowerBedRenderState extends BlockEntityRenderState {
        public final List<BambooPotBlockRenderer.PlantRenderEntry> entries = new ArrayList<>();
    }

    public FlowerBedBlockRenderer(BlockEntityRendererProvider.Context context) {
        this.itemModelResolver = context.itemModelResolver();
    }

    @Override
    public FlowerBedRenderState createRenderState() {
        return new FlowerBedRenderState();
    }

    @Override
    public void extractRenderState(FlowerBedBlockEntity be, FlowerBedRenderState state, float partialTick,
            Vec3 cameraPosition, ModelFeatureRenderer.@Nullable CrumblingOverlay breakProgress) {
        BlockEntityRenderer.super.extractRenderState(be, state, partialTick, cameraPosition, breakProgress);
        state.entries.clear();
        for (var e : be.getPlants()) {
            BambooPotBlockRenderer.PlantRenderEntry re = new BambooPotBlockRenderer.PlantRenderEntry();
            re.x = e.offsetX;
            re.z = e.offsetZ;
            re.scale = e.scale;
            this.itemModelResolver.updateForTopItem(re.itemState, e.stack, ItemDisplayContext.FIXED, be.getLevel(), null, 0);
            state.entries.add(re);
        }
    }

    @Override
    public void submit(FlowerBedRenderState state, PoseStack poseStack, SubmitNodeCollector collector, CameraRenderState camera) {
        int light = state.lightCoords;
        for (var e : state.entries) {
            poseStack.pushPose();
            poseStack.translate(0.5D + e.x, 1.0D + e.scale * 0.5D, 0.5D + e.z);
            poseStack.scale(e.scale, e.scale, e.scale);
            e.itemState.submit(poseStack, collector, light, OverlayTexture.NO_OVERLAY, 0);
            poseStack.popPose();
        }
    }
}
