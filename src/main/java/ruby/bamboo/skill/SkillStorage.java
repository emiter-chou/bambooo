package ruby.bamboo.skill;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.EnumMap;
import java.util.HashMap;
import java.util.Map;

public class SkillStorage {
    public static final MapCodec<SkillStorage> MAP_CODEC = RecordCodecBuilder.mapCodec(i -> i.group(
            Codec.unboundedMap(Codec.STRING, Codec.INT).optionalFieldOf("levels", Map.of()).forGetter(SkillStorage::levelsToMap),
            Codec.unboundedMap(Codec.STRING, Codec.INT).optionalFieldOf("xp", Map.of()).forGetter(SkillStorage::xpToMap)
    ).apply(i, SkillStorage::new));

    private final EnumMap<SkillType, Integer> levels = new EnumMap<>(SkillType.class);
    private final EnumMap<SkillType, Integer> xp = new EnumMap<>(SkillType.class);

    public SkillStorage() {
    }

    public SkillStorage(Map<String, Integer> lvlMap, Map<String, Integer> xpMap) {
        lvlMap.forEach((k, v) -> {
            SkillType t = SkillType.byId(k);
            if (t != null) {
                levels.put(t, v);
            }
        });
        xpMap.forEach((k, v) -> {
            SkillType t = SkillType.byId(k);
            if (t != null) {
                xp.put(t, v);
            }
        });
    }

    private Map<String, Integer> levelsToMap() {
        Map<String, Integer> m = new HashMap<>();
        levels.forEach((k, v) -> m.put(k.getId(), v));
        return m;
    }

    private Map<String, Integer> xpToMap() {
        Map<String, Integer> m = new HashMap<>();
        xp.forEach((k, v) -> m.put(k.getId(), v));
        return m;
    }

    public int getLevel(SkillType type) {
        return levels.getOrDefault(type, 0);
    }

    public int getXp(SkillType type) {
        return xp.getOrDefault(type, 0);
    }

    public boolean addXp(SkillType type, int amount) {
        int lvl = getLevel(type);
        if (lvl >= SkillType.DEFAULT_MAX_LEVEL) {
            return false;
        }
        int cur = getXp(type) + amount;
        boolean leveled = false;
        while (lvl < SkillType.DEFAULT_MAX_LEVEL && cur >= SkillType.requiredFor(lvl)) {
            cur -= SkillType.requiredFor(lvl);
            lvl++;
            leveled = true;
        }
        levels.put(type, lvl);
        xp.put(type, lvl >= SkillType.DEFAULT_MAX_LEVEL ? 0 : cur);
        return leveled;
    }
}
