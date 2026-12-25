package ruby.bamboo.client.renderer;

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
import net.minecraft.util.LightCoordsUtil;
import ruby.bamboo.BambooMod;
import ruby.bamboo.entity.FireflyEntity;

/** 螢火蟲：永遠面向鏡頭、忽明忽暗的光點。 */
public class FireflyRenderer extends EntityRenderer<FireflyEntity, EntityRenderState> {
    private static final Identifier TEXTURE = Identifier.fromNamespaceAndPath(BambooMod.MOD_ID, "textures/entity/firefly.png");

    public FireflyRenderer(EntityRendererProvider.Context context) {
        super(context);
    }

    @Override
    public EntityRenderState createRenderState() {
        return new EntityRenderState();
    }

    @Override
    public void submit(EntityRenderState state, PoseStack pose, SubmitNodeCollector collector, CameraRenderState camera) {
        submitGlow(pose, collector, camera, 0.35F, state.ageInTicks);
        super.submit(state, pose, collector, camera);
    }

    /** 光點，{@code age} 決定閃爍的明暗。螢火蟲瓶也用這個。 */
    public static void submitGlow(PoseStack pose, SubmitNodeCollector collector, CameraRenderState camera, float size, float age) {
        float wave = 0.5F + 0.5F * (float) Math.sin(age * 0.1047F);
        float alpha = wave * wave;
        float h = size / 2.0F;
        pose.pushPose();
        pose.rotate(camera.orientation);
        collector.submitCustomGeometry(pose, RenderTypes.entityTranslucentEmissive(TEXTURE), (last, buffer) -> {
            vertex(buffer, last, -h, -h, 0.0F, 1.0F, alpha);
            vertex(buffer, last, h, -h, 1.0F, 1.0F, alpha);
            vertex(buffer, last, h, h, 1.0F, 0.0F, alpha);
            vertex(buffer, last, -h, h, 0.0F, 0.0F, alpha);
        });
        pose.popPose();
    }

    private static void vertex(VertexConsumer buffer, PoseStack.Pose pose, float x, float y, float u, float v, float alpha) {
        buffer.addVertex(pose, x, y, 0.0F).setColor(1.0F, 1.0F, 1.0F, alpha).setUv(u, v)
                .setOverlay(OverlayTexture.NO_OVERLAY).setLight(LightCoordsUtil.FULL_BRIGHT).setNormal(0.0F, 1.0F, 0.0F);
    }
}
