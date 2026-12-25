package ruby.bamboo.item;

import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.Level;
import ruby.bamboo.client.BambooClientScreens;

public class StatusBookItem extends Item {
    public StatusBookItem(Item.Properties properties) {
        super(properties.stacksTo(1));
    }

    @Override
    public InteractionResult use(Level level, Player player, InteractionHand hand) {
        if (level.isClientSide()) {
            BambooClientScreens.openSkillStatus();
        }
        return InteractionResult.SUCCESS;
    }
}
