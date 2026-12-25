package ruby.bamboo.capability;

import java.util.Collections;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import net.minecraft.core.BlockPos;

public class ColoredLightStorage {
    private final Map<Long, Integer> colors = new ConcurrentHashMap<>();

    public void set(BlockPos pos, int rgb) {
        colors.put(pos.asLong(), rgb & 0xFFFFFF);
    }

    public int get(BlockPos pos) {
        return colors.getOrDefault(pos.asLong(), 0xFFFFFF);
    }

    public void remove(BlockPos pos) {
        colors.remove(pos.asLong());
    }

    public boolean contains(BlockPos pos) {
        return colors.containsKey(pos.asLong());
    }

    public boolean isEmpty() {
        return colors.isEmpty();
    }

    public Map<Long, Integer> getAll() {
        return Collections.unmodifiableMap(colors);
    }
}
