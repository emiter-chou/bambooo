package ruby.bamboo.item;

import ruby.bamboo.client.handler.ClientFishingHandler;
import java.util.function.Consumer;
import net.minecraft.world.item.component.TooltipDisplay;
import net.minecraft.world.item.Item;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.ItemUseAnimation;
import net.minecraft.world.level.Level;
import ruby.bamboo.handler.FishingHandler;

/**
 * 竹竿。パワーゲージトグル方式 (右クリックでゲージ表示→再右クリックで決定)。
 * ミニゲーム中は仮想GUIで移動ロック。
 */
public class BambooRodItem extends Item {

    public static final int MAX_CHARGE_TICKS = 20;

    public BambooRodItem(Item.Properties properties) {
        super(properties);
    }

    @Override
    public ItemUseAnimation getUseAnimation(ItemStack stack) {
        return ItemUseAnimation.BOW;
    }

    @Override
    public int getUseDuration(ItemStack stack, LivingEntity user) {
        return 72000;
    }

    @Override
    public InteractionResult use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        // 餌チェックのみ（pendingは上書きで安全、GUIで封じられる）
        if (!level.isClientSide()) {
            if (!FishingHandler.hasBait(player)) {
                player.sendOverlayMessage(Component.translatable("message.bamboomod.fishing.no_bait").withStyle(ChatFormatting.GRAY));
                return InteractionResult.FAIL;
            }
            player.startUsingItem(hand);
            return InteractionResult.CONSUME;
        } else {
            if (!FishingHandler.hasBait(player)) {
                player.sendOverlayMessage(Component.translatable("message.bamboomod.fishing.no_bait").withStyle(ChatFormatting.GRAY));
                return InteractionResult.FAIL;
            }
            player.startUsingItem(hand);
            // 仮想 GUI を開く (DistExecutor でクライアントクラスロードを回避)
            ClientFishingHandler.openPowerGauge();
            return InteractionResult.SUCCESS;
        }
    }

    @Override
    public boolean releaseUsing(ItemStack stack, Level level, LivingEntity entity, int timeLeft) {
        return false;
        // パワーゲージ中は通常の弓の発射を行わない
    }

    @Override
    public void appendHoverText(ItemStack stack, Item.TooltipContext context, TooltipDisplay display,
            Consumer<Component> tooltip, TooltipFlag flag) {
        tooltip.accept(Component.translatable("tooltip.bamboomod.bamboo_rod.gauge_hint")
                .withStyle(ChatFormatting.AQUA));
    }
}
