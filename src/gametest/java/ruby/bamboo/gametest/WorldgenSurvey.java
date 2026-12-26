package ruby.bamboo.gametest;

import java.util.Map;
import java.util.TreeMap;

import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraft.world.level.chunk.LevelChunkSection;

import ruby.bamboo.BambooMod;

/** 在真實地形產生新區塊，統計自然生成的模組方塊。只能用在存檔複本。 */
final class WorldgenSurvey {
    private static final int RADIUS = 11;

    private WorldgenSurvey() {
    }

    /** 記錄生態域搜尋點與修正後落點的狀況。 */
    static void landing(ServerPlayer player, String biomeName, BlockPos from) {
        ServerLevel level = null;
        for (ServerLevel l : player.level().getServer().getAllLevels()) {
            if (level == null && l.getChunkSource().getGenerator().getBiomeSource().possibleBiomes().stream()
                    .anyMatch(b -> b.is(Identifier.parse(biomeName)))) {
                level = l;
            }
        }
        if (level == null) {
            BambooMod.LOGGER.info("[landing] NODIM {}（現有維度 {}）", biomeName, player.level().getServer().levelKeys());
            return;
        }
        var key = ResourceKey.create(Registries.BIOME, Identifier.parse(biomeName));
        var hit = level.findClosestBiome3d(b -> b.is(key), from, 6400, 32, 64);
        if (hit == null) {
            BambooMod.LOGGER.info("[landing] NOTFOUND {}", biomeName);
            return;
        }
        BlockPos found = hit.getFirst();
        int floor = level.getChunkSource().getGenerator().getFirstFreeHeight(found.getX(), found.getZ(),
                net.minecraft.world.level.levelgen.Heightmap.Types.OCEAN_FLOOR_WG, level, level.getChunkSource().randomState());
        long start = System.nanoTime();
        BlockPos feet = ruby.bamboo.util.BiomeLanding.find(level, found, key);
        long ms = (System.nanoTime() - start) / 1000000;
        String result = feet == null ? "NONE" : ruby.bamboo.util.BiomeLanding.isSafe(level, feet) ? "LAND"
                : ruby.bamboo.util.BiomeLanding.isWaterSurface(level, feet) ? "WATER" : "DANGER";
        BambooMod.LOGGER.info("[landing] {} {} biome={} 搜尋點={}（{}） 落點={} {}ms", result, biomeName,
                feet != null && level.getBiome(feet).is(key), found.toShortString(), floor <= level.getSeaLevel() ? "水下" : "陸地",
                feet == null ? "-" : feet.toShortString(), ms);
    }

    static void run(ServerPlayer player, String biomeName) {
        ServerLevel level = (ServerLevel) player.level();
        var key = ResourceKey.create(Registries.BIOME, Identifier.parse(biomeName));
        // 從遠處找起，確保是新產生的區塊
        var hit = level.findClosestBiome3d(b -> b.is(key), new BlockPos(20000, 100, 20000), 6400, 32, 64);
        if (hit == null) {
            BambooMod.LOGGER.error("[worldgen] 找不到 {}", biomeName);
            return;
        }
        int cx = hit.getFirst().getX() >> 4;
        int cz = hit.getFirst().getZ() >> 4;
        Map<String, Integer> counts = new TreeMap<>();
        Map<String, Integer> trunks = new TreeMap<>();
        int chunks = 0;
        int inBiome = 0;
        int floating = 0;
        BlockPos tree = null;
        for (int x = cx - RADIUS; x <= cx + RADIUS; x++) {
            for (int z = cz - RADIUS; z <= cz + RADIUS; z++) {
                LevelChunk chunk = level.getChunk(x, z);
                chunks++;
                if (level.getBiome(new BlockPos(x * 16 + 8, 100, z * 16 + 8)).is(key)) {
                    inBiome++;
                }
                for (int i = 0; i < chunk.getSectionsCount(); i++) {
                    LevelChunkSection section = chunk.getSection(i);
                    if (!section.maybeHas(WorldgenSurvey::isMod)) {
                        continue;
                    }
                    int y0 = level.getSectionYFromSectionIndex(i) << 4;
                    for (int n = 0; n < 4096; n++) {
                        BlockState s = section.getBlockState(n & 15, n >> 8, n >> 4 & 15);
                        if (!isMod(s)) {
                            continue;
                        }
                        String name = BuiltInRegistries.BLOCK.getKey(s.getBlock()).getPath();
                        counts.merge(name, 1, Integer::sum);
                        BlockPos pos = new BlockPos(x * 16 + (n & 15), y0 + (n >> 8), z * 16 + (n >> 4 & 15));
                        if (name.endsWith("_log") && !level.getBlockState(pos.below()).is(s.getBlock())) {
                            if (level.getBlockState(pos.below()).is(BlockTags.SUPPORTS_VEGETATION)) {
                                trunks.merge(name, 1, Integer::sum);
                                tree = pos;
                            } else if (level.getBlockState(pos.below()).isAir()) {
                                floating++;
                            }
                        }
                    }
                }
            }
        }
        BambooMod.LOGGER.info("[worldgen] {}：{} 區塊（{} 個在此生態域），樹 {}，下方懸空的原木 {}（大樹側枝也算），方塊 {}",
                biomeName, chunks, inBiome, trunks, floating, counts);
        if (tree != null) {
            player.getAbilities().flying = true;
            player.onUpdateAbilities();
            player.connection.teleport(tree.getX() + 0.5, tree.getY() + 6, tree.getZ() + 14.5, 180, 15);
        }
    }

