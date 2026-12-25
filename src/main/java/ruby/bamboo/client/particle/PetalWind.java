package ruby.bamboo.client.particle;

import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import ruby.bamboo.BambooMod;

@EventBusSubscriber(modid = BambooMod.MOD_ID, value = Dist.CLIENT)
public final class PetalWind {
    private static double windX = 0.015D;
    private static double windZ = 0.008D;
    private static double angle;
    private static int gustTicks;

    public static double getWindX() {
        return windX;
    }

    public static double getWindZ() {
        return windZ;
    }

    public static boolean isGusting() {
        return gustTicks > 0;
    }

    @SubscribeEvent
    public static void onClientTick(ClientTickEvent.Post event) {
        angle += 0.005D;
        if (gustTicks > 0) {
            gustTicks--;
        } else if (Math.random() < 0.0015D) {
            gustTicks = 60 + (int) (Math.random() * 80);
        }
        double strength = gustTicks > 0 ? 0.065D : 0.015D;
        windX = Math.cos(angle) * strength;
        windZ = Math.sin(angle) * strength;
    }

    private PetalWind() {
    }
}
