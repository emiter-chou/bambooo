package ruby.bamboo.handler;

import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.Containers;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;
import ruby.bamboo.BambooMod;
import ruby.bamboo.core.init.BambooBlocks;
import ruby.bamboo.entity.FireflyEntity;

@EventBusSubscriber(modid = BambooMod.MOD_ID)
public final class FireflyHandler {
    private FireflyHandler() {
    }

    @SubscribeEvent
    public static void onCaptureFirefly(PlayerInteractEvent.EntityInteract event) {
        if (event.getLevel().isClientSide()) {
            return;
        }
        if (!(event.getTarget() instanceof FireflyEntity firefly)) {
            return;
        }
        if (!(event.getEntity() instanceof ServerPlayer player)) {
            return;
        }
        ItemStack held = event.getItemStack();
        if (!held.is(Items.GLASS_BOTTLE)) {
            return;
        }
        if (!player.getAbilities().instabuild) {
            held.shrink(1);
        }
        ItemStack bottle = new ItemStack(BambooBlocks.FIREFLY_BOTTLE.get());
        if (!player.getInventory().add(bottle)) {
            Containers.dropItemStack(player.level(), player.getX(), player.getY(), player.getZ(), bottle);
        }
        firefly.discard();
        event.setCanceled(true);
        event.setCancellationResult(InteractionResult.SUCCESS);
    }
}
