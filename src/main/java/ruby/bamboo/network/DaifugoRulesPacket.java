package ruby.bamboo.network;


import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.Identifier;
import net.neoforged.neoforge.network.handling.IPayloadContext;
import ruby.bamboo.BambooMod;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.server.level.ServerPlayer;
import ruby.bamboo.daifugo.DaifugoManager;

/**
 * C→S 大富豪のローカルルール設定 + CPU難易度 (部屋主が開始前に送信)。
 */
public class DaifugoRulesPacket implements CustomPacketPayload {
    public static final CustomPacketPayload.Type<DaifugoRulesPacket> TYPE =
            new CustomPacketPayload.Type<>(Identifier.fromNamespaceAndPath(BambooMod.MOD_ID, "daifugo_rules"));
    public static final StreamCodec<RegistryFriendlyByteBuf, DaifugoRulesPacket> STREAM_CODEC =
            StreamCodec.of((buf, msg) -> encode(msg, buf), DaifugoRulesPacket::decode);

    @Override
    public Type<DaifugoRulesPacket> type() {
        return TYPE;
    }

    public boolean eightCut = true;
    public boolean jback = false;
    public boolean suitLock = true;
    public boolean spe3 = true;
    public boolean miyako = true;
    /** CPU難易度 (false=ノーマル・true=ハード)。 */
    public boolean hard = false;

    public DaifugoRulesPacket() {
    }

    public DaifugoRulesPacket(boolean eightCut, boolean jback, boolean suitLock,
            boolean spe3, boolean miyako, boolean hard) {
        this.eightCut = eightCut;
        this.jback = jback;
        this.suitLock = suitLock;
        this.spe3 = spe3;
        this.miyako = miyako;
        this.hard = hard;
    }

    public static void encode(DaifugoRulesPacket msg, FriendlyByteBuf buf) {
        buf.writeBoolean(msg.eightCut);
        buf.writeBoolean(msg.jback);
        buf.writeBoolean(msg.suitLock);
        buf.writeBoolean(msg.spe3);
        buf.writeBoolean(msg.miyako);
        buf.writeBoolean(msg.hard);
    }

    public static DaifugoRulesPacket decode(FriendlyByteBuf buf) {
        DaifugoRulesPacket msg = new DaifugoRulesPacket();
        msg.eightCut = buf.readBoolean();
        msg.jback = buf.readBoolean();
        msg.suitLock = buf.readBoolean();
        msg.spe3 = buf.readBoolean();
        msg.miyako = buf.readBoolean();
        msg.hard = buf.readBoolean();
        return msg;
    }

    public static void handle(DaifugoRulesPacket msg, IPayloadContext ctx) {
        ctx.enqueueWork(() -> {
            ServerPlayer player = (ServerPlayer) ctx.player();
            if (player != null && player.level().getServer() != null) {
                DaifugoManager.rules(player.level().getServer(), player, msg.eightCut, msg.jback,
                        msg.suitLock, msg.spe3, msg.miyako, msg.hard);
            }
        });
    }
}
