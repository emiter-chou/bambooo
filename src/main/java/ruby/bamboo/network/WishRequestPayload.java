package ruby.bamboo.network;

import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.Identifier;
import ruby.bamboo.BambooMod;

public record WishRequestPayload(String text) implements CustomPacketPayload {
    public static final CustomPacketPayload.Type<WishRequestPayload> TYPE =
            new CustomPacketPayload.Type<>(Identifier.fromNamespaceAndPath(BambooMod.MOD_ID, "wish_request"));

    public static final StreamCodec<ByteBuf, WishRequestPayload> STREAM_CODEC = StreamCodec.composite(
            ByteBufCodecs.STRING_UTF8, WishRequestPayload::text,
            WishRequestPayload::new);

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
