package ruby.bamboo.crafting.grind;

import java.util.Collection;
import java.util.Collections;
import java.util.HashMap;
import java.util.Map;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import org.jspecify.annotations.Nullable;
import ruby.bamboo.crafting.BambooRecipes;

public final class GrindManager {
    private static final Map<Item, GrindRecipe> ITEM_RECIPES = new HashMap<>();
    private static final Map<TagKey<Item>, GrindRecipe> TAG_RECIPES = new HashMap<>();

    private GrindManager() {
    }

    public static void clear() {
        ITEM_RECIPES.clear();
        TAG_RECIPES.clear();
    }

    public static void addItemRecipe(Item input, int count, ItemStack output) {
        addItemRecipe(input, count, output, null, 0.0F);
    }

    public static void addItemRecipe(Item input, int count, ItemStack output, @Nullable ItemStack bonus, float bonusWeight) {
        ITEM_RECIPES.put(input, new GrindRecipe(GrindInput.of(input, count), output, bonus, bonusWeight));
    }

    public static void addTagRecipe(TagKey<Item> input, int count, ItemStack output) {
        addTagRecipe(input, count, output, null, 0.0F);
    }

    public static void addTagRecipe(TagKey<Item> input, int count, ItemStack output, @Nullable ItemStack bonus, float bonusWeight) {
        TAG_RECIPES.put(input, new GrindRecipe(GrindInput.ofTag(input, count), output, bonus, bonusWeight));
    }

    @Nullable
    public static GrindRecipe getOutput(ItemStack stack) {
        BambooRecipes.ensureInitialized();
        if (stack.isEmpty()) {
            return null;
        }
        GrindRecipe recipe = ITEM_RECIPES.get(stack.getItem());
        if (recipe != null) {
            return recipe.input().count() <= stack.getCount() ? recipe : null;
        }
        for (Map.Entry<TagKey<Item>, GrindRecipe> e : TAG_RECIPES.entrySet()) {
            if (stack.is(e.getKey())) {
                recipe = e.getValue();
                return recipe.input().count() <= stack.getCount() ? recipe : null;
            }
        }
        return null;
    }

    @Nullable
    public static GrindRecipe getByItem(Item item) {
        BambooRecipes.ensureInitialized();
        GrindRecipe recipe = ITEM_RECIPES.get(item);
        if (recipe != null) {
            return recipe;
        }
        for (Map.Entry<TagKey<Item>, GrindRecipe> e : TAG_RECIPES.entrySet()) {
            if (item.builtInRegistryHolder().is(e.getKey())) {
                return e.getValue();
            }
        }
        return null;
    }

    public static Collection<GrindRecipe> getRecipes() {
        BambooRecipes.ensureInitialized();
        return Collections.unmodifiableCollection(ITEM_RECIPES.values());
    }
}
