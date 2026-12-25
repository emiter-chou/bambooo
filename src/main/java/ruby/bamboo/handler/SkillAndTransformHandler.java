package ruby.bamboo.handler;

import net.minecraft.resources.Identifier;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.Projectile;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.living.LivingDamageEvent;
import net.neoforged.neoforge.event.entity.living.LivingDeathEvent;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.event.level.block.BreakBlockEvent;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;
import ruby.bamboo.BambooMod;
import ruby.bamboo.core.init.BambooAttachments;
import ruby.bamboo.skill.SkillStorage;
import ruby.bamboo.skill.SkillType;
import ruby.bamboo.transform.TransformType;

@EventBusSubscriber(modid = BambooMod.MOD_ID)
public final class SkillAndTransformHandler {
    private static final Identifier SPEED_MOD_ID = Identifier.fromNamespaceAndPath(BambooMod.MOD_ID, "skill_speed");
    private static final Identifier LUCK_MOD_ID = Identifier.fromNamespaceAndPath(BambooMod.MOD_ID, "skill_luck");

    @SubscribeEvent
    public static void onBlockBreak(BreakBlockEvent event) {
        Player p = event.getPlayer();
        if (p == null || p.level().isClientSide()) {
            return;
        }
        SkillStorage storage = p.getData(BambooAttachments.SKILL_DATA.get());
        var state = event.getState();
        if (state.is(BlockTags.MINEABLE_WITH_AXE)) {
            storage.addXp(SkillType.AXE, 3);
        } else if (state.is(BlockTags.MINEABLE_WITH_SHOVEL)) {
            storage.addXp(SkillType.SHOVEL, 3);
        } else {
            storage.addXp(SkillType.PICKAXE, 2);
        }
    }

    @SubscribeEvent
    public static void onBreakSpeed(PlayerEvent.BreakSpeed event) {
        Player p = event.getEntity();
        SkillStorage storage = p.getData(BambooAttachments.SKILL_DATA.get());
        var state = event.getState();
        int lv = state.is(BlockTags.MINEABLE_WITH_AXE) ? storage.getLevel(SkillType.AXE)
                : state.is(BlockTags.MINEABLE_WITH_SHOVEL) ? storage.getLevel(SkillType.SHOVEL)
                : storage.getLevel(SkillType.PICKAXE);
        if (lv > 0) {
            event.setNewSpeed(event.getNewSpeed() * (1.0F + 0.08F * lv));
        }
    }

    @SubscribeEvent
    public static void onLivingDamage(LivingDamageEvent.Pre event) {
        if (event.getSource().getEntity() instanceof Player attacker && !attacker.level().isClientSide()) {
            SkillStorage storage = attacker.getData(BambooAttachments.SKILL_DATA.get());
            if (event.getSource().getDirectEntity() instanceof Projectile) {
                int shootLv = storage.getLevel(SkillType.SHOOTING);
                if (shootLv > 0) {
                    event.setNewDamage(event.getNewDamage() * (1.0F + 0.06F * shootLv));
                }
            } else {
                int swordLv = storage.getLevel(SkillType.SWORD);
                int anatomyLv = storage.getLevel(SkillType.ANATOMY);
                if (swordLv > 0 || anatomyLv > 0) {
                    event.setNewDamage(event.getNewDamage() * (1.0F + 0.05F * (swordLv + anatomyLv * 0.5F)));
                }
            }
        }
        if (event.getEntity() instanceof Player defender && !defender.level().isClientSide() && defender.isBlocking()) {
            int shieldLv = defender.getData(BambooAttachments.SKILL_DATA.get()).getLevel(SkillType.SHIELD);
            if (shieldLv > 0) {
                float reduction = Math.min(0.4F, 0.04F * shieldLv);
                event.setNewDamage(event.getNewDamage() * (1.0F - reduction));
            }
        }
    }

    @SubscribeEvent
    public static void onEntityDeath(LivingDeathEvent event) {
        if (event.getSource().getEntity() instanceof Player p && !p.level().isClientSide()) {
            SkillStorage storage = p.getData(BambooAttachments.SKILL_DATA.get());
            if (event.getSource().getDirectEntity() instanceof Projectile) {
                storage.addXp(SkillType.SHOOTING, 12);
            } else {
                storage.addXp(SkillType.SWORD, 10);
                storage.addXp(SkillType.ANATOMY, 4);
            }
        }
    }

    @SubscribeEvent
    public static void onPlayerTick(PlayerTickEvent.Post event) {
        Player p = event.getEntity();
        if (p.level().isClientSide() || p.tickCount % 40 != 0) {
            return;
        }
        SkillStorage storage = p.getData(BambooAttachments.SKILL_DATA.get());

        int speedLv = storage.getLevel(SkillType.SPEED);
        AttributeInstance speedAttr = p.getAttribute(Attributes.MOVEMENT_SPEED);
        if (speedAttr != null) {
            speedAttr.removeModifier(SPEED_MOD_ID);
            if (speedLv > 0) {
                speedAttr.addTransientModifier(new AttributeModifier(SPEED_MOD_ID, 0.02D * speedLv, AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL));
            }
        }
        int luckLv = storage.getLevel(SkillType.LUCK);
        AttributeInstance luckAttr = p.getAttribute(Attributes.LUCK);
        if (luckAttr != null) {
            luckAttr.removeModifier(LUCK_MOD_ID);
            if (luckLv > 0) {
                luckAttr.addTransientModifier(new AttributeModifier(LUCK_MOD_ID, 0.5D * luckLv, AttributeModifier.Operation.ADD_VALUE));
            }
        }
        int swimLv = storage.getLevel(SkillType.SWIM);
        if (swimLv > 0 && p.isInWater()) {
            p.addEffect(new MobEffectInstance(MobEffects.DOLPHINS_GRACE, 80, Math.min(2, swimLv / 4), true, false));
        }

        TransformType tf = p.getData(BambooAttachments.TRANSFORM_DATA.get()).getType();
        switch (tf) {
            case SQUID, DOLPHIN -> p.addEffect(new MobEffectInstance(MobEffects.WATER_BREATHING, 80, 0, true, false));
            case BAT -> {
                p.addEffect(new MobEffectInstance(MobEffects.NIGHT_VISION, 260, 0, true, false));
                p.addEffect(new MobEffectInstance(MobEffects.SLOW_FALLING, 80, 0, true, false));
            }
            case FOX -> p.addEffect(new MobEffectInstance(MobEffects.SPEED, 80, 0, true, false));
            default -> {
            }
        }
    }

    private SkillAndTransformHandler() {
    }
}
