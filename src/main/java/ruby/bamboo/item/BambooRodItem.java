package ruby.bamboo.item;

import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import ruby.bamboo.core.init.BambooItems;
import ruby.bamboo.entity.FishingBobberEntity;

public class BambooRodItem extends Item {
    private static final Map<UUID, FishingBobberEntity> ACTIVE = new ConcurrentHashMap<>();

    public BambooRodItem(Item.Properties properties) {
        super(properties.durability(64));
    }

    @Override
    public InteractionResult use(Level level, Player player, InteractionHand hand) {
        ItemStack rod = player.getItemInHand(hand);
        if (!level.isClientSide()) {
            FishingBobberEntity existing = ACTIVE.remove(player.getUUID());
            if (existing != null && !existing.isRemoved()) {
                existing.reelIn(player);
                rod.hurtAndBreak(1, player, hand.asEquipmentSlot());
                level.playSound(null, player.blockPosition(), SoundEvents.FISHING_BOBBER_RETRIEVE, SoundSource.PLAYERS, 0.8F, 1.0F);
            } else {
                int bonus = 0;
                for (int i = 0; i < player.getInventory().getContainerSize(); i++) {
                    ItemStack s = player.getInventory().getItem(i);
                    if (s.getItem() instanceof LureItem lure) {
                        bonus = Math.max(bonus, lure.getPower());
                    } else if (s.is(BambooItems.FISHING_BAIT.get())) {
                        bonus = Math.max(bonus, 3);
                    }
                }
                FishingBobberEntity bobber = new FishingBobberEntity(level, player, bonus);
                level.addFreshEntity(bobber);
                ACTIVE.put(player.getUUID(), bobber);
                level.playSound(null, player.blockPosition(), SoundEvents.FISHING_BOBBER_THROW, SoundSource.PLAYERS, 0.8F, 1.0F);
            }
        }
        return InteractionResult.SUCCESS;
    }
}
