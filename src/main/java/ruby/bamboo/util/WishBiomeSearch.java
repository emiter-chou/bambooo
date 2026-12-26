package ruby.bamboo.util;

import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerLevel;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * バイオーム名の動的検索。日本語別名（ひらがな正規化）＋英語でマッチ。
 * WishManager のバイオーム願い用。
 */
public final class WishBiomeSearch {

    private static final Map<Identifier, List<String>> BIOME_ALIASES = new HashMap<>();

    static {
        // Overworld
        add("minecraft:plains", "平原", "へいげん", "plains");
        add("minecraft:sunflower_plains", "ひまわり平原", "sunflower");
        add("minecraft:snowy_plains", "雪原", "ゆきげん", "雪の平原", "snowy plains", "snowy");
        add("minecraft:ice_spikes", "氷のトゲ", "ice spikes");
        add("minecraft:desert", "砂漠", "さばく", "desert");
        add("minecraft:swamp", "湿地", "しつち", "沼", "swamp");
        add("minecraft:mangrove_swamp", "マングローブの沼地", "mangrove");
        add("minecraft:forest", "森", "もり", "forest");
        add("minecraft:flower_forest", "花の森", "flower forest");
        add("minecraft:birch_forest", "樺の森", "かばのもり", "birch");
        add("minecraft:dark_forest", "暗い森", "くらいもり", "dark forest");
        add("minecraft:old_growth_birch_forest", "樺の原生林", "old birch");
        add("minecraft:old_growth_pine_taiga", "マツの原生林", "pine taiga");
        add("minecraft:old_growth_spruce_taiga", "トウヒの原生林", "spruce taiga");
        add("minecraft:taiga", "タイガ", "taiga");
        add("minecraft:snowy_taiga", "雪のタイガ", "snowy taiga");
        add("minecraft:savanna", "サバンナ", "savanna");
        add("minecraft:savanna_plateau", "サバンナの高原", "savanna plateau");
        add("minecraft:windswept_hills", "山岳", "さんがく", "山", "やま", "hills", "windswept hills", "mountain");
        add("minecraft:windswept_gravelly_hills", "風化した山岳", "gravelly hills");
        add("minecraft:windswept_forest", "風化した森", "windswept forest");
        add("minecraft:windswept_savanna", "風化したサバンナ");
        add("minecraft:jungle", "ジャングル", "jungle");
        add("minecraft:sparse_jungle", "疎なジャングル", "sparse jungle");
        add("minecraft:bamboo_jungle", "竹林", "ちくりん", "竹ジャングル", "bamboo jungle");
        add("minecraft:river", "川", "かわ", "river");
        add("minecraft:frozen_river", "凍った川", "frozen river");
        add("minecraft:beach", "浜辺", "はまべ", "砂浜", "beach");
        add("minecraft:snowy_beach", "雪の浜辺", "snowy beach");
        add("minecraft:stony_shore", "石の海岸", "stony shore");
        add("minecraft:ocean", "海洋", "かいよう", "海", "うみ", "ocean");
        add("minecraft:cold_ocean", "冷たい海洋", "cold ocean");
        add("minecraft:deep_ocean", "深海", "deep ocean");
        add("minecraft:lukewarm_ocean", "ぬるい海洋", "lukewarm");
        add("minecraft:warm_ocean", "暖かい海洋", "warm ocean");
        add("minecraft:deep_cold_ocean", "深い冷たい海洋");
        add("minecraft:deep_lukewarm_ocean", "深いぬるい海洋");
        add("minecraft:deep_frozen_ocean", "深い凍った海洋");
        add("minecraft:frozen_ocean", "凍った海洋", "frozen ocean");
        add("minecraft:mushroom_fields", "きのこ島", "mushroom", "きのこげんや");
        add("minecraft:badlands", "荒地", "あれち", "メサ", "badlands", "mesa");
        add("minecraft:eroded_badlands", "浸食された荒地", "eroded badlands");
        add("minecraft:wooded_badlands", "森のある荒地", "wooded badlands");
        add("minecraft:dripstone_caves", "鍾乳洞", "しょうにゅうどう", "dripstone");
        add("minecraft:lush_caves", "繁茂した洞窟", "lush caves");
        add("minecraft:deep_dark", "深層暗黒", "deep dark");
        add("minecraft:meadow", "草地", "くさち", "meadow");
        add("minecraft:grove", "林", "はやし", "grove");
        add("minecraft:snowy_slopes", "雪の斜面", "snowy slopes");
        add("minecraft:frozen_peaks", "凍った山頂", "frozen peaks");
        add("minecraft:jagged_peaks", "尖った山頂", "jagged peaks");
        add("minecraft:stony_peaks", "石の山頂", "stony peaks");
        add("minecraft:cherry_grove", "桜の林", "さくらのもり", "cherry grove", "桜");
        // Nether
        add("minecraft:nether_wastes", "ネザーの荒地", "ネザー荒地", "nether wastes", "ネザー");
        add("minecraft:soul_sand_valley", "ソウルサンドの谷", "soul sand valley", "ソウルサンドバレー");
        add("minecraft:crimson_forest", "真紅の森", "しんくのもり", "crimson forest", "真紅");
        add("minecraft:warped_forest", "歪んだ森", "ゆがんだもり", "warped forest", "歪み");
        add("minecraft:basalt_deltas", "玄武岩の三角州", "げんぶがん", "玄武岩", "basalt deltas");
        // End
        add("minecraft:the_end", "エンド", "the end", "end");
        add("minecraft:end_highlands", "エンドの高地", "end highlands");
        add("minecraft:end_midlands", "エンドの中地", "end midlands");
        add("minecraft:small_end_islands", "小さなエンド島", "small end islands");
        add("minecraft:end_barrens", "エンドの荒地", "end barrens");
        // 繁體中文・簡體中文（原版譯名與常用簡稱；平原、雪原、森林、竹林、海洋、深海與日文同形）
        add("minecraft:sunflower_plains", "向日葵");
        add("minecraft:ice_spikes", "冰刺");
        add("minecraft:desert", "沙漠");
        add("minecraft:swamp", "沼澤", "沼泽");
        add("minecraft:mangrove_swamp", "紅樹林", "红树林");
        add("minecraft:flower_forest", "繁花森林");
        add("minecraft:birch_forest", "樺木森林", "桦木森林");
        add("minecraft:dark_forest", "黑森林");
        add("minecraft:old_growth_birch_forest", "原生樺木森林", "原始桦木森林");
        add("minecraft:old_growth_pine_taiga", "原生松木針葉林", "原始松木针叶林");
        add("minecraft:old_growth_spruce_taiga", "原生杉木針葉林", "原始云杉针叶林");
        add("minecraft:taiga", "針葉林", "针叶林");
        add("minecraft:snowy_taiga", "冰雪針葉林", "积雪针叶林");
        add("minecraft:savanna", "莽原", "热带草原");
        add("minecraft:savanna_plateau", "莽原高地", "热带高原");
        add("minecraft:windswept_hills", "風蝕丘陵", "风袭丘陵");
        add("minecraft:windswept_gravelly_hills", "風蝕礫質丘陵", "风袭沙砾丘陵");
        add("minecraft:windswept_forest", "風蝕森林", "风袭森林");
        add("minecraft:windswept_savanna", "風蝕莽原", "风袭热带草原");
        add("minecraft:jungle", "叢林", "丛林");
        add("minecraft:sparse_jungle", "稀疏叢林", "稀疏丛林");
        add("minecraft:river", "河");
        add("minecraft:frozen_river", "寒凍河流", "冻河");
        add("minecraft:beach", "沙灘", "沙滩");
        add("minecraft:snowy_beach", "冰雪沙灘", "积雪沙滩");
        add("minecraft:stony_shore", "石岸");
        add("minecraft:cold_ocean", "寒冷海洋", "冷水海洋");
        add("minecraft:lukewarm_ocean", "溫和海洋", "温水海洋");
        add("minecraft:warm_ocean", "溫暖海洋", "暖水海洋");
        add("minecraft:deep_cold_ocean", "寒冷深海", "冷水深海");
        add("minecraft:deep_lukewarm_ocean", "溫和深海", "温水深海");
        add("minecraft:deep_frozen_ocean", "寒凍深海", "冰冻深海");
        add("minecraft:frozen_ocean", "寒凍海洋", "冻洋");
        add("minecraft:mushroom_fields", "蘑菇地", "蘑菇島", "蘑菇岛");
        add("minecraft:badlands", "惡地", "恶地");
        add("minecraft:eroded_badlands", "侵蝕惡地", "风蚀恶地");
        add("minecraft:wooded_badlands", "疏林惡地", "疏林恶地");
        add("minecraft:dripstone_caves", "鐘乳石", "溶洞", "钟乳石");
        add("minecraft:lush_caves", "蒼鬱洞窟", "繁茂洞穴");
        add("minecraft:deep_dark", "深淵", "深暗之域");
        add("minecraft:meadow", "草甸");
        add("minecraft:grove", "雪林");
        add("minecraft:snowy_slopes", "雪坡", "积雪山坡");
        add("minecraft:frozen_peaks", "霜凍山峰", "冰封山峰");
        add("minecraft:jagged_peaks", "尖峭山峰");
        add("minecraft:stony_peaks", "裸岩山峰");
        add("minecraft:cherry_grove", "櫻花樹林", "櫻花林", "樱花树林", "樱花林");
        add("minecraft:nether_wastes", "地獄", "下界");
        add("minecraft:soul_sand_valley", "靈魂砂谷", "灵魂沙峡谷");
        add("minecraft:crimson_forest", "緋紅森林", "绯红森林");
        add("minecraft:warped_forest", "扭曲森林", "诡异森林");
        add("minecraft:basalt_deltas", "玄武岩三角洲");
        add("minecraft:the_end", "終界", "末地");
        add("minecraft:end_highlands", "終界高地", "末地高地");
        add("minecraft:end_midlands", "終界平地", "末地内陆");
        add("minecraft:small_end_islands", "終界小島", "末地小型岛屿");
        add("minecraft:end_barrens", "終界荒地", "末地荒地");
    }

