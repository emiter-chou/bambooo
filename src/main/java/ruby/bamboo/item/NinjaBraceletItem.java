package ruby.bamboo.item;

import ruby.bamboo.BambooMod;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.enchantment.ItemEnchantments;
import net.minecraft.core.component.DataComponents;
import java.util.function.Consumer;
import net.minecraft.world.item.component.TooltipDisplay;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.component.ItemAttributeModifiers;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.stats.Stats;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;
import ruby.bamboo.entity.ShurikenEntity;

import java.util.List;

/**
 * 手裏剣腕輪 (sakura NinjaBracelet の 1.20.1 移植)。
 * 即射+クール20tick、弾はインベントリの Shuriken を検索。
 */
public class NinjaBraceletItem extends Item {

    public static final float VELOCITY_BASE = 1.25F;
    public static final float INACCURACY_BASE = 1.75F;

    public NinjaBraceletItem(Properties properties) {
        super(properties);
    }

    @Override
    public InteractionResult use(Level level, Player player, InteractionHand hand) {
        ItemStack bracelet = player.getItemInHand(hand);
        ItemStack shurikenStack = findShuriken(player);
        if (shurikenStack.isEmpty()) {
            return InteractionResult.FAIL;
        }
        level.playSound(null, player.getX(), player.getY(), player.getZ(), SoundEvents.SNOWBALL_THROW, SoundSource.PLAYERS, 0.5F, 0.4F / (player.getRandom().nextFloat() * 0.4F + 0.8F));

        if (!level.isClientSide()) {
            ShurikenEntity entity = new ShurikenEntity(level, player);
            // エンチャント適用
            applyEnchantments(entity, bracelet, shurikenStack);
            // snipe補正
            float velocity = VELOCITY_BASE;
            float inaccuracy = INACCURACY_BASE;
            if (hasEnchant(bracelet, "snipe_throw")) {
                velocity *= 1.1F;
                inaccuracy *= 0.5F;
            }
            entity.setItemStack(shurikenStack.copyWithCount(1));
            entity.shootFromRotation(player, player.getXRot(), player.getYRot(), 0, velocity, inaccuracy);
            level.addFreshEntity(entity);

            player.getCooldowns().addCooldown(new ItemStack(this), getThrowingDelay(bracelet));

            if (!player.getAbilities().instabuild) {
                if (!entity.isNoPickup()) {
                    shurikenStack.shrink(1);
                }
                if (!isUnbreaking(bracelet, level.getRandom())) {
                    bracelet.hurtAndBreak(1, player, hand);
                }
            }
        }
        player.awardStat(Stats.ITEM_USED.get(this));
        return InteractionResult.SUCCESS;
    }

    @Override
    public boolean onLeftClickEntity(ItemStack stack, Player player, Entity entity) {
        if (entity instanceof LivingEntity le) {
            le.knockback(1.0D, Mth.sin(player.getYRot() * ((float) Math.PI / 180F)), -Mth.cos(player.getYRot() * ((float) Math.PI / 180F)), player.damageSources().playerAttack(player), 0.0F);
        }
        return true;
    }

    private ItemStack findShuriken(Player player) {
        for (ItemStack s : player.getInventory().getNonEquipmentItems()) {
            if (!s.isEmpty() && s.getItem() instanceof ShurikenItem) return s;
        }
        for (ItemStack s : List.of(player.getOffhandItem())) {
            if (!s.isEmpty() && s.getItem() instanceof ShurikenItem) return s;
        }
        return ItemStack.EMPTY;
    }

    // ===== Enchant helpers =====

    /** 附魔是資料檔，這裡直接從物品元件找，提示文字不需要世界也能算。 */
    public static int getEnchantLv(ItemStack stack, String id) {
        Identifier key = Identifier.fromNamespaceAndPath(BambooMod.MOD_ID, id);
        for (var entry : stack.getOrDefault(DataComponents.ENCHANTMENTS, ItemEnchantments.EMPTY).entrySet()) {
            if (entry.getKey().is(key)) {
                return entry.getIntValue();
            }
        }
        return 0;
    }

    public boolean hasEnchant(ItemStack stack, String id) {
        return getEnchantLv(stack, id) > 0;
    }

    public float getThrowingDamage(ItemStack bracelet) {
        int lv = getEnchantLv(bracelet, "power_throw");
        // 10%/lv -> +0.5/lv (旧式踏襲、stone2.0でlv5なら4.5)
        return lv * 0.5F;
    }

    public int getThrowingDelay(ItemStack bracelet) {
        int lv = getEnchantLv(bracelet, "quick_throw");
        int cool = 20 - lv * 2;
        return Math.max(5, cool);
    }

