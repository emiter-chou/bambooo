package ruby.bamboo.network;

import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.Identifier;
import ruby.bamboo.BambooMod;

public record TransformSyncPayload(String typeId) implements CustomPacketPayload {
    public static final CustomPacketPayload.Type<TransformSyncPayload> TYPE =
            new CustomPacketPayload.Type<>(Identifier.fromNamespaceAndPath(BambooMod.MOD_ID, "transform_sync"));

    public static final StreamCodec<ByteBuf, TransformSyncPayload> STREAM_CODEC = StreamCodec.composite(
            ByteBufCodecs.STRING_UTF8, TransformSyncPayload::typeId,
            TransformSyncPayload::new);

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
