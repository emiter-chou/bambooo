package ruby.bamboo.block.entity;

import ruby.bamboo.block.MiniatureBlock;
import net.minecraft.world.level.block.CropBlock;
import net.minecraft.world.level.Level;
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
    public static final int DEFAULT_SIZE = 8;
    private static final int RANDOM_TICK_CELLS = 8;

    private int size = 8;
    private BlockState[][][] cells;
    private @Nullable VoxelShape shapeCache;
    private int tickCursor;
    private int count;
    /** 描繪端的快取；內容一變就丟掉。 */
    public @Nullable Object renderCache;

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
            this.changed();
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

    /** 換掉一格並更新周圍的連接。 */
    public void setCell(BlockPos p, BlockState state) {
        this.putCell(p, state);
        if (this.level != null) {
            new MiniatureWorld(this, this.level).updateAround(p);
        }
        syncToClient();
    }

    public void putCell(BlockPos p, BlockState state) {
        if (isInRange(p.getX(), p.getY(), p.getZ())) {
            this.cells[p.getX()][p.getY()][p.getZ()] = state;
            this.changed();
        }
    }

    private void changed() {
        this.shapeCache = null;
        this.renderCache = null;
        this.count = -1;
    }

    /** 能不能放在這一格。 */
    public boolean canSurvive(BlockState state, BlockPos p) {
        return this.level == null || new MiniatureWorld(this, this.level).canSurvive(state, p);
    }

    public int getCount() {
        if (this.count < 0) {
            this.count = this.toCellList().size();
        }
        return this.count;
    }

    public boolean isEmpty() {
        return this.getCount() == 0;
    }

    /** 裡面的作物會慢慢長大；其他方塊保持靜止。 */
    public static void serverTick(Level level, BlockPos pos, BlockState state, MiniatureBlockEntity be) {
        if (be.isEmpty()) {
            return;
        }
        int s = be.size;
        for (int i = 0; i < RANDOM_TICK_CELLS; i++) {
            int idx = be.tickCursor++ % (s * s * s);
            BlockPos p = new BlockPos(idx % s, idx / s % s, idx / (s * s));
            BlockState cell = be.getCell(p);
            if (cell.getBlock() instanceof CropBlock crop && !crop.isMaxAge(cell) && level.getRandom().nextFloat() < 0.1F) {
                be.setCell(p, crop.getStateForAge(crop.getAge(cell) + 1));
            }
        }
        be.tickCursor %= s * s * s;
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
        this.changed();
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
        this.shapeCache = shape.optimize();
        return this.shapeCache;
    }

    public void syncToClient() {
        setChanged();
        if (this.level != null && !this.level.isClientSide()) {
            boolean filled = !isEmpty();
            if (getBlockState().getValue(MiniatureBlock.ENABLED) != filled) {
                this.level.setBlock(this.worldPosition, getBlockState().setValue(MiniatureBlock.ENABLED, filled), 3);
            }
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
        this.changed();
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
        return saveCustomOnly(registries);
    }

    @Override
    public @Nullable Packet<ClientGamePacketListener> getUpdatePacket() {
        return ClientboundBlockEntityDataPacket.create(this);
    }
}
