package ruby.bamboo.core.wish;

import net.minecraft.network.chat.Component;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * 許願選單的內容，client 畫面與伺服器共用。
 * client 只送 {@link Choice#key()}，伺服器在這裡查到對應的願望後執行，所以選單不受語言與關鍵字影響。
 */
public final class WishMenu {

    private static final String LANG = "bamboomod.wish.menu.";

    /**
     * @param label   格子上的短名稱
     * @param sentence 完整的願望，用於確認文字與全服廣播
     * @param entryId 要執行的 bamboo_wish 條目；傳送類為 null
     * @param biome   要傳送的生態域；其他類為 null
     */
    public record Choice(String key, String icon, Component label, Component sentence, @Nullable String entryId, @Nullable String biome) {
    }

    public record Category(String id, String icon, List<Choice> choices) {
        public Component label() {
            return Component.translatable(LANG + "category." + id);
        }
    }

    public static final List<Category> CATEGORIES;
    private static final Map<String, Choice> BY_KEY = new LinkedHashMap<>();

    static {
        List<Category> list = new ArrayList<>();

        List<Choice> friends = new ArrayList<>();
        for (String id : List.of("wolf", "cat", "horse", "panda", "parrot")) {
            friends.add(mob("friend", id, "wish/friend" + (id.equals("wolf") ? "" : "_" + id), "befriend"));
        }
        friends.add(companion("dolphin"));
        friends.add(companion("llama"));
        for (String id : List.of("chicken", "cow", "pig", "sheep")) {
            friends.add(mob("friend", id, "wish/mob_" + id, "befriend"));
        }
        list.add(new Category("friend", "minecraft:bone", List.copyOf(friends)));

        List<Choice> transforms = new ArrayList<>();
        transforms.add(simple("transform", "human", "minecraft:player_head", "wish/untransform"));
        // 小朋友熟悉的動物排前面
        for (String id : List.of("cat", "wolf", "fox", "rabbit", "pig", "cow", "sheep", "chicken", "horse", "panda",
                "goat", "ocelot", "parrot", "bee", "bat", "frog", "turtle", "dolphin", "squid", "glow_squid", "axolotl",
                "allay", "iron_golem", "snow_golem", "villager", "slime", "creeper", "zombie", "skeleton", "spider",
                "enderman", "witch", "ghast", "blaze", "phantom", "strider", "magma_cube", "warden", "ravager", "shulker",
                "guardian", "elder_guardian", "husk", "drowned", "stray", "wither_skeleton", "zombie_villager",
                "piglin", "piglin_brute", "zombified_piglin", "hoglin", "zoglin", "pillager", "vindicator", "evoker",
                "vex", "cave_spider", "endermite", "silverfish")) {
            transforms.add(mob("transform", id, "wish/transform_" + id, "become"));
        }
        list.add(new Category("transform", "minecraft:carved_pumpkin", List.copyOf(transforms)));

        list.add(new Category("power", "minecraft:potion", List.of(
                simple("power", "speed", "minecraft:sugar", "wish/potion_speed"),
                simple("power", "jump", "minecraft:rabbit_foot", "wish/potion_jump"),
                simple("power", "strength", "minecraft:blaze_powder", "wish/potion_strength"),
                simple("power", "tough", "minecraft:iron_chestplate", "wish/potion_tough"),
                simple("power", "night", "minecraft:golden_carrot", "wish/potion_night"),
                simple("power", "breath", "minecraft:pufferfish", "wish/potion_breath"),
                simple("power", "fireproof", "minecraft:magma_cream", "wish/potion_fireproof"),
                simple("power", "luck", "minecraft:emerald", "wish/potion_luck"),
                simple("power", "fly", "minecraft:feather", "wish/fly"))));

        list.add(new Category("treasure", "minecraft:chest", List.of(
                simple("treasure", "diamond", "minecraft:diamond", "wish/zh_diamond"),
                simple("treasure", "gold", "minecraft:gold_ingot", "wish/gold"),
                simple("treasure", "chest", "minecraft:chest", "wish/treasure"),
                simple("treasure", "coin", "bamboomod:gacha_coin", "wish/zh_coin"),
                simple("treasure", "katana", "bamboomod:commonkatana", "wish/zh_katana"),
                simple("treasure", "maid", "bamboomod:maid_clothes", "wish/zh_maid"),
                simple("treasure", "sakura", "bamboomod:sakura_gem", "wish/zh_sakura"),
                simple("treasure", "elytra", "minecraft:elytra", "wish/elytra"),
                simple("treasure", "hoe", "minecraft:diamond_hoe", "wish/diamond_hoe"),
                simple("treasure", "pork", "minecraft:porkchop", "wish/pork"),
                simple("treasure", "skill", "minecraft:enchanted_book", "wish/skill"),
                simple("treasure", "egg", "minecraft:egg", "wish/monster_egg"),
                simple("treasure", "spawner", "minecraft:spawner", "wish/spawner"))));

        list.add(new Category("travel", "minecraft:filled_map", List.of(
                travel("forest", "minecraft:oak_sapling"),
                travel("cherry_grove", "minecraft:cherry_sapling"),
                travel("bamboo_jungle", "minecraft:bamboo"),
                travel("jungle", "minecraft:jungle_sapling"),
                travel("ocean", "minecraft:water_bucket"),
                travel("beach", "minecraft:sand"),
                travel("river", "minecraft:oak_boat"),
                travel("desert", "minecraft:cactus"),
                travel("snowy_plains", "minecraft:snowball"),
                travel("mushroom_fields", "minecraft:red_mushroom"),
                travel("flower_forest", "minecraft:poppy"),
                travel("badlands", "minecraft:red_sand"))));

        list.add(new Category("help", "minecraft:golden_apple", List.of(
                simple("help", "heal", "minecraft:golden_apple", "wish/heal"),
                simple("help", "home", "minecraft:red_bed", "wish/return"),
                simple("help", "sunny", "minecraft:sunflower", "wish/weather_clear"),
                simple("help", "xp", "minecraft:experience_bottle", "wish/xp"))));

        List<Choice> monsters = new ArrayList<>();
        for (String id : List.of("slime", "zombie", "skeleton", "spider", "creeper", "villager", "iron_golem")) {
            monsters.add(mob("monster", id, "wish/mob_" + id, "summon"));
        }
        list.add(new Category("monster", "minecraft:creeper_head", List.copyOf(monsters)));

        CATEGORIES = List.copyOf(list);
        CATEGORIES.forEach(c -> c.choices().forEach(choice -> BY_KEY.put(choice.key(), choice)));
    }

    private WishMenu() {
    }

    @Nullable
    public static Choice byKey(String key) {
        return BY_KEY.get(key);
    }

    private static Choice simple(String category, String name, String icon, String entryId) {
        Component text = Component.translatable(LANG + category + "." + name);
        return new Choice(category + "/" + name, icon, text, text, entryId, null);
    }

    private static Choice mob(String category, String mob, String entryId, String verb) {
        Component name = Component.translatable("entity.minecraft." + mob);
        return new Choice(category + "/" + mob, "minecraft:" + mob + "_spawn_egg", name,
                Component.translatable(LANG + verb, name), entryId, null);
    }

    private static Choice companion(String mob) {
        Component name = Component.translatable("entity.minecraft." + mob);
        return new Choice("friend/" + mob, "minecraft:" + mob + "_spawn_egg", name,
                Component.translatable(LANG + "befriend", name), "wish/" + mob, null);
    }

    private static Choice travel(String biome, String icon) {
        Component name = Component.translatable("biome.minecraft." + biome);
        return new Choice("travel/" + biome, icon, name, Component.translatable(LANG + "go", name), null, "minecraft:" + biome);
    }
}
