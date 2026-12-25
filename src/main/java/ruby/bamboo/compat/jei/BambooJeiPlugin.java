package ruby.bamboo.compat.jei;

import java.util.Collection;
import java.util.List;
import java.util.function.Predicate;
import mezz.jei.api.IModPlugin;
import mezz.jei.api.JeiPlugin;
import mezz.jei.api.constants.VanillaTypes;
import mezz.jei.api.helpers.IGuiHelper;
import mezz.jei.api.ingredients.IIngredientType;
import mezz.jei.api.neoforge.NeoForgeTypes;
import mezz.jei.api.registration.IGuiHandlerRegistration;
import mezz.jei.api.registration.IRecipeCatalystRegistration;
import mezz.jei.api.registration.IRecipeCategoryRegistration;
import mezz.jei.api.registration.IRecipeRegistration;
import mezz.jei.api.registration.IRecipeTransferRegistration;
import mezz.jei.api.registration.ISubtypeRegistration;
import mezz.jei.api.runtime.IIngredientManager;
import mezz.jei.api.runtime.IJeiRuntime;
import net.minecraft.resources.Identifier;
import net.minecraft.world.level.block.Blocks;
import ruby.bamboo.BambooMod;
import ruby.bamboo.client.ClientRecipes;
import ruby.bamboo.core.init.BambooBlocks;
import ruby.bamboo.core.init.BambooDataComponents;
import ruby.bamboo.core.init.BambooItems;
import ruby.bamboo.core.init.BambooMenus;
import ruby.bamboo.core.init.SpringFluids;
import ruby.bamboo.crafting.BambooRecipes;
import ruby.bamboo.gui.CampfireMenu;
import ruby.bamboo.gui.CampfireScreen;
import ruby.bamboo.gui.MillStoneMenu;
import ruby.bamboo.gui.MillStoneScreen;
import ruby.bamboo.item.CutBlockItem;
import ruby.bamboo.item.SkillBookItem;

/** 由 JEI 掃描註解載入，沒裝 JEI 就不會碰到這個類別。 */
@JeiPlugin
public class BambooJeiPlugin implements IModPlugin {
    @Override
    public Identifier getPluginUid() {
        return Identifier.fromNamespaceAndPath(BambooMod.MOD_ID, "jei_plugin");
    }

    @Override
    public void registerItemSubtypes(ISubtypeRegistration registration) {
        registration.registerFromDataComponentTypes(BambooItems.CUT_BLOCK.get(), BambooDataComponents.CUT_PARTS.get());
        registration.registerFromDataComponentTypes(BambooItems.MINIATURE.get(),
                BambooDataComponents.MINIATURE_SIZE.get(), BambooDataComponents.MINIATURE_CELLS.get());
        registration.registerFromDataComponentTypes(BambooItems.SACK.get(), BambooDataComponents.SACK_CONTENT_ID.get());
        registration.registerFromDataComponentTypes(BambooItems.GACHA_CAPSULE.get(),
                BambooDataComponents.GACHA_CAPSULE_TYPE.get(), BambooDataComponents.GACHA_CAPSULE_OPENED.get());
        registration.registerFromDataComponentTypes(BambooItems.MONSTER_FIGURE.get(), BambooDataComponents.FIGURE_ENTITY_ID.get());
    }

    @Override
    public void registerCategories(IRecipeCategoryRegistration registration) {
        IGuiHelper guiHelper = registration.getJeiHelpers().getGuiHelper();
        registration.addRecipeCategories(new CampfireCategory(guiHelper), new MillstoneCategory(guiHelper), new CutBlockCategory(guiHelper));
    }

    @Override
    public void registerRecipes(IRecipeRegistration registration) {
        registration.addRecipes(CampfireCategory.TYPE, ClientRecipes.byType(BambooRecipes.CAMPFIRE_TYPE.get()));
        registration.addRecipes(MillstoneCategory.TYPE, ClientRecipes.byType(BambooRecipes.MILLSTONE_TYPE.get()));
        registration.addRecipes(CutBlockCategory.TYPE, CutBlockCategory.examples());
    }

    @Override
    public void registerRecipeCatalysts(IRecipeCatalystRegistration registration) {
        registration.addCraftingStation(CampfireCategory.TYPE, BambooBlocks.CAMPFIRE.get());
        registration.addCraftingStation(MillstoneCategory.TYPE, BambooBlocks.MILLSTONE.get());
        registration.addCraftingStation(CutBlockCategory.TYPE, Blocks.CRAFTING_TABLE);
    }

    @Override
    public void registerGuiHandlers(IGuiHandlerRegistration registration) {
        // 點箭頭開啟配方；範圍不可碰到物品格，否則點擊會被 JEI 搶走
        registration.addRecipeClickArea(CampfireScreen.class, 90, 35, 23, 16, CampfireCategory.TYPE);
        registration.addRecipeClickArea(MillStoneScreen.class, 80, 28, 16, 16, MillstoneCategory.TYPE);
    }

    @Override
    public void registerRecipeTransferHandlers(IRecipeTransferRegistration registration) {
        registration.addRecipeTransferHandler(CampfireMenu.class, BambooMenus.CAMPFIRE.get(), CampfireCategory.TYPE, 0, 9, 11, 36);
        registration.addRecipeTransferHandler(MillStoneMenu.class, BambooMenus.MILL_STONE.get(), MillstoneCategory.TYPE, 0, 1, 3, 36);
    }

    /** 隱藏無法取得的東西：沒有內容的切塊、技能書、許願杖、溫泉水。 */
    @Override
    public void onRuntimeAvailable(IJeiRuntime runtime) {
        IIngredientManager manager = runtime.getIngredientManager();
        hide(manager, VanillaTypes.ITEM_STACK, stack -> stack.getItem() instanceof SkillBookItem || stack.is(BambooItems.WISH_WAND.get())
                || stack.is(BambooItems.CUT_BLOCK.get()) && CutBlockItem.parts(stack).isEmpty());
        hide(manager, NeoForgeTypes.FLUID_STACK, stack -> stack.getFluid() == SpringFluids.SPRING_WATER_SOURCE.get());
    }

    private static <T> void hide(IIngredientManager manager, IIngredientType<T> type, Predicate<T> filter) {
        Collection<T> all = manager.getAllIngredients(type);
        List<T> hidden = all.stream().filter(filter).toList();
        // 移除清單外的東西 JEI 會報錯，所以只移除確實列出的
        if (!hidden.isEmpty()) {
            manager.removeIngredientsAtRuntime(type, hidden);
        }
    }
}
