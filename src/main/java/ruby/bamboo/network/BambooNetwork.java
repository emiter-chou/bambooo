package ruby.bamboo.network;

import net.minecraft.server.level.ServerPlayer;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;
import net.neoforged.neoforge.network.registration.PayloadRegistrar;
import ruby.bamboo.BambooMod;
import ruby.bamboo.core.init.BambooAttachments;
import ruby.bamboo.core.wish.WishManager;
import ruby.bamboo.transform.TransformType;

@EventBusSubscriber(modid = BambooMod.MOD_ID)
public final class BambooNetwork {
    @SubscribeEvent
    public static void registerPayloads(RegisterPayloadHandlersEvent event) {
        PayloadRegistrar registrar = event.registrar("1");
        registrar.playToServer(
                KaginawaInputPayload.TYPE,
                KaginawaInputPayload.STREAM_CODEC,
                (payload, ctx) -> KaginawaStateManager.set(ctx.player().getUUID(), payload.reelIn(), payload.jump()));
        registrar.playToServer(
                WishRequestPayload.TYPE,
                WishRequestPayload.STREAM_CODEC,
                (payload, ctx) -> {
                    if (ctx.player() instanceof ServerPlayer sp) {
                        WishManager.grantWish(sp, payload.text());
                    }
                });
        registrar.playToServer(
                TransformSyncPayload.TYPE,
                TransformSyncPayload.STREAM_CODEC,
                (payload, ctx) -> ctx.player().getData(BambooAttachments.TRANSFORM_DATA.get())
                        .setType(TransformType.byId(payload.typeId())));
    }

    private BambooNetwork() {
    }
}
