package ruby.bamboo.skill;

import ruby.bamboo.core.init.BambooAttachments;
import java.util.Optional;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;

/**
 * スキル操作の単一入口 (サーバー側)。
 * 変更後は必ず同期パケットを送る。
 */
public final class SkillHelper {

    private SkillHelper() {
    }

    public static Optional<SkillStorage> get(Player player) {
        return Optional.of(player.getData(BambooAttachments.SKILL_DATA.get()));
    }

    public static int getLevel(Player player, SkillType type) {
        return get(player).map(s -> s.getLevel(type)).orElse(0);
    }

    /** xp 加算。上昇時はメッセージ + 同期。 */
    public static boolean addXp(Player player, SkillType type, int amount) {
        boolean[] leveled = { false };
        get(player).ifPresent(s -> {
            if (s.addXp(type, amount)) {
                leveled[0] = true;
            }
        });
        if (leveled[0]) {
            if (!player.level().isClientSide()) {
                player.sendSystemMessage(
                        Component.translatable("message.bamboomod.skill.levelup",
                                Component.translatable(
                                        "skill.bamboomod." + type.getId() + ".name"),
                                getLevel(player, type)));
            }
            SkillEffects.applyPersistent(player);
            sync(player);
        }
        return leveled[0];
    }

    /** xp 加算 (小数、0.01精度)。上昇時はメッセージ + 同期。 */
    public static boolean addXpDouble(Player player, SkillType type, double amount) {
        boolean[] leveled = { false };
        get(player).ifPresent(s -> {
            if (s.addXpDouble(type, amount)) {
                leveled[0] = true;
            }
        });
        if (leveled[0]) {
            if (!player.level().isClientSide()) {
                player.sendSystemMessage(
                        Component.translatable("message.bamboomod.skill.levelup",
                                Component.translatable(
                                        "skill.bamboomod." + type.getId() + ".name"),
                                getLevel(player, type)));
            }
            SkillEffects.applyPersistent(player);
            sync(player);
        }
        return leveled[0];
    }

    public static void sync(Player player) {
        if (player instanceof ServerPlayer) {
            player.syncData(BambooAttachments.SKILL_DATA.get());
        }
    }

    public static void syncTo(ServerPlayer sp) {
        sync(sp);
    }
}
