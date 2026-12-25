package ruby.bamboo.crafting.cooking;

import com.mojang.datafixers.util.Either;
import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.List;
import java.util.Optional;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ItemStackTemplate;
import net.minecraft.world.item.crafting.CraftingInput;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.PlacementInfo;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.RecipeBookCategories;
import net.minecraft.world.item.crafting.RecipeBookCategory;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.item.crafting.ShapedRecipePattern;
import net.minecraft.world.item.crafting.SingleRecipeInput;
import net.minecraft.world.level.Level;
import net.neoforged.neoforge.common.util.RecipeMatcher;
import org.jspecify.annotations.Nullable;
import ruby.bamboo.crafting.BambooRecipes;

/**
 * 地爐配方：3×3 定型（pattern/key）或不定形（ingredients），每個材料格消耗 1 個。
 */
public record CookingRecipe(Either<ShapedRecipePattern, List<Ingredient>> layout, ItemStackTemplate result,
        float experience, int cookTime, int fuelCost) implements Recipe<CraftingInput> {
    private static final int DEFAULT_COOK_TIME = 200;
    private static final int DEFAULT_FUEL_COST = 200;

    public static final MapCodec<CookingRecipe> MAP_CODEC = RecordCodecBuilder.mapCodec(i -> i.group(
            Codec.mapEither(ShapedRecipePattern.MAP_CODEC, Ingredient.CODEC.listOf(1, 9).fieldOf("ingredients"))
                    .forGetter(CookingRecipe::layout),
            ItemStackTemplate.CODEC.fieldOf("result").forGetter(CookingRecipe::result),
            Codec.FLOAT.optionalFieldOf("experience", 0.0F).forGetter(CookingRecipe::experience),
            Codec.intRange(1, Integer.MAX_VALUE).optionalFieldOf("cookingtime", DEFAULT_COOK_TIME).forGetter(CookingRecipe::cookTime),
            Codec.intRange(0, Integer.MAX_VALUE).optionalFieldOf("fuel_cost", DEFAULT_FUEL_COST).forGetter(CookingRecipe::fuelCost)
    ).apply(i, CookingRecipe::new));

    public static final StreamCodec<RegistryFriendlyByteBuf, CookingRecipe> STREAM_CODEC = StreamCodec.composite(
            ByteBufCodecs.either(ShapedRecipePattern.STREAM_CODEC, Ingredient.CONTENTS_STREAM_CODEC.apply(ByteBufCodecs.list())),
            CookingRecipe::layout,
            ItemStackTemplate.STREAM_CODEC, CookingRecipe::result,
            ByteBufCodecs.FLOAT, CookingRecipe::experience,
            ByteBufCodecs.VAR_INT, CookingRecipe::cookTime,
            ByteBufCodecs.VAR_INT, CookingRecipe::fuelCost,
            CookingRecipe::new);

    /** 找出 9 格材料對應的配方；只有一種材料時，退而使用原版熔爐配方。 */
    public static @Nullable CookingRecipe find(List<ItemStack> matrix, ServerLevel level) {
        CraftingInput input = CraftingInput.of(3, 3, matrix);
        if (input.isEmpty()) {
            return null;
        }
        var found = level.recipeAccess().getRecipeFor(BambooRecipes.CAMPFIRE_TYPE.get(), input, level);
        if (found.isPresent()) {
            return found.get().value();
        }
        if (input.ingredientCount() != 1) {
            return null;
        }
        // CraftingInput 會裁掉空格，單一材料必在第 0 格
        ItemStack single = input.getItem(0);
        SingleRecipeInput smeltingInput = new SingleRecipeInput(single);
        return level.recipeAccess().getRecipeFor(RecipeType.SMELTING, smeltingInput, level).map(holder -> {
            ItemStack out = holder.value().assemble(smeltingInput);
            return out.isEmpty() ? null : new CookingRecipe(Either.right(List.of(Ingredient.of(single.getItem()))),
                    ItemStackTemplate.fromNonEmptyStack(out), holder.value().experience(),
                    Math.max(1, holder.value().cookingTime()), DEFAULT_FUEL_COST);
        }).orElse(null);
    }

    public ItemStack output() {
        return result.create();
    }

    @Override
    public boolean matches(CraftingInput input, Level level) {
        return layout.map(pattern -> pattern.matches(input), ingredients -> input.ingredientCount() == ingredients.size()
                && RecipeMatcher.findMatches(input.items().stream().filter(s -> !s.isEmpty()).toList(), ingredients) != null);
    }

    @Override
    public ItemStack assemble(CraftingInput input) {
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
    public RecipeSerializer<CookingRecipe> getSerializer() {
        return BambooRecipes.CAMPFIRE_SERIALIZER.get();
    }

    @Override
    public RecipeType<CookingRecipe> getType() {
        return BambooRecipes.CAMPFIRE_TYPE.get();
    }

    @Override
    public PlacementInfo placementInfo() {
        return PlacementInfo.createFromOptionals(slots());
    }

    /** 依格子順序的材料；空格為 empty。 */
    public List<Optional<Ingredient>> slots() {
        return layout.map(ShapedRecipePattern::ingredients, l -> l.stream().map(Optional::of).toList());
    }

    /** 材料排列的寬度；不定形配方視為 3。 */
    public int width() {
        return layout.map(ShapedRecipePattern::width, l -> 3);
    }

    @Override
    public RecipeBookCategory recipeBookCategory() {
        return RecipeBookCategories.CRAFTING_MISC;
    }
}
