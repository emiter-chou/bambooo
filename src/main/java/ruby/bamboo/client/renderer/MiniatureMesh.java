package ruby.bamboo.client.renderer;

import com.mojang.blaze3d.platform.Transparency;
import com.mojang.blaze3d.vertex.PoseStack;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.client.color.block.BlockTintSource;
import net.minecraft.client.model.geom.builders.UVPair;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.block.BlockAndTintGetter;
import net.minecraft.client.renderer.block.FluidModel;
import net.minecraft.client.renderer.block.dispatch.BlockStateModelPart;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.client.resources.model.geometry.BakedQuad;
import net.minecraft.client.resources.model.sprite.Material;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.FluidState;
import org.joml.Vector3f;
import org.joml.Vector3fc;
import org.jspecify.annotations.Nullable;
import ruby.bamboo.block.entity.MiniatureBlockEntity;
import ruby.bamboo.block.entity.MiniatureCell;
import ruby.bamboo.core.config.LeafColorConfig;

/**
 * 把整個微縮模型合成一份網格：互相遮住的面先剔除，之後每幀只送出一次。
 * 內容沒變就沿用，所以格子再多也不會逐格描繪。
 */
public final class MiniatureMesh {
    /** 箱子、床這類靠方塊實體描繪的格子。 */
    public record Special(BlockPos pos, BlockEntity entity) {
    }

    private final Object models;
    private final LeafColorConfig.Style leafStyle;
    private final Bucket solid = new Bucket();
    private final Bucket translucent = new Bucket();
    private final List<Integer> tints = new ArrayList<>();
    private int[] tintArray = new int[0];
    public final List<Special> specials = new ArrayList<>();
    public final int size;

    private static final class Bucket implements BlockStateModelPart {
        private final List<BakedQuad> quads = new ArrayList<>();
        private Material.@Nullable Baked particle;
        private int flags;

        void add(BakedQuad quad) {
            this.quads.add(quad);
            this.flags |= quad.materialInfo().flags();
            if (this.particle == null) {
                this.particle = new Material.Baked(quad.materialInfo().sprite(), false);
            }
        }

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
            return this.particle;
        }

