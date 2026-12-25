package ruby.bamboo.block.entity;

import java.util.ArrayList;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderGetter;
import net.minecraft.core.component.DataComponentGetter;
import net.minecraft.core.component.DataComponentMap;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.jspecify.annotations.Nullable;
import ruby.bamboo.block.CutBlock;
import ruby.bamboo.core.init.BambooBlockEntities;
import ruby.bamboo.core.init.BambooDataComponents;

/** 一格之內可以拼進多塊不同材質的切塊。 */
public class CutBlockEntity extends BlockEntity {
    private List<CutPart> parts = List.of();
    /** 目前的擺放方向是相對哪個朝向；方塊被結構或指令旋轉後，內容要跟著轉。 */
    private Direction partsFacing;
    private @Nullable VoxelShape shape;

    public CutBlockEntity(BlockPos pos, BlockState state) {
        super(BambooBlockEntities.CUT_BLOCK_BE.get(), pos, state);
        this.partsFacing = state.getValue(CutBlock.FACING);
    }

    public List<CutPart> getParts() {
        return this.parts;
    }

    public void setParts(List<CutPart> parts) {
        this.parts = List.copyOf(parts);
        this.shape = null;
        this.setChanged();
        if (this.level != null) {
            this.level.sendBlockUpdated(this.worldPosition, this.getBlockState(), this.getBlockState(), Block.UPDATE_ALL);
        }
    }

    public void add(CutPart part) {
        List<CutPart> next = new ArrayList<>(this.parts);
        next.add(part);
        this.setParts(next);
    }

    public void remove(CutPart part) {
        List<CutPart> next = new ArrayList<>(this.parts);
        next.remove(part);
        this.setParts(next);
    }

    public VoxelShape getShape() {
        if (this.shape == null) {
            VoxelShape s = Shapes.empty();
            for (CutPart part : this.parts) {
                s = Shapes.or(s, part.shape());
            }
            this.shape = s;
        }
        return this.shape;
    }

    @Override
    public void setBlockState(BlockState state) {
        super.setBlockState(state);
        this.alignToFacing();
    }

    private void alignToFacing() {
        Direction facing = this.getBlockState().getValue(CutBlock.FACING);
        int turns = Math.floorMod(facing.get2DDataValue() - this.partsFacing.get2DDataValue(), 4);
        if (turns != 0) {
            Rotation rot = Rotation.values()[turns];
            this.parts = this.parts.stream().map(p -> p.rotate(rot)).toList();
            this.partsFacing = facing;
            this.shape = null;
        }
    }

    @Override
    protected void loadAdditional(ValueInput input) {
        super.loadAdditional(input);
        this.parts = input.read("Parts", CutPart.CODEC.listOf()).orElse(List.of());
        this.partsFacing = input.read("Facing", Direction.CODEC).orElse(this.getBlockState().getValue(CutBlock.FACING));
        this.shape = null;
        this.alignToFacing();
    }

    @Override
    protected void saveAdditional(ValueOutput output) {
        super.saveAdditional(output);
        output.store("Parts", CutPart.CODEC.listOf(), this.parts);
        output.store("Facing", Direction.CODEC, this.partsFacing);
    }

    @Override
    protected void applyImplicitComponents(DataComponentGetter components) {
        super.applyImplicitComponents(components);
        this.parts = components.getOrDefault(BambooDataComponents.CUT_PARTS.get(), List.of());
        this.shape = null;
    }

    @Override
    protected void collectImplicitComponents(DataComponentMap.Builder components) {
        super.collectImplicitComponents(components);
        components.set(BambooDataComponents.CUT_PARTS.get(), this.parts);
    }

    @Override
    public CompoundTag getUpdateTag(HolderGetter.Provider registries) {
        return this.saveCustomOnly(registries);
    }

    @Override
    public Packet<ClientGamePacketListener> getUpdatePacket() {
        return ClientboundBlockEntityDataPacket.create(this);
    }
}
