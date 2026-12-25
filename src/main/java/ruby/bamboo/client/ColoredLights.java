package ruby.bamboo.client;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.Deque;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.core.BlockPos;
import net.minecraft.core.SectionPos;
import net.minecraft.util.ARGB;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraft.world.level.chunk.LevelChunkSection;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.event.level.ChunkEvent;
import ruby.bamboo.api.ILightColor;
import ruby.bamboo.core.config.ColoredLightConfig;

/**
 * 間接照明的彩色光：把光源附近的方塊染上燈的顏色。
 * 主執行緒維護光源清單，區段建網格的執行緒只讀取。
 */
@EventBusSubscriber(value = Dist.CLIENT)
public final class ColoredLights {
    private static final int RADIUS = 12;

    /** 區塊 → 光源位置與顏色 */
    private static final Map<Long, Map<BlockPos, Integer>> LIGHTS = new ConcurrentHashMap<>();
    private static final Deque<SectionPos> DIRTY = new ArrayDeque<>();
    private static ClientLevel level;
    private static int lastDaylight = -1;
    private static volatile float strength = 1.0F;

    private ColoredLights() {
    }

    // ---- 光源清單 ----

    @SubscribeEvent
    public static void onChunkLoad(ChunkEvent.Load event) {
        if (!(event.getLevel() instanceof ClientLevel) || !(event.getChunk() instanceof LevelChunk chunk)) {
            return;
        }
        Map<BlockPos, Integer> found = new ConcurrentHashMap<>();
        LevelChunkSection[] sections = chunk.getSections();
        for (int i = 0; i < sections.length; i++) {
            LevelChunkSection section = sections[i];
            if (section.hasOnlyAir() || !section.maybeHas(s -> s.getBlock() instanceof ILightColor)) {
                continue;
            }
            BlockPos origin = SectionPos.of(chunk.getPos(), chunk.getSectionYFromSectionIndex(i)).origin();
            for (BlockPos p : BlockPos.betweenClosed(0, 0, 0, 15, 15, 15)) {
                BlockState state = section.getBlockState(p.getX(), p.getY(), p.getZ());
                if (state.getBlock() instanceof ILightColor light) {
                    BlockPos pos = origin.offset(p);
                    found.put(pos, light.getLightColor(state, chunk, pos));
                }
            }
        }
        long key = chunk.getPos().pack();
        Map<BlockPos, Integer> old = found.isEmpty() ? LIGHTS.remove(key) : LIGHTS.put(key, found);
        // 隔壁區塊可能已經畫好了，補上新光源的顏色
        if (!found.equals(old == null ? Map.of() : old)) {
            found.keySet().forEach(pos -> markAround(pos, RADIUS));
        }
    }

    @SubscribeEvent
    public static void onChunkUnload(ChunkEvent.Unload event) {
        if (event.getLevel() instanceof ClientLevel) {
            LIGHTS.remove(event.getChunk().getPos().pack());
        }
    }

    /** 客戶端方塊改變時由 mixin 呼叫。 */
    public static void onBlockChanged(ClientLevel changed, BlockPos pos, BlockState oldState, BlockState newState) {
        boolean was = oldState.getBlock() instanceof ILightColor;
        if (!was && !(newState.getBlock() instanceof ILightColor) || oldState.getBlock() == newState.getBlock()) {
            return;
        }
        long key = ChunkPos.pack(pos);
        if (newState.getBlock() instanceof ILightColor light) {
            LIGHTS.computeIfAbsent(key, k -> new ConcurrentHashMap<>()).put(pos.immutable(), light.getLightColor(newState, changed, pos));
        } else if (LIGHTS.get(key) instanceof Map<BlockPos, Integer> chunk) {
            chunk.remove(pos);
        }
        markAround(pos, RADIUS);
    }

    private static void markAround(BlockPos pos, int radius) {
        Minecraft.getInstance().levelExtractor.setSectionRangeDirty(
                pos.getX() - radius >> 4, pos.getY() - radius >> 4, pos.getZ() - radius >> 4,
                pos.getX() + radius >> 4, pos.getY() + radius >> 4, pos.getZ() + radius >> 4);
    }

    // ---- 顏色 ----

