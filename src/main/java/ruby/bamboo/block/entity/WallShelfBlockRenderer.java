package ruby.bamboo.block.entity;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.blockentity.state.BlockEntityRenderState;
import net.minecraft.client.renderer.feature.ModelFeatureRenderer;
import net.minecraft.client.renderer.item.ItemModelResolver;
import net.minecraft.client.renderer.item.ItemStackRenderState;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.core.Direction;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.Nullable;
import ruby.bamboo.block.WallShelfBlock;

public class WallShelfBlockRenderer implements BlockEntityRenderer<WallShelfBlockEntity, WallShelfBlockRenderer.WallShelfRenderState> {
    private final ItemModelResolver itemModelResolver;

    public static class WallShelfRenderState extends BlockEntityRenderState {
        public Direction facing = Direction.NORTH;
        public final ItemStackRenderState left = new ItemStackRenderState();
        public final ItemStackRenderState right = new ItemStackRenderState();
    }

    public WallShelfBlockRenderer(BlockEntityRendererProvider.Context context) {
        this.itemModelResolver = context.itemModelResolver();
    }

    @Override
    public WallShelfRenderState createRenderState() {
        return new WallShelfRenderState();
    }

    @Override
    public void extractRenderState(WallShelfBlockEntity be, WallShelfRenderState state, float partialTick,
            Vec3 cameraPosition, ModelFeatureRenderer.@Nullable CrumblingOverlay breakProgress) {
        BlockEntityRenderer.super.extractRenderState(be, state, partialTick, cameraPosition, breakProgress);
        state.facing = be.getBlockState().hasProperty(WallShelfBlock.FACING) ? be.getBlockState().getValue(WallShelfBlock.FACING) : Direction.NORTH;
        this.itemModelResolver.updateForTopItem(state.left, be.getItem(WallShelfBlockEntity.SLOT_LEFT), ItemDisplayContext.FIXED, be.getLevel(), null, 0);
        this.itemModelResolver.updateForTopItem(state.right, be.getItem(WallShelfBlockEntity.SLOT_RIGHT), ItemDisplayContext.FIXED, be.getLevel(), null, 0);
    }

    @Override
    public void submit(WallShelfRenderState state, PoseStack poseStack, SubmitNodeCollector collector, CameraRenderState camera) {
        // 面向牆壁時左右各偏 0.25，往牆邊偏 0.25
        Direction toRight = state.facing.getClockWise();
        this.submitItem(state, state.right, toRight, poseStack, collector);
        this.submitItem(state, state.left, toRight.getOpposite(), poseStack, collector);
    }

    private void submitItem(WallShelfRenderState state, ItemStackRenderState item, Direction side, PoseStack poseStack, SubmitNodeCollector collector) {
        if (item.isEmpty()) {
            return;
        }
        poseStack.pushPose();
        poseStack.translate(0.5D + (side.getStepX() + state.facing.getStepX()) * 0.25D, item.usesBlockLight() ? 0.5D : 0.6D,
                0.5D + (side.getStepZ() + state.facing.getStepZ()) * 0.25D);
        poseStack.rotateDegrees(Axis.YP, state.facing.getAxis() == Direction.Axis.X ? 90.0F : 180.0F);
        poseStack.scale(0.5F, 0.5F, 0.5F);
        item.submit(poseStack, collector, state.lightCoords, OverlayTexture.NO_OVERLAY, 0);
        poseStack.popPose();
    }
}
