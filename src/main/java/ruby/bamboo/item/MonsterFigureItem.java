package ruby.bamboo.item;

import java.util.function.Consumer;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.TooltipDisplay;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import ruby.bamboo.core.init.BambooDataComponents;
import ruby.bamboo.core.init.BambooEntities;
import ruby.bamboo.entity.FigureEntity;

public class MonsterFigureItem extends Item {
    public MonsterFigureItem(Item.Properties properties) {
        super(properties.stacksTo(1));
    }

    @Override
    public InteractionResult useOn(UseOnContext context) {
        Level level = context.getLevel();
        if (!level.isClientSide()) {
            BlockPos pos = context.getClickedPos().relative(context.getClickedFace());
            FigureEntity fig = new FigureEntity(BambooEntities.FIGURE.get(), level);
            fig.setPos(pos.getX() + 0.5D, pos.getY(), pos.getZ() + 0.5D);
            fig.setStoredEntityId(context.getItemInHand().getOrDefault(BambooDataComponents.FIGURE_ENTITY_ID.get(), "minecraft:pig"));
            fig.setFigureYaw(context.getPlayer() != null ? (context.getPlayer().getYRot() + 180.0F) % 360.0F : 0.0F);
            level.addFreshEntity(fig);
            if (context.getPlayer() == null || !context.getPlayer().getAbilities().instabuild) {
                context.getItemInHand().shrink(1);
            }
        }
        return InteractionResult.SUCCESS;
    }

    @Override
    public void appendHoverText(ItemStack stack, Item.TooltipContext context, TooltipDisplay display,
            Consumer<Component> builder, TooltipFlag flag) {
        String id = stack.get(BambooDataComponents.FIGURE_ENTITY_ID.get());
        if (id != null) {
            builder.accept(Component.literal(id).withStyle(ChatFormatting.GOLD));
        }
    }
}
