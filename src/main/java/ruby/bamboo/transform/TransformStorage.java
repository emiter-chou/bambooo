package ruby.bamboo.transform;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;

public class TransformStorage {
    public static final MapCodec<TransformStorage> MAP_CODEC = RecordCodecBuilder.mapCodec(i -> i.group(
            Codec.STRING.optionalFieldOf("type", "none").forGetter(s -> s.getType().id)
    ).apply(i, id -> new TransformStorage(TransformType.byId(id))));

    private TransformType type;

    public TransformStorage() {
        this.type = TransformType.NONE;
    }

    public TransformStorage(TransformType type) {
        this.type = type == null ? TransformType.NONE : type;
    }

    public TransformType getType() {
        return type;
    }

    public void setType(TransformType type) {
        this.type = type == null ? TransformType.NONE : type;
    }
}
