package ruby.bamboo.item;

import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import ruby.bamboo.network.BambooNetwork;
import ruby.bamboo.network.FreeCellOpenPacket;

/**
 * フリーセル起動札 (テスト用)。
 * 右クリックでフリーセル画面を開く。ゲーム状態はクライアント側のみで持つ。
 */
public class FreeCellItem extends Item {

    public FreeCellItem(Item.Properties props) {
        super(props);
    }

    @Override
    public InteractionResult use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (!level.isClientSide() && player instanceof ServerPlayer sp) {
            BambooNetwork.send(sp, new FreeCellOpenPacket());
        }
        return InteractionResult.SUCCESS;
    }
}
