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

public class BambooPotBlockEntity extends BlockEntity {
    public static final int MAX_PLANTS = 16;

    public static class PlantEntry {
        public final ItemStack stack;
        public final float offsetX;
        public final float offsetZ;
        public final float scale;
        public final boolean isGrid;

        public PlantEntry(ItemStack stack, float offsetX, float offsetZ, float scale, boolean isGrid) {
            this.stack = stack;
            this.offsetX = offsetX;
            this.offsetZ = offsetZ;
            this.scale = scale;
            this.isGrid = isGrid;
        }
    }

    private final List<PlantEntry> plants = new ArrayList<>();

    public BambooPotBlockEntity(BlockPos pos, BlockState state) {
        super(BambooBlockEntities.BAMBOO_POT_BE.get(), pos, state);
    }

    public List<PlantEntry> getPlants() {
        return plants;
    }

    public int getPlantCount() {
        return plants.size();
    }

    public boolean addPlant(ItemStack stack, float offsetX, float offsetZ, float scale, boolean isGrid) {
        if (plants.size() >= MAX_PLANTS) {
            return false;
        }
        ItemStack copy = stack.copy();
        copy.setCount(1);
        plants.add(new PlantEntry(copy, offsetX, offsetZ, scale, isGrid));
        setChanged();
        if (level != null) {
            level.sendBlockUpdated(worldPosition, getBlockState(), getBlockState(), 3);
        }
        return true;
    }

    public ItemStack removeNearest(float targetX, float targetZ) {
        if (plants.isEmpty()) {
            return ItemStack.EMPTY;
        }
        int bestIdx = 0;
        double bestD2 = Double.MAX_VALUE;
        for (int i = 0; i < plants.size(); i++) {
            PlantEntry e = plants.get(i);
            double dx = e.offsetX - targetX;
            double dz = e.offsetZ - targetZ;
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
            PlantEntry e = plants.get(i);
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
            String raw = input.getStringOr("p_id_" + i, "");
            Identifier id = Identifier.tryParse(raw);
            if (id != null) {
                Item item = BuiltInRegistries.ITEM.getValue(id);
                if (item != Items.AIR) {
                    float ox = input.getFloatOr("p_x_" + i, 0.0F);
                    float oz = input.getFloatOr("p_z_" + i, 0.0F);
                    float sc = input.getFloatOr("p_s_" + i, 0.6F);
                    boolean g = input.getBooleanOr("p_g_" + i, false);
                    plants.add(new PlantEntry(new ItemStack(item), ox, oz, sc, g));
                }
            }
        }
    }

    @Override
    public CompoundTag getUpdateTag(HolderGetter.Provider registries) {
        CompoundTag tag = super.getUpdateTag(registries);
        tag.putInt("plantCount", plants.size());
        for (int i = 0; i < plants.size(); i++) {
            PlantEntry e = plants.get(i);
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
