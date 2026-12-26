package ruby.bamboo.util;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Holder;
import net.minecraft.core.QuartPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.BiomeTags;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.FluidTags;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.Heightmap;
import org.jetbrains.annotations.Nullable;

/**
 * 傳送到生態域時的落點。
 * 生態域搜尋回傳的點常在邊緣（蘑菇地的邊緣就是海），而且該處區塊通常還沒產生，
 * 高度圖查不到東西，所以先用地形產生器估算高度挑出陸地，再載入區塊確認。
 */
public final class BiomeLanding {

    /** 往外找陸地的範圍：16 格一步、共 20 步（320 格）。 */
    private static final int STEP = 16;
    private static final int STEPS = 20;
    /** 最多實際載入幾個候選區塊，避免卡住伺服器。 */
    private static final int MAX_CHUNKS = 16;

    private BiomeLanding() {
    }

    /** 回傳玩家腳的位置：能站的地面，海洋則可能是水面。沒有安全的位置時為 null，呼叫端不可傳送。 */
    @Nullable
    public static BlockPos find(ServerLevel level, BlockPos found, ResourceKey<Biome> biome) {
        if (level.dimensionType().hasCeiling()) {
            return belowCeiling(level, found, biome);
        }
        Holder<Biome> holder = level.registryAccess().lookupOrThrow(Registries.BIOME).getOrThrow(biome);
        if (!holder.is(BiomeTags.IS_OCEAN)) {
            BlockPos land = holder.is(BiomeTags.IS_RIVER) ? null : searchLand(level, found, biome);
            if (land == null) {
                // 河流選岸邊；地下的生態域（鐘乳石洞窟等）選正上方附近的陸地
                land = searchLand(level, found, null);
            }
            if (land != null) {
                return land;
            }
        }
        level.getChunk(found.getX() >> 4, found.getZ() >> 4);
        BlockPos surface = level.getHeightmapPos(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, found);
        return isSafe(level, surface) || isWaterSurface(level, surface) ? surface : null;
    }

    @Nullable
    private static BlockPos searchLand(ServerLevel level, BlockPos found, @Nullable ResourceKey<Biome> biome) {
        var generator = level.getChunkSource().getGenerator();
        var random = level.getChunkSource().randomState();
        var biomes = generator.getBiomeSource().createUncachedResolver(random);
        int chunks = 0;
        for (BlockPos step : BlockPos.spiralAround(BlockPos.ZERO, STEPS, Direction.EAST, Direction.SOUTH)) {
            int x = found.getX() + step.getX() * STEP;
            int z = found.getZ() + step.getZ() * STEP;
            int y = generator.getFirstFreeHeight(x, z, Heightmap.Types.OCEAN_FLOOR_WG, level, random);
            if (y <= level.getSeaLevel()) {
                continue;
            }
            if (biome != null && !biomes.getNoiseBiome(QuartPos.fromBlock(x), QuartPos.fromBlock(y), QuartPos.fromBlock(z)).is(biome)) {
                continue;
            }
            BlockPos feet = standable(level, new BlockPos(x, y, z), biome);
            if (feet != null) {
                return feet;
            }
            if (++chunks >= MAX_CHUNKS) {
                return null;
            }
        }
        return null;
    }

    /** 載入候選點所在的區塊，在同一區塊內由近到遠找能站的地方。 */
    @Nullable
    private static BlockPos standable(ServerLevel level, BlockPos center, @Nullable ResourceKey<Biome> biome) {
        int cx = center.getX() >> 4;
        int cz = center.getZ() >> 4;
        level.getChunk(cx, cz);
        for (BlockPos pos : BlockPos.spiralAround(center, 7, Direction.EAST, Direction.SOUTH)) {
            if (pos.getX() >> 4 != cx || pos.getZ() >> 4 != cz) {
                continue;
            }
            // getHeightmapPos 回傳的是地表上方第一格空位，也就是腳的位置
            BlockPos feet = level.getHeightmapPos(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, pos);
            if (isSafe(level, feet) && (biome == null || level.getBiome(feet).is(biome))) {
                return feet;
            }
        }
        return null;
    }

    /** 地獄的高度圖是基岩天花板，改為從天花板下往下找，逐步擴大到周圍的區塊。 */
    @Nullable
    private static BlockPos belowCeiling(ServerLevel level, BlockPos found, ResourceKey<Biome> biome) {
        int top = level.getMinY() + level.dimensionType().logicalHeight() - 8;
        for (BlockPos step : BlockPos.spiralAround(BlockPos.ZERO, 2, Direction.EAST, Direction.SOUTH)) {
            int cx = (found.getX() >> 4) + step.getX();
            int cz = (found.getZ() >> 4) + step.getZ();
            level.getChunk(cx, cz);
            for (int y = top; y > level.getMinY() + 4; y--) {
                for (int i = 0; i < 256; i++) {
                    BlockPos feet = new BlockPos((cx << 4) + (i & 15), y, (cz << 4) + (i >> 4));
                    if (isSafe(level, feet) && level.getBiome(feet).is(biome)) {
                        return feet;
                    }
                }
            }
        }
        return null;
    }

    public static boolean isWaterSurface(ServerLevel level, BlockPos feet) {
        return level.getFluidState(feet.below()).is(FluidTags.WATER) && isFree(level, feet) && isFree(level, feet.above());
    }

    public static boolean isSafe(ServerLevel level, BlockPos feet) {
        BlockState ground = level.getBlockState(feet.below());
        return ground.isFaceSturdy(level, feet.below(), Direction.UP)
                && ground.getFluidState().isEmpty()
                && !ground.is(BlockTags.LOGS) && !ground.is(Blocks.MAGMA_BLOCK)
                && !ground.is(Blocks.RED_MUSHROOM_BLOCK) && !ground.is(Blocks.BROWN_MUSHROOM_BLOCK)
                && isFree(level, feet) && isFree(level, feet.above());
    }

    private static boolean isFree(ServerLevel level, BlockPos pos) {
        BlockState state = level.getBlockState(pos);
        return state.getFluidState().isEmpty() && state.getCollisionShape(level, pos).isEmpty() && !state.is(BlockTags.FIRE);
    }
}
