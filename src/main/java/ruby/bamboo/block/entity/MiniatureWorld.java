package ruby.bamboo.block.entity;

import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Holder;
import net.minecraft.core.RegistryAccess;
import net.minecraft.util.RandomSource;
import net.minecraft.world.attribute.EnvironmentAttributeReader;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.flag.FeatureFlagSet;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.ScheduledTickAccess;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.border.WorldBorder;
import net.minecraft.world.level.chunk.ChunkAccess;
import net.minecraft.world.level.chunk.status.ChunkStatus;
import net.minecraft.world.level.dimension.DimensionType;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.lighting.LevelLightEngine;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.shapes.VoxelShape;
import net.minecraft.world.ticks.BlackholeTickAccess;
import net.minecraft.world.ticks.LevelTickAccess;
import net.minecraft.world.ticks.ScheduledTick;
import net.minecraft.world.ticks.TickPriority;
import org.jspecify.annotations.Nullable;

/**
 * 把微縮模型的格子當成一個小世界，讓原版方塊用自己的規則判斷能不能放、要不要相連。
 * 超出範圍的座標對應到外面相鄰的真方塊；排程 tick 一律丟棄，不會影響真實世界。
 */
final class MiniatureWorld implements LevelReader, ScheduledTickAccess {
    private final MiniatureBlockEntity be;
    private final Level outer;

    MiniatureWorld(MiniatureBlockEntity be, Level outer) {
        this.be = be;
        this.outer = outer;
    }

    /** 某格改變後，更新它自己與周圍的連接狀態；失去支撐的會消失，並一路傳遞下去。 */
    void updateAround(BlockPos pos) {
        this.update(pos, 0);
        for (Direction dir : Direction.values()) {
            this.update(pos.relative(dir), 0);
        }
    }

    private void update(BlockPos pos, int depth) {
        BlockState old = this.be.getCell(pos);
        if (old.isAir() || depth > 64) {
            return;
        }
        BlockState state = old;
        try {
            if (!state.canSurvive(this, pos)) {
                state = Blocks.AIR.defaultBlockState();
            }
            for (Direction dir : Direction.values()) {
                if (!state.isAir()) {
                    BlockPos near = pos.relative(dir);
                    state = state.updateShape(this, this, pos, dir, near, this.getBlockState(near), RandomSource.create(0L));
                }
            }
        } catch (RuntimeException e) {
            // 有些方塊會要求真正的世界；維持原樣即可
            return;
        }
        if (state != old) {
            this.be.putCell(pos, state);
            for (Direction dir : Direction.values()) {
                this.update(pos.relative(dir), depth + 1);
            }
        }
    }

    boolean canSurvive(BlockState state, BlockPos pos) {
        try {
            return state.canSurvive(this, pos);
        } catch (RuntimeException e) {
            return true;
        }
    }

    private @Nullable BlockPos outside(BlockPos p) {
        int size = this.be.getSize();
        if (this.be.isInRange(p.getX(), p.getY(), p.getZ())) {
            return null;
        }
        return this.be.getBlockPos().offset(Math.floorDiv(p.getX(), size), Math.floorDiv(p.getY(), size), Math.floorDiv(p.getZ(), size));
    }

    @Override
    public BlockState getBlockState(BlockPos pos) {
        BlockPos outside = this.outside(pos);
        return outside == null ? this.be.getCell(pos) : this.outer.getBlockState(outside);
    }

    @Override
    public FluidState getFluidState(BlockPos pos) {
        return this.getBlockState(pos).getFluidState();
    }

    @Override
    public @Nullable BlockEntity getBlockEntity(BlockPos pos) {
        return null;
    }

    private BlockPos real() {
        return this.be.getBlockPos();
    }

    @Override
    public int getRawBrightness(BlockPos pos, int darkening) {
        return this.outer.getRawBrightness(this.real(), darkening);
    }

    @Override
    public LevelLightEngine getLightEngine() {
        return this.outer.getLightEngine();
    }

    @Override
    public @Nullable ChunkAccess getChunk(int x, int z, ChunkStatus status, boolean load) {
        return this.outer.getChunk(this.real());
    }

    @Override
    public boolean hasChunk(int x, int z) {
        return true;
    }

    @Override
    public int getHeight(Heightmap.Types type, int x, int z) {
        return this.be.getSize();
    }

    @Override
    public int getSkyDarken() {
        return this.outer.getSkyDarken();
    }

    @Override
    public Holder<Biome> getBiome(int x, int y, int z) {
        return this.outer.getBiome(this.real());
    }

    @Override
    public Holder<Biome> getUncachedBiome(int x, int y, int z) {
        return this.outer.getBiome(this.real());
    }

    @Override
    public boolean isClientSide() {
        return this.outer.isClientSide();
    }

    @Override
    public int getSeaLevel() {
        return this.outer.getSeaLevel();
    }

    @Override
    public DimensionType dimensionType() {
        return this.outer.dimensionType();
    }

    @Override
    public RegistryAccess registryAccess() {
        return this.outer.registryAccess();
    }

    @Override
    public FeatureFlagSet enabledFeatures() {
        return this.outer.enabledFeatures();
    }

    @Override
    public EnvironmentAttributeReader environmentAttributes() {
        return this.outer.environmentAttributes();
    }

    @Override
    public WorldBorder getWorldBorder() {
        return this.outer.getWorldBorder();
    }

    @Override
    public @Nullable BlockGetter getChunkForCollisions(int x, int z) {
        return this;
    }

    @Override
    public List<VoxelShape> getEntityCollisions(@Nullable Entity entity, AABB box) {
        return List.of();
    }

    @Override
    public <T> ScheduledTick<T> createTick(BlockPos pos, T type, int delay, TickPriority priority) {
        return this.outer.createTick(pos, type, delay, priority);
    }

    @Override
    public <T> ScheduledTick<T> createTick(BlockPos pos, T type, int delay) {
        return this.outer.createTick(pos, type, delay);
    }

    @Override
    public LevelTickAccess<Block> getBlockTicks() {
        return BlackholeTickAccess.emptyLevelList();
    }

    @Override
    public LevelTickAccess<Fluid> getFluidTicks() {
        return BlackholeTickAccess.emptyLevelList();
    }
}
