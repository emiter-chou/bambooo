package ruby.bamboo.crafting;

import net.minecraft.core.registries.Registries;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.RecipeType;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;
import ruby.bamboo.BambooMod;
import ruby.bamboo.crafting.cooking.CookingRecipe;
import ruby.bamboo.crafting.grind.GrindRecipe;

/** 地爐與石臼的配方類型；配方內容在 data/bamboomod/recipe/{campfire,millstone}。 */
public final class BambooRecipes {
    private static final DeferredRegister<RecipeType<?>> TYPES = DeferredRegister.create(Registries.RECIPE_TYPE, BambooMod.MOD_ID);
    private static final DeferredRegister<RecipeSerializer<?>> SERIALIZERS = DeferredRegister.create(Registries.RECIPE_SERIALIZER, BambooMod.MOD_ID);

    public static final DeferredHolder<RecipeType<?>, RecipeType<CookingRecipe>> CAMPFIRE_TYPE =
            TYPES.register("campfire", id -> RecipeType.simple(id));
    public static final DeferredHolder<RecipeType<?>, RecipeType<GrindRecipe>> MILLSTONE_TYPE =
            TYPES.register("millstone", id -> RecipeType.simple(id));

    public static final DeferredHolder<RecipeSerializer<?>, RecipeSerializer<CookingRecipe>> CAMPFIRE_SERIALIZER =
            SERIALIZERS.register("campfire", () -> new RecipeSerializer<>(CookingRecipe.MAP_CODEC, CookingRecipe.STREAM_CODEC));
    public static final DeferredHolder<RecipeSerializer<?>, RecipeSerializer<GrindRecipe>> MILLSTONE_SERIALIZER =
            SERIALIZERS.register("millstone", () -> new RecipeSerializer<>(GrindRecipe.MAP_CODEC, GrindRecipe.STREAM_CODEC));

    public static final DeferredHolder<RecipeSerializer<?>, RecipeSerializer<CutBlockRecipe>> CUT_BLOCK_SERIALIZER =
            SERIALIZERS.register("cut_block", () -> CutBlockRecipe.SERIALIZER);

    private BambooRecipes() {
    }

    public static void register(IEventBus modEventBus) {
        TYPES.register(modEventBus);
        SERIALIZERS.register(modEventBus);
    }
}
