package ruby.bamboo.network;


import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.Identifier;
import net.neoforged.neoforge.network.handling.IPayloadContext;
import ruby.bamboo.BambooMod;
import net.minecraft.network.FriendlyByteBuf;
import ruby.bamboo.client.handler.ClientSolitaireHandler;

/**
 * S→C ソリティア画面を開かせる (テスト用)。
 */
public class SolitaireOpenPacket implements CustomPacketPayload {
    public static final CustomPacketPayload.Type<SolitaireOpenPacket> TYPE =
            new CustomPacketPayload.Type<>(Identifier.fromNamespaceAndPath(BambooMod.MOD_ID, "solitaire_open"));
    public static final StreamCodec<RegistryFriendlyByteBuf, SolitaireOpenPacket> STREAM_CODEC =
            StreamCodec.of((buf, msg) -> encode(msg, buf), SolitaireOpenPacket::decode);

    @Override
    public Type<SolitaireOpenPacket> type() {
        return TYPE;
    }


    public static void encode(SolitaireOpenPacket msg, FriendlyByteBuf buf) {
    }

    public static SolitaireOpenPacket decode(FriendlyByteBuf buf) {
        return new SolitaireOpenPacket();
    }

    public static void handle(SolitaireOpenPacket msg, IPayloadContext ctx) {
        ctx.enqueueWork(ClientSolitaireHandler::open);
    }
}
