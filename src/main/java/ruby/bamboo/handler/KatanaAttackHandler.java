package ruby.bamboo.handler;

import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.living.LivingDamageEvent;
import net.neoforged.neoforge.event.entity.living.LivingDeathEvent;
import ruby.bamboo.BambooMod;
import ruby.bamboo.core.init.BambooItems;
import ruby.bamboo.item.CommonKatana;

@EventBusSubscriber(modid = BambooMod.MOD_ID)
public final class KatanaAttackHandler {
    private KatanaAttackHandler() {
    }

    @SubscribeEvent
    public static void onKatanaDamage(LivingDamageEvent.Pre event) {
        if (!(event.getSource().getEntity() instanceof Player player)) {
            return;
        }
        if (!(player.getMainHandItem().getItem() instanceof CommonKatana)) {
            return;
        }
        LivingEntity target = event.getEntity();
        String path = BuiltInRegistries.ENTITY_TYPE.getKey(target.getType()).getPath();
        float dmg = event.getNewDamage() + 2.0F;
        switch (path) {
            case "spider", "cave_spider", "silverfish", "enderman", "creeper" -> dmg *= 1.4F;
            case "zombie", "skeleton", "husk", "stray" -> dmg *= 1.2F;
            default -> {
            }
        }
        event.setNewDamage(dmg);
    }

    @SubscribeEvent
    public static void onKatanaKill(LivingDeathEvent event) {
        if (!(event.getSource().getEntity() instanceof Player player)) {
            return;
        }
        if (!(player.level() instanceof ServerLevel sl)) {
            return;
        }
        if (!(player.getMainHandItem().getItem() instanceof CommonKatana)) {
            return;
        }
        if (sl.getRandom().nextFloat() >= 0.20F) {
            return;
        }
        ItemStack bonus = switch (sl.getRandom().nextInt(6)) {
            case 0 -> new ItemStack(Items.IRON_INGOT);
            case 1 -> new ItemStack(Items.EMERALD);
            case 2 -> new ItemStack(Items.ENDER_PEARL);
            case 3 -> new ItemStack(Items.GUNPOWDER);
            case 4 -> new ItemStack(Items.STRING);
            default -> new ItemStack(BambooItems.SAKURA_GEM.get());
        };
        event.getEntity().spawnAtLocation(sl, bonus);
    }
}
