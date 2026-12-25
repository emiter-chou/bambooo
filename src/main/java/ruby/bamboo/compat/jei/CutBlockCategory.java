package ruby.bamboo.compat.jei;

import java.util.List;
import mezz.jei.api.gui.builder.IRecipeLayoutBuilder;
import mezz.jei.api.gui.drawable.IDrawable;
import mezz.jei.api.gui.ingredient.IRecipeSlotsView;
import mezz.jei.api.helpers.IGuiHelper;
import mezz.jei.api.recipe.IFocusGroup;
import mezz.jei.api.recipe.category.AbstractRecipeCategory;
import mezz.jei.api.recipe.types.IRecipeType;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import ruby.bamboo.BambooMod;
import ruby.bamboo.core.init.BambooItems;
import ruby.bamboo.crafting.CutBlockRecipe;

/** 切塊適用所有完整方塊，無法逐一列出，以鵝卵石示範三個階段。 */
public class CutBlockCategory extends AbstractRecipeCategory<CutBlockCategory.Example> {
    public record Example(String stage, ItemStack input, ItemStack output) {
    }

    public static final IRecipeType<Example> TYPE = IRecipeType.create(BambooMod.MOD_ID, "cut_block", Example.class);

    private final IDrawable arrow;

    public CutBlockCategory(IGuiHelper guiHelper) {
        super(TYPE, Component.translatable("jei.bamboomod.cut_block"), guiHelper.createDrawableItemLike(BambooItems.COMMON_KATANA.get()), 150, 66);
        this.arrow = guiHelper.getRecipeArrow();
    }

    static List<Example> examples() {
        ItemStack full = new ItemStack(Items.COBBLESTONE);
        ItemStack half = CutBlockRecipe.cut(full);
        ItemStack eighth = CutBlockRecipe.cut(half);
        return List.of(
                new Example("half", full, half),
                new Example("eighth", half.copyWithCount(1), eighth),
                new Example("quarter", eighth.copyWithCount(1), CutBlockRecipe.cut(eighth)));
    }

    @Override
    public Identifier getIdentifier(Example recipe) {
        return Identifier.fromNamespaceAndPath(BambooMod.MOD_ID, "/cut_block/" + recipe.stage());
    }

    @Override
    public void setRecipe(IRecipeLayoutBuilder builder, Example recipe, IFocusGroup focuses) {
        builder.addInputSlot(10, 12).setStandardSlotBackground().add(recipe.input());
        builder.addInputSlot(28, 12).setStandardSlotBackground().add(BambooItems.COMMON_KATANA.get());
        builder.addOutputSlot(86, 12).setStandardSlotBackground().add(recipe.output());
    }

    @Override
    public void draw(Example recipe, IRecipeSlotsView view, GuiGraphicsExtractor g, double mouseX, double mouseY) {
        this.arrow.draw(g, 53, 12);
        Font font = Minecraft.getInstance().font;
        g.text(font, Component.translatable("jei.tooltip.cut_block.katana_not_consumed"), 4, 36, CampfireCategory.TEXT_COLOR, false);
        g.textWithWordWrap(font, Component.translatable("jei.tooltip.cut_block.any_full_cube"), 4, 46, 146, CampfireCategory.TEXT_COLOR, false);
    }
}
