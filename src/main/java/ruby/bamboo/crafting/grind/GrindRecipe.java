package ruby.bamboo.crafting.grind;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.Optional;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ItemStackTemplate;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.PlacementInfo;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.RecipeBookCategories;
import net.minecraft.world.item.crafting.RecipeBookCategory;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.item.crafting.SingleRecipeInput;
import net.minecraft.world.level.Level;
import org.jspecify.annotations.Nullable;
import ruby.bamboo.crafting.BambooRecipes;

/** 石臼配方：消耗 count 個材料，必得 result，另有機率得到 bonus。 */
public record GrindRecipe(Ingredient ingredient, int count, ItemStackTemplate result,
        Optional<ItemStackTemplate> bonusItem, float bonusChance) implements Recipe<SingleRecipeInput> {
    public static final MapCodec<GrindRecipe> MAP_CODEC = RecordCodecBuilder.mapCodec(i -> i.group(
            Ingredient.CODEC.fieldOf("ingredient").forGetter(GrindRecipe::ingredient),
            Codec.intRange(1, 64).optionalFieldOf("count", 1).forGetter(GrindRecipe::count),
            ItemStackTemplate.CODEC.fieldOf("result").forGetter(GrindRecipe::result),
            ItemStackTemplate.CODEC.optionalFieldOf("bonus").forGetter(GrindRecipe::bonusItem),
            Codec.floatRange(0.0F, 1.0F).optionalFieldOf("bonus_chance", 0.0F).forGetter(GrindRecipe::bonusChance)
    ).apply(i, GrindRecipe::new));

    public static final StreamCodec<RegistryFriendlyByteBuf, GrindRecipe> STREAM_CODEC = StreamCodec.composite(
            Ingredient.CONTENTS_STREAM_CODEC, GrindRecipe::ingredient,
            ByteBufCodecs.VAR_INT, GrindRecipe::count,
            ItemStackTemplate.STREAM_CODEC, GrindRecipe::result,
            ByteBufCodecs.optional(ItemStackTemplate.STREAM_CODEC), GrindRecipe::bonusItem,
            ByteBufCodecs.FLOAT, GrindRecipe::bonusChance,
            GrindRecipe::new);

    public static @Nullable GrindRecipe find(ItemStack stack, ServerLevel level) {
        return level.recipeAccess().getRecipeFor(BambooRecipes.MILLSTONE_TYPE.get(), new SingleRecipeInput(stack), level)
                .map(RecipeHolder::value).orElse(null);
    }

    /** 不看數量，用於讀檔後接續研磨（材料在開始時已扣除）。 */
    public static @Nullable GrindRecipe findByItem(Item item, ServerLevel level) {
        ItemStack stack = new ItemStack(item);
        return level.recipeAccess().recipeMap().byType(BambooRecipes.MILLSTONE_TYPE.get()).stream()
                .map(RecipeHolder::value).filter(r -> r.ingredient.test(stack)).findFirst().orElse(null);
    }

    public ItemStack output() {
        return result.create();
    }

    public boolean hasBonus() {
        return bonusItem.isPresent() && bonusChance > 0.0F;
    }

    public ItemStack bonus() {
        return bonusItem.map(ItemStackTemplate::create).orElse(ItemStack.EMPTY);
    }

    @Override
    public boolean matches(SingleRecipeInput input, Level level) {
        return input.item().getCount() >= count && ingredient.test(input.item());
    }

    @Override
    public ItemStack assemble(SingleRecipeInput input) {
        return output();
    }

    /** 不顯示在原版配方書。 */
    @Override
    public boolean isSpecial() {
        return true;
    }

    @Override
    public boolean showNotification() {
        return false;
    }

    @Override
    public String group() {
        return "";
    }

    @Override
    public RecipeSerializer<GrindRecipe> getSerializer() {
        return BambooRecipes.MILLSTONE_SERIALIZER.get();
    }

    @Override
    public RecipeType<GrindRecipe> getType() {
        return BambooRecipes.MILLSTONE_TYPE.get();
    }

    @Override
    public PlacementInfo placementInfo() {
        return PlacementInfo.create(ingredient);
    }

    @Override
    public RecipeBookCategory recipeBookCategory() {
        return RecipeBookCategories.CRAFTING_MISC;
    }
}
