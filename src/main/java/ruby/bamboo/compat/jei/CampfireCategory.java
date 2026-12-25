package ruby.bamboo.compat.jei;

import java.util.List;
import java.util.Optional;
import mezz.jei.api.gui.builder.IRecipeLayoutBuilder;
import mezz.jei.api.gui.builder.IRecipeSlotBuilder;
import mezz.jei.api.gui.builder.ITooltipBuilder;
import mezz.jei.api.gui.drawable.IDrawable;
import mezz.jei.api.gui.ingredient.IRecipeSlotsView;
import mezz.jei.api.helpers.IGuiHelper;
import mezz.jei.api.recipe.IFocusGroup;
import mezz.jei.api.recipe.category.AbstractRecipeCategory;
import mezz.jei.api.recipe.types.IRecipeHolderType;
import mezz.jei.api.recipe.types.IRecipeType;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.RecipeHolder;
import ruby.bamboo.core.init.BambooBlocks;
import ruby.bamboo.crafting.BambooRecipes;
import ruby.bamboo.crafting.cooking.CookingRecipe;

public class CampfireCategory extends AbstractRecipeCategory<RecipeHolder<CookingRecipe>> {
    public static final IRecipeHolderType<CookingRecipe> TYPE = IRecipeType.create(BambooRecipes.CAMPFIRE_TYPE.get());
    static final int TEXT_COLOR = 0xFF555555;

    private final IDrawable arrow;

    public CampfireCategory(IGuiHelper guiHelper) {
        super(TYPE, Component.translatable("jei.bamboomod.campfire"), guiHelper.createDrawableItemLike(BambooBlocks.CAMPFIRE.get()), 128, 68);
        this.arrow = guiHelper.getRecipeArrow();
    }

    @Override
    public void setRecipe(IRecipeLayoutBuilder builder, RecipeHolder<CookingRecipe> holder, IFocusGroup focuses) {
        CookingRecipe recipe = holder.value();
        List<Optional<Ingredient>> slots = recipe.slots();
        // 空格也要建立：JEI 的「+」是依順序把材料放進 3×3 的
        for (int i = 0; i < 9; i++) {
            int x = i % 3;
            IRecipeSlotBuilder slot = builder.addInputSlot(x * 18 + 3, i / 3 * 18 + 3).setStandardSlotBackground();
            int index = i / 3 * recipe.width() + x;
            if (x < recipe.width() && index < slots.size()) {
                slots.get(index).ifPresent(slot::add);
            }
        }
        builder.addOutputSlot(95, 21).setStandardSlotBackground().add(recipe.output());
    }

    @Override
    public void draw(RecipeHolder<CookingRecipe> holder, IRecipeSlotsView view, GuiGraphicsExtractor g, double mouseX, double mouseY) {
        CookingRecipe recipe = holder.value();
        this.arrow.draw(g, 63, 21);
        Font font = Minecraft.getInstance().font;
        g.text(font, Component.translatable("jei.bamboomod.campfire.fuel", recipe.fuelCost()), 3, 59, TEXT_COLOR, false);
        g.text(font, Component.translatable("jei.bamboomod.campfire.time", recipe.cookTime()), 63, 59, TEXT_COLOR, false);
        if (recipe.experience() > 0) {
            g.text(font, String.format("%.2f xp", recipe.experience()), 63, 47, TEXT_COLOR, false);
        }
    }

    @Override
    public void getTooltip(ITooltipBuilder tooltip, RecipeHolder<CookingRecipe> holder, IRecipeSlotsView view, double mouseX, double mouseY) {
        if (holder.value().layout().right().isPresent() && 63 <= mouseX && mouseX < 87 && 21 <= mouseY && mouseY < 38) {
            tooltip.add(Component.translatable("jei.tooltip.shapeless.recipe"));
        }
    }
}
