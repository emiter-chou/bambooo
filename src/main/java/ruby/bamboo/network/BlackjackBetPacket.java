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
 * C→S ベットモードの入金 (エメラルド→点)。
 */
public class BlackjackBetPacket implements CustomPacketPayload {
    public static final CustomPacketPayload.Type<BlackjackBetPacket> TYPE =
            new CustomPacketPayload.Type<>(Identifier.fromNamespaceAndPath(BambooMod.MOD_ID, "blackjack_bet"));
    public static final StreamCodec<RegistryFriendlyByteBuf, BlackjackBetPacket> STREAM_CODEC =
            StreamCodec.of((buf, msg) -> encode(msg, buf), BlackjackBetPacket::decode);

    @Override
    public Type<BlackjackBetPacket> type() {
        return TYPE;
    }

    public int emeralds = 1;

    public BlackjackBetPacket() {
    }

    public BlackjackBetPacket(int emeralds) {
        this.emeralds = emeralds;
    }

    public static void encode(BlackjackBetPacket msg, FriendlyByteBuf buf) {
        buf.writeVarInt(msg.emeralds);
    }

    public static BlackjackBetPacket decode(FriendlyByteBuf buf) {
        return new BlackjackBetPacket(buf.readVarInt());
    }

    public static void handle(BlackjackBetPacket msg, IPayloadContext ctx) {
        ctx.enqueueWork(() -> {
            ServerPlayer player = (ServerPlayer) ctx.player();
            if (player != null && player.level().getServer() != null) {
                BlackjackManager.bet(player.level().getServer(), player, msg.emeralds);
            }
        });
    }
}
