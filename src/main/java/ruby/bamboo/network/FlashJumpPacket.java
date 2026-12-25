package ruby.bamboo.network;

import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.Identifier;
import net.neoforged.neoforge.network.handling.IPayloadContext;
import ruby.bamboo.BambooMod;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.server.level.ServerPlayer;
import ruby.bamboo.enchant.FlashJumpHandler;


/**
 * クライアント→サーバ 閃跳発動パケット。
 * クライアントでジャンプキーの rising edge を検出し、WASD入力の forward/strafe を添えて送信。
 */
public class FlashJumpPacket implements CustomPacketPayload {
    public static final CustomPacketPayload.Type<FlashJumpPacket> TYPE =
            new CustomPacketPayload.Type<>(Identifier.fromNamespaceAndPath(BambooMod.MOD_ID, "flash_jump"));
    public static final StreamCodec<RegistryFriendlyByteBuf, FlashJumpPacket> STREAM_CODEC =
            StreamCodec.of((buf, msg) -> encode(msg, buf), FlashJumpPacket::decode);

    @Override
    public Type<FlashJumpPacket> type() {
        return TYPE;
    }


    private final float forward;
    private final float strafe;

    public FlashJumpPacket(float forward, float strafe) {
        this.forward = forward;
        this.strafe = strafe;
    }

    public static void encode(FlashJumpPacket msg, FriendlyByteBuf buf) {
        buf.writeFloat(msg.forward);
        buf.writeFloat(msg.strafe);
    }

    public static FlashJumpPacket decode(FriendlyByteBuf buf) {
        float fwd = buf.readFloat();
        float str = buf.readFloat();
        return new FlashJumpPacket(fwd, str);
    }

    public static void handle(FlashJumpPacket msg, IPayloadContext ctx) {
        ctx.enqueueWork(() -> {
            ServerPlayer player = (ServerPlayer) ctx.player();
            if (player == null) return;
            FlashJumpHandler.handlePacket(player, msg.forward, msg.strafe);
        });
    }
}
