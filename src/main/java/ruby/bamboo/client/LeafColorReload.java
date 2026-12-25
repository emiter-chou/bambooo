package ruby.bamboo.client;

import net.minecraft.client.Minecraft;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.fml.event.config.ModConfigEvent;
import ruby.bamboo.BambooMod;
import ruby.bamboo.core.config.LeafColorConfig;

/** 改了葉色設定後重繪地形；顏色在建立區塊網格時就已寫入，不重繪不會變。 */
@EventBusSubscriber(modid = BambooMod.MOD_ID, value = Dist.CLIENT)
public final class LeafColorReload {
    private LeafColorReload() {
    }

    @SubscribeEvent
    public static void onConfigChanged(ModConfigEvent.Reloading event) {
        if (event.getConfig().getSpec() == LeafColorConfig.CLIENT_SPEC) {
            Minecraft.getInstance().execute(() -> Minecraft.getInstance().levelExtractor.allChanged());
        }
    }
}
