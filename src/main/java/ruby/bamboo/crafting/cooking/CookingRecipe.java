package ruby.bamboo.crafting.cooking;

import net.minecraft.world.item.ItemStack;

public record CookingRecipe(ItemStack output, ItemStack[] ingredients, int fuelCost, int cookTime) {
    public CookingRecipe {
        if (fuelCost <= 0) {
            fuelCost = 200;
        }
        if (cookTime <= 0) {
            cookTime = 200;
        }
    }

    public boolean matches(ItemStack[] matrix) {
        boolean[] used = new boolean[ingredients.length];
        for (ItemStack slot : matrix) {
            if (slot.isEmpty()) {
                continue;
            }
            boolean matched = false;
            for (int i = 0; i < ingredients.length; i++) {
                if (!used[i] && ItemStack.isSameItemSameComponents(slot, ingredients[i])) {
                    used[i] = true;
                    matched = true;
                    break;
                }
            }
            if (!matched) {
                return false;
            }
        }
        for (boolean u : used) {
            if (!u) {
                return false;
            }
        }
        return true;
    }
}
