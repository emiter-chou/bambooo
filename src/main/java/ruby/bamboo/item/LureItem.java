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
 * ルアー (耐久制)。仕様書 §2: バイトパワー 2 / 4 / 6。
 */
public class LureItem extends Item {

    private final int bitePower;

    public LureItem(Item.Properties properties, int bitePower) {
        super(properties);
        this.bitePower = bitePower;
    }

    public int getBitePower() {
        return bitePower;
    }

    @Override
    public void appendHoverText(ItemStack stack, Item.TooltipContext context, TooltipDisplay display,
            Consumer<Component> tooltip, TooltipFlag flag) {
        tooltip.accept(Component.translatable("tooltip.bamboomod.bait_lure")
                .withStyle(ChatFormatting.DARK_GRAY));
        if (stack.isDamageableItem()) {
            int remaining = stack.getMaxDamage() - stack.getDamageValue();
            tooltip.accept(Component.translatable("tooltip.bamboomod.lure_durability", remaining, stack.getMaxDamage())
                    .withStyle(ChatFormatting.GRAY));
        }
    }
}
