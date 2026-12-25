package ruby.bamboo.network;

import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.Identifier;
import ruby.bamboo.BambooMod;

public record KaginawaInputPayload(boolean reelIn, boolean jump) implements CustomPacketPayload {
    public static final CustomPacketPayload.Type<KaginawaInputPayload> TYPE =
            new CustomPacketPayload.Type<>(Identifier.fromNamespaceAndPath(BambooMod.MOD_ID, "kaginawa_input"));

    public static final StreamCodec<ByteBuf, KaginawaInputPayload> STREAM_CODEC = StreamCodec.composite(
            ByteBufCodecs.BOOL, KaginawaInputPayload::reelIn,
            ByteBufCodecs.BOOL, KaginawaInputPayload::jump,
            KaginawaInputPayload::new);

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
