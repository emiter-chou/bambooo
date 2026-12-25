package ruby.bamboo.client.renderer;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.state.EntityRenderState;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.Identifier;
import net.minecraft.util.ARGB;
import ruby.bamboo.BambooMod;
import ruby.bamboo.entity.ZabutonColor;
import ruby.bamboo.entity.ZabutonEntity;

public class ZabutonRenderer extends EntityRenderer<ZabutonEntity, ZabutonRenderer.ZabutonRenderState> {
    private static final Identifier TEXTURE = Identifier.fromNamespaceAndPath(BambooMod.MOD_ID, "textures/entity/zabuton.png");

    private final ModelPart box;
    private final ModelPart plate;

    public static class ZabutonRenderState extends EntityRenderState {
        public ZabutonColor color = ZabutonColor.WHITE;
        public float yRot;
    }

    public ZabutonRenderer(EntityRendererProvider.Context context) {
        super(context);
        ModelPart root = LayerDefinition.create(createMesh(), 64, 32).bakeRoot();
        this.box = root.getChild("box");
        this.plate = root.getChild("plate");
        this.shadowRadius = 0.25F;
    }

    private static MeshDefinition createMesh() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        root.addOrReplaceChild("box",
                CubeListBuilder.create().texOffs(0, 0).addBox(-7.0F, 0.0F, -7.0F, 14.0F, 2.0F, 14.0F),
                PartPose.ZERO);
        root.addOrReplaceChild("plate",
                CubeListBuilder.create().texOffs(0, 17).addBox(-5.0F, 1.0F, -5.0F, 10.0F, 1.0F, 10.0F),
                PartPose.ZERO);
        return mesh;
    }

    @Override
    public ZabutonRenderState createRenderState() {
        return new ZabutonRenderState();
    }

    @Override
    public void extractRenderState(ZabutonEntity entity, ZabutonRenderState state, float partialTick) {
        super.extractRenderState(entity, state, partialTick);
        state.color = entity.getColor();
        state.yRot = entity.getYRot(partialTick);
    }

    @Override
    public void submit(ZabutonRenderState state, PoseStack poseStack, SubmitNodeCollector collector, CameraRenderState camera) {
        float cr = state.color.redF();
        float cg = state.color.greenF();
        float cb = state.color.blueF();
        poseStack.pushPose();
        poseStack.rotateDegrees(Axis.YP, 180.0F - state.yRot);
        collector.submitModelPart(this.box, poseStack, RenderTypes.entityCutout(TEXTURE),
                state.lightCoords, OverlayTexture.NO_OVERLAY, null, ARGB.colorFromFloat(1.0F, cr, cg, cb));
        collector.submitModelPart(this.plate, poseStack, RenderTypes.entityCutout(TEXTURE),
                state.lightCoords, OverlayTexture.NO_OVERLAY, null, -1);
        poseStack.popPose();
    }
}
