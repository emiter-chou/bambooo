package ruby.bamboo.enchant;

import java.util.List;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.event.entity.living.LivingDropsEvent;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import ruby.bamboo.BambooMod;
import ruby.bamboo.item.NinjaBraceletItem;
import ruby.bamboo.handler.KatanaAttackHandler;

/**
 * 追い剥ぎ (pickpocket) ハンドラ。
 * 腕輪の pickpocket lv*10% でドロップ再抽選。
 */
@EventBusSubscriber(modid = BambooMod.MOD_ID)
public class PickpocketHandler {

    @SubscribeEvent
    public static void onLivingDrops(LivingDropsEvent event) {
        LivingEntity target = event.getEntity();
        if (!(target.level() instanceof ServerLevel serverLevel)) return;
        // killerはdamage sourceから取るが、ここでは攻撃者を event.getSource().getEntity() で取得
        var src = event.getSource().getEntity();
        if (!(src instanceof Player player)) return;

        int lv = 0;
        for (ItemStack s : player.getInventory().getNonEquipmentItems()) {
            if (!s.isEmpty() && s.getItem() instanceof NinjaBraceletItem) {
                int cur = NinjaBraceletItem.getEnchantLv(s, "pickpocket");
                if (cur > lv) lv = cur;
            }
        }
        for (ItemStack s : List.of(player.getOffhandItem())) {
            if (!s.isEmpty() && s.getItem() instanceof NinjaBraceletItem) {
                int cur = NinjaBraceletItem.getEnchantLv(s, "pickpocket");
                if (cur > lv) lv = cur;
            }
        }
        if (lv <= 0) return;
        float chance = lv * 0.1F;
        if (serverLevel.getRandom().nextFloat() >= chance) return;

        // 刀のドロップ表を流用: 対象EntityTypeのkatanaテーブルから1件抽選
        ItemStack extra = KatanaAttackHandler.rollDrop(serverLevel, target, event.getSource());
        if (extra != null && !extra.isEmpty()) {
            // ドロップ追加: event.getDrops() に EntityItem を追加
            var entityItem = new ItemEntity(serverLevel, target.getX(), target.getY(), target.getZ(), extra.copy());
            entityItem.setDefaultPickUpDelay();
            event.getDrops().add(entityItem);
        }
    }
}
