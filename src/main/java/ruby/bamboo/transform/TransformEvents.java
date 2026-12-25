package ruby.bamboo.transform;

import net.minecraft.server.level.ServerPlayer;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import ruby.bamboo.BambooMod;

/**
 * 変身 Cap の永続・再解決・同期。
 * 死亡時は維持する (人間戻しは願いで行う)。
 */
@EventBusSubscriber(modid = BambooMod.MOD_ID)
public final class TransformEvents {

    private TransformEvents() {
    }

    @SubscribeEvent
    public static void onClone(PlayerEvent.Clone event) {
        // 資料由 attachment 的 copyOnDeath 帶過去；屬性修飾是暫時的，要重新套用
        TransformHelper.dropCache(event.getEntity().getUUID());
    }

    @SubscribeEvent
    public static void onLoggedIn(PlayerEvent.PlayerLoggedInEvent event) {
        if (event.getEntity() instanceof ServerPlayer sp) {
            TransformHelper.revalidate(sp);
        }
    }

    @SubscribeEvent
    public static void onLoggedOut(PlayerEvent.PlayerLoggedOutEvent event) {
        TransformHelper.dropCache(event.getEntity().getUUID());
    }

    @SubscribeEvent
    public static void onChangedDimension(PlayerEvent.PlayerChangedDimensionEvent event) {
        if (event.getEntity() instanceof ServerPlayer sp) {
            TransformHelper.sync(sp);
        }
    }

    @SubscribeEvent
    public static void onRespawn(PlayerEvent.PlayerRespawnEvent event) {
        if (event.getEntity() instanceof ServerPlayer sp) {
            TransformHelper.revalidate(sp);
        }
    }
}
