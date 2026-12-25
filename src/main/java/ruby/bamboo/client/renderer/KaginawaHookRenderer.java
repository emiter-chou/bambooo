package ruby.bamboo.client.renderer;

import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.ItemStack;
import org.jspecify.annotations.Nullable;
import net.minecraft.world.phys.Vec3;
import net.minecraft.client.renderer.culling.Frustum;
import net.minecraft.client.renderer.item.ItemModelResolver;
import net.minecraft.client.renderer.item.ItemStackRenderState;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.state.EntityRenderState;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.Identifier;
import ruby.bamboo.BambooMod;
import ruby.bamboo.entity.KaginawaHookEntity;

public class KaginawaHookRenderer extends EntityRenderer<KaginawaHookEntity, KaginawaHookRenderer.State> {
    private static final Identifier WHITE = Identifier.fromNamespaceAndPath(BambooMod.MOD_ID, "textures/entity/white.png");

    public static class State extends EntityRenderState {
        final ItemStackRenderState item = new ItemStackRenderState();
        /** 玩家到鉤子的向量（以鉤子為原點）；沒有主人時為 null。 */
        @Nullable Vec3 owner;
    }

    private final ItemModelResolver items;

    public KaginawaHookRenderer(EntityRendererProvider.Context context) {
        super(context);
        this.items = context.getItemModelResolver();
    }

    @Override
    public State createRenderState() {
        return new State();
    }

    /** 繩子很長，鉤子本身在畫面外也要畫。 */
    @Override
    public boolean shouldRender(KaginawaHookEntity entity, Frustum culler, double camX, double camY, double camZ, float partialTick) {
        return true;
    }

    @Override
    public void extractRenderState(KaginawaHookEntity entity, State state, float partialTick) {
        super.extractRenderState(entity, state, partialTick);
        this.items.updateForNonLiving(state.item, new ItemStack(Items.SLIME_BALL), ItemDisplayContext.GROUND, entity);
        Player owner = entity.getOwnerPlayer();
        state.owner = owner == null ? null : owner.getPosition(partialTick)
                .add(0.0D, owner.getEyeHeight() * 0.5D, 0.0D).subtract(state.x, state.y, state.z);
    }

    @Override
    public void submit(State state, PoseStack poseStack, SubmitNodeCollector collector, CameraRenderState camera) {
        poseStack.pushPose();
        poseStack.translate(0.0D, 0.15D, 0.0D);
        poseStack.scale(0.8F, 0.8F, 0.8F);
        state.item.submit(poseStack, collector, state.lightCoords, OverlayTexture.NO_OVERLAY, state.outlineColor);
        poseStack.popPose();
        if (state.owner != null && state.owner.lengthSqr() > 0.01D) {
            // 一條永遠面向鏡頭的細帶子
            Vec3 toCamera = camera.pos.subtract(state.x, state.y, state.z).subtract(state.owner.scale(0.5D));
            Vec3 side = state.owner.cross(toCamera);
            Vec3 half = side.lengthSqr() < 1.0E-6D ? new Vec3(0.03D, 0.0D, 0.0D) : side.normalize().scale(0.03D);
            Vec3 a = state.owner.add(half);
            Vec3 b = state.owner.subtract(half);
            collector.submitCustomGeometry(poseStack, RenderTypes.entityCutout(WHITE), (pose, buf) -> {
                rope(buf, pose, state.lightCoords, a, b, half.scale(-1.0D), half);
                rope(buf, pose, state.lightCoords, half, half.scale(-1.0D), b, a);
            });
        }
        super.submit(state, poseStack, collector, camera);
    }

    private static void rope(VertexConsumer buf, PoseStack.Pose pose, int light, Vec3... corners) {
        for (int i = 0; i < 4; i++) {
            Vec3 c = corners[i];
            buf.addVertex(pose, (float) c.x, (float) c.y, (float) c.z).setColor(0.8F, 0.8F, 0.8F, 1.0F)
                    .setUv(i == 0 || i == 3 ? 0 : 1, i < 2 ? 0 : 1).setOverlay(OverlayTexture.NO_OVERLAY)
                    .setLight(light).setNormal(pose, 0, 1, 0);
        }
    }
}
