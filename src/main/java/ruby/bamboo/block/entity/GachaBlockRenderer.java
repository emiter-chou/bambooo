package ruby.bamboo.block.entity;

import java.util.List;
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
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.Nullable;
import ruby.bamboo.BambooMod;
import ruby.bamboo.block.GachaBlock;
import ruby.bamboo.core.init.BambooBlocks;

public class GachaBlockRenderer implements BlockEntityRenderer<GachaBlockEntity, GachaBlockRenderer.GachaRenderState> {
    private static final Identifier TEX_RED = Identifier.fromNamespaceAndPath(BambooMod.MOD_ID, "textures/entity/gacha.png");
    private static final Identifier TEX_BLUE = Identifier.fromNamespaceAndPath(BambooMod.MOD_ID, "textures/entity/gacha_blue.png");

    /** 相鄰部件互相嵌入的量，避免共面閃爍。 */
    private static final float EPS = 0.02F;

    // 底座、機身、白色頸圈（y 0～17）
    private static final ModelPart BASE = bake(0, 26, -7.0F, 0.0F, -7.0F, 14.0F, 3.0F, 14.0F);
    private static final ModelPart BODY = bake(0, 0, -6.0F, 3.0F - EPS, -6.0F, 12.0F, 12.0F, 12.0F);
    private static final ModelPart COLLAR = bake(0, 46, -6.5F, 15.0F - EPS, -6.5F, 13.0F, 2.0F, 13.0F);
    // 正面（+z）：投幣口、旋鈕、取物口
    private static final ModelPart COIN_PLATE = bake(0, 62, 1.5F, 10.5F, 6.0F + EPS, 3.5F, 3.5F, 0.5F);
    private static final ModelPart COIN_SLOT = bake(0, 26, 2.65F, 11.5F, 6.42F, 1.2F, 1.8F, 0.2F);
    private static final ModelPart KNOB_AXLE = bake(0, 66, -3.7F, 10.6F, 6.0F + EPS, 2.2F, 2.2F, 1.0F);
    private static final ModelPart KNOB_HANDLE = bake(0, 70, -5.4F, 11.1F, 7.04F, 5.6F, 1.2F, 0.8F);
    private static final ModelPart DISPENSER = bake(0, 26, -4.3F, 3.4F, 6.0F + EPS, 8.6F, 3.4F, 0.2F);
    private static final ModelPart FLAP = bake(0, 74, -3.8F, 3.7F, 6.24F, 7.6F, 2.8F, 0.25F);
    // 透明球：只有四面側板，上下由頸圈與蓋子遮住
    private static final ModelPart GLASS_FRONT = bake(0, 78, -6.0F, 16.5F, 5.7F, 12.0F, 9.0F, 0.3F);
    private static final ModelPart GLASS_BACK = bake(0, 78, -6.0F, 16.5F, -6.0F, 12.0F, 9.0F, 0.3F);
    private static final ModelPart GLASS_LEFT = bake(0, 78, -6.0F, 16.5F, -5.68F, 0.3F, 9.0F, 11.36F);
    private static final ModelPart GLASS_RIGHT = bake(0, 78, 5.7F, 16.5F, -5.68F, 0.3F, 9.0F, 11.36F);
    // 蓋子（y 25～31）
    private static final ModelPart LID = bake(0, 0, -6.5F, 25.0F, -6.5F, 13.0F, 2.0F, 13.0F);
    private static final ModelPart LID_TOP = bake(0, 0, -4.5F, 27.0F - EPS, -4.5F, 9.0F, 2.0F, 8.0F);
    private static final ModelPart FINIAL = bake(0, 0, -1.5F, 29.0F - EPS, -1.5F, 3.0F, 2.0F, 3.0F);
    // 球內膠囊：下半白、上半彩色
    private static final ModelPart CAPSULE_LO = bake(0, 46, -2.0F, 0.0F, -2.0F, 4.0F, 2.0F, 4.0F);
    private static final ModelPart CAPSULE_HI = bake(0, 46, -2.0F, -2.0F, -2.0F, 4.0F, 2.0F, 4.0F);

