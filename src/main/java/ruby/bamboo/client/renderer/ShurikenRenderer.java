package ruby.bamboo.client.renderer;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.state.ThrownItemRenderState;
import net.minecraft.client.renderer.item.ItemModelResolver;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.world.item.ItemDisplayContext;
import ruby.bamboo.entity.ShurikenEntity;

public class ShurikenRenderer extends EntityRenderer<ShurikenEntity, ShurikenRenderer.State> {
    private final ItemModelResolver items;

    public static class State extends ThrownItemRenderState {
        float yaw;
        float tilt;
        float spin;
    }

    public ShurikenRenderer(EntityRendererProvider.Context context) {
        super(context);
        this.items = context.getItemModelResolver();
    }

    @Override
    public State createRenderState() {
        return new State();
    }

    @Override
    public void extractRenderState(ShurikenEntity entity, State state, float partialTick) {
        super.extractRenderState(entity, state, partialTick);
        this.items.updateForNonLiving(state.item, entity.getItem(), ItemDisplayContext.FIXED, entity);
        state.yaw = entity.getYRot(partialTick) - 90.0F;
        state.tilt = entity.xAngle;
        state.spin = entity.getXRot(partialTick);
    }

    @Override
    public void submit(State state, PoseStack poseStack, SubmitNodeCollector collector, CameraRenderState camera) {
        poseStack.pushPose();
        poseStack.translate(0.0D, 0.25D, 0.0D);
        poseStack.rotateDegrees(Axis.YP, state.yaw);
        poseStack.rotateDegrees(Axis.XP, state.tilt);
        poseStack.rotateDegrees(Axis.ZP, state.spin);
        poseStack.scale(0.25F, 0.25F, 0.25F);
        state.item.submit(poseStack, collector, state.lightCoords, OverlayTexture.NO_OVERLAY, state.outlineColor);
        poseStack.popPose();
        super.submit(state, poseStack, collector, camera);
    }
}
