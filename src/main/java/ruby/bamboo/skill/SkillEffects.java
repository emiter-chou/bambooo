package ruby.bamboo.skill;

import net.minecraft.core.Holder;
import net.neoforged.neoforge.common.NeoForgeMod;
import net.minecraft.resources.Identifier;

import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;

/**
 * 属性系スキルの適用 (feat-spec-skill §3)。
 * 速度: MOVEMENT_SPEED +1%/Lv、泳速: SWIM_SPEED +3%/Lv (要 EntityType 登録)、
 * 盾: 構え中のみ +5%/Lv (減速デバフの相対軽減)。
 */
public final class SkillEffects {

    public static final Identifier SPEED_UUID = Identifier.fromNamespaceAndPath("bamboomod", "speed_uuid");
    public static final Identifier SWIM_UUID = Identifier.fromNamespaceAndPath("bamboomod", "swim_uuid");
    public static final Identifier SHIELD_UUID = Identifier.fromNamespaceAndPath("bamboomod", "shield_uuid");

    private SkillEffects() {
    }

    public static void refreshModifier(Player player, Holder<Attribute> attr, Identifier uuid, String name, double amount,
            AttributeModifier.Operation op) {
        AttributeInstance inst = player.getAttribute(attr);
        if (inst == null) {
            return;
        }
        AttributeModifier existing = inst.getModifier(uuid);
        if (amount <= 0.0D) {
            if (existing != null) {
                inst.removeModifier(uuid);
            }
            return;
        }
        if (existing == null || Double.compare(existing.amount(), amount) != 0
                || existing.operation() != op) {
            inst.removeModifier(uuid);
            inst.addTransientModifier(new AttributeModifier(uuid, amount, op));
        }
    }

    /** 常時系 (速度・泳速) を掛け直す。ログイン・転送・リスポーン・上昇時に呼ぶ。 */
    public static void applyPersistent(Player player) {
        int speedLv = SkillHelper.getLevel(player, SkillType.SPEED);
        refreshModifier(player, Attributes.MOVEMENT_SPEED, SPEED_UUID, "bamboomod:speed_skill",
                0.01D * speedLv, AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL);
        int swimLv = SkillHelper.getLevel(player, SkillType.SWIM);
        refreshModifier(player, NeoForgeMod.SWIM_SPEED, SWIM_UUID, "bamboomod:swim_skill",
                0.03D * swimLv, AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL);
    }

    /** 盾構え中のみ呼ぶ。非構え時は除去する。 */
    public static void applyShield(Player player, boolean blocking) {
        if (!blocking) {
            refreshModifier(player, Attributes.MOVEMENT_SPEED, SHIELD_UUID, "bamboomod:shield_skill",
                    0.0D, AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL);
            return;
        }
        int lv = SkillHelper.getLevel(player, SkillType.SHIELD);
        refreshModifier(player, Attributes.MOVEMENT_SPEED, SHIELD_UUID, "bamboomod:shield_skill",
                0.05D * lv, AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL);
    }
}
