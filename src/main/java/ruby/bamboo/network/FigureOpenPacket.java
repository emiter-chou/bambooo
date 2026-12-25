package ruby.bamboo.network;


import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.Identifier;
import net.neoforged.neoforge.network.handling.IPayloadContext;
import ruby.bamboo.BambooMod;
import net.minecraft.network.FriendlyByteBuf;
import ruby.bamboo.client.handler.ClientFigureHandler;

/**
 * S→C フィギュア調整GUIの開放指示 (entityIdのみ。中身はクライアント側EntityDataから読む)。
 */
public class FigureOpenPacket implements CustomPacketPayload {
    public static final CustomPacketPayload.Type<FigureOpenPacket> TYPE =
            new CustomPacketPayload.Type<>(Identifier.fromNamespaceAndPath(BambooMod.MOD_ID, "figure_open"));
    public static final StreamCodec<RegistryFriendlyByteBuf, FigureOpenPacket> STREAM_CODEC =
            StreamCodec.of((buf, msg) -> encode(msg, buf), FigureOpenPacket::decode);

    @Override
    public Type<FigureOpenPacket> type() {
        return TYPE;
    }


    private final int entityId;

    public FigureOpenPacket(int entityId) {
        this.entityId = entityId;
    }

    public static void encode(FigureOpenPacket msg, FriendlyByteBuf buf) {
        buf.writeInt(msg.entityId);
    }

    public static FigureOpenPacket decode(FriendlyByteBuf buf) {
        return new FigureOpenPacket(buf.readInt());
    }

    public static void handle(FigureOpenPacket msg, IPayloadContext ctx) {
        ctx.enqueueWork(() -> ClientFigureHandler.openFigure(msg.entityId));
    }
}
