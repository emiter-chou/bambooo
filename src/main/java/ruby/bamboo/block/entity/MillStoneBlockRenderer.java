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
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.Nullable;
import ruby.bamboo.BambooMod;

public class MillStoneBlockRenderer implements BlockEntityRenderer<MillStoneBlockEntity, MillStoneBlockRenderer.MillStoneRenderState> {
    private static final Identifier TEXTURE = Identifier.fromNamespaceAndPath(BambooMod.MOD_ID, "textures/entity/millstone.png");

    private static final ModelPart BASE = bake(CubeListBuilder.create().texOffs(0, 0).addBox(-7.0F, 0.0F, -7.0F, 14.0F, 8.0F, 14.0F));
    private static final ModelPart TOP = bake(CubeListBuilder.create().texOffs(0, 22).addBox(-6.0F, 8.0F, -6.0F, 12.0F, 6.0F, 12.0F));
    private static final ModelPart HANDLE = bake(CubeListBuilder.create().texOffs(48, 22).addBox(5.0F, 10.0F, -1.0F, 3.0F, 2.0F, 2.0F));

    public static class MillStoneRenderState extends BlockEntityRenderState {
        public float roll;
    }

    private static ModelPart bake(CubeListBuilder builder) {
        MeshDefinition mesh = new MeshDefinition();
        mesh.getRoot().addOrReplaceChild("part", builder, PartPose.ZERO);
        return LayerDefinition.create(mesh, 64, 64).bakeRoot().getChild("part");
    }

    public MillStoneBlockRenderer(BlockEntityRendererProvider.Context context) {
    }

    @Override
    public MillStoneRenderState createRenderState() {
        return new MillStoneRenderState();
    }

    @Override
    public void extractRenderState(MillStoneBlockEntity be, MillStoneRenderState state, float partialTick,
            Vec3 cameraPosition, ModelFeatureRenderer.@Nullable CrumblingOverlay breakProgress) {
        BlockEntityRenderer.super.extractRenderState(be, state, partialTick, cameraPosition, breakProgress);
        state.roll = Mth.lerp(partialTick, be.prevRoll, be.roll);
    }

    @Override
    public void submit(MillStoneRenderState state, PoseStack poseStack, SubmitNodeCollector collector, CameraRenderState camera) {
        RenderType rt = RenderTypes.entityCutout(TEXTURE);
        int light = state.lightCoords;
        int overlay = OverlayTexture.NO_OVERLAY;

        poseStack.pushPose();
        poseStack.translate(0.5D, 0.0D, 0.5D);
        collector.submitModelPart(BASE, poseStack, rt, light, overlay, null);
        poseStack.rotateDegrees(Axis.YP, state.roll);
        collector.submitModelPart(TOP, poseStack, rt, light, overlay, null);
        collector.submitModelPart(HANDLE, poseStack, rt, light, overlay, null);
        poseStack.popPose();
    }
}
