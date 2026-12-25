package ruby.bamboo.block.entity;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.EmptyBlockGetter;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Mirror;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.jspecify.annotations.Nullable;

/** 切塊裡的一塊：原方塊加上佔用範圍，座標為 0 到 16。 */
public record CutPart(BlockState state, int x0, int y0, int z0, int x1, int y1, int z1) {
    public static final Codec<CutPart> CODEC = RecordCodecBuilder.create(i -> i.group(
            BlockState.CODEC.fieldOf("state").forGetter(CutPart::state),
            Codec.intRange(0, 16).listOf(6, 6).fieldOf("bounds")
                    .forGetter(p -> List.of(p.x0, p.y0, p.z0, p.x1, p.y1, p.z1))
    ).apply(i, (state, b) -> new CutPart(state, b.get(0), b.get(1), b.get(2), b.get(3), b.get(4), b.get(5))));

    /** 可以擺放的三種大小：半塊、八分之一、六十四分之一。 */
    public enum Size {
        HALF, EIGHTH, QUARTER;

        public CutPart of(BlockState state) {
            return switch (this) {
                case HALF -> new CutPart(state, 0, 0, 0, 8, 16, 16);
                case EIGHTH -> new CutPart(state, 0, 0, 0, 8, 8, 8);
                case QUARTER -> new CutPart(state, 0, 0, 0, 4, 4, 4);
            };
        }
    }

    public @Nullable Size size() {
        int x = this.x1 - this.x0;
        int y = this.y1 - this.y0;
        int z = this.z1 - this.z0;
        if (x * y * z == 8 * 16 * 16 && Math.max(x, Math.max(y, z)) == 16) {
            return Size.HALF;
        }
        if (x == y && y == z) {
            return x == 8 ? Size.EIGHTH : x == 4 ? Size.QUARTER : null;
        }
        return null;
    }

    public VoxelShape shape() {
        return Block.box(this.x0, this.y0, this.z0, this.x1, this.y1, this.z1);
    }

    public boolean overlaps(CutPart o) {
        return this.x0 < o.x1 && this.x1 > o.x0 && this.y0 < o.y1 && this.y1 > o.y0 && this.z0 < o.z1 && this.z1 > o.z0;
    }

    /** 方塊內座標（0 到 1）是否落在這一塊裡。 */
    public boolean contains(Vec3 p) {
        double x = p.x * 16.0D;
        double y = p.y * 16.0D;
        double z = p.z * 16.0D;
        return x >= this.x0 && x <= this.x1 && y >= this.y0 && y <= this.y1 && z >= this.z0 && z <= this.z1;
    }

    /** 只有完整方塊而且沒有方塊實體的才能切。 */
    public static boolean canCut(BlockState state) {
        return !state.isAir() && !state.hasBlockEntity() && state.getRenderShape() == RenderShape.MODEL
                && Block.isShapeFullBlock(state.getShape(EmptyBlockGetter.INSTANCE, BlockPos.ZERO));
    }

    public CutPart rotate(Rotation rot) {
        return switch (rot) {
            case CLOCKWISE_90 -> new CutPart(this.state.rotate(rot), 16 - this.z1, this.y0, this.x0, 16 - this.z0, this.y1, this.x1);
            case CLOCKWISE_180 -> new CutPart(this.state.rotate(rot), 16 - this.x1, this.y0, 16 - this.z1, 16 - this.x0, this.y1, 16 - this.z0);
            case COUNTERCLOCKWISE_90 -> new CutPart(this.state.rotate(rot), this.z0, this.y0, 16 - this.x1, this.z1, this.y1, 16 - this.x0);
            case NONE -> this;
        };
    }

    public CutPart mirror(Mirror mirror) {
        return switch (mirror) {
            case LEFT_RIGHT -> new CutPart(this.state.mirror(mirror), this.x0, this.y0, 16 - this.z1, this.x1, this.y1, 16 - this.z0);
            case FRONT_BACK -> new CutPart(this.state.mirror(mirror), 16 - this.x1, this.y0, this.z0, 16 - this.x0, this.y1, this.z1);
            case NONE -> this;
        };
    }

    /**
     * 依準心決定擺放位置。{@code hit} 是方塊內座標，已經沿著點擊面往外推一點點。
     * 半塊：點中央貼著點擊面，點邊緣則直立靠邊；小塊：最接近準心的格子，八分之一可以落在四分之一格的位置。
     */
    public static @Nullable CutPart place(BlockState state, Size size, List<CutPart> existing, Vec3 hit, Direction face) {
        if (hit.x < 0 || hit.x > 1 || hit.y < 0 || hit.y > 1 || hit.z < 0 || hit.z > 1) {
            return null;
        }
        CutPart best = null;
        if (size == Size.HALF) {
            Direction.Axis axis = face.getAxis();
            double farthest = 0.25D;
            for (Direction.Axis a : Direction.Axis.values()) {
                double off = Math.abs(hit.get(a) - 0.5D);
                if (a != face.getAxis() && off > farthest) {
                    farthest = off;
                    axis = a;
                }
            }
            int from = hit.get(axis) < 0.5D ? 0 : 8;
            best = switch (axis) {
                case X -> new CutPart(state, from, 0, 0, from + 8, 16, 16);
                case Y -> new CutPart(state, 0, from, 0, 16, from + 8, 16);
                case Z -> new CutPart(state, 0, 0, from, 16, 16, from + 8);
            };
            return fits(best, existing) ? best : null;
        }
        int s = size == Size.EIGHTH ? 8 : 4;
        double nearest = Double.MAX_VALUE;
        for (int x = 0; x + s <= 16; x += 4) {
            for (int y = 0; y + s <= 16; y += 4) {
                for (int z = 0; z + s <= 16; z += 4) {
                    CutPart candidate = new CutPart(state, x, y, z, x + s, y + s, z + s);
                    double d = hit.scale(16.0D).distanceToSqr(x + s / 2.0D, y + s / 2.0D, z + s / 2.0D);
                    if (d < nearest && candidate.contains(hit) && fits(candidate, existing)) {
                        nearest = d;
                        best = candidate;
                    }
                }
            }
        }
        return best;
    }

    private static boolean fits(CutPart part, List<CutPart> existing) {
        return existing.stream().noneMatch(part::overlaps);
    }
}
