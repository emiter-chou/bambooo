package ruby.bamboo.handler;

import ruby.bamboo.core.init.BambooVillagers;
import net.minecraft.world.entity.npc.villager.VillagerData;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.Containers;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.EntityDimensions;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.entity.npc.villager.Villager;
import net.minecraft.world.item.ItemStack;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.EntityEvent;
import net.neoforged.neoforge.event.entity.living.LivingEquipmentChangeEvent;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;
import ruby.bamboo.BambooMod;
import ruby.bamboo.core.init.BambooItems;

@EventBusSubscriber(modid = BambooMod.MOD_ID)
public final class MaidClothesHandler {
    private MaidClothesHandler() {
    }

    @SubscribeEvent
    public static void onMaidEquip(PlayerInteractEvent.EntityInteract event) {
        if (event.getLevel().isClientSide()) {
            return;
        }
        if (!(event.getTarget() instanceof Villager villager)) {
            return;
        }
        if (!(event.getEntity() instanceof ServerPlayer player)) {
            return;
        }
        if (!player.isShiftKeyDown()) {
            return;
        }
        ItemStack held = event.getItemStack();
        if (!held.is(BambooItems.MAID_CLOTHES.get())) {
            return;
        }

        ItemStack chest = villager.getItemBySlot(EquipmentSlot.CHEST);
        if (!chest.isEmpty() && !chest.is(BambooItems.MAID_CLOTHES.get())) {
            ItemStack back = chest.copy();
            if (!player.getInventory().add(back)) {
                Containers.dropItemStack(player.level(), player.getX(), player.getY(), player.getZ(), back);
            }
        }
        villager.setItemSlot(EquipmentSlot.CHEST, held.copyWithCount(1));
        villager.setDropChance(EquipmentSlot.CHEST, 0.0F);
        villager.refreshDimensions();
        if (player.level() instanceof ServerLevel sl) {
            sl.sendParticles(ParticleTypes.POOF, villager.getX(), villager.getY() + 1.0D, villager.getZ(),
                    24, 0.5D, 0.7D, 0.5D, 0.02D);
        }
        if (!player.getAbilities().instabuild) {
            held.shrink(1);
        }
        event.setCanceled(true);
        event.setCancellationResult(InteractionResult.SUCCESS);
    }

    public static void wearOnJob(Villager villager, VillagerData data) {
        if (!(villager.level() instanceof ServerLevel level)
                || data.profession().value() != BambooVillagers.ASOBININ.get()
                        && data.profession().value() != BambooVillagers.FISH_COLLECTOR.get()
                || villager.getItemBySlot(EquipmentSlot.CHEST).is(BambooItems.MAID_CLOTHES.get())) {
            return;
        }
        villager.setItemSlot(EquipmentSlot.CHEST, new ItemStack(BambooItems.MAID_CLOTHES.get()));
        villager.setDropChance(EquipmentSlot.CHEST, 0.0F);
        villager.refreshDimensions();
        level.sendParticles(ParticleTypes.POOF, villager.getX(), villager.getY() + 1.0D, villager.getZ(),
                24, 0.5D, 0.7D, 0.5D, 0.02D);
    }

    private static boolean isMaidSafe(Villager villager) {
        try {
            return villager.getItemBySlot(EquipmentSlot.CHEST).is(BambooItems.MAID_CLOTHES.get());
        } catch (RuntimeException e) {
            return false;
        }
    }

    @SubscribeEvent
    public static void onMaidSize(EntityEvent.Size event) {
        if (!(event.getEntity() instanceof Villager villager)) {
            return;
        }
        if (event.getPose() == Pose.SLEEPING || !isMaidSafe(villager)) {
            return;
        }
        boolean baby = villager.isBaby();
        event.setNewSize(EntityDimensions.fixed(baby ? 0.3F : 0.6F, baby ? 0.75F : 1.5F));
    }

    @SubscribeEvent
    public static void onMaidEquipmentChange(LivingEquipmentChangeEvent event) {
        if (event.getEntity() instanceof Villager villager && event.getSlot() == EquipmentSlot.CHEST) {
            villager.refreshDimensions();
        }
    }
}
