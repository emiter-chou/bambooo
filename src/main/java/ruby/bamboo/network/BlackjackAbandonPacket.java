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
 * C→S 終了せずに閉じた (没収)。
 */
public class BlackjackAbandonPacket implements CustomPacketPayload {
    public static final CustomPacketPayload.Type<BlackjackAbandonPacket> TYPE =
            new CustomPacketPayload.Type<>(Identifier.fromNamespaceAndPath(BambooMod.MOD_ID, "blackjack_abandon"));
    public static final StreamCodec<RegistryFriendlyByteBuf, BlackjackAbandonPacket> STREAM_CODEC =
            StreamCodec.of((buf, msg) -> encode(msg, buf), BlackjackAbandonPacket::decode);

    @Override
    public Type<BlackjackAbandonPacket> type() {
        return TYPE;
    }


    public static void encode(BlackjackAbandonPacket msg, FriendlyByteBuf buf) {
    }

    public static BlackjackAbandonPacket decode(FriendlyByteBuf buf) {
        return new BlackjackAbandonPacket();
    }

    public static void handle(BlackjackAbandonPacket msg, IPayloadContext ctx) {
        ctx.enqueueWork(() -> {
            ServerPlayer player = (ServerPlayer) ctx.player();
            if (player != null) {
                BlackjackManager.abandon(player);
            }
        });
    }
}
