package ruby.bamboo.handler;

import ruby.bamboo.core.init.BambooItems;
import net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent;
import net.minecraft.world.entity.projectile.arrow.AbstractArrow;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.world.entity.Entity;
import net.neoforged.neoforge.event.entity.player.AttackEntityEvent;
import java.util.List;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.storage.loot.LootParams;
import net.minecraft.world.level.storage.loot.LootTable;
import net.minecraft.world.level.storage.loot.parameters.LootContextParamSets;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.living.LivingDropsEvent;
import ruby.bamboo.BambooMod;
import ruby.bamboo.item.CommonKatana;

@EventBusSubscriber(modid = BambooMod.MOD_ID)
public final class KatanaAttackHandler {
    private KatanaAttackHandler() {
    }

    /** 取代原版的揮砍（沒有橫掃、暴擊與蓄力），改用刀自己的固定傷害。 */
    @SubscribeEvent
    public static void onAttackEntity(AttackEntityEvent event) {
        Player player = event.getEntity();
        if (player.getMainHandItem().getItem() instanceof CommonKatana && event.getTarget() instanceof LivingEntity target) {
            event.setCanceled(true);
            if (player.level() instanceof ServerLevel level) {
                target.hurtServer(level, player.damageSources().playerAttack(player), CommonKatana.getAttackDamage(target));
            }
        }
    }

    /** 剛甩出鉤子的瞬間可以反擊：彈回飛來的箭，近身攻擊則還給對方。 */
    @SubscribeEvent
    public static void onCounter(LivingIncomingDamageEvent event) {
        if (!(event.getEntity() instanceof Player player) || !(player.level() instanceof ServerLevel level)
                || player.getCooldowns().getCooldownPercent(new ItemStack(BambooItems.COMMON_KATANA.get()), 0.0F) <= 0.9F) {
            return;
        }
        DamageSource source = event.getSource();
        Entity direct = source.getDirectEntity();
        if (direct == null) {
            return;
        }
        if (source.is(DamageTypeTags.IS_PROJECTILE)) {
            event.setCanceled(true);
            if (direct instanceof AbstractArrow arrow) {
                arrow.setOwner(player);
                arrow.pickup = AbstractArrow.Pickup.ALLOWED;
            }
            direct.setDeltaMovement(direct.getDeltaMovement().scale(10.0D));
            return;
        }
        if (source.getEntity() instanceof LivingEntity attacker
                && (source.getMsgId().equals("player") || source.getMsgId().equals("mob"))) {
            event.setCanceled(true);
            attacker.setInvulnerableTime(0);
            DamageSource magic = level.damageSources().magic();
            if (attacker.hurtServer(level, magic, event.getAmount())) {
                attacker.knockback(0.5D, player.getX() - attacker.getX(), player.getZ() - attacker.getZ(), magic, event.getAmount());
                attacker.setInvulnerableTime(0);
            }
        }
    }

    /** 只有玩家親手用刀擊倒才算；手持刀時用投擲物擊倒不算。 */
    @SubscribeEvent
    public static void onKatanaDrops(LivingDropsEvent event) {
        LivingEntity target = event.getEntity();
        if (!(event.getSource().getDirectEntity() instanceof Player player) || !(target.level() instanceof ServerLevel level)
                || !(player.getMainHandItem().getItem() instanceof CommonKatana)) {
            return;
        }
        ItemStack bonus = rollDrop(level, target, event.getSource());
        if (!bonus.isEmpty()) {
            ItemEntity drop = new ItemEntity(level, target.getX(), target.getY(), target.getZ(), bonus);
            drop.setDefaultPickUpDelay();
            event.getDrops().add(drop);
        }
    }

    /** 抽選 {@code loot_table/katana/<命名空間>/<生物>.json}；沒有對應表的生物不會掉東西。 */
    public static ItemStack rollDrop(ServerLevel level, LivingEntity target, DamageSource source) {
        Identifier type = BuiltInRegistries.ENTITY_TYPE.getKey(target.getType());
        LootTable table = level.getServer().reloadableRegistries().getLootTable(ResourceKey.create(Registries.LOOT_TABLE,
                Identifier.fromNamespaceAndPath(BambooMod.MOD_ID, "katana/" + type.getNamespace() + "/" + type.getPath())));
        LootParams params = new LootParams.Builder(level)
                .withParameter(LootContextParams.THIS_ENTITY, target)
                .withParameter(LootContextParams.ORIGIN, target.position())
                .withParameter(LootContextParams.DAMAGE_SOURCE, source)
                .withOptionalParameter(LootContextParams.ATTACKING_ENTITY, source.getEntity())
                .withOptionalParameter(LootContextParams.DIRECT_ATTACKING_ENTITY, source.getDirectEntity())
                .create(LootContextParamSets.ENTITY);
        List<ItemStack> items = table.getRandomItems(params);
        return items.isEmpty() ? ItemStack.EMPTY : items.getFirst();
    }
}
