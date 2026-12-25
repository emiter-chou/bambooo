package ruby.bamboo.client.renderer;

import com.mojang.blaze3d.vertex.PoseStack;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import net.minecraft.client.Minecraft;
import net.minecraft.client.color.block.BlockTintSource;
import net.minecraft.client.model.geom.builders.UVPair;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.block.BlockAndTintGetter;
import net.minecraft.client.renderer.block.dispatch.BlockStateModel;
import net.minecraft.client.renderer.block.dispatch.BlockStateModelPart;
import net.minecraft.client.resources.model.geometry.BakedQuad;
import net.minecraft.client.resources.model.sprite.Material;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.RandomSource;
import org.joml.Vector3f;
import org.joml.Vector3fc;
import org.jspecify.annotations.Nullable;
import ruby.bamboo.block.entity.CutPart;

/** 把方塊模型裁到指定範圍，貼圖比例與原方塊相同，切面沿用該方向的貼圖。 */
public final class CutModels {
    private static final int CACHE_MAX = 1024;
    private static final Map<CutPart, Cropped> CACHE = new HashMap<>();
    private static @Nullable Object bakedWith;

    private CutModels() {
    }

    public record Cropped(List<BlockStateModelPart> parts, boolean translucent) {
    }

    private record Part(BlockStateModelPart source, List<BakedQuad> quads) implements BlockStateModelPart {
        @Override
        public List<BakedQuad> getQuads(@Nullable Direction direction) {
            return direction == null ? this.quads : List.of();
        }

        @Override
        public boolean useAmbientOcclusion() {
            return false;
        }

        @Override
        public Material.Baked particleMaterial() {
            return this.source.particleMaterial();
        }

        @Override
        public int materialFlags() {
            return this.source.materialFlags();
        }
    }

    public static Cropped get(CutPart part) {
        var models = Minecraft.getInstance().getModelManager().getBlockStateModelSet();
        // 重新載入資源包後模型會換掉
        if (bakedWith != models || CACHE.size() > CACHE_MAX) {
            CACHE.clear();
            bakedWith = models;
        }
        return CACHE.computeIfAbsent(part, p -> crop(models.get(p.state()), p));
    }

    @SuppressWarnings("deprecation")
    private static Cropped crop(BlockStateModel model, CutPart part) {
        List<BlockStateModelPart> sources = new ArrayList<>();
        model.collectParts(RandomSource.create(42L), sources);
        List<BlockStateModelPart> out = new ArrayList<>();
        for (BlockStateModelPart source : sources) {
            List<BakedQuad> quads = new ArrayList<>();
            source.getQuads(null).forEach(q -> quads.add(crop(q, part)));
            for (Direction direction : Direction.values()) {
                source.getQuads(direction).forEach(q -> quads.add(crop(q, part)));
            }
            out.add(new Part(source, List.copyOf(quads)));
        }
        return new Cropped(out, model.hasMaterialFlag(BakedQuad.FLAG_TRANSLUCENT));
    }

    private static BakedQuad crop(BakedQuad q, CutPart part) {
        Vector3f[] pos = new Vector3f[4];
        long[] uv = new long[4];
        Vector3fc origin = q.position(0);
        Vector3f toNext = new Vector3f(q.position(1)).sub(origin);
        Vector3f toLast = new Vector3f(q.position(3)).sub(origin);
        float u0 = UVPair.unpackU(q.packedUV(0));
        float v0 = UVPair.unpackV(q.packedUV(0));
        for (int i = 0; i < 4; i++) {
            Vector3fc p = q.position(i);
            pos[i] = new Vector3f(
                    Math.clamp(p.x(), part.x0() / 16.0F, part.x1() / 16.0F),
                    Math.clamp(p.y(), part.y0() / 16.0F, part.y1() / 16.0F),
                    Math.clamp(p.z(), part.z0() / 16.0F, part.z1() / 16.0F));
            // 用兩條邊當座標軸，算出新位置在原貼圖上的比例
            Vector3f d = new Vector3f(pos[i]).sub(origin);
            float a = d.dot(toNext) / Math.max(1.0E-6F, toNext.lengthSquared());
            float b = d.dot(toLast) / Math.max(1.0E-6F, toLast.lengthSquared());
            uv[i] = UVPair.pack(
                    u0 + a * (UVPair.unpackU(q.packedUV(1)) - u0) + b * (UVPair.unpackU(q.packedUV(3)) - u0),
                    v0 + a * (UVPair.unpackV(q.packedUV(1)) - v0) + b * (UVPair.unpackV(q.packedUV(3)) - v0));
        }
        return new BakedQuad(pos[0], pos[1], pos[2], pos[3], uv[0], uv[1], uv[2], uv[3], q.direction(), q.materialInfo());
    }

    public static int[] tints(CutPart part, @Nullable BlockAndTintGetter level, @Nullable BlockPos pos) {
        List<BlockTintSource> sources = Minecraft.getInstance().getBlockColors().getTintSources(part.state());
        int[] tints = new int[sources.size()];
        for (int i = 0; i < tints.length; i++) {
            tints[i] = level != null && pos != null ? sources.get(i).colorInWorld(part.state(), level, pos) : sources.get(i).color(part.state());
        }
        return tints;
    }

    public static void submit(CutPart part, int[] tints, PoseStack pose, SubmitNodeCollector collector, int light, int overlay, int outline) {
        Cropped cropped = get(part);
        collector.submitMultiLayerBlockModel(pose, cropped.parts(), cropped.translucent(), tints, light, overlay, outline);
    }
}
