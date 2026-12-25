package ruby.bamboo.crafting;

import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.neoforged.bus.api.IEventBus;
import ruby.bamboo.core.init.BambooBlocks;
import ruby.bamboo.core.init.BambooItems;
import ruby.bamboo.crafting.cooking.CookingManager;
import ruby.bamboo.crafting.grind.GrindManager;
import ruby.bamboo.item.BambooFoods;

public final class BambooRecipes {
    private static volatile boolean initialized = false;

    private BambooRecipes() {
    }

    public static void register(IEventBus modEventBus) {
        // Recipes are initialized lazily once item data components are bound at runtime.
    }

    public static synchronized void ensureInitialized() {
        if (initialized) {
            return;
        }
        registerMillStoneRecipes();
        registerCampfireRecipes();
        initialized = true;
    }

    private static void registerMillStoneRecipes() {
        GrindManager.clear();
        GrindManager.addItemRecipe(Items.WHEAT, 1, new ItemStack(BambooItems.FLOUR.get(), 2), new ItemStack(Items.WHEAT_SEEDS, 1), 0.1F);
        GrindManager.addItemRecipe(BambooItems.RICE_SEED.get(), 4, new ItemStack(BambooItems.RAW_RICE.get(), 2), new ItemStack(BambooItems.STRAW.get(), 1), 0.25F);
        GrindManager.addItemRecipe(Items.BONE, 1, new ItemStack(Items.BONE_MEAL, 5));
        GrindManager.addItemRecipe(Items.BLAZE_ROD, 1, new ItemStack(Items.BLAZE_POWDER, 4));
        GrindManager.addItemRecipe(Items.SUGAR_CANE, 1, new ItemStack(Items.SUGAR, 3));
        GrindManager.addItemRecipe(Items.COBBLESTONE, 1, new ItemStack(Items.GRAVEL, 1), new ItemStack(Items.FLINT, 1), 0.1F);
        GrindManager.addItemRecipe(Items.GRAVEL, 1, new ItemStack(Items.SAND, 1), new ItemStack(Items.FLINT, 1), 0.25F);
        GrindManager.addItemRecipe(Items.SANDSTONE, 1, new ItemStack(Items.SAND, 4));
        GrindManager.addItemRecipe(Items.GRANITE, 1, new ItemStack(Items.SAND, 2));
        GrindManager.addItemRecipe(BambooItems.BEAN.get(), 2, food(BambooFoods.TOFU, 2));
    }

