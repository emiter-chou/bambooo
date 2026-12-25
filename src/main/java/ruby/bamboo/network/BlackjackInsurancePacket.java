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
 * C→S インシュランス申告 (掛け金の半分・1ラウンド1回)。
 * dealerBj=trueならBJ確定で2:1、falseなら没収。
 * サーバーは必ず残高応答を返す。
 */
public class BlackjackInsurancePacket implements CustomPacketPayload {
    public static final CustomPacketPayload.Type<BlackjackInsurancePacket> TYPE =
            new CustomPacketPayload.Type<>(Identifier.fromNamespaceAndPath(BambooMod.MOD_ID, "blackjack_insurance"));
    public static final StreamCodec<RegistryFriendlyByteBuf, BlackjackInsurancePacket> STREAM_CODEC =
            StreamCodec.of((buf, msg) -> encode(msg, buf), BlackjackInsurancePacket::decode);

    @Override
    public Type<BlackjackInsurancePacket> type() {
        return TYPE;
    }

    public int bet = 50;
    public boolean dealerBj;
    public long seq = 0;

    public BlackjackInsurancePacket() {
    }

    public BlackjackInsurancePacket(int bet, boolean dealerBj, long seq) {
        this.bet = bet;
        this.dealerBj = dealerBj;
        this.seq = seq;
    }

    public static void encode(BlackjackInsurancePacket msg, FriendlyByteBuf buf) {
        buf.writeVarInt(msg.bet);
        buf.writeBoolean(msg.dealerBj);
        buf.writeVarLong(msg.seq);
    }

    public static BlackjackInsurancePacket decode(FriendlyByteBuf buf) {
        return new BlackjackInsurancePacket(buf.readVarInt(), buf.readBoolean(),
                buf.readVarLong());
    }

    public static void handle(BlackjackInsurancePacket msg, IPayloadContext ctx) {
        ctx.enqueueWork(() -> {
            ServerPlayer player = (ServerPlayer) ctx.player();
            if (player != null && player.level().getServer() != null) {
                BlackjackManager.insurance(player.level().getServer(), player, msg.bet,
                        msg.dealerBj, msg.seq);
            }
        });
    }
}
