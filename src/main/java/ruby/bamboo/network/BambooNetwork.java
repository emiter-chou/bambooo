package ruby.bamboo.network;

import net.minecraft.server.level.ServerPlayer;
import net.neoforged.neoforge.network.PacketDistributor;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;
import net.neoforged.neoforge.network.registration.PayloadRegistrar;
import ruby.bamboo.BambooMod;

@EventBusSubscriber(modid = BambooMod.MOD_ID)
public final class BambooNetwork {
    @SubscribeEvent
    public static void registerPayloads(RegisterPayloadHandlersEvent event) {
        PayloadRegistrar registrar = event.registrar("1");
        registrar.playToClient(FigureOpenPacket.TYPE, FigureOpenPacket.STREAM_CODEC, FigureOpenPacket::handle);
        registrar.playToServer(FigurePosePacket.TYPE, FigurePosePacket.STREAM_CODEC, FigurePosePacket::handle);
        registrar.playToServer(BlackjackAbandonPacket.TYPE, BlackjackAbandonPacket.STREAM_CODEC, BlackjackAbandonPacket::handle);
        registrar.playToClient(BlackjackBalancePacket.TYPE, BlackjackBalancePacket.STREAM_CODEC, BlackjackBalancePacket::handle);
        registrar.playToServer(BlackjackBetPacket.TYPE, BlackjackBetPacket.STREAM_CODEC, BlackjackBetPacket::handle);
        registrar.playToServer(BlackjackCashoutPacket.TYPE, BlackjackCashoutPacket.STREAM_CODEC, BlackjackCashoutPacket::handle);
        registrar.playToServer(BlackjackInsurancePacket.TYPE, BlackjackInsurancePacket.STREAM_CODEC, BlackjackInsurancePacket::handle);
        registrar.playToClient(BlackjackOpenPacket.TYPE, BlackjackOpenPacket.STREAM_CODEC, BlackjackOpenPacket::handle);
        registrar.playToServer(BlackjackSettlePacket.TYPE, BlackjackSettlePacket.STREAM_CODEC, BlackjackSettlePacket::handle);
        registrar.playToServer(DaifugoActionPacket.TYPE, DaifugoActionPacket.STREAM_CODEC, DaifugoActionPacket::handle);
        registrar.playToServer(DaifugoLeavePacket.TYPE, DaifugoLeavePacket.STREAM_CODEC, DaifugoLeavePacket::handle);
        registrar.playToClient(DaifugoRoomPacket.TYPE, DaifugoRoomPacket.STREAM_CODEC, DaifugoRoomPacket::handle);
        registrar.playToServer(DaifugoRulesPacket.TYPE, DaifugoRulesPacket.STREAM_CODEC, DaifugoRulesPacket::handle);
        registrar.playToServer(DaifugoStartPacket.TYPE, DaifugoStartPacket.STREAM_CODEC, DaifugoStartPacket::handle);
        registrar.playToServer(DaifugoTributePacket.TYPE, DaifugoTributePacket.STREAM_CODEC, DaifugoTributePacket::handle);
        registrar.playToClient(FreeCellOpenPacket.TYPE, FreeCellOpenPacket.STREAM_CODEC, FreeCellOpenPacket::handle);
        registrar.playToClient(SolitaireOpenPacket.TYPE, SolitaireOpenPacket.STREAM_CODEC, SolitaireOpenPacket::handle);
        registrar.playToServer(FishingCastRequestPacket.TYPE, FishingCastRequestPacket.STREAM_CODEC, FishingCastRequestPacket::handle);
        registrar.playToClient(FishingCastResultPacket.TYPE, FishingCastResultPacket.STREAM_CODEC, FishingCastResultPacket::handle);
        registrar.playToServer(FishingResultPacket.TYPE, FishingResultPacket.STREAM_CODEC, FishingResultPacket::handle);
        registrar.playToClient(WishOpenPacket.TYPE, WishOpenPacket.STREAM_CODEC, WishOpenPacket::handle);
        registrar.playToServer(WishRequestPacket.TYPE, WishRequestPacket.STREAM_CODEC, WishRequestPacket::handle);
        registrar.playToServer(WishChoicePacket.TYPE, WishChoicePacket.STREAM_CODEC, WishChoicePacket::handle);
        registrar.playToServer(SkillReadCancelPacket.TYPE, SkillReadCancelPacket.STREAM_CODEC, SkillReadCancelPacket::handle);
        registrar.playToClient(SkillReadClosePacket.TYPE, SkillReadClosePacket.STREAM_CODEC, SkillReadClosePacket::handle);
        registrar.playToClient(SkillReadOpenPacket.TYPE, SkillReadOpenPacket.STREAM_CODEC, SkillReadOpenPacket::handle);
        registrar.playToClient(SkillStatusOpenPacket.TYPE, SkillStatusOpenPacket.STREAM_CODEC, SkillStatusOpenPacket::handle);
        registrar.playToServer(KaginawaInputPacket.TYPE, KaginawaInputPacket.STREAM_CODEC, KaginawaInputPacket::handle);
        registrar.playToServer(TransformGlidePacket.TYPE, TransformGlidePacket.STREAM_CODEC, TransformGlidePacket::handle);
        registrar.playToServer(FlashJumpPacket.TYPE, FlashJumpPacket.STREAM_CODEC, FlashJumpPacket::handle);
    }

    /** 對方沒有裝本模組（或是假玩家）時略過，不讓遊戲邏輯因此中斷。 */
    public static void send(ServerPlayer player, CustomPacketPayload payload) {
        if (player.connection.hasChannel(payload.type())) {
            PacketDistributor.sendToPlayer(player, payload);
        }
    }

    private BambooNetwork() {
    }
}
