package ruby.bamboo.client.renderer;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.serialization.MapCodec;
import java.util.List;
import java.util.function.Consumer;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.special.SpecialModelRenderer;
import net.minecraft.world.item.ItemStack;
import org.joml.Vector3f;
import org.joml.Vector3fc;
import org.jspecify.annotations.Nullable;
import ruby.bamboo.block.entity.CutPart;
import ruby.bamboo.item.CutBlockItem;

/** 切塊物品顯示實際的材質與大小；單獨一塊時置中。 */
public class CutBlockItemRenderer implements SpecialModelRenderer<List<CutPart>> {
    @Override
    public List<CutPart> extractArgument(ItemStack stack) {
        return CutBlockItem.parts(stack);
    }

    @Override
    public void submit(@Nullable List<CutPart> parts, PoseStack pose, SubmitNodeCollector collector, int light, int overlay,
            boolean foil, int outline) {
        if (parts == null || parts.isEmpty()) {
            return;
        }
        pose.pushPose();
        if (parts.size() == 1) {
            CutPart p = parts.getFirst();
            pose.translate((16 - p.x0() - p.x1()) / 32.0F, (16 - p.y0() - p.y1()) / 32.0F, (16 - p.z0() - p.z1()) / 32.0F);
        }
        for (CutPart part : parts) {
            CutModels.submit(part, CutModels.tints(part, null, null), pose, collector, light, overlay, outline);
        }
        pose.popPose();
    }

    @Override
    public void getExtents(Consumer<Vector3fc> output) {
        output.accept(new Vector3f(0.0F, 0.0F, 0.0F));
        output.accept(new Vector3f(1.0F, 1.0F, 1.0F));
    }

    public record Unbaked() implements SpecialModelRenderer.Unbaked<List<CutPart>> {
        public static final MapCodec<Unbaked> MAP_CODEC = MapCodec.unit(new Unbaked());

        @Override
        public MapCodec<Unbaked> type() {
            return MAP_CODEC;
        }

        @Override
        public CutBlockItemRenderer bake(SpecialModelRenderer.BakingContext context) {
            return new CutBlockItemRenderer();
        }
    }
}
