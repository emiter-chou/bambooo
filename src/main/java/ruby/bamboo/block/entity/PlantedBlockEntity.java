package ruby.bamboo.block.entity;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderGetter;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import org.jspecify.annotations.Nullable;

/** 上面插著植物的方塊（竹盆與花壇）。座標以方塊中心為原點。 */
public abstract class PlantedBlockEntity extends BlockEntity {
    public static final int MAX_PLANTS = 16;
    private static final String TAG_PLANTS = "Plants";

    public record PlantEntry(ItemStack stack, float offsetX, float offsetZ, float scale, boolean isGrid) {
        static final Codec<PlantEntry> CODEC = RecordCodecBuilder.create(i -> i.group(
                ItemStack.CODEC.fieldOf("Item").forGetter(PlantEntry::stack),
                Codec.FLOAT.optionalFieldOf("OffsetX", 0.0F).forGetter(PlantEntry::offsetX),
                Codec.FLOAT.optionalFieldOf("OffsetZ", 0.0F).forGetter(PlantEntry::offsetZ),
                Codec.FLOAT.optionalFieldOf("Scale", 0.35F).forGetter(PlantEntry::scale),
                Codec.BOOL.optionalFieldOf("IsGrid", false).forGetter(PlantEntry::isGrid)
        ).apply(i, PlantEntry::new));
    }

    private final List<PlantEntry> plants = new ArrayList<>();
    private final int maxGrid;

    protected PlantedBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state, int maxGrid) {
        super(type, pos, state);
        this.maxGrid = maxGrid;
    }

    public List<PlantEntry> getPlants() {
        return this.plants;
    }

    public int getPlantCount() {
        return this.plants.size();
    }

    /** 對齊格線的植物有數量上限，而且同一格不能重複。 */
    public boolean addPlant(ItemStack stack, float offsetX, float offsetZ, float scale, boolean isGrid) {
        if (this.plants.size() >= MAX_PLANTS) {
            return false;
        }
        if (isGrid && (this.plants.stream().filter(PlantEntry::isGrid).count() >= this.maxGrid
                || this.plants.stream().anyMatch(e -> e.isGrid && Math.abs(e.offsetX - offsetX) < 0.001F && Math.abs(e.offsetZ - offsetZ) < 0.001F))) {
            return false;
        }
        this.plants.add(new PlantEntry(stack.copyWithCount(1), offsetX, offsetZ, scale, isGrid));
        this.sync();
        return true;
    }

    public ItemStack removeNearest(float x, float z) {
        PlantEntry nearest = null;
        for (PlantEntry e : this.plants) {
            if (nearest == null || Math.hypot(e.offsetX - x, e.offsetZ - z) < Math.hypot(nearest.offsetX - x, nearest.offsetZ - z)) {
                nearest = e;
            }
        }
        if (nearest == null) {
            return ItemStack.EMPTY;
        }
        this.plants.remove(nearest);
        this.sync();
        return nearest.stack;
    }

    private void sync() {
        this.setChanged();
        if (this.level != null && !this.level.isClientSide()) {
            this.level.sendBlockUpdated(this.worldPosition, this.getBlockState(), this.getBlockState(), 3);
        }
    }

    @Override
    public void preRemoveSideEffects(BlockPos pos, BlockState state) {
        super.preRemoveSideEffects(pos, state);
        if (this.level != null) {
            this.plants.forEach(p -> Block.popResource(this.level, pos, p.stack.copy()));
            this.plants.clear();
        }
    }

    @Override
    protected void saveAdditional(ValueOutput output) {
        super.saveAdditional(output);
        output.store(TAG_PLANTS, PlantEntry.CODEC.listOf(), this.plants);
    }

    @Override
    protected void loadAdditional(ValueInput input) {
        super.loadAdditional(input);
        this.plants.clear();
        input.read(TAG_PLANTS, PlantEntry.CODEC.listOf()).ifPresent(list -> list.stream().limit(MAX_PLANTS).forEach(this.plants::add));
    }

    @Override
    public CompoundTag getUpdateTag(HolderGetter.Provider registries) {
        return this.saveCustomOnly(registries);
    }

    @Override
    public @Nullable Packet<ClientGamePacketListener> getUpdatePacket() {
        return ClientboundBlockEntityDataPacket.create(this);
    }
}
