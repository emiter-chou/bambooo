package ruby.bamboo.client.renderer;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.state.EntityRenderState;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import org.jspecify.annotations.Nullable;
import ruby.bamboo.client.FigureDummies;
import ruby.bamboo.entity.FigureEntity;

public class FigureRenderer extends EntityRenderer<FigureEntity, FigureRenderer.FigureRenderState> {
    public static class FigureRenderState extends EntityRenderState {
        FigureDummies.@Nullable Drawable drawable;
        float scale;
    }

    public FigureRenderer(EntityRendererProvider.Context context) {
        super(context);
        this.shadowRadius = 0.0F;
    }

    @Override
    public FigureRenderState createRenderState() {
        return new FigureRenderState();
    }

    @Override
    public void extractRenderState(FigureEntity entity, FigureRenderState state, float partialTick) {
        super.extractRenderState(entity, state, partialTick);
        var dummy = FigureDummies.get(entity.level(), entity.getStoredEntityId(), entity.getStoredData());
        state.scale = entity.getFigureScale();
        state.drawable = dummy == null ? null : FigureDummies.extract(dummy, entity.position(), entity.getFigureYaw(),
                entity.getFigurePose(), state.lightCoords);
    }

    @Override
    public void submit(FigureRenderState state, PoseStack pose, SubmitNodeCollector collector, CameraRenderState camera) {
        if (state.drawable != null) {
            pose.pushPose();
            pose.scale(state.scale, state.scale, state.scale);
            state.drawable.renderer().submit(state.drawable.state(), pose, collector, camera);
            pose.popPose();
        }
        super.submit(state, pose, collector, camera);
    }
}
