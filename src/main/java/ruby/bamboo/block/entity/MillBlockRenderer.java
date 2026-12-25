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
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.Nullable;
import ruby.bamboo.BambooMod;
import ruby.bamboo.block.MillBlock;

public class MillBlockRenderer implements BlockEntityRenderer<MillBlockEntity, MillBlockRenderer.MillRenderState> {

    public static final Identifier WINDMILL_TEXTURE = Identifier.fromNamespaceAndPath(BambooMod.MOD_ID, "textures/entity/windmill.png");
    public static final Identifier WINDMILL_CLOTH_TEXTURE = Identifier.fromNamespaceAndPath(BambooMod.MOD_ID, "textures/entity/windmill_cloth.png");
    public static final Identifier WATERWHEEL_TEXTURE = Identifier.fromNamespaceAndPath(BambooMod.MOD_ID, "textures/entity/waterwheel.png");

    private static final ModelPart HUB = bake(CubeListBuilder.create().texOffs(0, 0).addBox(-3.0F, -3.0F, -2.0F, 6.0F, 6.0F, 4.0F));
    private static final ModelPart POLE = bake(CubeListBuilder.create().texOffs(55, 0).addBox(-1.0F, 3.0F, -1.0F, 2.0F, 30.0F, 2.0F));
    private static final ModelPart SAIL = bake(CubeListBuilder.create().texOffs(24, 0).addBox(1.0F, 3.0F, -1.0F, 10.0F, 30.0F, 1.0F));
    private static final ModelPart WIND_AXLE = bake(CubeListBuilder.create().texOffs(0, 12).addBox(-2.0F, -2.0F, 0.0F, 4.0F, 4.0F, 8.0F));

    private static final ModelPart AXLE = bake(CubeListBuilder.create().texOffs(0, 0).addBox(-8.0F, -3.0F, -3.0F, 14.0F, 6.0F, 6.0F));
    private static final ModelPart SPOKE_A = bake(CubeListBuilder.create().texOffs(58, 0).addBox(4.0F, 2.0F, -1.0F, 1.0F, 30.0F, 2.0F));
    private static final ModelPart SPOKE_B = bake(CubeListBuilder.create().texOffs(58, 0).addBox(-4.0F, 2.0F, -1.0F, 1.0F, 30.0F, 2.0F));
    private static final ModelPart PADDLE = bake(CubeListBuilder.create().texOffs(45, 10).addBox(-2.0F, 21.0F, -1.0F, 5.0F, 10.0F, 1.0F));
    private static final ModelPart BUCKET_L = bake(CubeListBuilder.create().texOffs(26, 7).addBox(3.0F, 20.0F, -5.0F, 1.0F, 10.0F, 15.0F));
    private static final ModelPart BUCKET_R = bake(CubeListBuilder.create().texOffs(26, 7).addBox(-3.0F, 20.0F, -5.0F, 1.0F, 10.0F, 15.0F));

    private static final float SAIL_TILT_Y = (float) Math.toRadians(-12.0D);
    private static final int SPOKES = 12;

    public static class MillRenderState extends BlockEntityRenderState {
        public boolean waterwheel;
        public boolean cloth;
        public float yaw;
        public float scale = 1.0F;
        public float angle;
    }

    private static ModelPart bake(CubeListBuilder builder) {
        MeshDefinition mesh = new MeshDefinition();
        mesh.getRoot().addOrReplaceChild("part", builder, PartPose.ZERO);
        return LayerDefinition.create(mesh, 64, 32).bakeRoot().getChild("part");
    }

    public MillBlockRenderer(BlockEntityRendererProvider.Context context) {
    }

    @Override
    public MillRenderState createRenderState() {
        return new MillRenderState();
    }

    @Override
    public void extractRenderState(
            MillBlockEntity be,
            MillRenderState state,
            float partialTick,
            Vec3 cameraPosition,
            ModelFeatureRenderer.@Nullable CrumblingOverlay breakProgress
    ) {
        BlockEntityRenderer.super.extractRenderState(be, state, partialTick, cameraPosition, breakProgress);
        BlockState bs = be.getBlockState();
        if (!(bs.getBlock() instanceof MillBlock mill)) {
            return;
        }
        float delta = Mth.wrapDegrees(be.roll - be.prevRoll);
        state.angle = be.prevRoll + delta * partialTick;
        state.scale = 0.5F * (bs.getValue(MillBlock.SIZE) + 1);
        state.yaw = bs.getValue(MillBlock.FACING).toYRot() + 180.0F;
        state.waterwheel = mill.getType().waterwheel;
        state.cloth = mill.getType().cloth;
    }

    @Override
    public void submit(MillRenderState state, PoseStack poseStack, SubmitNodeCollector collector, CameraRenderState camera) {
        int light = state.lightCoords;
        int overlay = OverlayTexture.NO_OVERLAY;

        if (state.waterwheel) {
            RenderType rt = RenderTypes.entityCutout(WATERWHEEL_TEXTURE);
            poseStack.pushPose();
            poseStack.translate(0.5D, 0.5D, 0.5D);
            poseStack.rotateDegrees(Axis.YP, state.yaw + 90.0F);
            poseStack.scale(state.scale, state.scale, state.scale);
            poseStack.rotateDegrees(Axis.XP, state.angle);

            collector.submitModelPart(AXLE, poseStack, rt, light, overlay, null);
            for (int i = 0; i < SPOKES; i++) {
                float rot = (float) Math.toRadians(i * 30.0D);
                float bucket = (float) Math.toRadians(i * 30.0D - 20.0D);

                poseStack.pushPose();
                poseStack.rotate(Axis.XP, rot);
                collector.submitModelPart(SPOKE_A, poseStack, rt, light, overlay, null);
                collector.submitModelPart(SPOKE_B, poseStack, rt, light, overlay, null);
                collector.submitModelPart(PADDLE, poseStack, rt, light, overlay, null);
                poseStack.popPose();

                poseStack.pushPose();
                poseStack.rotate(Axis.XP, bucket);
                collector.submitModelPart(BUCKET_L, poseStack, rt, light, overlay, null);
                collector.submitModelPart(BUCKET_R, poseStack, rt, light, overlay, null);
                poseStack.popPose();
            }
            poseStack.popPose();
        } else {
            RenderType rt = RenderTypes.entityCutout(state.cloth ? WINDMILL_CLOTH_TEXTURE : WINDMILL_TEXTURE);
            poseStack.pushPose();
            poseStack.translate(0.5D, 0.5D, 0.5D);
            poseStack.rotateDegrees(Axis.YP, state.yaw);
            poseStack.scale(state.scale, state.scale, state.scale);
            poseStack.rotateDegrees(Axis.ZP, state.angle);

            collector.submitModelPart(WIND_AXLE, poseStack, rt, light, overlay, null);
            collector.submitModelPart(HUB, poseStack, rt, light, overlay, null);
            for (int i = 0; i < 4; i++) {
                float blade = (float) (Math.PI * 2.0D * i / 4.0D);
                poseStack.pushPose();
                poseStack.rotate(Axis.ZP, blade);
                collector.submitModelPart(POLE, poseStack, rt, light, overlay, null);
                poseStack.rotate(Axis.YP, SAIL_TILT_Y);
                collector.submitModelPart(SAIL, poseStack, rt, light, overlay, null);
                poseStack.popPose();
            }
            poseStack.popPose();
        }
    }

    @Override
    public boolean shouldRenderOffScreen() {
        return true;
    }

    @Override
    public int getViewDistance() {
        return 128;
    }
}
