package ruby.bamboo.crafting.grind;

import net.minecraft.world.item.ItemStack;
import org.jspecify.annotations.Nullable;

public record GrindRecipe(GrindInput input, ItemStack output, @Nullable ItemStack bonus, float bonusWeight) {
    public boolean hasBonus() {
        return bonus != null && !bonus.isEmpty() && bonusWeight > 0.0F;
    }
}
