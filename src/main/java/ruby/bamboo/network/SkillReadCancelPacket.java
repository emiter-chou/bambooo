package ruby.bamboo.network;


import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.Identifier;
import net.neoforged.neoforge.network.handling.IPayloadContext;
import ruby.bamboo.BambooMod;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.server.level.ServerPlayer;
import ruby.bamboo.skill.SkillReading;

/**
 * C→S 読書キャンセル (Esc等で画面を閉じた)。
 */
public class SkillReadCancelPacket implements CustomPacketPayload {
    public static final CustomPacketPayload.Type<SkillReadCancelPacket> TYPE =
            new CustomPacketPayload.Type<>(Identifier.fromNamespaceAndPath(BambooMod.MOD_ID, "skill_read_cancel"));
    public static final StreamCodec<RegistryFriendlyByteBuf, SkillReadCancelPacket> STREAM_CODEC =
            StreamCodec.of((buf, msg) -> encode(msg, buf), SkillReadCancelPacket::decode);

    @Override
    public Type<SkillReadCancelPacket> type() {
        return TYPE;
    }


    public static void encode(SkillReadCancelPacket msg, FriendlyByteBuf buf) {
    }

    public static SkillReadCancelPacket decode(FriendlyByteBuf buf) {
        return new SkillReadCancelPacket();
    }

    public static void handle(SkillReadCancelPacket msg, IPayloadContext ctx) {
        ctx.enqueueWork(() -> {
            ServerPlayer sp = (ServerPlayer) ctx.player();
            if (sp != null) {
                SkillReading.onClientCancel(sp);
            }
        });
    }
}