    private static BlockPos center;

    /** 前往第 index 個遠處的村莊並統計內容。 */
    static void village(ServerPlayer player, int index) {
        ServerLevel level = (ServerLevel) player.level();
        var key = ResourceKey.create(Registries.STRUCTURE, Identifier.fromNamespaceAndPath(BambooMod.MOD_ID, "village"));
        var structure = level.registryAccess().lookupOrThrow(Registries.STRUCTURE).getOrThrow(key);
        BlockPos from = new BlockPos(index == 0 ? 20000 : -20000, 100, 20000);
        BlockPos hit = level.findNearestMapStructure(net.minecraft.core.HolderSet.direct(structure), from, 30, false);
        if (hit == null) {
            BambooMod.LOGGER.error("[worldgen] {} 附近找不到村莊", from);
            return;
        }
        var chunk = level.getChunkAt(hit);
        var start = chunk.getStartForStructure(structure.value());
        var box = start.getBoundingBox();
        for (int x = (box.minX() >> 4) - 1; x <= (box.maxX() >> 4) + 1; x++) {
            for (int z = (box.minZ() >> 4) - 1; z <= (box.maxZ() >> 4) + 1; z++) {
                level.getChunk(x, z);
            }
        }
        Map<String, Integer> counts = new TreeMap<>();
        BlockPos.betweenClosedStream(box).forEach(p -> {
            BlockState s = level.getBlockState(p);
            if (isMod(s) || s.is(net.minecraft.world.level.block.Blocks.CHEST) || s.is(net.minecraft.world.level.block.Blocks.BELL)
                    || s.is(net.minecraft.world.level.block.Blocks.JIGSAW) || s.is(BlockTags.BEDS)) {
                counts.merge(BuiltInRegistries.BLOCK.getKey(s.getBlock()).getPath(), 1, Integer::sum);
            }
        });
        var area = net.minecraft.world.phys.AABB.of(box);
        int villagers = level.getEntitiesOfClass(net.minecraft.world.entity.npc.villager.Villager.class, area).size();
        int scrolls = level.getEntitiesOfClass(ruby.bamboo.entity.KakezikuEntity.class, area).size();
        center = new BlockPos((box.minX() + box.maxX()) / 2, 0, (box.minZ() + box.maxZ()) / 2);
        center = level.getHeightmapPos(net.minecraft.world.level.levelgen.Heightmap.Types.WORLD_SURFACE, center);
        BambooMod.LOGGER.info("[worldgen] 村莊 {}：距起點 {}，部件 {}，村民 {}，掛軸 {}，方塊 {}", hit,
                (int) Math.sqrt(hit.distToCenterSqr(from.getX(), hit.getY(), from.getZ())), start.getPieces().size(), villagers, scrolls, counts);
        fly(player, center.getX() + 0.5, center.getY() + 14, center.getZ() + 36, 180, 25);
    }

    static void villageTop(ServerPlayer player) {
        if (center != null) {
            fly(player, center.getX() + 0.5, center.getY() + 45, center.getZ() + 0.5, 180, 90);
        }
    }

    private static void fly(ServerPlayer player, double x, double y, double z, float yaw, float pitch) {
        player.getAbilities().flying = true;
        player.onUpdateAbilities();
        player.connection.teleport(x, y, z, yaw, pitch);
    }

    private static boolean isMod(BlockState s) {
        return BuiltInRegistries.BLOCK.getKey(s.getBlock()).getNamespace().equals(BambooMod.MOD_ID);
    }
}
