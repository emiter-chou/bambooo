package ruby.bamboo.network;


import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.Identifier;
import net.neoforged.neoforge.network.handling.IPayloadContext;
import ruby.bamboo.BambooMod;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.server.level.ServerPlayer;
import ruby.bamboo.transform.TransformHelper;
import ruby.bamboo.transform.TransformRegistry;

/**
 * クライアント→サーバ 滑空トグルパケット。
 * 空中スペースの rising edge で送信。滑空可能種のみ反転する。
 * FlashJumpPacket と同じ検出方式 (input.jumping の立ち上がり)。
 */
public class TransformGlidePacket implements CustomPacketPayload {
    public static final CustomPacketPayload.Type<TransformGlidePacket> TYPE =
            new CustomPacketPayload.Type<>(Identifier.fromNamespaceAndPath(BambooMod.MOD_ID, "transform_glide"));
    public static final StreamCodec<RegistryFriendlyByteBuf, TransformGlidePacket> STREAM_CODEC =
            StreamCodec.of((buf, msg) -> encode(msg, buf), TransformGlidePacket::decode);

    @Override
    public Type<TransformGlidePacket> type() {
        return TYPE;
    }


    public TransformGlidePacket() {
    }

    public static void encode(TransformGlidePacket msg, FriendlyByteBuf buf) {
    }

    public static TransformGlidePacket decode(FriendlyByteBuf buf) {
        return new TransformGlidePacket();
    }

    public static void handle(TransformGlidePacket msg, IPayloadContext ctx) {
        ctx.enqueueWork(() -> {
            ServerPlayer player = (ServerPlayer) ctx.player();
            if (player == null) {
                return;
            }
            if (player.onGround() || player.isInWater() || player.isInLava() || player.isFallFlying()) {
                return;
            }
            String id = TransformHelper.resolvedId(player);
            if (!TransformRegistry.GLIDE.contains(id)) {
                return;
            }
            TransformHelper.get(player).ifPresent(s -> {
                s.setGlideOn(!s.isGlideOn());
            });
        });
    }
}