    public float getEconomyRate(ItemStack stack) {
        int lv = getEnchantLv(stack, "economy_bracelet");
        return lv * 0.1F;
    }

    boolean isUnbreaking(ItemStack stack, RandomSource random) {
        int lv = getEnchantLv(stack, "unbreaking_bracelet");
        return random.nextFloat() < lv * 0.25F;
    }

    void applyEnchantments(ShurikenEntity entity, ItemStack bracelet, ItemStack shurikenStack) {
        // power
        float dmg = getThrowingDamage(bracelet);
        entity.setBaseDamage(dmg);

        // crit
        int critLv = getEnchantLv(bracelet, "critical_throw");
        if (critLv > 0) {
            float crit = critLv * 0.1F;
            if (entity.level().getRandom().nextFloat() < crit) {
                entity.setCritArrow(true);
            }
        }

        // poison
        int poisonLv = getEnchantLv(bracelet, "poison_throw");
        if (poisonLv > 0) {
            boolean isVenom = poisonLv >= 3;
            int amp = isVenom ? 1 : 0;
            int duration = isVenom ? 15 * 20 : 10 * 20;
            // ランダム選択: POISON or WITHER + WEAKNESS/SLOWNESS/GLOWING
            if (isVenom && entity.level().getRandom().nextBoolean()) {
                entity.addEffect(new MobEffectInstance(MobEffects.WITHER, duration, amp));
            } else {
                // lv1-2はPOISON、lv3はWITHER(50%)
                if (isVenom) {
                    entity.addEffect(new MobEffectInstance(MobEffects.WITHER, duration, amp));
                } else {
                    entity.addEffect(new MobEffectInstance(MobEffects.POISON, duration, 0));
                }
            }
            // 追加デバフ 30%程度
            if (entity.level().getRandom().nextFloat() < 0.3F) {
                MobEffectInstance[] extra = new MobEffectInstance[]{
                        new MobEffectInstance(MobEffects.WEAKNESS, 10 * 20, 0),
                        new MobEffectInstance(MobEffects.SLOWNESS, 10 * 20, 0),
                        new MobEffectInstance(MobEffects.GLOWING, 10 * 20, 0)
                };
                entity.addEffect(extra[entity.level().getRandom().nextInt(extra.length)]);
            }
        }

        // flame
        if (hasEnchant(bracelet, "flame_throw")) {
            entity.igniteForSeconds(100);
        }

        // infinity
        if (hasEnchant(bracelet, "infinity_throw")) {
            if (shurikenStack.getItem() instanceof ShurikenItem shuriken) {
                entity.setInfinity(shuriken.getTier());
                entity.setNonPickup();
            }
        } else if (entity.level().getRandom().nextFloat() < getEconomyRate(bracelet)) {
            // economy (infinityが無い場合のみ)
            entity.setNonPickup();
        }

        // snipe
        int snipeLv = getEnchantLv(bracelet, "snipe_throw");
        if (snipeLv > 0) {
            entity.setSnipeLevel(snipeLv);
        }

        // double / triple
        if (hasEnchant(bracelet, "double_throw")) {
            entity.setMultiThrow(1);
        } else if (hasEnchant(bracelet, "triple_throw")) {
            entity.setMultiThrow(2);
        }
    }

    @Override
    public void appendHoverText(ItemStack stack, Item.TooltipContext context, TooltipDisplay display,
            Consumer<Component> tooltip, TooltipFlag flag) {
        float dmg = getThrowingDamage(stack);
        int delay = getThrowingDelay(stack);
        int eco = (int) (getEconomyRate(stack) * 100);
        if (dmg > 0) {
            tooltip.accept(Component.translatable("attribute.modifier.equals.0", ItemAttributeModifiers.ATTRIBUTE_MODIFIER_FORMAT.format(dmg), Component.translatable("tooltip.bamboomod.throwing_damage")).withStyle(ChatFormatting.DARK_GREEN));
        }
        tooltip.accept(Component.translatable("attribute.modifier.equals.0", ItemAttributeModifiers.ATTRIBUTE_MODIFIER_FORMAT.format(delay), Component.translatable("tooltip.bamboomod.throwing_delay")).withStyle(ChatFormatting.DARK_GREEN));
        if (eco > 0) {
            tooltip.accept(Component.translatable("attribute.modifier.equals.0", ItemAttributeModifiers.ATTRIBUTE_MODIFIER_FORMAT.format(eco), Component.translatable("tooltip.bamboomod.throwing_save")).withStyle(ChatFormatting.DARK_GREEN));
        }
        tooltip.accept(Component.translatable("tooltip.bamboomod.flash_jump").withStyle(ChatFormatting.AQUA));
    }
}
