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

/** C→S 大富豪の退出 (ロビー=席削除、対戦中=CPU化)。 */
public class DaifugoLeavePacket implements CustomPacketPayload {
    public static final CustomPacketPayload.Type<DaifugoLeavePacket> TYPE =
            new CustomPacketPayload.Type<>(Identifier.fromNamespaceAndPath(BambooMod.MOD_ID, "daifugo_leave"));
    public static final StreamCodec<RegistryFriendlyByteBuf, DaifugoLeavePacket> STREAM_CODEC =
            StreamCodec.of((buf, msg) -> encode(msg, buf), DaifugoLeavePacket::decode);

    @Override
    public Type<DaifugoLeavePacket> type() {
        return TYPE;
    }


    public static void encode(DaifugoLeavePacket msg, FriendlyByteBuf buf) {
    }

    public static DaifugoLeavePacket decode(FriendlyByteBuf buf) {
        return new DaifugoLeavePacket();
    }

    public static void handle(DaifugoLeavePacket msg, IPayloadContext ctx) {
        ctx.enqueueWork(() -> {
            ServerPlayer player = (ServerPlayer) ctx.player();
            if (player != null && player.level().getServer() != null) {
                DaifugoManager.leave(player.level().getServer(), player);
            }
        });
    }
}
