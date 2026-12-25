package ruby.bamboo.util;

import com.mojang.serialization.Codec;
import java.util.Optional;
import java.util.function.Consumer;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.resources.Identifier;
import net.minecraft.util.ExtraCodecs;
import net.minecraft.util.ProblemReporter;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.CustomData;
import net.minecraft.world.level.storage.TagValueInput;
import net.minecraft.world.level.storage.TagValueOutput;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import org.jspecify.annotations.Nullable;

/** 存檔資料與物品自訂資料的小工具。 */
public final class NbtUtil {
    private static final Codec<ListTag> LIST_CODEC = ExtraCodecs.NBT.comapFlatMap(
            tag -> tag instanceof ListTag list ? com.mojang.serialization.DataResult.success(list)
                    : com.mojang.serialization.DataResult.error(() -> "Not a list"), list -> list);

    private NbtUtil() {
    }

    public static boolean has(ValueInput input, String key) {
        return input.read(key, ExtraCodecs.NBT).isPresent();
    }

    public static CompoundTag compound(ValueInput input, String key) {
        return input.read(key, CompoundTag.CODEC).orElseGet(CompoundTag::new);
    }

    public static ListTag list(ValueInput input, String key) {
        return input.read(key, LIST_CODEC).orElseGet(ListTag::new);
    }

    public static void put(ValueOutput output, String key, Tag tag) {
        output.store(key, ExtraCodecs.NBT, tag);
    }

    public static void putStack(ValueOutput output, String key, ItemStack stack) {
        output.store(key, ItemStack.OPTIONAL_CODEC, stack);
    }

    public static ItemStack getStack(ValueInput input, String key) {
        return input.read(key, ItemStack.OPTIONAL_CODEC).orElse(ItemStack.EMPTY);
    }

    /** 物品的自訂資料（唯讀複本）。 */
    public static CompoundTag tag(ItemStack stack) {
        CustomData data = stack.get(DataComponents.CUSTOM_DATA);
        return data == null ? new CompoundTag() : data.copyTag();
    }

    public static void edit(ItemStack stack, Consumer<CompoundTag> edit) {
        CustomData.update(DataComponents.CUSTOM_DATA, stack, edit);
    }

    public static Optional<EntityType<?>> entityType(@Nullable String id) {
        Identifier key = id == null ? null : Identifier.tryParse(id);
        return key == null ? Optional.empty() : BuiltInRegistries.ENTITY_TYPE.getOptional(key);
    }

    public static CompoundTag save(Entity entity) {
        TagValueOutput output = TagValueOutput.createWithContext(ProblemReporter.DISCARDING, entity.registryAccess());
        entity.saveWithoutId(output);
        return output.buildResult();
    }

    public static void load(Entity entity, CompoundTag tag) {
        entity.load(TagValueInput.create(ProblemReporter.DISCARDING, entity.registryAccess(), tag));
    }
}
