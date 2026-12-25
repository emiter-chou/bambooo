package ruby.bamboo.handler;

import net.minecraft.world.Container;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.entity.item.ItemEntity;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import ruby.bamboo.BambooMod;
import ruby.bamboo.item.Sack;

/** 把裝著東西的麻袋放進合成格，會倒出裡面的東西，拿回空袋。 */
@EventBusSubscriber(modid = BambooMod.MOD_ID)
public final class SackReleaseHandler {
    private SackReleaseHandler() {
    }

    @SubscribeEvent
    public static void onItemCrafted(PlayerEvent.ItemCraftedEvent event) {
        Player player = event.getEntity();
        if (player.level().isClientSide()) {
            return;
        }
        Container grid = event.getInventory();
        for (int i = 0; i < grid.getContainerSize(); i++) {
            ItemStack stack = grid.getItem(i);
            if (stack.getItem() instanceof Sack && Sack.hasContent(stack)) {
                release(player, stack);
            }
        }
    }

    private static void release(Player player, ItemStack sack) {
        Item content = Sack.findItem(Sack.getContentId(sack));
        int count = Sack.getCount(sack);
        Sack.setCount(sack, 0);
        while (content != null && count > 0) {
            int n = Math.min(count, content.getDefaultMaxStackSize());
            player.level().addFreshEntity(new ItemEntity(player.level(), player.getX(), player.getY() + 0.5D, player.getZ(),
                    new ItemStack(content, n)));
            count -= n;
        }
    }
}
