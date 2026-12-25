package ruby.bamboo.network;

import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.Identifier;
import net.neoforged.neoforge.network.handling.IPayloadContext;
import ruby.bamboo.BambooMod;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.server.level.ServerPlayer;
import ruby.bamboo.handler.FishingHandler;


/**
 * C→S キャストリクエスト。パワーゲージで決定した距離 (4-15) をサーバーへ送信する。
 */
public class FishingCastRequestPacket implements CustomPacketPayload {
    public static final CustomPacketPayload.Type<FishingCastRequestPacket> TYPE =
            new CustomPacketPayload.Type<>(Identifier.fromNamespaceAndPath(BambooMod.MOD_ID, "fishing_cast_request"));
    public static final StreamCodec<RegistryFriendlyByteBuf, FishingCastRequestPacket> STREAM_CODEC =
            StreamCodec.of((buf, msg) -> encode(msg, buf), FishingCastRequestPacket::decode);

    @Override
    public Type<FishingCastRequestPacket> type() {
        return TYPE;
    }


    private final int distance;

    public FishingCastRequestPacket(int distance) {
        this.distance = distance;
    }

    public int getDistance() {
        return distance;
    }

    public static void encode(FishingCastRequestPacket msg, FriendlyByteBuf buf) {
        buf.writeVarInt(msg.distance);
    }

    public static FishingCastRequestPacket decode(FriendlyByteBuf buf) {
        int d = buf.readVarInt();
        return new FishingCastRequestPacket(d);
    }

    public static void handle(FishingCastRequestPacket msg, IPayloadContext ctx) {
        ctx.enqueueWork(() -> {
            ServerPlayer player = (ServerPlayer) ctx.player();
            if (player == null) return;
            int d = msg.distance;
            if (d < 4) d = 4;
            if (d > 15) d = 15;
            FishingHandler.handleCastRequest(player, d);
        });
    }
}
