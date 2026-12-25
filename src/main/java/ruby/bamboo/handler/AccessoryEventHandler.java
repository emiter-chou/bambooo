package ruby.bamboo.handler;

import net.minecraft.core.BlockPos;
import net.minecraft.tags.FluidTags;
import net.minecraft.world.entity.ExperienceOrb;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;
import ruby.bamboo.BambooMod;
import ruby.bamboo.core.init.BambooItems;

@EventBusSubscriber(modid = BambooMod.MOD_ID)
public final class AccessoryEventHandler {
    private static boolean hasItem(Player player, Item item) {
        var inv = player.getInventory();
        for (int i = 0; i < inv.getContainerSize(); i++) {
            ItemStack s = inv.getItem(i);
            if (s.is(item)) {
                return true;
            }
        }
        return false;
    }

    @SubscribeEvent
    public static void onPlayerTick(PlayerTickEvent.Post event) {
        Player player = event.getEntity();
        if (player.isSpectator()) {
            return;
        }

        if (hasItem(player, BambooItems.ITEM_MAGNET.get()) && !player.level().isClientSide()) {
            AABB range = player.getBoundingBox().inflate(5.0D);
            Vec3 target = player.position().add(0.0D, 0.5D, 0.0D);
            for (ItemEntity item : player.level().getEntitiesOfClass(ItemEntity.class, range)) {
                if (!item.hasPickUpDelay()) {
                    Vec3 pull = target.subtract(item.position()).normalize().scale(0.18D);
                    item.setDeltaMovement(item.getDeltaMovement().add(pull));
                }
            }
            for (ExperienceOrb orb : player.level().getEntitiesOfClass(ExperienceOrb.class, range)) {
                Vec3 pull = target.subtract(orb.position()).normalize().scale(0.18D);
                orb.setDeltaMovement(orb.getDeltaMovement().add(pull));
            }
        }

        if (hasItem(player, BambooItems.CLIMBING_CLAW.get()) && player.horizontalCollision) {
            Vec3 v = player.getDeltaMovement();
            double ny = player.isShiftKeyDown() ? 0.0D : 0.2D;
            player.setDeltaMovement(v.x, Math.max(v.y, ny), v.z);
            player.fallDistance = 0.0F;
        }

        if (hasItem(player, BambooItems.WATER_WALKER.get()) && !player.isShiftKeyDown()) {
            BlockPos below = BlockPos.containing(player.getX(), player.getY() - 0.1D, player.getZ());
            if (player.level().getFluidState(below).is(FluidTags.WATER) && player.getDeltaMovement().y < 0.0D) {
                Vec3 v = player.getDeltaMovement();
                player.setDeltaMovement(v.x, 0.0D, v.z);
                player.setOnGround(true);
            }
        }
    }

    private AccessoryEventHandler() {
    }
}
