package ruby.bamboo.network;


import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.Identifier;
import net.neoforged.neoforge.network.handling.IPayloadContext;
import ruby.bamboo.BambooMod;
import net.minecraft.network.FriendlyByteBuf;
import ruby.bamboo.client.BambooClientScreens;

/**
 * S→C ステータス本を開かせる (開封前に同期済みのため最新表示)。
 */
public class SkillStatusOpenPacket implements CustomPacketPayload {
    public static final CustomPacketPayload.Type<SkillStatusOpenPacket> TYPE =
            new CustomPacketPayload.Type<>(Identifier.fromNamespaceAndPath(BambooMod.MOD_ID, "skill_status_open"));
    public static final StreamCodec<RegistryFriendlyByteBuf, SkillStatusOpenPacket> STREAM_CODEC =
            StreamCodec.of((buf, msg) -> encode(msg, buf), SkillStatusOpenPacket::decode);

    @Override
    public Type<SkillStatusOpenPacket> type() {
        return TYPE;
    }


    public static void encode(SkillStatusOpenPacket msg, FriendlyByteBuf buf) {
    }

    public static SkillStatusOpenPacket decode(FriendlyByteBuf buf) {
        return new SkillStatusOpenPacket();
    }

    public static void handle(SkillStatusOpenPacket msg, IPayloadContext ctx) {
        ctx.enqueueWork(BambooClientScreens::openSkillStatus);
    }
}
