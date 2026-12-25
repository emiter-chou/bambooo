package ruby.bamboo.network;

import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.Identifier;
import net.neoforged.neoforge.network.handling.IPayloadContext;
import ruby.bamboo.BambooMod;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.server.level.ServerPlayer;
import ruby.bamboo.core.wish.WishManager;
import ruby.bamboo.handler.WishEventHandler;


/**
 * C→S 願い送信パケット。最大30文字。
 */
public class WishRequestPacket implements CustomPacketPayload {
    public static final CustomPacketPayload.Type<WishRequestPacket> TYPE =
            new CustomPacketPayload.Type<>(Identifier.fromNamespaceAndPath(BambooMod.MOD_ID, "wish_request"));
    public static final StreamCodec<RegistryFriendlyByteBuf, WishRequestPacket> STREAM_CODEC =
            StreamCodec.of((buf, msg) -> encode(msg, buf), WishRequestPacket::decode);

    @Override
    public Type<WishRequestPacket> type() {
        return TYPE;
    }


    private final String wish;

    public WishRequestPacket(String wish) {
        this.wish = wish;
    }

    public String getWish() {
        return wish;
    }

    public static void encode(WishRequestPacket msg, FriendlyByteBuf buf) {
        buf.writeUtf(msg.wish, 30);
    }

    public static WishRequestPacket decode(FriendlyByteBuf buf) {
        String s = buf.readUtf(30);
        return new WishRequestPacket(s);
    }

    public static void handle(WishRequestPacket msg, IPayloadContext ctx) {
        ctx.enqueueWork(() -> {
            ServerPlayer player = (ServerPlayer) ctx.player();
            if (player == null) {
                return;
            }
            if (!WishEventHandler.validateAndConsumePending(player)) {
                BambooMod.LOGGER.warn("Wish request without valid pending from {}", player.getName().getString());
                return;
            }
            String raw = msg.wish;
            if (raw == null) {
                raw = "";
            }
            raw = raw.trim();
            if (raw.length() > 30) {
                raw = raw.substring(0, 30);
            }
            raw = raw.replaceAll("\\p{Cntrl}", "");
            BambooMod.LOGGER.info("Wish received from {}: '{}'", player.getName().getString(), raw);
            boolean wand = WishEventHandler.pollWand(player.getUUID());
            WishManager.resolveAndExecute(player, raw, wand);
        });
    }
}
