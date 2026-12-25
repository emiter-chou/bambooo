package ruby.bamboo.handler;

import net.minecraft.core.BlockPos;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.Containers;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.level.block.BreakBlockEvent;
import ruby.bamboo.BambooMod;
import ruby.bamboo.block.MiniatureBlock;
import ruby.bamboo.block.entity.MiniatureBlockEntity;
import ruby.bamboo.core.init.BambooBlocks;

@EventBusSubscriber(modid = BambooMod.MOD_ID)
public final class MiniatureEventHandler {
    private MiniatureEventHandler() {
    }

    @SubscribeEvent
    public static void onBreakMiniature(BreakBlockEvent event) {
        if (!event.getState().is(BambooBlocks.MINIATURE.get())) {
            return;
        }
        if (!(event.getLevel() instanceof Level level)) {
            return;
        }
        BlockPos pos = event.getPos();
        if (!(level.getBlockEntity(pos) instanceof MiniatureBlockEntity be) || be.isEmpty()) {
            return;
        }
        // Protect non-empty miniature outer frame; break inner cell instead
        event.setCanceled(true);
        event.setNotifyClient(true);
        if (level.isClientSide()) {
            return;
        }
        Player player = event.getPlayer();
        BlockHitResult hit = MiniatureBlock.raycastForPlayer(player, level);
        if (hit == null || !hit.getBlockPos().equals(pos)) {
            return;
        }
        int size = be.getSize();
        BlockPos target = MiniatureBlock.calcHitPos(pos, hit.getLocation(), hit.getDirection().getOpposite(), size);
        BlockState inner = be.getCell(target);
        if (inner.isAir()) {
            BlockPos alt = MiniatureBlock.calcHitPos(pos, hit.getLocation(), hit.getDirection(), size);
            if (!be.getCell(alt).isAir()) {
                target = alt;
                inner = be.getCell(alt);
            } else {
                return;
            }
        }
        be.setCell(target, Blocks.AIR.defaultBlockState());
        level.playSound(null, pos, SoundEvents.ITEM_BREAK.value(), SoundSource.BLOCKS, 0.7F, 1.2F);
        if (!player.getAbilities().instabuild) {
            Item item = inner.getBlock().asItem();
            if (item != Items.AIR) {
                Containers.dropItemStack(level, pos.getX() + 0.5D, pos.getY() + 0.5D, pos.getZ() + 0.5D, new ItemStack(item));
            }
        }
        if (be.isEmpty()) {
            level.setBlock(pos, event.getState().setValue(MiniatureBlock.ENABLED, false), 3);
        }
    }
}
