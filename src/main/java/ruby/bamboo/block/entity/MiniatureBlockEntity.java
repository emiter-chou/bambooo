package ruby.bamboo.block.entity;

import java.util.ArrayList;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderGetter;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.jspecify.annotations.Nullable;
import ruby.bamboo.core.init.BambooBlockEntities;

public class MiniatureBlockEntity extends BlockEntity {
    public static final String TAG_SIZE = "Size";
    public static final String TAG_CELLS = "Cells";
    public static final VoxelShape BASE_SHAPE = Block.box(0.0D, 0.0D, 0.0D, 16.0D, 1.0D, 16.0D);

    private int size = 8;
    private BlockState[][][] cells;
    private @Nullable VoxelShape shapeCache;

    public MiniatureBlockEntity(BlockPos pos, BlockState state) {
        super(BambooBlockEntities.MINIATURE_BE.get(), pos, state);
        this.cells = allocate(this.size);
    }

    private static BlockState[][][] allocate(int s) {
        BlockState air = Blocks.AIR.defaultBlockState();
        BlockState[][][] arr = new BlockState[s][s][s];
        for (int x = 0; x < s; x++) {
            for (int y = 0; y < s; y++) {
                for (int z = 0; z < s; z++) {
                    arr[x][y][z] = air;
                }
            }
        }
        return arr;
    }

    public int getSize() {
        return this.size;
    }

    public void setSize(int size) {
        int clamped = Math.max(4, Math.min(16, size));
        if (clamped != this.size) {
            this.size = clamped;
            this.cells = allocate(clamped);
            this.shapeCache = null;
            syncToClient();
        }
    }

    public boolean isInRange(int x, int y, int z) {
        return x >= 0 && y >= 0 && z >= 0 && x < size && y < size && z < size;
    }

    public BlockState getCell(int x, int y, int z) {
        if (!isInRange(x, y, z)) {
            return Blocks.AIR.defaultBlockState();
        }
        return this.cells[x][y][z];
    }

    public BlockState getCell(BlockPos p) {
        return getCell(p.getX(), p.getY(), p.getZ());
    }

    public void setCell(int x, int y, int z, BlockState state) {
        if (!isInRange(x, y, z)) {
            return;
        }
        this.cells[x][y][z] = state == null ? Blocks.AIR.defaultBlockState() : state;
        this.shapeCache = null;
        syncToClient();
    }

    public void setCell(BlockPos p, BlockState state) {
        setCell(p.getX(), p.getY(), p.getZ(), state);
    }

    public boolean isEmpty() {
        for (int x = 0; x < size; x++) {
            for (int y = 0; y < size; y++) {
                for (int z = 0; z < size; z++) {
                    if (!this.cells[x][y][z].isAir()) {
                        return false;
                    }
                }
            }
        }
        return true;
    }

    public List<MiniatureCell> toCellList() {
        List<MiniatureCell> list = new ArrayList<>();
        for (int x = 0; x < size; x++) {
            for (int y = 0; y < size; y++) {
                for (int z = 0; z < size; z++) {
                    BlockState s = this.cells[x][y][z];
                    if (!s.isAir()) {
                        list.add(new MiniatureCell(x, y, z, s));
                    }
                }
            }
        }
        return list;
    }

    public void loadCellList(List<MiniatureCell> list) {
        this.cells = allocate(this.size);
        for (MiniatureCell cell : list) {
            if (isInRange(cell.x(), cell.y(), cell.z()) && cell.state() != null && !cell.state().isAir()) {
                this.cells[cell.x()][cell.y()][cell.z()] = cell.state();
            }
        }
        this.shapeCache = null;
        syncToClient();
    }

    public VoxelShape getOrBuildShape() {
        if (this.shapeCache != null) {
            return this.shapeCache;
        }
        VoxelShape shape = Shapes.empty();
        double unit = 16.0D / this.size;
        for (int x = 0; x < size; x++) {
            for (int y = 0; y < size; y++) {
                for (int z = 0; z < size; z++) {
                    if (!this.cells[x][y][z].isAir()) {
                        shape = Shapes.or(shape, Block.box(
                                x * unit, y * unit, z * unit,
                                (x + 1) * unit, (y + 1) * unit, (z + 1) * unit));
                    }
                }
            }
        }
        this.shapeCache = shape.isEmpty() ? BASE_SHAPE : shape.optimize();
        return this.shapeCache;
    }

    public void syncToClient() {
        setChanged();
        if (this.level != null && !this.level.isClientSide()) {
            this.level.sendBlockUpdated(this.worldPosition, getBlockState(), getBlockState(), 3);
        }
    }

    @Override
    protected void loadAdditional(ValueInput input) {
        super.loadAdditional(input);
        this.size = Math.max(4, Math.min(16, input.getIntOr(TAG_SIZE, 8)));
        this.cells = allocate(this.size);
        input.read(TAG_CELLS, MiniatureCell.CODEC.listOf()).ifPresent(list -> {
            for (MiniatureCell cell : list) {
                if (isInRange(cell.x(), cell.y(), cell.z()) && cell.state() != null && !cell.state().isAir()) {
                    this.cells[cell.x()][cell.y()][cell.z()] = cell.state();
                }
            }
        });
        this.shapeCache = null;
    }

    @Override
    protected void saveAdditional(ValueOutput output) {
        super.saveAdditional(output);
        output.putInt(TAG_SIZE, this.size);
        List<MiniatureCell> list = toCellList();
        if (!list.isEmpty()) {
            output.store(TAG_CELLS, MiniatureCell.CODEC.listOf(), list);
        }
    }

    @Override
    public CompoundTag getUpdateTag(HolderGetter.Provider registries) {
        return saveWithoutMetadata(registries);
    }

    @Override
    public @Nullable Packet<ClientGamePacketListener> getUpdatePacket() {
        return ClientboundBlockEntityDataPacket.create(this);
    }
}
