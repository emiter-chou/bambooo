package ruby.bamboo.item;

import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import ruby.bamboo.core.init.BambooDataComponents;
import ruby.bamboo.core.init.BambooItems;
import ruby.bamboo.gacha.GachaCapsule;
import ruby.bamboo.gacha.GachaRarity;
import ruby.bamboo.gacha.GachaTable;

public class GachaCapsuleItem extends Item {
    public GachaCapsuleItem(Item.Properties properties) {
        super(properties.stacksTo(16));
    }

    public static ItemStack create(GachaCapsule capsule) {
        ItemStack stack = new ItemStack(BambooItems.GACHA_CAPSULE.get());
        stack.set(BambooDataComponents.GACHA_CAPSULE_TYPE.get(), capsule.id);
        return stack;
    }

    public static GachaCapsule getCapsule(ItemStack stack) {
        String id = stack.get(BambooDataComponents.GACHA_CAPSULE_TYPE.get());
        return GachaCapsule.byId(id);
    }

    @Override
    public Component getName(ItemStack stack) {
        return super.getName(stack).copy().append(" (").append(getCapsule(stack).id).append(")");
    }

    @Override
    public InteractionResult use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (!level.isClientSide()) {
            GachaCapsule capsule = getCapsule(stack);
            GachaRarity rarity = capsule.rollContent(level.getRandom());
            ItemStack reward = GachaTable.rollReward(rarity, level.getRandom());
            if (!player.getInventory().add(reward)) {
                player.spawnAtLocation((net.minecraft.server.level.ServerLevel) level, reward);
            }
            player.sendOverlayMessage(Component.literal("[" + rarity.id.toUpperCase() + "] ").append(reward.getHoverName()));
            level.playSound(null, player.blockPosition(), SoundEvents.PLAYER_LEVELUP, SoundSource.PLAYERS, 0.7F, 1.3F);
            if (!player.getAbilities().instabuild) {
                stack.shrink(1);
            }
        }
        return InteractionResult.SUCCESS;
    }
}
