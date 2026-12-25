package ruby.bamboo.client.model;

import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeDeformation;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.client.renderer.entity.state.VillagerRenderState;

/** 女僕戴的職業帽子，貼圖沿用原版村民的職業貼圖。 */
public class VillagerHatModel extends EntityModel<VillagerRenderState> {
    private final ModelPart head;

    public VillagerHatModel() {
        super(createBodyLayer().bakeRoot());
        this.head = this.root.getChild("head");
    }

    private static LayerDefinition createBodyLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition head = mesh.getRoot().addOrReplaceChild("head", CubeListBuilder.create(), PartPose.offset(0F, 8F, 0F));
        PartDefinition hat = head.addOrReplaceChild("hat",
                CubeListBuilder.create().texOffs(32, 0).addBox(-4F, -10F, -4F, 8F, 10F, 8F, new CubeDeformation(0.51F)),
                PartPose.offset(0F, 2F, 0F));
        hat.addOrReplaceChild("hat_rim",
                CubeListBuilder.create().texOffs(30, 47).addBox(-8F, -8F, -6F, 16F, 16F, 1F),
                PartPose.offsetAndRotation(0F, -2F, 0F, -(float) Math.PI / 2F, 0F, 0F));
        return LayerDefinition.create(mesh, 64, 64);
    }

    /** 帽子高度依職業微調。 */
    private static float yOffset(String profession) {
        return switch (profession) {
            case "farmer" -> -1.1F;
            case "fisherman", "fletcher" -> -3F;
            case "librarian", "shepherd" -> -1F;
            default -> 0F;
        };
    }

    @Override
    public void setupAnim(VillagerRenderState state) {
        super.setupAnim(state);
        String profession = state.villagerData == null ? "none"
                : state.villagerData.profession().unwrapKey().map(k -> k.identifier().getPath()).orElse("none");
        MaidModel.poseHead(this.head, state, yOffset(profession));
    }
}
