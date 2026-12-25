package ruby.bamboo.crafting;

import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.OnDatapackSyncEvent;
import ruby.bamboo.BambooMod;

/** client 預設拿不到配方內容；地爐與石臼的配方要主動送過去，JEI 才查得到。 */
@EventBusSubscriber(modid = BambooMod.MOD_ID)
public final class RecipeSync {
    private RecipeSync() {
    }

    @SubscribeEvent
    public static void onDatapackSync(OnDatapackSyncEvent event) {
        event.sendRecipes(BambooRecipes.CAMPFIRE_TYPE.get(), BambooRecipes.MILLSTONE_TYPE.get());
    }
}
