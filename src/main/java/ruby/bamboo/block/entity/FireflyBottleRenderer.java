package ruby.bamboo.block.entity;

import ruby.bamboo.client.renderer.FireflyRenderer;
import net.minecraft.util.Mth;
import net.minecraft.core.BlockPos;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.blockentity.state.BlockEntityRenderState;
import net.minecraft.client.renderer.feature.ModelFeatureRenderer;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.Nullable;

public class FireflyBottleRenderer implements BlockEntityRenderer<FireflyBottleBlockEntity, FireflyBottleRenderer.FireflyBottleRenderState> {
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
        BlockPos pos = be.getBlockPos();
        float offset = (pos.getX() * 7 + pos.getY() * 13 + pos.getZ() * 5) % 100 * 0.1F;
        state.time = be.getLevel() == null ? offset : (be.getLevel().getGameTime() + partialTick) * 0.03F + offset;
    }

    @Override
    public void submit(FireflyBottleRenderState state, PoseStack poseStack, SubmitNodeCollector collector, CameraRenderState camera) {
        float t = state.time;
        poseStack.pushPose();
        poseStack.translate(0.5F + 0.15F * Mth.sin(t), 0.42F + 0.12F * Mth.sin(t * 1.7F), 0.5F + 0.15F * Mth.cos(t * 0.8F));
        FireflyRenderer.submitGlow(poseStack, collector, camera, 0.22F, t * 33.0F);
        poseStack.popPose();
    }
}
