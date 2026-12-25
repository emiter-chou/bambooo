package ruby.bamboo.gametest;

import java.util.List;
import java.util.Optional;
import mezz.jei.api.IModPlugin;
import mezz.jei.api.JeiPlugin;
import mezz.jei.api.constants.VanillaTypes;
import mezz.jei.api.gui.IRecipeLayoutDrawable;
import mezz.jei.api.recipe.category.IRecipeCategory;
import mezz.jei.api.recipe.types.IRecipeType;
import mezz.jei.api.runtime.IJeiRuntime;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.resources.Identifier;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.RecipeHolder;
import org.jspecify.annotations.Nullable;
import ruby.bamboo.BambooMod;
import ruby.bamboo.crafting.cooking.CookingRecipe;

/** 實機檢查 JEI 用；只有裝了 JEI 時才會被載入。 */
@JeiPlugin
public class JeiProbe implements IModPlugin {
    private static @Nullable IJeiRuntime runtime;
    private static @Nullable RecipeHolder<CookingRecipe> sample;

    @Override
    public Identifier getPluginUid() {
        return Identifier.fromNamespaceAndPath(BambooGameTestMod.MOD_ID, "probe");
    }

    @Override
    public void onRuntimeAvailable(IJeiRuntime jeiRuntime) {
        runtime = jeiRuntime;
    }

    private static IRecipeType<?> type(String path) {
        return runtime.getRecipeManager().getRecipeType(Identifier.fromNamespaceAndPath(BambooMod.MOD_ID, path)).orElseThrow();
    }

    static void show(String path) {
        runtime.getRecipesGui().showTypes(List.of(type(path)));
    }

    static void report() {
        for (String path : List.of("campfire", "millstone", "cut_block")) {
            BambooMod.LOGGER.info("[autorun] JEI {}：{} 個配方", path, runtime.getRecipeManager().createRecipeLookup(type(path)).get().count());
        }
        BambooMod.LOGGER.info("[autorun] JEI 應隱藏但仍列出：{}", runtime.getIngredientManager().getAllIngredients(VanillaTypes.ITEM_STACK).stream()
                .map(s -> s.getItem().toString()).filter(s -> s.contains("skill_book") || s.contains("wish_wand")).toList());
    }

    @SuppressWarnings("unchecked")
    private static IRecipeType<RecipeHolder<CookingRecipe>> campfire() {
        return (IRecipeType<RecipeHolder<CookingRecipe>>) type("campfire");
    }

    /** 找一個寬度不是 3 的定型配方：最容易看出「+」有沒有放錯格。 */
    static List<ItemStack> sampleIngredients() {
        sample = runtime.getRecipeManager().createRecipeLookup(campfire()).get()
                .filter(r -> r.value().layout().left().filter(p -> p.width() == 2 && p.height() > 1).isPresent()).findFirst().orElseThrow();
        return sample.value().slots().stream().flatMap(Optional::stream).map(Ingredient::items)
                .map(items -> new ItemStack(items.findFirst().orElseThrow())).toList();
    }

    static void transfer() {
        Minecraft mc = Minecraft.getInstance();
        IRecipeCategory<RecipeHolder<CookingRecipe>> category = runtime.getRecipeManager().getRecipeCategory(campfire());
        IRecipeLayoutDrawable<RecipeHolder<CookingRecipe>> layout = runtime.getRecipeManager().createRecipeLayoutDrawable(category, sample,
                runtime.getJeiHelpers().getFocusFactory().getEmptyFocusGroup()).orElseThrow();
        var error = runtime.getRecipeTransferManager().transferRecipe((AbstractContainerScreen<AbstractContainerMenu>) mc.gui.screen(), layout, mc.player, false, true);
        BambooMod.LOGGER.info("[autorun] JEI 傳送 {}：錯誤={}", sample.id().identifier(), error.map(e -> e.getType().toString()).orElse("無"));
    }

    static void checkGrid(List<ItemStack> grid) {
        boolean ok = sample.value().matches(net.minecraft.world.item.crafting.CraftingInput.of(3, 3, grid), null);
        BambooMod.LOGGER.info("[autorun] JEI 傳送後材料符合配方：{} {}", ok, grid);
    }
}
