package ruby.bamboo.item;

import java.util.function.Consumer;
import net.minecraft.world.item.component.TooltipDisplay;
import net.minecraft.world.item.Item;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;

import java.util.List;

/**
 * 釣りエサ (汎用・消耗)。仕様書 §2: バイトパワー 6。
 */
public class FishingBaitItem extends Item {

    public static final int BITE_POWER = 6;

    public FishingBaitItem(Item.Properties properties) {
        super(properties);
    }

    public int getBitePower() {
        return BITE_POWER;
    }

    @Override
    public void appendHoverText(ItemStack stack, Item.TooltipContext context, TooltipDisplay display,
            Consumer<Component> tooltip, TooltipFlag flag) {
        tooltip.accept(Component.translatable("tooltip.bamboomod.bait_consumable")
                .withStyle(ChatFormatting.DARK_GRAY));
    }
}
