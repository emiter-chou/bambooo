package ruby.bamboo.block.entity;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.world.level.block.state.BlockState;

public record MiniatureCell(int x, int y, int z, BlockState state) {
    public static final Codec<MiniatureCell> CODEC = RecordCodecBuilder.create(i -> i.group(
            Codec.INT.fieldOf("x").forGetter(MiniatureCell::x),
            Codec.INT.fieldOf("y").forGetter(MiniatureCell::y),
            Codec.INT.fieldOf("z").forGetter(MiniatureCell::z),
            BlockState.CODEC.fieldOf("state").forGetter(MiniatureCell::state)
    ).apply(i, MiniatureCell::new));
}
