package ruby.bamboo.item;

import ruby.bamboo.network.BambooNetwork;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import ruby.bamboo.network.SkillStatusOpenPacket;
import ruby.bamboo.skill.SkillHelper;

/**
 * ステータス本 (feat-spec-skill §5)。
 * 初スキル取得時に1冊配布 + 常時クラフト可。
 * GUI完成まではチャットに一覧表示する。
 */
public class StatusBookItem extends Item {

    public StatusBookItem(Properties props) {
        super(props);
    }

    @Override
    public InteractionResult use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (!level.isClientSide() && player instanceof ServerPlayer sp) {
            SkillHelper.syncTo(sp);
            BambooNetwork.send(sp, new SkillStatusOpenPacket());
        }
        return InteractionResult.SUCCESS;
    }
}
