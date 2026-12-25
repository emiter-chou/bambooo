package ruby.bamboo.core.fishing;

import net.minecraft.resources.FileToIdConverter;
import net.minecraft.util.ExtraCodecs;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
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
 * datapack loader for fishing/fish. Each file = one FishingEntry.
 * path: data/<namespace>/fishing/fish/<id>.json
 * If no files found, FishingManager keeps buildDefaultEntries fallback.
 */
@EventBusSubscriber(modid = BambooMod.MOD_ID)
public class FishingFishJsonLoader extends SimpleJsonResourceReloadListener<JsonElement> {

    private static final Logger LOGGER = LogUtils.getLogger();
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().disableHtmlEscaping().create();

    public static final FishingFishJsonLoader INSTANCE = new FishingFishJsonLoader();

    private FishingFishJsonLoader() {
        super(ExtraCodecs.JSON, FileToIdConverter.json("fishing/fish"));
    }

    @SubscribeEvent
    public static void onAddReloadListener(AddServerReloadListenersEvent event) {
        event.addListener(Identifier.fromNamespaceAndPath(BambooMod.MOD_ID, "fishing/fish"), INSTANCE);
    }

    @Override
    protected void apply(Map<Identifier, JsonElement> map, ResourceManager manager, ProfilerFiller profiler) {
        List<FishingEntry> loaded = new ArrayList<>();
        for (Map.Entry<Identifier, JsonElement> e : map.entrySet()) {
            Identifier rl = e.getKey();
            JsonElement elem = e.getValue();
            if (!elem.isJsonObject()) {
                LOGGER.warn("Fishing fish json {} not an object, skipping", rl);
                continue;
            }
            JsonObject obj = elem.getAsJsonObject();
            try {
                FishingEntry entry = parseEntry(rl, obj);
                if (entry != null) loaded.add(entry);
            } catch (Exception ex) {
                LOGGER.error("Failed to parse fishing fish json {}", rl, ex);
            }
        }
        if (loaded.isEmpty()) {
            LOGGER.warn("No fishing/fish json found, keeping default entries ({} entries)", FishingManager.getEntries().size());
            return;
        }
        FishingManager.setEntries(loaded);
        LOGGER.info("Loaded {} fishing fish entries", loaded.size());
    }

    private static FishingEntry parseEntry(Identifier rl, JsonObject obj) {
        // id: defaults to rl
        Identifier id = rl;
        if (obj.has("id")) {
            try {
                id = Identifier.parse(obj.get("id").getAsString());
            } catch (Exception ex) {
                LOGGER.warn("Invalid id in {}: {}", rl, obj.get("id").getAsString());
                return null;
            }
        }
        if (!obj.has("item")) {
            LOGGER.warn("Fishing fish {} missing 'item', skipping", rl);
            return null;
        }
        Identifier itemId;
        try {
            itemId = Identifier.parse(obj.get("item").getAsString());
        } catch (Exception ex) {
            LOGGER.warn("Invalid item in {}: {}", rl, obj.get("item").getAsString());
            return null;
        }
        String catStr = obj.has("category") ? obj.get("category").getAsString().toUpperCase() : "FISH";
        FishingEntry.Category category;
        try {
            category = FishingEntry.Category.valueOf(catStr);
        } catch (Exception ex) {
            LOGGER.warn("Invalid category {} in {}, default FISH", catStr, rl);
            category = FishingEntry.Category.FISH;
        }
        int weight = obj.has("weight") ? obj.get("weight").getAsInt() : 1;
        if (weight <= 0) weight = 1;
        int reqBitePower = obj.has("reqBitePower") ? obj.get("reqBitePower").getAsInt() : 0;
        boolean nightOnly = obj.has("nightOnly") && obj.get("nightOnly").getAsBoolean();
        int stamina = obj.has("stamina") ? obj.get("stamina").getAsInt() : 10;
        int power = obj.has("power") ? obj.get("power").getAsInt() : 1;
        String moveStr = obj.has("move") ? obj.get("move").getAsString().toUpperCase() : "SMOOTH";
        FishingEntry.MovePattern move;
        try {
            move = FishingEntry.MovePattern.valueOf(moveStr);
        } catch (Exception ex) {
            LOGGER.warn("Invalid move {} in {}, default SMOOTH", moveStr, rl);
            move = FishingEntry.MovePattern.SMOOTH;
        }
        String preferredBiomeTag = null;
        if (obj.has("preferredBiomeTag") && !obj.get("preferredBiomeTag").isJsonNull()) {
            preferredBiomeTag = obj.get("preferredBiomeTag").getAsString();
            if (preferredBiomeTag.isEmpty()) preferredBiomeTag = null;
        }
        float preferredMultiplier = obj.has("preferredMultiplier") ? obj.get("preferredMultiplier").getAsFloat() : 1f;
        if (preferredMultiplier <= 0) preferredMultiplier = 1f;

        return new FishingEntry(id, itemId, category, weight, reqBitePower, nightOnly, stamina, power, move, preferredBiomeTag, preferredMultiplier);
    }
}
