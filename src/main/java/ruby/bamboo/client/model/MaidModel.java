package ruby.bamboo.client.model;

import java.util.stream.Stream;
import java.util.List;
import java.util.EnumSet;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeDeformation;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.client.renderer.entity.state.VillagerRenderState;
import net.minecraft.core.Direction;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Mth;
import net.minecraft.util.context.ContextKey;
import ruby.bamboo.BambooMod;

public class MaidModel extends EntityModel<VillagerRenderState> {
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
    private final List<ModelPart> hair;

    /** 同一個模型分三次畫：身體、不透明的配件、半透明的鏡片。 */
    public enum Pass {
        BODY, ACCESSORY, LENS
    }

    public static final ContextKey<Boolean> SITTING = new ContextKey<>(Identifier.fromNamespaceAndPath(BambooMod.MOD_ID, "maid_sitting"));

    private final Pass pass;

    public MaidModel(Pass pass) {
        super(createBodyLayer().bakeRoot());
        this.pass = pass;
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
        this.hair = Stream.of("hire", "chignon_r", "chignon_l", "chignon_b", "tail", "sidetail_r", "sidetail_l").map(this.head::getChild).toList();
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

    /** 擺好頭部；幼年時頭是 3/4、身體是 1/2。 */
    static void poseHead(ModelPart head, VillagerRenderState state, float yOffset) {
        head.resetPose();
        head.y = 8.0F + yOffset;
        head.yRot = state.yRot * Mth.DEG_TO_RAD;
        head.xRot = state.xRot * Mth.DEG_TO_RAD;
        if (state.isBaby) {
            head.y = 0.75F * (head.y + 16.0F);
            head.xScale = head.yScale = head.zScale = 0.75F;
        }
    }

    @Override
    public void setupAnim(VillagerRenderState state) {
        super.setupAnim(state);
        poseHead(this.head, state, 0.0F);

        float walkPos = state.walkAnimationPos;
        float walkAmt = state.walkAnimationSpeed;
        float age = state.ageInTicks;
        this.rightArm.xRot = Mth.cos(walkPos * 0.6662F + Mth.PI) * walkAmt;
        this.leftArm.xRot = Mth.cos(walkPos * 0.6662F) * walkAmt;
        this.rightLeg.xRot = Mth.cos(walkPos * 0.6662F) * 1.4F * walkAmt;
        this.leftLeg.xRot = Mth.cos(walkPos * 0.6662F + Mth.PI) * 1.4F * walkAmt;
        if (state.getRenderData(SITTING) == Boolean.TRUE) {
            this.rightArm.xRot -= Mth.PI / 5.0F;
            this.leftArm.xRot -= Mth.PI / 5.0F;
            this.rightLeg.xRot = -1.4137167F;
            this.rightLeg.yRot = Mth.PI / 10.0F;
            this.rightLeg.zRot = 0.07853982F;
            this.leftLeg.xRot = -1.4137167F;
            this.leftLeg.yRot = -Mth.PI / 10.0F;
            this.leftLeg.zRot = -0.07853982F;
        }
        this.rightArm.zRot += Mth.cos(age * 0.09F) * 0.05F + 0.05F;
        this.leftArm.zRot -= Mth.cos(age * 0.09F) * 0.05F + 0.05F;
        this.rightArm.xRot += Mth.sin(age * 0.067F) * 0.05F;
        this.leftArm.xRot -= Mth.sin(age * 0.067F) * 0.05F;
        this.skirt.xRot = Mth.cos(walkPos * 0.6662F) * 0.5F * walkAmt;
        this.ahoge.xRot = Mth.sin(age * 0.09F) * 0.07F;
        this.ahoge.zRot = Mth.cos(age * 0.11F) * 0.07F;

        boolean body = this.pass == Pass.BODY;
        for (ModelPart part : List.of(this.body, this.rightArm, this.leftArm, this.rightLeg, this.leftLeg, this.skirt)) {
            part.visible = body;
            if (state.isBaby) {
                part.x *= 0.5F;
                part.y = 0.5F * (part.y + 24.0F);
                part.xScale = part.yScale = part.zScale = 0.5F;
            }
        }
        this.head.skipDraw = !body;
        this.hair.forEach(part -> part.visible = body);
        boolean blink = age % 61.0F < 3.0F;
        this.eyeR.visible = body && blink;
        this.eyeL.visible = body && blink;
        this.ahoge.visible = this.pass == Pass.ACCESSORY;
        this.monocle.visible = this.pass == Pass.ACCESSORY;
        this.glasses.visible = this.pass == Pass.ACCESSORY;
        this.lens.visible = this.pass == Pass.LENS;
    }
}
