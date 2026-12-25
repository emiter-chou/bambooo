package ruby.bamboo.block.entity;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.block.MovingBlockRenderState;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.blockentity.state.BlockEntityRenderState;
import net.minecraft.client.renderer.feature.ModelFeatureRenderer;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.core.BlockPos;
import net.minecraft.util.Mth;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.Nullable;
import ruby.bamboo.block.SlideDoorBlock;

public class SlideDoorBlockRenderer implements BlockEntityRenderer<SlideDoorBlockEntity, SlideDoorBlockRenderer.SlideDoorRenderState> {

    public static class SlideDoorRenderState extends BlockEntityRenderState {
        public float xOffset;
        public float zOffset;
        public @Nullable MovingBlockRenderState movingBlock;
    }

    public SlideDoorBlockRenderer(BlockEntityRendererProvider.Context context) {
    }

    @Override
    public SlideDoorRenderState createRenderState() {
        return new SlideDoorRenderState();
    }

    @Override
    public void extractRenderState(
            SlideDoorBlockEntity be,
            SlideDoorRenderState state,
            float partialTick,
            Vec3 cameraPosition,
            ModelFeatureRenderer.@Nullable CrumblingOverlay breakProgress
    ) {
        BlockEntityRenderer.super.extractRenderState(be, state, partialTick, cameraPosition, breakProgress);
        state.movingBlock = null;
        BlockState blockState = be.getBlockState();
        if (!blockState.hasProperty(SlideDoorBlock.FACING) || !(be.getLevel() instanceof ClientLevel level)) {
            return;
        }
        float x = Mth.lerp(partialTick, be.prevPosX, be.posX);
        float z = Mth.lerp(partialTick, be.prevPosZ, be.posZ);
        if (x == 0.0F && z == 0.0F && !blockState.getValue(SlideDoorBlock.OPEN) && !blockState.getValue(SlideDoorBlock.MOVED)) {
            return;
        }
        BlockPos pos = be.getBlockPos();
        MovingBlockRenderState mb = new MovingBlockRenderState();
        mb.randomSeedPos = pos;
        mb.blockPos = pos;
        mb.blockState = blockState.setValue(SlideDoorBlock.OPEN, false).setValue(SlideDoorBlock.MOVED, false);
        mb.biome = level.getBiome(pos);
        mb.cardinalLighting = level.cardinalLighting();
        mb.lightEngine = level.getLightEngine();
        state.xOffset = x;
        state.zOffset = z;
        state.movingBlock = mb;
    }

    @Override
    public void submit(SlideDoorRenderState state, PoseStack poseStack, SubmitNodeCollector submitNodeCollector, CameraRenderState camera) {
        if (state.movingBlock != null) {
            poseStack.pushPose();
            poseStack.translate(state.xOffset, 0.0D, state.zOffset);
            submitNodeCollector.submitMovingBlock(poseStack, state.movingBlock, 0);
            poseStack.popPose();
        }
    }

    @Override
    public boolean shouldRenderOffScreen() {
        return true;
    }
}
