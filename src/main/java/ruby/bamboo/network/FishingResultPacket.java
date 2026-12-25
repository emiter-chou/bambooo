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
 * C→S 釣り結果報告。success=0, fail=1, cancel=2。
 */
public class FishingResultPacket implements CustomPacketPayload {
    public static final CustomPacketPayload.Type<FishingResultPacket> TYPE =
            new CustomPacketPayload.Type<>(Identifier.fromNamespaceAndPath(BambooMod.MOD_ID, "fishing_result"));
    public static final StreamCodec<RegistryFriendlyByteBuf, FishingResultPacket> STREAM_CODEC =
            StreamCodec.of((buf, msg) -> encode(msg, buf), FishingResultPacket::decode);

    @Override
    public Type<FishingResultPacket> type() {
        return TYPE;
    }


    public static final int SUCCESS = 0;
    public static final int FAIL = 1;
    public static final int CANCEL = 2;

    private final int resultType;

    public FishingResultPacket(int resultType) {
        this.resultType = resultType;
    }

    public int getResultType() {
        return resultType;
    }

    public static void encode(FishingResultPacket msg, FriendlyByteBuf buf) {
        buf.writeByte(msg.resultType);
    }

    public static FishingResultPacket decode(FriendlyByteBuf buf) {
        int t = buf.readByte();
        return new FishingResultPacket(t);
    }

    public static void handle(FishingResultPacket msg, IPayloadContext ctx) {
        ctx.enqueueWork(() -> {
            ServerPlayer player = (ServerPlayer) ctx.player();
            if (player == null) return;
            if (msg.resultType < 0 || msg.resultType > 2) {
                BambooMod.LOGGER.warn("Invalid fishing result type {}", msg.resultType);
                return;
            }
            FishingHandler.handleResult(player, msg.resultType);
        });
    }
}
