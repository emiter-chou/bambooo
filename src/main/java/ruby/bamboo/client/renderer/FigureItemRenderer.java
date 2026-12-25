package ruby.bamboo.client.renderer;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import java.util.function.Consumer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.special.SpecialModelRenderer;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.Vec3;
import org.joml.Vector3f;
import org.joml.Vector3fc;
import org.jspecify.annotations.Nullable;
import ruby.bamboo.client.FigureDummies;
import ruby.bamboo.item.MonsterFigureItem;

/** 公仔物品直接畫出裡面的生物。物品欄裡縮放到剛好塞滿格子，其他場合是實際大小。 */
public record FigureItemRenderer(boolean fit) implements SpecialModelRenderer<MonsterFigureItem.FigureData> {
    @Override
    public MonsterFigureItem.@Nullable FigureData extractArgument(ItemStack stack) {
        return MonsterFigureItem.read(stack);
    }

    @Override
    public void submit(MonsterFigureItem.@Nullable FigureData figure, PoseStack pose, SubmitNodeCollector collector,
            int light, int overlay, boolean foil, int outline) {
        Minecraft mc = Minecraft.getInstance();
        if (figure == null || mc.level == null) {
            return;
        }
        var dummy = FigureDummies.get(mc.level, figure.entityId(), figure.data());
        var drawable = dummy == null ? null : FigureDummies.extract(dummy, Vec3.ZERO, this.fit ? 45.0F : 0.0F, figure.pose().copyTag(), light);
        if (drawable == null) {
            return;
        }
        float scale = this.fit ? 0.8F / Math.max(dummy.getBbHeight(), dummy.getBbWidth()) : figure.scale();
        pose.pushPose();
        pose.translate(0.5F, this.fit ? 0.1F : 0.0F, 0.5F);
        if (!this.fit) {
            pose.rotateDegrees(Axis.YP, 45.0F);
        }
        pose.scale(scale, scale, scale);
        drawable.renderer().submit(drawable.state(), pose, collector, new CameraRenderState());
        pose.popPose();
    }

    @Override
    public void getExtents(Consumer<Vector3fc> output) {
        output.accept(new Vector3f(0.0F, 0.0F, 0.0F));
        output.accept(new Vector3f(1.0F, 1.0F, 1.0F));
    }

    public record Unbaked(boolean fit) implements SpecialModelRenderer.Unbaked<MonsterFigureItem.FigureData> {
        public static final MapCodec<Unbaked> MAP_CODEC =
                Codec.BOOL.optionalFieldOf("fit", false).xmap(Unbaked::new, Unbaked::fit);

        @Override
        public MapCodec<Unbaked> type() {
            return MAP_CODEC;
        }

        @Override
        public FigureItemRenderer bake(SpecialModelRenderer.BakingContext context) {
            return new FigureItemRenderer(this.fit);
        }
    }
}
