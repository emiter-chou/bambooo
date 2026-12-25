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
import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.Nullable;
import ruby.bamboo.BambooMod;
import ruby.bamboo.block.entity.CampfireBlockEntity.BakeType;

public class CampfireBlockRenderer implements BlockEntityRenderer<CampfireBlockEntity, CampfireBlockRenderer.CampfireRenderState> {

    public static final Identifier TEXTURE = Identifier.fromNamespaceAndPath(BambooMod.MOD_ID, "textures/entity/campfire.png");

    private static final ModelPart WOOD = bake(CubeListBuilder.create().texOffs(44, 22).addBox(-1.0F, 0.0F, -1.0F, 2.0F, 2.0F, 8.0F));
    private static final ModelPart ROD = bake(CubeListBuilder.create().texOffs(0, 0).addBox(-7.0F, 0.0F, -1.0F, 1.0F, 15.0F, 2.0F));
    private static final ModelPart POT_ROD = bake(CubeListBuilder.create().texOffs(0, 30).addBox(-8.0F, 9.0F, -0.5F, 16.0F, 1.0F, 1.0F));
    private static final ModelPart POT = bake(CubeListBuilder.create().texOffs(6, 0).addBox(-5.0F, 4.0F, -5.0F, 10.0F, 8.0F, 10.0F));
    private static final ModelPart MEAT = bake(CubeListBuilder.create().texOffs(8, 18).addBox(-5.0F, -3.0F, -3.0F, 10.0F, 6.0F, 6.0F));
    private static final ModelPart BONE = bake(CubeListBuilder.create().texOffs(0, 30).addBox(-8.0F, -0.5F, -0.5F, 16.0F, 1.0F, 1.0F));
    private static final ModelPart FISH = bake(CubeListBuilder.create().texOffs(0, 17).addBox(-1.0F, -12.0F, 5.0F, 3.0F, 13.0F, 0.0F));

    private static final float[] WOOD_ROT_Y = new float[7];
    private static final float[] WOOD_ROT_X = new float[7];

    static {
        for (int i = 0; i < 7; i++) {
            WOOD_ROT_Y[i] = (float) (Math.PI * 360 / 7 * i) / 180.0F;
            WOOD_ROT_X[i] = (i % 2 == 0) ? (float) (Math.PI * 10) / 180.0F : (float) (Math.PI * 20) / 180.0F;
        }
    }

    public static class CampfireRenderState extends BlockEntityRenderState {
        public float rotate;
        public BakeType bakeType = BakeType.NONE;
        public int meatroll;
    }

    private static ModelPart bake(CubeListBuilder builder) {
        MeshDefinition mesh = new MeshDefinition();
        mesh.getRoot().addOrReplaceChild("part", builder, PartPose.ZERO);
        return LayerDefinition.create(mesh, 64, 32).bakeRoot().getChild("part");
    }

    public CampfireBlockRenderer(BlockEntityRendererProvider.Context context) {
    }

    @Override
    public CampfireRenderState createRenderState() {
        return new CampfireRenderState();
    }

    @Override
    public void extractRenderState(
            CampfireBlockEntity be,
            CampfireRenderState state,
            float partialTick,
            Vec3 cameraPosition,
            ModelFeatureRenderer.@Nullable CrumblingOverlay breakProgress
    ) {
        BlockEntityRenderer.super.extractRenderState(be, state, partialTick, cameraPosition, breakProgress);
        state.rotate = be.getRotate();
        state.bakeType = be.getBakeType();
        state.meatroll = be.getMeatroll();
    }

    @Override
    public void submit(CampfireRenderState state, PoseStack poseStack, SubmitNodeCollector collector, CameraRenderState camera) {
        RenderType rt = RenderTypes.entityCutout(TEXTURE);
        int light = state.lightCoords;
        int overlay = OverlayTexture.NO_OVERLAY;

        poseStack.pushPose();
        poseStack.translate(0.5D, 0.0D, 0.5D);
        poseStack.rotateDegrees(Axis.YP, state.rotate);

        submitWood(poseStack, collector, light, overlay);

        switch (state.bakeType) {
            case ATHER -> {
                collector.submitModelPart(ROD, poseStack, rt, light, overlay, null);
                poseStack.pushPose();
                poseStack.rotateDegrees(Axis.YP, 180.0F);
                collector.submitModelPart(ROD, poseStack, rt, light, overlay, null);
                poseStack.popPose();
                collector.submitModelPart(POT_ROD, poseStack, rt, light, overlay, null);
                collector.submitModelPart(POT, poseStack, rt, light, overlay, null);
            }
            case FISH -> {
                for (int i = 0; i < 4; i++) {
                    poseStack.pushPose();
                    poseStack.translate(0.0D, 10.0D / 16.0D, 0.0D);
                    poseStack.rotateDegrees(Axis.YP, 90.0F * i + 45.0F);
                    poseStack.rotateDegrees(Axis.XP, -20.0F);
                    collector.submitModelPart(FISH, poseStack, rt, light, overlay, null);
                    poseStack.popPose();
                }
            }
            case MEAT -> {
                collector.submitModelPart(ROD, poseStack, rt, light, overlay, null);
                poseStack.pushPose();
                poseStack.rotateDegrees(Axis.YP, 180.0F);
                collector.submitModelPart(ROD, poseStack, rt, light, overlay, null);
                poseStack.popPose();
                poseStack.pushPose();
                poseStack.translate(0.0D, 11.0D / 16.0D, 0.0D);
                poseStack.rotateDegrees(Axis.XP, state.meatroll);
                collector.submitModelPart(MEAT, poseStack, rt, light, overlay, null);
                collector.submitModelPart(BONE, poseStack, rt, light, overlay, null);
                poseStack.popPose();
            }
            default -> {
            }
        }

        poseStack.popPose();
    }

    /** 柴堆，物品也用這個畫。 */
    public static void submitWood(PoseStack poseStack, SubmitNodeCollector collector, int light, int overlay) {
        RenderType rt = RenderTypes.entityCutout(TEXTURE);
        for (int i = 0; i < 7; i++) {
            poseStack.pushPose();
            poseStack.translate(0.0D, 1.0D / 16.0D, 0.0D);
            poseStack.rotate(Axis.YP, WOOD_ROT_Y[i]);
            poseStack.rotate(Axis.XP, WOOD_ROT_X[i]);
            collector.submitModelPart(WOOD, poseStack, rt, light, overlay, null);
            poseStack.popPose();
        }
    }
}
