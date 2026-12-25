package ruby.bamboo.network;


import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.Identifier;
import net.neoforged.neoforge.network.handling.IPayloadContext;
import ruby.bamboo.BambooMod;
import net.minecraft.network.FriendlyByteBuf;
import ruby.bamboo.client.handler.ClientSkillReadHandler;

/**
 * S→C 読書終了・中断。クライアントの ReadingScreen を閉じさせる。
 */
public class SkillReadClosePacket implements CustomPacketPayload {
    public static final CustomPacketPayload.Type<SkillReadClosePacket> TYPE =
            new CustomPacketPayload.Type<>(Identifier.fromNamespaceAndPath(BambooMod.MOD_ID, "skill_read_close"));
    public static final StreamCodec<RegistryFriendlyByteBuf, SkillReadClosePacket> STREAM_CODEC =
            StreamCodec.of((buf, msg) -> encode(msg, buf), SkillReadClosePacket::decode);

    @Override
    public Type<SkillReadClosePacket> type() {
        return TYPE;
    }


    public static void encode(SkillReadClosePacket msg, FriendlyByteBuf buf) {
    }

    public static SkillReadClosePacket decode(FriendlyByteBuf buf) {
        return new SkillReadClosePacket();
    }

    public static void handle(SkillReadClosePacket msg, IPayloadContext ctx) {
        ctx.enqueueWork(ClientSkillReadHandler::close);
    }
}
