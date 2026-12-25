package ruby.bamboo.block.entity;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.blockentity.state.BlockEntityRenderState;
import net.minecraft.client.renderer.feature.ModelFeatureRenderer;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.core.Direction;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.Nullable;
import ruby.bamboo.BambooMod;
import ruby.bamboo.block.GachaBlock;
import ruby.bamboo.core.init.BambooBlocks;

public class GachaBlockRenderer implements BlockEntityRenderer<GachaBlockEntity, GachaBlockRenderer.GachaRenderState> {
    private static final Identifier TEX_RED = Identifier.fromNamespaceAndPath(BambooMod.MOD_ID, "textures/entity/gacha.png");
    private static final Identifier TEX_BLUE = Identifier.fromNamespaceAndPath(BambooMod.MOD_ID, "textures/entity/gacha_blue.png");

    private static final ModelPart BODY = bake(CubeListBuilder.create().texOffs(0, 0).addBox(-6.0F, 0.0F, -6.0F, 12.0F, 16.0F, 12.0F));
    private static final ModelPart TOP = bake(CubeListBuilder.create().texOffs(0, 28).addBox(-5.0F, 16.0F, -5.0F, 10.0F, 12.0F, 10.0F));
    private static final ModelPart HANDLE = bake(CubeListBuilder.create().texOffs(40, 28).addBox(-1.0F, -1.0F, -8.0F, 2.0F, 2.0F, 2.0F));

    public static class GachaRenderState extends BlockEntityRenderState {
        public Direction facing = Direction.NORTH;
        public boolean blue;
        public float handleAngle;
    }

    private static ModelPart bake(CubeListBuilder builder) {
        MeshDefinition mesh = new MeshDefinition();
        mesh.getRoot().addOrReplaceChild("part", builder, PartPose.ZERO);
        return LayerDefinition.create(mesh, 64, 64).bakeRoot().getChild("part");
    }

    public GachaBlockRenderer(BlockEntityRendererProvider.Context context) {
    }

    @Override
    public GachaRenderState createRenderState() {
        return new GachaRenderState();
    }

    @Override
    public void extractRenderState(GachaBlockEntity be, GachaRenderState state, float partialTick,
            Vec3 cameraPosition, ModelFeatureRenderer.@Nullable CrumblingOverlay breakProgress) {
        BlockEntityRenderer.super.extractRenderState(be, state, partialTick, cameraPosition, breakProgress);
        state.facing = be.getBlockState().hasProperty(GachaBlock.FACING) ? be.getBlockState().getValue(GachaBlock.FACING) : Direction.NORTH;
        state.blue = be.getBlockState().is(BambooBlocks.GACHA_BLUE.get());
        state.handleAngle = Mth.lerp(partialTick, be.prevHandleAngle, be.handleAngle);
    }

    @Override
    public void submit(GachaRenderState state, PoseStack poseStack, SubmitNodeCollector collector, CameraRenderState camera) {
        var rt = RenderTypes.entityCutout(state.blue ? TEX_BLUE : TEX_RED);
        int light = state.lightCoords;
        poseStack.pushPose();
        poseStack.translate(0.5D, 0.0D, 0.5D);
        poseStack.rotateDegrees(Axis.YP, -state.facing.toYRot());
        collector.submitModelPart(BODY, poseStack, rt, light, OverlayTexture.NO_OVERLAY, null);
        collector.submitModelPart(TOP, poseStack, rt, light, OverlayTexture.NO_OVERLAY, null);
        poseStack.pushPose();
        poseStack.translate(0.0D, 0.55D, 0.0D);
        poseStack.rotateDegrees(Axis.ZP, state.handleAngle);
        collector.submitModelPart(HANDLE, poseStack, rt, light, OverlayTexture.NO_OVERLAY, null);
        poseStack.popPose();
        poseStack.popPose();
    }
}
