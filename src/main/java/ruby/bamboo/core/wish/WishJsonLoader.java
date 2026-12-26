package ruby.bamboo.core.wish;

import net.minecraft.resources.FileToIdConverter;
import net.minecraft.util.ExtraCodecs;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.mojang.logging.LogUtils;
import net.minecraft.resources.Identifier;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.server.packs.resources.SimpleJsonResourceReloadListener;
import net.minecraft.util.profiling.ProfilerFiller;
import net.neoforged.neoforge.event.AddServerReloadListenersEvent;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import org.slf4j.Logger;
import ruby.bamboo.BambooMod;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * datapack JSON loader for bamboo_wish.
 * port-spec-wish §6 準拠。
 */
@EventBusSubscriber(modid = BambooMod.MOD_ID)
public class WishJsonLoader extends SimpleJsonResourceReloadListener<JsonElement> {

    private static final Logger LOGGER = LogUtils.getLogger();
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().disableHtmlEscaping().create();

    public static final WishJsonLoader INSTANCE = new WishJsonLoader();

    private WishJsonLoader() {
        super(ExtraCodecs.JSON, FileToIdConverter.json("bamboo_wish"));
    }

    @SubscribeEvent
    public static void onAddReloadListener(AddServerReloadListenersEvent event) {
        event.addListener(Identifier.fromNamespaceAndPath(BambooMod.MOD_ID, "bamboo_wish"), INSTANCE);
    }

    @Override
    protected void apply(Map<Identifier, JsonElement> map, ResourceManager manager, ProfilerFiller profiler) {
        List<WishEntry> newEntries = new ArrayList<>();
        List<String> newPrefixes = new ArrayList<>(List.of("アイテム", "あいてむ", "item", "物品"));

        for (Map.Entry<Identifier, JsonElement> e : map.entrySet()) {
            Identifier rl = e.getKey();
            JsonElement elem = e.getValue();
            if (!elem.isJsonObject()) {
                continue;
            }
            JsonObject obj = elem.getAsJsonObject();
            // _meta.json
            if (rl.getPath().endsWith("_meta")) {
                if (obj.has("itemPrefixAliases") && obj.get("itemPrefixAliases").isJsonArray()) {
                    JsonArray arr = obj.getAsJsonArray("itemPrefixAliases");
                    newPrefixes.clear();
                    for (JsonElement a : arr) {
                        try {
                            newPrefixes.add(a.getAsString());
                        } catch (Exception ex) {
                            LOGGER.warn("Invalid prefix alias {}", a);
                        }
                    }
                    LOGGER.info("Wish prefixes loaded: {}", newPrefixes);
                }
                continue;
            }

            // 複数エントリ形式 (transform.json 等): {"entries": [{...}, ...]}
            if (obj.has("entries") && obj.get("entries").isJsonArray()) {
                JsonArray entries = obj.getAsJsonArray("entries");
                for (JsonElement ee : entries) {
                    if (!ee.isJsonObject()) {
                        continue;
                    }
                    try {
                        WishEntry we = parseEntry(rl, ee.getAsJsonObject());
                        if (we != null) {
                            newEntries.add(we);
                        }
                    } catch (Exception ex) {
                        LOGGER.error("Failed to parse wish json entry in {}", rl, ex);
                    }
                }
                continue;
            }

            try {
                WishEntry we = parseEntry(rl, obj);
                if (we != null) {
                    newEntries.add(we);
                }
            } catch (Exception ex) {
                LOGGER.error("Failed to parse wish json {}", rl, ex);
            }
            continue;
        }

        WishManager.setEntries(newEntries, newPrefixes);
        LOGGER.info("Loaded {} wish entries", newEntries.size());
    }

    /** 単一エントリの解析。entries 配列要素と単体ファイルで共用する。 */
    private static WishEntry parseEntry(Identifier rl, JsonObject obj) {
        String id = obj.has("id") ? obj.get("id").getAsString() : rl.toString();
        String pattern = obj.has("pattern") ? obj.get("pattern").getAsString() : "";
        if (pattern.isEmpty()) {
            LOGGER.warn("Wish entry {} missing pattern, skipping", id);
            return null;
        }
        String match = obj.has("match") ? obj.get("match").getAsString() : "contains";
        boolean priority = obj.has("priority") && obj.get("priority").getAsBoolean();
        int weight = obj.has("weight") ? obj.get("weight").getAsInt() : 1;
        String message = obj.has("message") ? obj.get("message").getAsString() : null;
        List<WishEffect> effects = new ArrayList<>();

        if (obj.has("effect") && obj.get("effect").isJsonObject()) {
            JsonObject eobj = obj.getAsJsonObject("effect");
            String type = eobj.has("type") ? eobj.get("type").getAsString() : "";
            if (!type.isEmpty()) {
                JsonObject args = eobj.deepCopy();
                args.remove("type");
                effects.add(new WishEffect(type, args));
            }
        } else if (obj.has("effects") && obj.get("effects").isJsonArray()) {
            JsonArray arr = obj.getAsJsonArray("effects");
            for (JsonElement ee : arr) {
                if (!ee.isJsonObject()) continue;
                JsonObject eobj = ee.getAsJsonObject();
                String type = eobj.has("type") ? eobj.get("type").getAsString() : "";
                if (type.isEmpty()) continue;
                JsonObject args = eobj.deepCopy();
                args.remove("type");
                effects.add(new WishEffect(type, args));
            }
        } else {
            LOGGER.warn("Wish entry {} has no effect/effects", id);
            return null;
        }

        if (effects.isEmpty()) {
            LOGGER.warn("Wish entry {} has empty effects", id);
            return null;
        }

        return new WishEntry(id, pattern, match, priority, weight, message, effects);
    }
}
