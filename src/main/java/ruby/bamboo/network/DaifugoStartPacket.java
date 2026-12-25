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

/** C→S 大富豪の開始 (オーナーのみ)。 */
public class DaifugoStartPacket implements CustomPacketPayload {
    public static final CustomPacketPayload.Type<DaifugoStartPacket> TYPE =
            new CustomPacketPayload.Type<>(Identifier.fromNamespaceAndPath(BambooMod.MOD_ID, "daifugo_start"));
    public static final StreamCodec<RegistryFriendlyByteBuf, DaifugoStartPacket> STREAM_CODEC =
            StreamCodec.of((buf, msg) -> encode(msg, buf), DaifugoStartPacket::decode);

    @Override
    public Type<DaifugoStartPacket> type() {
        return TYPE;
    }


    public static void encode(DaifugoStartPacket msg, FriendlyByteBuf buf) {
    }

    public static DaifugoStartPacket decode(FriendlyByteBuf buf) {
        return new DaifugoStartPacket();
    }

    public static void handle(DaifugoStartPacket msg, IPayloadContext ctx) {
        ctx.enqueueWork(() -> {
            ServerPlayer player = (ServerPlayer) ctx.player();
            if (player != null && player.level().getServer() != null) {
                DaifugoManager.start(player.level().getServer(), player);
            }
        });
    }
}
