package ruby.bamboo.client.model;

import java.util.EnumSet;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeDeformation;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;
import net.minecraft.core.Direction;
import net.minecraft.util.Mth;

public class MaidModel extends EntityModel<LivingEntityRenderState> {
    public final ModelPart head;
    public final ModelPart body;
    public final ModelPart rightArm;
    public final ModelPart leftArm;
    public final ModelPart rightLeg;
    public final ModelPart leftLeg;
    public final ModelPart skirt;
    public final ModelPart eyeR;
    public final ModelPart eyeL;
    public final ModelPart ahoge;
    public final ModelPart monocle;
    public final ModelPart lens;
    public final ModelPart glasses;

    public MaidModel(ModelPart root) {
        super(root);
        this.head = root.getChild("head");
        this.body = root.getChild("body");
        this.rightArm = root.getChild("right_arm");
        this.leftArm = root.getChild("left_arm");
        this.rightLeg = root.getChild("right_leg");
        this.leftLeg = root.getChild("left_leg");
        this.skirt = root.getChild("skirt");
        this.eyeR = this.head.getChild("eye_r");
        this.eyeL = this.head.getChild("eye_l");
        this.ahoge = this.head.getChild("ahoge");
        this.monocle = this.head.getChild("monocle");
        this.lens = this.head.getChild("lens");
        this.glasses = this.head.getChild("glasses");
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        PartDefinition head = root.addOrReplaceChild("head",
                CubeListBuilder.create().texOffs(0, 0).addBox(-4F, -8F, -4F, 8F, 8F, 8F, CubeDeformation.NONE),
                PartPose.offset(0F, 8F, 0F));
        head.addOrReplaceChild("hire",
                CubeListBuilder.create().texOffs(24, 0).addBox(-4F, 0F, 1F, 8F, 4F, 3F, CubeDeformation.NONE),
                PartPose.ZERO);
        head.addOrReplaceChild("chignon_r",
                CubeListBuilder.create().texOffs(24, 18).addBox(-5F, -7F, 0.2F, 1F, 3F, 3F, CubeDeformation.NONE),
                PartPose.ZERO);
        head.addOrReplaceChild("chignon_l",
                CubeListBuilder.create().texOffs(24, 18).addBox(4F, -7F, 0.2F, 1F, 3F, 3F, CubeDeformation.NONE),
                PartPose.ZERO);
        head.addOrReplaceChild("chignon_b",
                CubeListBuilder.create().texOffs(52, 10).addBox(-2F, -7.2F, 4F, 4F, 4F, 2F, CubeDeformation.NONE),
                PartPose.ZERO);
        head.addOrReplaceChild("tail",
                CubeListBuilder.create().texOffs(46, 20).addBox(-1.5F, -6.8F, 4F, 3F, 9F, 3F, CubeDeformation.NONE),
                PartPose.ZERO);
        head.addOrReplaceChild("sidetail_r",
                CubeListBuilder.create().texOffs(58, 21).addBox(-5.5F, -6.8F, 0.9F, 1F, 8F, 2F, CubeDeformation.NONE),
                PartPose.ZERO);
        head.addOrReplaceChild("sidetail_l",
                CubeListBuilder.create().texOffs(58, 21).addBox(4.5F, -6.8F, 0.9F, 1F, 8F, 2F, CubeDeformation.NONE),
                PartPose.ZERO);
        head.addOrReplaceChild("eye_r",
                CubeListBuilder.create().texOffs(0, 0).addBox(-4F, -8F, -4.02F, 4F, 8F, 0F,
                        EnumSet.of(Direction.NORTH)),
                PartPose.ZERO);
        head.addOrReplaceChild("eye_l",
                CubeListBuilder.create().texOffs(4, 0).addBox(0F, -8F, -4.02F, 4F, 8F, 0F,
                        EnumSet.of(Direction.NORTH)),
                PartPose.ZERO);
        head.addOrReplaceChild("ahoge",
                CubeListBuilder.create().texOffs(0, 0).addBox(0F, -5F, -2.5F, 0F, 5F, 5F),
                PartPose.offset(0F, -8F, -4F));
        head.addOrReplaceChild("monocle",
                CubeListBuilder.create().texOffs(36, 0).addBox(0F, -4F, -4.08F, 4F, 4F, 0F,
                        EnumSet.of(Direction.NORTH)),
                PartPose.ZERO);
        head.addOrReplaceChild("lens",
                CubeListBuilder.create().texOffs(40, 0).addBox(0F, -4F, -4.10F, 4F, 4F, 0F,
                        EnumSet.of(Direction.NORTH)),
                PartPose.ZERO);
        head.addOrReplaceChild("glasses",
                CubeListBuilder.create().texOffs(44, 0).addBox(-4F, -4F, -4.07F, 8F, 4F, 0F,
                        EnumSet.of(Direction.NORTH)),
                PartPose.ZERO);
        root.addOrReplaceChild("body",
                CubeListBuilder.create().texOffs(32, 8).addBox(-3F, 0F, -2F, 6F, 7F, 4F, CubeDeformation.NONE),
                PartPose.offset(0F, 8F, 0F));
        root.addOrReplaceChild("right_arm",
                CubeListBuilder.create().texOffs(48, 0).addBox(-2F, -1F, -1F, 2F, 8F, 2F, CubeDeformation.NONE),
                PartPose.offset(-3F, 9.5F, 0F));
        root.addOrReplaceChild("left_arm",
                CubeListBuilder.create().texOffs(56, 0).addBox(0F, -1F, -1F, 2F, 8F, 2F, CubeDeformation.NONE),
                PartPose.offset(3F, 9.5F, 0F));
        root.addOrReplaceChild("right_leg",
                CubeListBuilder.create().texOffs(32, 19).addBox(-2F, 0F, -2F, 3F, 9F, 4F, CubeDeformation.NONE),
                PartPose.offset(-1F, 15F, 0F));
        root.addOrReplaceChild("left_leg",
                CubeListBuilder.create().texOffs(32, 19).mirror().addBox(-1F, 0F, -2F, 3F, 9F, 4F, CubeDeformation.NONE),
                PartPose.offset(1F, 15F, 0F));
        root.addOrReplaceChild("skirt",
                CubeListBuilder.create().texOffs(0, 16).addBox(-4F, -2F, -4F, 8F, 8F, 8F, CubeDeformation.NONE),
                PartPose.offset(0F, 15F, 0F));
        return LayerDefinition.create(mesh, 64, 32);
    }