    private static void registerCampfireRecipes() {
        CookingManager.clear();
        Item rice = BambooItems.RAW_RICE.get();
        Item sea = BambooItems.SEAWEED.get();
        Item flour = BambooItems.FLOUR.get();
        Item bean = BambooItems.BEAN.get();
        Item tomato = BambooItems.TOMATO.get();
        Item bamboo = BambooBlocks.BAMBOO.get().asItem();
        Item shoot = BambooBlocks.BAMBOO_SHOOT.get().asItem();

        CookingManager.addRecipe(food(BambooFoods.MUGIMESI, 1), new ItemStack(rice), new ItemStack(Items.WHEAT));
        CookingManager.addRecipe(food(BambooFoods.GYUMESI, 1), new ItemStack(rice), new ItemStack(Items.COOKED_BEEF));
        CookingManager.addRecipe(food(BambooFoods.BUTAMESI, 1), new ItemStack(rice), new ItemStack(Items.COOKED_PORKCHOP));
        CookingManager.addRecipe(food(BambooFoods.KINOKOMESI, 1), new ItemStack(rice), new ItemStack(Items.BROWN_MUSHROOM));
        CookingManager.addRecipe(food(BambooFoods.TAKEMESI, 1), new ItemStack(rice), new ItemStack(shoot));
        CookingManager.addRecipe(food(BambooFoods.TAMAKAKE, 1), new ItemStack(rice), new ItemStack(Items.EGG));
        CookingManager.addRecipe(food(BambooFoods.OYAKO, 1), new ItemStack(rice), new ItemStack(Items.COOKED_CHICKEN), new ItemStack(Items.EGG));
        CookingManager.addRecipe(food(BambooFoods.TEKKA, 1), new ItemStack(rice), new ItemStack(Items.COOKED_SALMON));
        CookingManager.addRecipe(food(BambooFoods.SAKEONI, 1), new ItemStack(rice), new ItemStack(Items.COOKED_SALMON), new ItemStack(sea));
        CookingManager.addRecipe(food(BambooFoods.TUNAONI, 1), new ItemStack(rice), new ItemStack(Items.COOKED_COD), new ItemStack(sea));
        CookingManager.addRecipe(food(BambooFoods.WAKAMEONI, 1), new ItemStack(rice), new ItemStack(sea));
        CookingManager.addRecipe(food(BambooFoods.TAKEONI, 1), new ItemStack(rice), new ItemStack(shoot), new ItemStack(sea));
        CookingManager.addRecipe(food(BambooFoods.KINOONI, 1), new ItemStack(rice), new ItemStack(Items.BROWN_MUSHROOM), new ItemStack(sea));
        CookingManager.addRecipe(food(BambooFoods.BUTAKUSI, 2), new ItemStack(Items.PORKCHOP), new ItemStack(Items.STICK));
        CookingManager.addRecipe(food(BambooFoods.GYUKUSI, 2), new ItemStack(Items.BEEF), new ItemStack(Items.STICK));
        CookingManager.addRecipe(food(BambooFoods.TORIKUSI, 2), new ItemStack(Items.CHICKEN), new ItemStack(Items.STICK));
        CookingManager.addRecipe(food(BambooFoods.MOCHI, 2), new ItemStack(rice), new ItemStack(rice));
        CookingManager.addRecipe(food(BambooFoods.COOKEDMOCHI, 1), food(BambooFoods.MOCHI, 1));
        CookingManager.addRecipe(food(BambooFoods.NATTO, 2), new ItemStack(bean), new ItemStack(BambooItems.STRAW.get()));
        CookingManager.addRecipe(food(BambooFoods.NATTOMESHI, 1), new ItemStack(rice), food(BambooFoods.NATTO, 1));
        CookingManager.addRecipe(food(BambooFoods.TAMANATTOMESHI, 1), new ItemStack(rice), food(BambooFoods.NATTO, 1), new ItemStack(Items.EGG));
        CookingManager.addRecipe(food(BambooFoods.MEN, 2), new ItemStack(flour), new ItemStack(Items.WATER_BUCKET));
        CookingManager.addRecipe(food(BambooFoods.UDON, 1), food(BambooFoods.MEN, 1), new ItemStack(sea));
        CookingManager.addRecipe(food(BambooFoods.SOBA, 1), food(BambooFoods.MEN, 1), new ItemStack(Items.WHEAT));
        CookingManager.addRecipe(food(BambooFoods.RAMEN, 1), food(BambooFoods.MEN, 1), new ItemStack(Items.COOKED_PORKCHOP), new ItemStack(Items.EGG));
        CookingManager.addRecipe(food(BambooFoods.PIZZA, 1), new ItemStack(BambooItems.DOUGH.get()), new ItemStack(tomato), new ItemStack(Items.COOKED_PORKCHOP));
        CookingManager.addRecipe(food(BambooFoods.KATSUDON, 1), new ItemStack(rice), new ItemStack(Items.COOKED_PORKCHOP), new ItemStack(Items.EGG));
        CookingManager.addRecipe(food(BambooFoods.TAMAGYUMESHI, 1), new ItemStack(rice), new ItemStack(Items.COOKED_BEEF), new ItemStack(Items.EGG));
        CookingManager.addRecipe(food(BambooFoods.AGEDASHI, 1), food(BambooFoods.TOFU, 1), new ItemStack(flour));
        CookingManager.addRecipe(food(BambooFoods.SEKIHAN, 1), new ItemStack(rice), new ItemStack(bean));
        CookingManager.addRecipe(food(BambooFoods.ONISEKIHAN, 1), food(BambooFoods.SEKIHAN, 1), new ItemStack(sea));
        CookingManager.addRecipe(food(BambooFoods.KAISENOYAKO, 1), new ItemStack(rice), new ItemStack(Items.SALMON), new ItemStack(Items.COD));
        CookingManager.addRecipe(food(BambooFoods.UMEONI, 1), new ItemStack(rice), new ItemStack(sea), new ItemStack(Items.APPLE));
        CookingManager.addRecipe(food(BambooFoods.DANANKO, 2), food(BambooFoods.MOCHI, 1), new ItemStack(bean));
        CookingManager.addRecipe(food(BambooFoods.DANKINAKO, 2), food(BambooFoods.MOCHI, 1), new ItemStack(Items.SUGAR));
        CookingManager.addRecipe(food(BambooFoods.DANMITARASHI, 2), food(BambooFoods.MOCHI, 1), new ItemStack(Items.SUGAR), new ItemStack(Items.STICK));
        CookingManager.addRecipe(food(BambooFoods.DANSANSYOKU, 2), food(BambooFoods.MOCHI, 1), new ItemStack(Items.DYE.pink()), new ItemStack(Items.DYE.green()));
        CookingManager.addRecipe(food(BambooFoods.DANZUNDA, 2), food(BambooFoods.MOCHI, 1), new ItemStack(bean), new ItemStack(Items.DYE.green()));
        CookingManager.addRecipe(food(BambooFoods.OHAANKO, 1), new ItemStack(rice), new ItemStack(bean), new ItemStack(Items.SUGAR));
        CookingManager.addRecipe(food(BambooFoods.OHAKINAKO, 1), new ItemStack(rice), new ItemStack(Items.WHEAT), new ItemStack(Items.SUGAR));
        CookingManager.addRecipe(food(BambooFoods.OHAZUNDA, 1), new ItemStack(rice), new ItemStack(bean), new ItemStack(Items.DYE.green()));
        CookingManager.addRecipe(food(BambooFoods.SAKURAMOCHI, 2), food(BambooFoods.MOCHI, 1), new ItemStack(BambooItems.SAKURA_LEAVE.get()));
        CookingManager.addRecipe(new ItemStack(BambooItems.WATERWHEEL.get()), 400, 300,
                new ItemStack(bamboo, 4), new ItemStack(Items.OAK_PLANKS, 4));
        CookingManager.addRecipe(new ItemStack(BambooItems.WINDMILL.get()), 400, 300,
                new ItemStack(bamboo, 4), new ItemStack(Items.STICK, 4), new ItemStack(Items.OAK_PLANKS, 2));
        CookingManager.addRecipe(new ItemStack(BambooItems.WINDMILL_CLOTH.get()), 400, 300,
                new ItemStack(BambooItems.WINDMILL.get()), new ItemStack(Items.WOOL.white(), 4));
        CookingManager.addRecipe(new ItemStack(BambooItems.BAMBOO_EXTRACT.get()), 400, 300,
                new ItemStack(bamboo), new ItemStack(bamboo), new ItemStack(bamboo));
    }

    private static ItemStack food(BambooFoods type, int count) {
        return new ItemStack(BambooItems.BAMBOO_FOODS.get(type.ordinal()).get(), count);
    }
}
