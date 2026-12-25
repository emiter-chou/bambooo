package ruby.bamboo.compat.jei;

import mezz.jei.api.gui.builder.IRecipeLayoutBuilder;
import mezz.jei.api.gui.drawable.IDrawable;
import mezz.jei.api.gui.ingredient.IRecipeSlotsView;
import mezz.jei.api.helpers.IGuiHelper;
import mezz.jei.api.recipe.IFocusGroup;
import mezz.jei.api.recipe.category.AbstractRecipeCategory;
import mezz.jei.api.recipe.types.IRecipeHolderType;
import mezz.jei.api.recipe.types.IRecipeType;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.RecipeHolder;
import ruby.bamboo.core.init.BambooBlocks;
import ruby.bamboo.crafting.BambooRecipes;
import ruby.bamboo.crafting.grind.GrindRecipe;

public class MillstoneCategory extends AbstractRecipeCategory<RecipeHolder<GrindRecipe>> {
    public static final IRecipeHolderType<GrindRecipe> TYPE = IRecipeType.create(BambooRecipes.MILLSTONE_TYPE.get());

    private final IDrawable arrow;

    public MillstoneCategory(IGuiHelper guiHelper) {
        super(TYPE, Component.translatable("jei.bamboomod.millstone"), guiHelper.createDrawableItemLike(BambooBlocks.MILLSTONE.get()), 110, 40);
        this.arrow = guiHelper.getRecipeArrow();
    }

    @Override
    public void setRecipe(IRecipeLayoutBuilder builder, RecipeHolder<GrindRecipe> holder, IFocusGroup focuses) {
        GrindRecipe recipe = holder.value();
        builder.addInputSlot(10, 12).setStandardSlotBackground()
                .addItemStacks(recipe.ingredient().items().map(item -> new ItemStack(item, recipe.count())).toList());
        builder.addOutputSlot(60, 12).setStandardSlotBackground().add(recipe.output());
        if (recipe.hasBonus()) {
            ItemStack bonus = recipe.bonus();
            builder.addOutputSlot(84, 12).setStandardSlotBackground().add(bonus)
                    .addRichTooltipCallback((view, tooltip) -> tooltip.add(
                            Component.translatable("tooltip.bamboomod.millstone.bonus", bonus.getHoverName(), percent(recipe))));
        }
    }

    private static int percent(GrindRecipe recipe) {
        return Math.round(recipe.bonusChance() * 100);
    }

    @Override
    public void draw(RecipeHolder<GrindRecipe> holder, IRecipeSlotsView view, GuiGraphicsExtractor g, double mouseX, double mouseY) {
        this.arrow.draw(g, 32, 12);
        if (holder.value().hasBonus()) {
            g.text(Minecraft.getInstance().font, percent(holder.value()) + "%", 84, 31, CampfireCategory.TEXT_COLOR, false);
        }
    }
}