    @Override
    public void setupAnim(LivingEntityRenderState state) {
        super.setupAnim(state);
        this.head.setPos(0F, 8F, 0F);
        this.body.setPos(0F, 8F, 0F);
        this.rightArm.setPos(-3F, 9.5F, 0F);
        this.leftArm.setPos(3F, 9.5F, 0F);
        this.rightLeg.setPos(-1F, 15F, 0F);
        this.leftLeg.setPos(1F, 15F, 0F);
        this.skirt.setPos(0F, 15F, 0F);

        this.head.yRot = state.yRot * Mth.DEG_TO_RAD;
        this.head.xRot = state.xRot * Mth.DEG_TO_RAD;

        float walkPos = state.walkAnimationPos;
        float walkAmt = state.walkAnimationSpeed;
        this.rightLeg.xRot = Mth.cos(walkPos * 0.6662F) * 1.4F * walkAmt;
        this.leftLeg.xRot = Mth.cos(walkPos * 0.6662F + Mth.PI) * 1.4F * walkAmt;
        this.rightArm.xRot = Mth.cos(walkPos * 0.6662F + Mth.PI) * 1.1F * walkAmt;
        this.leftArm.xRot = Mth.cos(walkPos * 0.6662F) * 1.1F * walkAmt;
        this.rightArm.zRot = 0.1F + Mth.cos(state.ageInTicks * 0.09F) * 0.04F;
        this.leftArm.zRot = -0.1F - Mth.cos(state.ageInTicks * 0.09F) * 0.04F;
        this.skirt.xRot = walkAmt * 0.12F;

        boolean blink = ((int) state.ageInTicks % 90) >= 87;
        this.eyeR.visible = blink;
        this.eyeL.visible = blink;
        this.ahoge.visible = false;
        this.monocle.visible = false;
        this.lens.visible = false;
        this.glasses.visible = false;
    }
}
