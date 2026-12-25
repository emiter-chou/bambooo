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
import ruby.bamboo.entity.FirecrackerEntity;

public class FirecrackerRenderer extends EntityRenderer<FirecrackerEntity, FirecrackerRenderer.State> {
    private final ItemModelResolver items;

    public static class State extends ThrownItemRenderState {
        float size;
        float spin;
    }

    public FirecrackerRenderer(EntityRendererProvider.Context context) {
        super(context);
        this.items = context.getItemModelResolver();
    }

    @Override
    public State createRenderState() {
        return new State();
    }

    @Override
    public void extractRenderState(FirecrackerEntity entity, State state, float partialTick) {
        super.extractRenderState(entity, state, partialTick);
        this.items.updateForNonLiving(state.item, entity.getItem(), ItemDisplayContext.GROUND, entity);
        state.size = entity.getFirecrackerType().renderScale;
        // 飛得越快轉得越快，停下後只緩慢旋轉
        state.spin = (entity.tickCount + partialTick) * (float) (8.0D + entity.getDeltaMovement().length() * 40.0D);
    }

    @Override
    public void submit(State state, PoseStack poseStack, SubmitNodeCollector collector, CameraRenderState camera) {
        poseStack.pushPose();
        poseStack.scale(state.size, state.size, state.size);
        poseStack.rotate(camera.orientation);
        poseStack.rotateDegrees(Axis.ZP, state.spin);
        state.item.submit(poseStack, collector, state.lightCoords, OverlayTexture.NO_OVERLAY, state.outlineColor);
        poseStack.popPose();
        super.submit(state, poseStack, collector, camera);
    }
}
