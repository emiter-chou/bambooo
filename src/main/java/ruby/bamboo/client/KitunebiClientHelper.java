package ruby.bamboo.client;

import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import ruby.bamboo.BambooMod;
import ruby.bamboo.block.KitunebiBlock;
import ruby.bamboo.core.init.BambooBlocks;
import ruby.bamboo.core.init.BambooItems;

@EventBusSubscriber(modid = BambooMod.MOD_ID, value = Dist.CLIENT)
public final class KitunebiClientHelper {
    private static boolean lastHolding = false;

    private KitunebiClientHelper() {
    }

    public static boolean isHoldingKitunebi(Player player) {
        return player.getMainHandItem().is(BambooItems.KITUNEBI.get())
                || player.getOffhandItem().is(BambooItems.KITUNEBI.get());
    }

    public static void onAnimateTick(BlockState state, Level level, BlockPos pos) {
        Player player = Minecraft.getInstance().player;
        if (player == null) {
            return;
        }
        boolean visible = isHoldingKitunebi(player);
        if (visible != state.getValue(KitunebiBlock.VISIBLE)) {
            level.setBlock(pos, state.setValue(KitunebiBlock.VISIBLE, visible), 3);
        }
    }

    @SubscribeEvent
    public static void onClientTick(ClientTickEvent.Post event) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null || mc.level == null) {
            lastHolding = false;
            return;
        }
        boolean holding = isHoldingKitunebi(mc.player);
        if (holding != lastHolding) {
            lastHolding = holding;
            BlockPos center = mc.player.blockPosition();
            for (BlockPos p : BlockPos.betweenClosed(center.offset(-12, -12, -12), center.offset(12, 12, 12))) {
                BlockState s = mc.level.getBlockState(p);
                if (s.is(BambooBlocks.KITUNEBI.get()) && s.getValue(KitunebiBlock.VISIBLE) != holding) {
                    mc.level.setBlock(p.immutable(), s.setValue(KitunebiBlock.VISIBLE, holding), 3);
                }
            }
        }
    }
}