    private static final List<ModelPart> MACHINE = List.of(BASE, BODY, COLLAR, COIN_PLATE, COIN_SLOT, KNOB_AXLE,
            DISPENSER, FLAP, LID, LID_TOP, FINIAL);
    private static final List<ModelPart> GLASS = List.of(GLASS_FRONT, GLASS_BACK, GLASS_LEFT, GLASS_RIGHT);
    private static final int[] RING_COLORS = {0xFFFF8CA6, 0xFFFFE059, 0xFF73BFFF, 0xFF8CFF8C};
    private static final int CENTER_COLOR = 0xFFF2F2F2;
    private static final int WHITE = 0xFFFFFFFF;
    private static final int GLASS_COLOR = 0x66FFFFFF;

    public static class GachaRenderState extends BlockEntityRenderState {
        public Direction facing = Direction.NORTH;
        public boolean blue;
        public float handleAngle;
        public float rotor;
    }

    private static ModelPart bake(int u, int v, float x, float y, float z, float w, float h, float d) {
        MeshDefinition mesh = new MeshDefinition();
        mesh.getRoot().addOrReplaceChild("part", CubeListBuilder.create().texOffs(u, v).addBox(x, y, z, w, h, d), PartPose.ZERO);
        return LayerDefinition.create(mesh, 64, 128).bakeRoot().getChild("part");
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
        state.handleAngle = Mth.lerp(partialTick, be.prevLever, be.lever);
        state.rotor = Mth.lerp(partialTick, be.prevRotor, be.rotor);
    }

    @Override
    public void submit(GachaRenderState state, PoseStack poseStack, SubmitNodeCollector collector, CameraRenderState camera) {
        Identifier texture = state.blue ? TEX_BLUE : TEX_RED;
        RenderType solid = RenderTypes.entityCutout(texture);
        poseStack.pushPose();
        poseStack.translate(0.5D, 0.0D, 0.5D);
        poseStack.rotateDegrees(Axis.YP, -state.facing.toYRot());
        MACHINE.forEach(part -> submitPart(part, poseStack, collector, solid, state, WHITE));

        // 旋鈕繞自己的中心轉
        poseStack.pushPose();
        poseStack.translate(-2.6D / 16.0D, 11.7D / 16.0D, 7.4D / 16.0D);
        poseStack.rotateDegrees(Axis.ZP, state.handleAngle * 1.5F);
        poseStack.translate(2.6D / 16.0D, -11.7D / 16.0D, -7.4D / 16.0D);
        submitPart(KNOB_HANDLE, poseStack, collector, solid, state, WHITE);
        poseStack.popPose();

        for (int i = 0; i < RING_COLORS.length; i++) {
            poseStack.pushPose();
            poseStack.translate(0.0D, 19.6D / 16.0D, 0.0D);
            poseStack.rotateDegrees(Axis.YP, state.rotor + i * 90.0F);
            poseStack.translate(3.4D / 16.0D, 0.0D, 0.0D);
            submitCapsule(poseStack, collector, solid, state, RING_COLORS[i]);
            poseStack.popPose();
        }
        poseStack.pushPose();
        poseStack.translate(0.0D, 20.2D / 16.0D, 0.0D);
        poseStack.rotateDegrees(Axis.YP, -state.rotor);
        submitCapsule(poseStack, collector, solid, state, CENTER_COLOR);
        poseStack.popPose();

        RenderType glass = RenderTypes.entityTranslucent(texture);
        GLASS.forEach(part -> submitPart(part, poseStack, collector, glass, state, GLASS_COLOR));
        poseStack.popPose();
    }

    private static void submitCapsule(PoseStack poseStack, SubmitNodeCollector collector, RenderType type, GachaRenderState state, int color) {
        submitPart(CAPSULE_LO, poseStack, collector, type, state, WHITE);
        submitPart(CAPSULE_HI, poseStack, collector, type, state, color);
    }

    private static void submitPart(ModelPart part, PoseStack poseStack, SubmitNodeCollector collector, RenderType type, GachaRenderState state, int color) {
        collector.submitModelPart(part, poseStack, type, state.lightCoords, OverlayTexture.NO_OVERLAY, null, color);
    }

    /** 機器高約兩格，超出方塊本身。 */
    @Override
    public AABB getRenderBoundingBox(GachaBlockEntity be) {
        return new AABB(be.getBlockPos()).expandTowards(0.0D, 1.0D, 0.0D);
    }
}
