package ruby.bamboo.network;

import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.Identifier;
import net.neoforged.neoforge.network.handling.IPayloadContext;
import ruby.bamboo.BambooMod;
import net.minecraft.network.FriendlyByteBuf;
import ruby.bamboo.client.ClientWishHandler;


/**
 * S→C 願い画面を開けパケット。retry=前の旅行先が見つからず、選び直してもらう場合。
 */
public class WishOpenPacket implements CustomPacketPayload {
    public static final CustomPacketPayload.Type<WishOpenPacket> TYPE =
            new CustomPacketPayload.Type<>(Identifier.fromNamespaceAndPath(BambooMod.MOD_ID, "wish_open"));
    public static final StreamCodec<RegistryFriendlyByteBuf, WishOpenPacket> STREAM_CODEC =
            StreamCodec.of((buf, msg) -> encode(msg, buf), WishOpenPacket::decode);

    @Override
    public Type<WishOpenPacket> type() {
        return TYPE;
    }


    private final boolean retry;

    public WishOpenPacket() {
        this(false);
    }

    public WishOpenPacket(boolean retry) {
        this.retry = retry;
    }

    public static void encode(WishOpenPacket msg, FriendlyByteBuf buf) {
        buf.writeBoolean(msg.retry);
    }

    public static WishOpenPacket decode(FriendlyByteBuf buf) {
        return new WishOpenPacket(buf.readBoolean());
    }

    public static void handle(WishOpenPacket msg, IPayloadContext ctx) {
        ctx.enqueueWork(() -> ClientWishHandler.handleOpen(msg.retry));
    }
}
