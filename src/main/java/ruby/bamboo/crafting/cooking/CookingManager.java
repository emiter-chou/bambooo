package ruby.bamboo.crafting.cooking;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.item.crafting.SingleRecipeInput;
import net.minecraft.world.level.Level;
import org.jspecify.annotations.Nullable;
import ruby.bamboo.crafting.BambooRecipes;

public final class CookingManager {
    private static final List<CookingRecipe> RECIPES = new ArrayList<>();

    private CookingManager() {
    }

    public static void clear() {
        RECIPES.clear();
    }

    public static void addRecipe(ItemStack output, ItemStack... ingredients) {
        addRecipe(output, 200, 200, ingredients);
    }

    public static void addRecipe(ItemStack output, int fuelCost, int cookTime, ItemStack... ingredients) {
        RECIPES.add(new CookingRecipe(output, ingredients, fuelCost, cookTime));
    }

    @Nullable
    public static CookingRecipe findMatchingRecipe(ItemStack[] matrix, Level level) {
        BambooRecipes.ensureInitialized();
        int itemCount = 0;
        ItemStack single = null;
        for (ItemStack slot : matrix) {
            if (!slot.isEmpty()) {
                if (itemCount == 0) {
                    single = slot;
                }
                itemCount++;
            }
        }
        if (itemCount == 1 && single != null && level instanceof ServerLevel serverLevel) {
            SingleRecipeInput input = new SingleRecipeInput(single);
            var smelting = serverLevel.recipeAccess().getRecipeFor(RecipeType.SMELTING, input, serverLevel);
            if (smelting.isPresent()) {
                ItemStack result = smelting.get().value().assemble(input);
                if (!result.isEmpty()) {
                    int cookTime = Math.max(20, smelting.get().value().cookingTime());
                    return new CookingRecipe(result.copy(), new ItemStack[]{single.copy()}, 200, cookTime);
                }
            }
        }
        for (CookingRecipe recipe : RECIPES) {
            if (recipe.matches(matrix)) {
                return recipe;
            }
        }
        return null;
    }

    public static List<CookingRecipe> getRecipes() {
        BambooRecipes.ensureInitialized();
        return Collections.unmodifiableList(RECIPES);
    }
}