        @Override
        public int materialFlags() {
            return this.flags;
        }
    }

    public static MiniatureMesh of(MiniatureBlockEntity be) {
        Object models = Minecraft.getInstance().getModelManager().getBlockStateModelSet();
        if (be.renderCache instanceof MiniatureMesh mesh && mesh.models == models && mesh.leafStyle == LeafColorConfig.current()) {
            return mesh;
        }
        MiniatureMesh mesh = new MiniatureMesh(be, models);
        be.renderCache = mesh;
        return mesh;
    }

    private MiniatureMesh(MiniatureBlockEntity be, Object models) {
        this.models = models;
        this.leafStyle = LeafColorConfig.current();
        this.size = be.getSize();
        for (MiniatureCell cell : be.toCellList()) {
            BlockPos pos = new BlockPos(cell.x(), cell.y(), cell.z());
            BlockState state = cell.state();
            if (!state.getFluidState().isEmpty()) {
                this.addFluid(be, pos, state);
            }
            if (state.getRenderShape() == RenderShape.MODEL) {
                this.addModel(be, pos, state);
            }
            if (state.hasBlockEntity() && state.getBlock() instanceof EntityBlock block) {
                BlockEntity entity = block.newBlockEntity(be.getBlockPos(), state);
                if (entity != null && Minecraft.getInstance().getBlockEntityRenderDispatcher().getRenderer(entity) != null) {
                    entity.setLevel(be.getLevel());
                    this.specials.add(new Special(pos, entity));
                }
            }
        }
        this.tintArray = this.tints.stream().mapToInt(Integer::intValue).toArray();
    }

    @SuppressWarnings("deprecation")
    private void addModel(MiniatureBlockEntity be, BlockPos pos, BlockState state) {
        var level = (BlockAndTintGetter) be.getLevel();
        int firstTint = this.tints.size();
        for (BlockTintSource source : Minecraft.getInstance().getBlockColors().getTintSources(state)) {
            this.tints.add(source.colorInWorld(state, level, be.getBlockPos()));
        }
        List<BlockStateModelPart> parts = new ArrayList<>();
        Minecraft.getInstance().getModelManager().getBlockStateModelSet().get(state).collectParts(RandomSource.create(state.getSeed(pos)), parts);
        for (BlockStateModelPart part : parts) {
            part.getQuads(null).forEach(q -> this.add(q, pos, firstTint));
            for (Direction direction : Direction.values()) {
                if (Block.shouldRenderFace(state, be.getCell(pos.relative(direction)), direction)) {
                    part.getQuads(direction).forEach(q -> this.add(q, pos, firstTint));
                }
            }
        }
    }

    private void add(BakedQuad q, BlockPos cell, int firstTint) {
        Vector3fc[] p = new Vector3fc[4];
        for (int i = 0; i < 4; i++) {
            p[i] = new Vector3f(q.position(i)).add(cell.getX(), cell.getY(), cell.getZ()).div(this.size);
        }
        BakedQuad.MaterialInfo m = q.materialInfo();
        int tint = m.isTinted() && firstTint + m.tintIndex() < this.tints.size() ? firstTint + m.tintIndex() : -1;
        var info = new BakedQuad.MaterialInfo(m.sprite(), m.layer(), m.itemRenderType(), m.itemGlintRenderType(),
                m.itemGlintSpecialRenderType(), tint, m.shadeDirectionOverride(), m.lightEmission(), m.ambientOcclusion());
        (m.layer().translucent() ? this.translucent : this.solid).add(new BakedQuad(p[0], p[1], p[2], p[3],
                q.packedUV0(), q.packedUV1(), q.packedUV2(), q.packedUV3(), q.direction(), info, q.bakedNormals(), q.bakedColors()));
    }

    private void addFluid(MiniatureBlockEntity be, BlockPos pos, BlockState state) {
        FluidState fluid = state.getFluidState();
        FluidModel model = Minecraft.getInstance().getModelManager().getFluidStateModelSet().get(fluid);
        int tint = -1;
        if (model.fluidTintSource() != null) {
            tint = this.tints.size();
            this.tints.add(model.fluidTintSource().colorInWorld(fluid, state, (BlockAndTintGetter) be.getLevel(), be.getBlockPos()));
        }
        boolean covered = sameFluid(be.getCell(pos.above()), fluid);
        float height = covered ? 1.0F : fluid.getOwnHeight();
        boolean clear = model.layer().translucent();
        for (Direction dir : Direction.values()) {
            BlockState near = be.getCell(pos.relative(dir));
            if (sameFluid(near, fluid) || dir != Direction.UP && near.canOcclude()) {
                continue;
            }
            Material.Baked material = dir.getAxis().isVertical() ? model.stillMaterial() : model.flowingMaterial();
            var info = BakedQuad.MaterialInfo.of(material, clear ? Transparency.TRANSLUCENT : Transparency.NONE, tint, null,
                    fluid.createLegacyBlock().getLightEmission(), false);
            (clear ? this.translucent : this.solid).add(this.face(pos, dir, height, info, material.sprite()));
        }
    }

    private static boolean sameFluid(BlockState state, FluidState fluid) {
        return !state.getFluidState().isEmpty() && state.getFluidState().createLegacyBlock().is(fluid.createLegacyBlock().getBlock());
    }

    /** 由外側看為逆時針的一面。 */
    private BakedQuad face(BlockPos cell, Direction dir, float height, BakedQuad.MaterialInfo info, TextureAtlasSprite sprite) {
        float[][] c = switch (dir) {
            case UP -> new float[][] {{0, 1, 0}, {0, 1, 1}, {1, 1, 1}, {1, 1, 0}};
            case DOWN -> new float[][] {{0, 0, 1}, {0, 0, 0}, {1, 0, 0}, {1, 0, 1}};
            case NORTH -> new float[][] {{1, 1, 0}, {1, 0, 0}, {0, 0, 0}, {0, 1, 0}};
            case SOUTH -> new float[][] {{0, 1, 1}, {0, 0, 1}, {1, 0, 1}, {1, 1, 1}};
            case WEST -> new float[][] {{0, 1, 0}, {0, 0, 0}, {0, 0, 1}, {0, 1, 1}};
            case EAST -> new float[][] {{1, 1, 1}, {1, 0, 1}, {1, 0, 0}, {1, 1, 0}};
        };
        // 流動貼圖是 2×2 格，只取一格
        float span = dir.getAxis().isVertical() ? 1.0F : 0.5F;
        float top = dir.getAxis().isVertical() ? 0.0F : (1.0F - height) * span;
        Vector3f[] p = new Vector3f[4];
        long[] uv = new long[4];
        for (int i = 0; i < 4; i++) {
            p[i] = new Vector3f(cell.getX() + c[i][0], cell.getY() + c[i][1] * height, cell.getZ() + c[i][2]).div(this.size);
            uv[i] = UVPair.pack(sprite.getU(i < 2 ? 0.0F : span), sprite.getV(i == 0 || i == 3 ? top : span));
        }
        return new BakedQuad(p[0], p[1], p[2], p[3], uv[0], uv[1], uv[2], uv[3], dir, info);
    }

    public void submit(PoseStack pose, SubmitNodeCollector collector, int light) {
        for (Bucket bucket : List.of(this.solid, this.translucent)) {
            if (!bucket.quads.isEmpty()) {
                collector.submitMultiLayerBlockModel(pose, List.of(bucket), bucket == this.translucent, this.tintArray, light, OverlayTexture.NO_OVERLAY, 0);
            }
        }
    }
}
