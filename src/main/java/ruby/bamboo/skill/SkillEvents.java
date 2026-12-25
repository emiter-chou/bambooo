package ruby.bamboo.skill;

import net.minecraft.server.level.ServerPlayer;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import ruby.bamboo.BambooMod;

/**
 * スキル永続・同期 (feat-spec-skill Phase0)。
 * 死亡時は維持 (wasDeath によらず全コピー)。
 */
@EventBusSubscriber(modid = BambooMod.MOD_ID)
public final class SkillEvents {

    private SkillEvents() {
    }

    @SubscribeEvent
    public static void onLoggedIn(PlayerEvent.PlayerLoggedInEvent event) {
        if (event.getEntity() instanceof ServerPlayer sp) {
            SkillEffects.applyPersistent(sp);
            SkillHelper.syncTo(sp);
        }
    }

    @SubscribeEvent
    public static void onChangedDimension(PlayerEvent.PlayerChangedDimensionEvent event) {
        if (event.getEntity() instanceof ServerPlayer sp) {
            SkillEffects.applyPersistent(sp);
            SkillHelper.syncTo(sp);
        }
    }

    @SubscribeEvent
    public static void onRespawn(PlayerEvent.PlayerRespawnEvent event) {
        if (event.getEntity() instanceof ServerPlayer sp) {
            SkillEffects.applyPersistent(sp);
            SkillHelper.syncTo(sp);
        }
    }
}
