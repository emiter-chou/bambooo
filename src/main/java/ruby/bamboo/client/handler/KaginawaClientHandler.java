package ruby.bamboo.client.handler;

import net.minecraft.client.Minecraft;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.network.ClientPacketDistributor;
import ruby.bamboo.BambooMod;
import ruby.bamboo.item.CommonKatana;
import ruby.bamboo.network.KaginawaInputPayload;

@EventBusSubscriber(modid = BambooMod.MOD_ID, value = Dist.CLIENT)
public final class KaginawaClientHandler {
    private static boolean lastReel;
    private static boolean lastJump;

    @SubscribeEvent
    public static void onClientTick(ClientTickEvent.Post event) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null || mc.getConnection() == null) {
            lastReel = false;
            lastJump = false;
            return;
        }
        boolean holding = mc.player.getMainHandItem().getItem() instanceof CommonKatana
                || mc.player.getOffhandItem().getItem() instanceof CommonKatana;
        boolean reel = holding && mc.options.keyShift.isDown();
        boolean jump = holding && mc.options.keyJump.isDown();
        if (reel != lastReel || jump != lastJump) {
            lastReel = reel;
            lastJump = jump;
            ClientPacketDistributor.sendToServer(new KaginawaInputPayload(reel, jump));
        }
    }

    private KaginawaClientHandler() {
    }
}
