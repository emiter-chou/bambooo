package ruby.bamboo.client.renderer;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.state.EntityRenderState;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.Entity;

public class SimpleBoxEntityRenderer<T extends Entity> extends EntityRenderer<T, EntityRenderState> {
    private final Identifier texture;
    private final float hx, hy, hz;
    private final float r, g, b;
    private final boolean fullBright;

    public SimpleBoxEntityRenderer(EntityRendererProvider.Context context, Identifier texture,
            float hx, float hy, float hz, float r, float g, float b, boolean fullBright) {
        super(context);
        this.texture = texture;
        this.hx = hx;
        this.hy = hy;
        this.hz = hz;
        this.r = r;
        this.g = g;
        this.b = b;
        this.fullBright = fullBright;
    }

    @Override
    public EntityRenderState createRenderState() {
        return new EntityRenderState();
    }

    @Override
    public void submit(EntityRenderState state, PoseStack poseStack, SubmitNodeCollector collector, CameraRenderState camera) {
        int l = fullBright ? 0x00F000F0 : state.lightCoords;
        collector.submitCustomGeometry(poseStack, RenderTypes.entityCutout(texture), (pose, buf) -> {
            quad(buf, pose, l, -hx, hy * 2, hz, hx, hy * 2, hz, hx, hy * 2, -hz, -hx, hy * 2, -hz);
            quad(buf, pose, l, -hx, 0, -hz, hx, 0, -hz, hx, 0, hz, -hx, 0, hz);
            quad(buf, pose, l, -hx, 0, hz, hx, 0, hz, hx, hy * 2, hz, -hx, hy * 2, hz);
            quad(buf, pose, l, hx, 0, -hz, -hx, 0, -hz, -hx, hy * 2, -hz, hx, hy * 2, -hz);
            quad(buf, pose, l, -hx, 0, -hz, -hx, 0, hz, -hx, hy * 2, hz, -hx, hy * 2, -hz);
            quad(buf, pose, l, hx, 0, hz, hx, 0, -hz, hx, hy * 2, -hz, hx, hy * 2, hz);
        });
    }

    private void quad(com.mojang.blaze3d.vertex.VertexConsumer buf, PoseStack.Pose pose, int l,
            float x0, float y0, float z0, float x1, float y1, float z1,
            float x2, float y2, float z2, float x3, float y3, float z3) {
        buf.addVertex(pose, x0, y0, z0).setColor(r, g, b, 1.0F).setUv(0, 0).setOverlay(OverlayTexture.NO_OVERLAY).setLight(l).setNormal(pose, 0, 1, 0);
        buf.addVertex(pose, x1, y1, z1).setColor(r, g, b, 1.0F).setUv(1, 0).setOverlay(OverlayTexture.NO_OVERLAY).setLight(l).setNormal(pose, 0, 1, 0);
        buf.addVertex(pose, x2, y2, z2).setColor(r, g, b, 1.0F).setUv(1, 1).setOverlay(OverlayTexture.NO_OVERLAY).setLight(l).setNormal(pose, 0, 1, 0);
        buf.addVertex(pose, x3, y3, z3).setColor(r, g, b, 1.0F).setUv(0, 1).setOverlay(OverlayTexture.NO_OVERLAY).setLight(l).setNormal(pose, 0, 1, 0);
    }
}
