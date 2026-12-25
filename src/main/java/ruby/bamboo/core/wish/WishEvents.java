package ruby.bamboo.core.wish;

import net.minecraft.server.level.ServerPlayer;
import net.neoforged.neoforge.event.entity.player.PlayerWakeUpEvent;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import ruby.bamboo.BambooMod;

/**
 * 願いカウントの永続・起床減衰。
 * 死亡・リログで維持 (Clone コピー + Cap NBT 保存)。ベッド起床で1減少(0止まり)。
 * 布団は夜間睡眠をバニラ BedBlock に委譲するため PlayerWakeUpEvent で拾える。
 */
@EventBusSubscriber(modid = BambooMod.MOD_ID)
public final class WishEvents {

    private WishEvents() {
    }

    @SubscribeEvent
    public static void onWakeUp(PlayerWakeUpEvent event) {
        if (!(event.getEntity() instanceof ServerPlayer sp)) {
            return;
        }
        WishHelper.decrement(sp);
    }
}
