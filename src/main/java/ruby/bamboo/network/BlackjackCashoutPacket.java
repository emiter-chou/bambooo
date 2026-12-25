package ruby.bamboo.network;


import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.Identifier;
import net.neoforged.neoforge.network.handling.IPayloadContext;
import ruby.bamboo.BambooMod;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.server.level.ServerPlayer;
import ruby.bamboo.blackjack.BlackjackManager;

/**
 * C→S 終了 (点→エメラルド換金)。
 */
public class BlackjackCashoutPacket implements CustomPacketPayload {
    public static final CustomPacketPayload.Type<BlackjackCashoutPacket> TYPE =
            new CustomPacketPayload.Type<>(Identifier.fromNamespaceAndPath(BambooMod.MOD_ID, "blackjack_cashout"));
    public static final StreamCodec<RegistryFriendlyByteBuf, BlackjackCashoutPacket> STREAM_CODEC =
            StreamCodec.of((buf, msg) -> encode(msg, buf), BlackjackCashoutPacket::decode);

    @Override
    public Type<BlackjackCashoutPacket> type() {
        return TYPE;
    }


    public static void encode(BlackjackCashoutPacket msg, FriendlyByteBuf buf) {
    }

    public static BlackjackCashoutPacket decode(FriendlyByteBuf buf) {
        return new BlackjackCashoutPacket();
    }

    public static void handle(BlackjackCashoutPacket msg, IPayloadContext ctx) {
        ctx.enqueueWork(() -> {
            ServerPlayer player = (ServerPlayer) ctx.player();
            if (player != null && player.level().getServer() != null) {
                BlackjackManager.cashout(player.level().getServer(), player);
            }
        });
    }
}
