package ruby.bamboo.network;


import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.Identifier;
import net.neoforged.neoforge.network.handling.IPayloadContext;
import ruby.bamboo.BambooMod;
import net.minecraft.network.FriendlyByteBuf;
import ruby.bamboo.client.handler.ClientFreeCellHandler;

/**
 * S→C フリーセル画面を開かせる (テスト用)。
 */
public class FreeCellOpenPacket implements CustomPacketPayload {
    public static final CustomPacketPayload.Type<FreeCellOpenPacket> TYPE =
            new CustomPacketPayload.Type<>(Identifier.fromNamespaceAndPath(BambooMod.MOD_ID, "free_cell_open"));
    public static final StreamCodec<RegistryFriendlyByteBuf, FreeCellOpenPacket> STREAM_CODEC =
            StreamCodec.of((buf, msg) -> encode(msg, buf), FreeCellOpenPacket::decode);

    @Override
    public Type<FreeCellOpenPacket> type() {
        return TYPE;
    }


    public static void encode(FreeCellOpenPacket msg, FriendlyByteBuf buf) {
    }

    public static FreeCellOpenPacket decode(FriendlyByteBuf buf) {
        return new FreeCellOpenPacket();
    }

    public static void handle(FreeCellOpenPacket msg, IPayloadContext ctx) {
        ctx.enqueueWork(ClientFreeCellHandler::open);
    }
}
