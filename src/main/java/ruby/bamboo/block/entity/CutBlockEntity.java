package ruby.bamboo.block.entity;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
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
import net.minecraft.world.phys.shapes.VoxelShape;
import ruby.bamboo.core.init.BambooBlockEntities;

public class CutBlockEntity extends BlockEntity {
    private static final int STEP = 2;
    private static final int MIN_THICKNESS = 2;

    private BlockState material = Blocks.OAK_PLANKS.defaultBlockState();
    private int xMin = 0, yMin = 0, zMin = 0;
    private int xMax = 16, yMax = 16, zMax = 16;

    public CutBlockEntity(BlockPos pos, BlockState state) {
        super(BambooBlockEntities.CUT_BLOCK_BE.get(), pos, state);
    }

    public BlockState getMaterial() {
        return material;
    }

    public void setMaterial(BlockState state) {
        if (state != null && !state.isAir()) {
            this.material = state;
            syncToClient();
        }
    }

    public int getXMin() { return xMin; }
    public int getYMin() { return yMin; }
    public int getZMin() { return zMin; }
    public int getXMax() { return xMax; }
    public int getYMax() { return yMax; }
    public int getZMax() { return zMax; }

    public void shrinkFace(Direction face) {
        switch (face) {
            case WEST -> { if (xMax - xMin > MIN_THICKNESS) xMin = Math.min(xMax - MIN_THICKNESS, xMin + STEP); }
            case EAST -> { if (xMax - xMin > MIN_THICKNESS) xMax = Math.max(xMin + MIN_THICKNESS, xMax - STEP); }
            case DOWN -> { if (yMax - yMin > MIN_THICKNESS) yMin = Math.min(yMax - MIN_THICKNESS, yMin + STEP); }
            case UP -> { if (yMax - yMin > MIN_THICKNESS) yMax = Math.max(yMin + MIN_THICKNESS, yMax - STEP); }
            case NORTH -> { if (zMax - zMin > MIN_THICKNESS) zMin = Math.min(zMax - MIN_THICKNESS, zMin + STEP); }
            case SOUTH -> { if (zMax - zMin > MIN_THICKNESS) zMax = Math.max(zMin + MIN_THICKNESS, zMax - STEP); }
        }
        syncToClient();
    }

    public void expandFace(Direction face) {
        switch (face) {
            case WEST -> xMin = Math.max(0, xMin - STEP);
            case EAST -> xMax = Math.min(16, xMax + STEP);
            case DOWN -> yMin = Math.max(0, yMin - STEP);
            case UP -> yMax = Math.min(16, yMax + STEP);
            case NORTH -> zMin = Math.max(0, zMin - STEP);
            case SOUTH -> zMax = Math.min(16, zMax + STEP);
        }
        syncToClient();
    }

    public VoxelShape getShape() {
        return Block.box(xMin, yMin, zMin, xMax, yMax, zMax);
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
        this.material = input.read("Material", BlockState.CODEC).orElse(Blocks.OAK_PLANKS.defaultBlockState());
        this.xMin = Math.max(0, Math.min(14, input.getIntOr("xMin", 0)));
        this.yMin = Math.max(0, Math.min(14, input.getIntOr("yMin", 0)));
        this.zMin = Math.max(0, Math.min(14, input.getIntOr("zMin", 0)));
        this.xMax = Math.max(this.xMin + 2, Math.min(16, input.getIntOr("xMax", 16)));
        this.yMax = Math.max(this.yMin + 2, Math.min(16, input.getIntOr("yMax", 16)));
        this.zMax = Math.max(this.zMin + 2, Math.min(16, input.getIntOr("zMax", 16)));
    }

    @Override
    protected void saveAdditional(ValueOutput output) {
        super.saveAdditional(output);
        output.store("Material", BlockState.CODEC, this.material);
        output.putInt("xMin", this.xMin);
        output.putInt("yMin", this.yMin);
        output.putInt("zMin", this.zMin);
        output.putInt("xMax", this.xMax);
        output.putInt("yMax", this.yMax);
        output.putInt("zMax", this.zMax);
    }

    @Override
    public CompoundTag getUpdateTag(HolderGetter.Provider registries) {
        return saveWithoutMetadata(registries);
    }

    @Override
    public Packet<ClientGamePacketListener> getUpdatePacket() {
        return ClientboundBlockEntityDataPacket.create(this);
    }
}
