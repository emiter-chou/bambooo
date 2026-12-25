package ruby.bamboo.network;


import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.Identifier;
import net.neoforged.neoforge.network.handling.IPayloadContext;
import ruby.bamboo.BambooMod;
import net.minecraft.network.FriendlyByteBuf;
import ruby.bamboo.client.handler.ClientBlackjackHandler;

/**
 * S→C ブラックジャック画面を開かせる (テスト用)。
 */
public class BlackjackOpenPacket implements CustomPacketPayload {
    public static final CustomPacketPayload.Type<BlackjackOpenPacket> TYPE =
            new CustomPacketPayload.Type<>(Identifier.fromNamespaceAndPath(BambooMod.MOD_ID, "blackjack_open"));
    public static final StreamCodec<RegistryFriendlyByteBuf, BlackjackOpenPacket> STREAM_CODEC =
            StreamCodec.of((buf, msg) -> encode(msg, buf), BlackjackOpenPacket::decode);

    @Override
    public Type<BlackjackOpenPacket> type() {
        return TYPE;
    }


    public static void encode(BlackjackOpenPacket msg, FriendlyByteBuf buf) {
    }

    public static BlackjackOpenPacket decode(FriendlyByteBuf buf) {
        return new BlackjackOpenPacket();
    }

    public static void handle(BlackjackOpenPacket msg, IPayloadContext ctx) {
        ctx.enqueueWork(ClientBlackjackHandler::open);
    }
}
