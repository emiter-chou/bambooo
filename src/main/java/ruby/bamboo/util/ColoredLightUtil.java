package ruby.bamboo.util;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.LevelChunk;
import ruby.bamboo.api.ILightColor;
import ruby.bamboo.capability.ColoredLightStorage;
import ruby.bamboo.core.init.BambooAttachments;

public final class ColoredLightUtil {
    private ColoredLightUtil() {
    }

    public static void updateLight(Level level, BlockPos pos, BlockState state) {
        if (!level.isLoaded(pos)) {
            return;
        }
        LevelChunk chunk = level.getChunkAt(pos);
        ColoredLightStorage storage = chunk.getData(BambooAttachments.COLORED_LIGHT.get());
        if (state.getBlock() instanceof ILightColor lightColor) {
            storage.set(pos, lightColor.getLightColor(state, level, pos));
        } else {
            storage.remove(pos);
        }
    }

    public static int getLightColor(Level level, BlockPos pos) {
        if (!level.isLoaded(pos)) {
            return 0xFFFFFF;
        }
        LevelChunk chunk = level.getChunkAt(pos);
        ColoredLightStorage storage = chunk.getData(BambooAttachments.COLORED_LIGHT.get());
        return storage.get(pos);
    }
}
