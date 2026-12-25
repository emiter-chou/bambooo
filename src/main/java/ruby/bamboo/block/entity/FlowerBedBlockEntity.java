package ruby.bamboo.block.entity;

import java.util.ArrayList;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderGetter;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import org.jspecify.annotations.Nullable;
import ruby.bamboo.core.init.BambooBlockEntities;

public class FlowerBedBlockEntity extends BlockEntity {
    public static final int MAX_PLANTS = 16;

    private final List<BambooPotBlockEntity.PlantEntry> plants = new ArrayList<>();

    public FlowerBedBlockEntity(BlockPos pos, BlockState state) {
        super(BambooBlockEntities.FLOWER_BED_BE.get(), pos, state);
    }

    public List<BambooPotBlockEntity.PlantEntry> getPlants() {
        return plants;
    }

    public int getPlantCount() {
        return plants.size();
    }

    public boolean addPlant(ItemStack stack, float ox, float oz, float scale, boolean isGrid) {
        if (plants.size() >= MAX_PLANTS) {
            return false;
        }
        ItemStack copy = stack.copy();
        copy.setCount(1);
        plants.add(new BambooPotBlockEntity.PlantEntry(copy, ox, oz, scale, isGrid));
        setChanged();
        if (level != null) {
            level.sendBlockUpdated(worldPosition, getBlockState(), getBlockState(), 3);
        }
        return true;
    }

    public ItemStack removeNearest(float tx, float tz) {
        if (plants.isEmpty()) {
            return ItemStack.EMPTY;
        }
        int bestIdx = 0;
        double bestD2 = Double.MAX_VALUE;
        for (int i = 0; i < plants.size(); i++) {
            var e = plants.get(i);
            double dx = e.offsetX - tx;
            double dz = e.offsetZ - tz;
            double d2 = dx * dx + dz * dz;
            if (d2 < bestD2) {
                bestD2 = d2;
                bestIdx = i;
            }
        }
        ItemStack taken = plants.remove(bestIdx).stack.copy();
        setChanged();
        if (level != null) {
            level.sendBlockUpdated(worldPosition, getBlockState(), getBlockState(), 3);
        }
        return taken;
    }

    @Override
    protected void saveAdditional(ValueOutput output) {
        super.saveAdditional(output);
        output.putInt("plantCount", plants.size());
        for (int i = 0; i < plants.size(); i++) {
            var e = plants.get(i);
            output.putString("p_id_" + i, BuiltInRegistries.ITEM.getKey(e.stack.getItem()).toString());
            output.putFloat("p_x_" + i, e.offsetX);
            output.putFloat("p_z_" + i, e.offsetZ);
            output.putFloat("p_s_" + i, e.scale);
            output.putBoolean("p_g_" + i, e.isGrid);
        }
    }

    @Override
    protected void loadAdditional(ValueInput input) {
        super.loadAdditional(input);
        plants.clear();
        int count = Math.min(MAX_PLANTS, input.getIntOr("plantCount", 0));
        for (int i = 0; i < count; i++) {
            Identifier id = Identifier.tryParse(input.getStringOr("p_id_" + i, ""));
            if (id != null) {
                Item item = BuiltInRegistries.ITEM.getValue(id);
                if (item != Items.AIR) {
                    plants.add(new BambooPotBlockEntity.PlantEntry(
                            new ItemStack(item),
                            input.getFloatOr("p_x_" + i, 0.0F),
                            input.getFloatOr("p_z_" + i, 0.0F),
                            input.getFloatOr("p_s_" + i, 0.6F),
                            input.getBooleanOr("p_g_" + i, false)));
                }
            }
        }
    }

    @Override
    public CompoundTag getUpdateTag(HolderGetter.Provider registries) {
        CompoundTag tag = super.getUpdateTag(registries);
        tag.putInt("plantCount", plants.size());
        for (int i = 0; i < plants.size(); i++) {
            var e = plants.get(i);
            tag.putString("p_id_" + i, BuiltInRegistries.ITEM.getKey(e.stack.getItem()).toString());
            tag.putFloat("p_x_" + i, e.offsetX);
            tag.putFloat("p_z_" + i, e.offsetZ);
            tag.putFloat("p_s_" + i, e.scale);
            tag.putBoolean("p_g_" + i, e.isGrid);
        }
        return tag;
    }

    @Override
    public @Nullable Packet<ClientGamePacketListener> getUpdatePacket() {
        return ClientboundBlockEntityDataPacket.create(this);
    }
}
