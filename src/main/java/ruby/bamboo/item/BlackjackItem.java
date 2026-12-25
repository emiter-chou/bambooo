package ruby.bamboo.item;

import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import ruby.bamboo.network.BambooNetwork;
import ruby.bamboo.network.BlackjackOpenPacket;

/**
 * ブラックジャック起動札 (テスト用)。
 * 右クリックでブラックジャック画面を開く。フリーはクライアントのみ、
 * ベットはサーバーでエメラルド=点を管理する。
 */
public class BlackjackItem extends Item {

    public BlackjackItem(Item.Properties props) {
        super(props);
    }

    @Override
    public InteractionResult use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (!level.isClientSide() && player instanceof ServerPlayer sp) {
            BambooNetwork.send(sp, new BlackjackOpenPacket());
        }
        return InteractionResult.SUCCESS;
    }
}