    private static void add(String rl, String... aliases) {
        Identifier id = Identifier.parse(rl);
        List<String> list = BIOME_ALIASES.computeIfAbsent(id, k -> new ArrayList<>());
        for (String a : aliases) list.add(a);
        // also add rl path itself as alias
        list.add(id.getPath());
        list.add(id.toString());
    }

    private WishBiomeSearch() {}

    /**
     * normalizedInput (WishNormalizer済み) から最も適したバイオームを返す。見つからなければ null。
     * 長い別名を優先（「暗い森」 > 「森」）。
     */
    public static Identifier findBest(String normalizedInput, ServerLevel level) {
        if (normalizedInput == null || normalizedInput.isEmpty()) return null;
        String normInput = normalizedInput;
        Identifier best = null;
        int bestLen = -1;
        for (Map.Entry<Identifier, List<String>> e : BIOME_ALIASES.entrySet()) {
            Identifier rl = e.getKey();
            for (String alias : e.getValue()) {
                String normAlias = WishNormalizer.normalize(alias);
                if (normAlias.isEmpty()) continue;
                if (normInput.contains(normAlias)) {
                    int len = normAlias.length();
                    // prefer longer alias (more specific)
                    if (len > bestLen) {
                        // also ensure biome exists in registry (avoid stale)
                        var key = ResourceKey.create(Registries.BIOME, rl);
                        var reg = level.registryAccess().lookupOrThrow(Registries.BIOME);
                        if (reg.containsKey(key) || rl.getNamespace().equals("minecraft")) {
                            best = rl;
                            bestLen = len;
                        }
                    }
                }
            }
        }
        return best;
    }
}