    /** 這個位置的方塊要乘上的顏色；沒有光源時為 -1（白）。 */
    public static int tint(BlockPos pos) {
        if (LIGHTS.isEmpty()) {
            return -1;
        }
        float r = 1.0F;
        float g = 1.0F;
        float b = 1.0F;
        float total = 0.0F;
        for (int cx = pos.getX() - RADIUS >> 4; cx <= pos.getX() + RADIUS >> 4; cx++) {
            for (int cz = pos.getZ() - RADIUS >> 4; cz <= pos.getZ() + RADIUS >> 4; cz++) {
                Map<BlockPos, Integer> lights = LIGHTS.get(ChunkPos.pack(cx, cz));
                if (lights == null) {
                    continue;
                }
                for (Map.Entry<BlockPos, Integer> light : lights.entrySet()) {
                    double distSqr = light.getKey().distSqr(pos);
                    if (distSqr > RADIUS * RADIUS) {
                        continue;
                    }
                    // 濾色混合：顏色越多越接近白
                    float weight = 1.0F / (1.0F + (float) Math.sqrt(distSqr));
                    r *= 1.0F - ARGB.redFloat(light.getValue()) * weight;
                    g *= 1.0F - ARGB.greenFloat(light.getValue()) * weight;
                    b *= 1.0F - ARGB.blueFloat(light.getValue()) * weight;
                    total += weight;
                }
            }
        }
        if (total == 0.0F) {
            return -1;
        }
        // 與白色混合後把最亮的色版拉回 1，只改色相、不變暗
        float alpha = Math.min(1.0F, total) * 0.8F * strength;
        r = 1.0F - r * alpha;
        g = 1.0F - g * alpha;
        b = 1.0F - b * alpha;
        float max = Math.max(r, Math.max(g, b));
        return ARGB.colorFromFloat(1.0F, r / max, g / max, b / max);
    }

    // ---- 白天減弱 ----

    /** 白天的程度：夜晚 0、正午 1；沒有天空的維度一律 0。 */
    public static float daylight(Level level) {
        if (!level.dimensionType().hasSkyLight()) {
            return 0.0F;
        }
        float d = (float) Math.max(0.0D, Math.sin(Math.floorMod(level.getOverworldClockTime(), 24000L) / 24000.0D * Math.PI * 2.0D));
        return d * d * (3.0F - 2.0F * d);
    }

    @SubscribeEvent
    public static void onTick(ClientTickEvent.Post event) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.level != level) {
            level = mc.level;
            DIRTY.clear();
            lastDaylight = -1;
            if (level == null) {
                LIGHTS.clear();
            }
        }
        if (level == null || mc.player == null) {
            return;
        }
        ColoredLightConfig.Client config = ColoredLightConfig.CLIENT;
        for (int i = 0; i < config.sectionsPerTick.get() && !DIRTY.isEmpty(); i++) {
            SectionPos s = DIRTY.poll();
            mc.levelExtractor.setSectionDirty(s.x(), s.y(), s.z());
        }
        // 分級，只有跨級時才重畫；白天正中與夜晚都不變
        int levels = config.daylightLevels.get();
        boolean suppress = config.daylightSuppressEnabled.get();
        int now = suppress ? Math.min(levels, (int) (daylight(level) * levels)) : 0;
        float next = suppress ? 1.0F - (float) now / levels * config.daylightSuppressRate.get().floatValue() : 1.0F;
        if (now == lastDaylight && next == strength) {
            return;
        }
        lastDaylight = now;
        strength = next;
        int radius = config.dirtyRadius.get();
        Set<SectionPos> sections = new LinkedHashSet<>();
        for (Map<BlockPos, Integer> chunk : LIGHTS.values()) {
            for (BlockPos p : chunk.keySet()) {
                SectionPos.betweenClosedStream(p.getX() - radius >> 4, p.getY() - radius >> 4, p.getZ() - radius >> 4,
                        p.getX() + radius >> 4, p.getY() + radius >> 4, p.getZ() + radius >> 4).forEach(sections::add);
            }
        }
        List<SectionPos> sorted = new ArrayList<>(sections);
        BlockPos center = mc.player.blockPosition();
        sorted.sort(Comparator.comparingDouble(s -> s.center().distSqr(center)));
        DIRTY.clear();
        DIRTY.addAll(sorted);
    }
}
