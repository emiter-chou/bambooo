package ruby.bamboo.item;

import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import ruby.bamboo.client.handler.ClientDaifugoHandler;
import ruby.bamboo.daifugo.DaifugoManager;

/**
 * 大富豪札 (テスト用)。
 * 右クリックで参加受付中の部屋に参加、なければ作成 (再入場も兼ねる)。
 * 画面はサーバーからのスナップショットで開く。
 */
public class DaifugoItem extends Item {

    public DaifugoItem(Item.Properties props) {
        super(props);
    }

    @Override
    public InteractionResult use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (!level.isClientSide() && player instanceof ServerPlayer sp && sp.level().getServer() != null) {
            DaifugoManager.joinOrCreate(sp.level().getServer(), sp);
        } else if (level.isClientSide()) {
            // 再開指示 (ESC等で閉じた後の自動オープン抑止を解除する)
            ClientDaifugoHandler.expectOpen();
        }
        return InteractionResult.SUCCESS;
    }
}
