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
 * S→C 読書開始。クライアントに ReadingScreen を開かせる。
 */
public class SkillReadOpenPacket implements CustomPacketPayload {
    public static final CustomPacketPayload.Type<SkillReadOpenPacket> TYPE =
            new CustomPacketPayload.Type<>(Identifier.fromNamespaceAndPath(BambooMod.MOD_ID, "skill_read_open"));
    public static final StreamCodec<RegistryFriendlyByteBuf, SkillReadOpenPacket> STREAM_CODEC =
            StreamCodec.of((buf, msg) -> encode(msg, buf), SkillReadOpenPacket::decode);

    @Override
    public Type<SkillReadOpenPacket> type() {
        return TYPE;
    }


    private final String skillId;

    public SkillReadOpenPacket(String skillId) {
        this.skillId = skillId;
    }

    public static void encode(SkillReadOpenPacket msg, FriendlyByteBuf buf) {
        buf.writeUtf(msg.skillId);
    }

    public static SkillReadOpenPacket decode(FriendlyByteBuf buf) {
        return new SkillReadOpenPacket(buf.readUtf());
    }

    public static void handle(SkillReadOpenPacket msg, IPayloadContext ctx) {
        ctx.enqueueWork(() -> ClientSkillReadHandler.open(msg.skillId));
    }
}
