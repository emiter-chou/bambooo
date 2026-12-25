package ruby.bamboo.item;

import java.util.function.Consumer;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ToolMaterial;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.TooltipDisplay;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.gameevent.GameEvent;
import ruby.bamboo.core.init.BambooBlocks;

public class PaddyFieldHoeItem extends Item {
    public PaddyFieldHoeItem(Item.Properties props) {
        super(props.hoe(ToolMaterial.DIAMOND, -3.0F, 0.0F).stacksTo(1));
    }

    @Override
    public InteractionResult useOn(UseOnContext context) {
        Level level = context.getLevel();
        BlockPos pos = context.getClickedPos();
        if (context.getClickedFace() != Direction.DOWN && level.isEmptyBlock(pos.above())) {
            BlockState state = level.getBlockState(pos);
            Block block = state.getBlock();
            boolean isTillable = block == Blocks.GRASS_BLOCK
                    || block == Blocks.DIRT
                    || block == Blocks.DIRT_PATH
                    || block == Blocks.COARSE_DIRT
                    || block == Blocks.ROOTED_DIRT
                    || block == Blocks.FARMLAND;
            if (isTillable) {
                Player player = context.getPlayer();
                level.playSound(player, pos, SoundEvents.HOE_TILL, SoundSource.BLOCKS, 1.0F, 1.0F);
                if (!level.isClientSide()) {
                    BlockState target = BambooBlocks.PADDY_FIELD.get().defaultBlockState();
                    level.setBlock(pos, target, 11);
                    level.gameEvent(GameEvent.BLOCK_CHANGE, pos, GameEvent.Context.of(player, target));
                    if (player != null) {
                        context.getItemInHand().hurtAndBreak(1, player, context.getHand().asEquipmentSlot());
                    }
                }
                return InteractionResult.SUCCESS;
            }
        }
        return InteractionResult.PASS;
    }

    @Override
    public void appendHoverText(ItemStack stack, Item.TooltipContext context, TooltipDisplay display,
            Consumer<Component> builder, TooltipFlag flag) {
        builder.accept(Component.translatable("tooltip.bamboomod.paddy_field_hoe").withStyle(ChatFormatting.AQUA));
        builder.accept(Component.translatable("tooltip.bamboomod.paddy_field.bucket").withStyle(ChatFormatting.AQUA));
    }
}
