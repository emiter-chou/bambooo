package ruby.bamboo.gametest;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import io.netty.channel.embedded.EmbeddedChannel;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeSet;
import java.util.function.Consumer;
import java.util.stream.Collectors;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.NonNullList;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.network.Connection;
import net.minecraft.network.protocol.PacketFlow;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.network.CommonListenerCookie;
import net.minecraft.server.network.ServerGamePacketListenerImpl;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.ItemTags;
import net.minecraft.util.ProblemReporter;
import net.minecraft.world.Container;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.npc.villager.Villager;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.item.crafting.CraftingInput;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.BonemealableBlock;
import net.minecraft.world.level.block.CropBlock;
import net.minecraft.world.level.block.DoorBlock;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.SaplingBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.DoubleBlockHalf;
import net.minecraft.world.level.storage.TagValueInput;
import net.minecraft.world.level.storage.TagValueOutput;
import net.minecraft.world.level.levelgen.densityfunction.SamplerContext;
import net.minecraft.world.level.storage.loot.LootTable;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.registries.DeferredRegister;
import ruby.bamboo.BambooMod;
import ruby.bamboo.block.PaddyFieldBlock;
import ruby.bamboo.block.SpringBlock;
import ruby.bamboo.block.SpringColor;
import ruby.bamboo.block.SpringWaterBlock;
import ruby.bamboo.block.entity.BambooPotBlockEntity;
import ruby.bamboo.block.entity.CampfireBlockEntity;
import ruby.bamboo.block.entity.FishTrapBlockEntity;
import ruby.bamboo.block.entity.MillStoneBlockEntity;
import ruby.bamboo.block.entity.MiniatureBlockEntity;
import ruby.bamboo.block.entity.FlowerBedBlockEntity;
import ruby.bamboo.block.entity.WallShelfBlockEntity;
import ruby.bamboo.core.init.BambooAttachments;
import ruby.bamboo.core.init.BambooBlocks;
import ruby.bamboo.core.init.BambooDataComponents;
import ruby.bamboo.core.init.BambooEntities;
import ruby.bamboo.core.init.BambooItems;
import ruby.bamboo.crafting.BambooRecipes;
import ruby.bamboo.crafting.cooking.CookingRecipe;
import ruby.bamboo.crafting.grind.GrindRecipe;
import ruby.bamboo.item.GachaCapsuleItem;
import ruby.bamboo.gacha.GachaCapsule;
import ruby.bamboo.entity.CapsuleBallEntity;
import ruby.bamboo.entity.FigureEntity;
import ruby.bamboo.entity.FirecrackerEntity;
import ruby.bamboo.entity.ShurikenEntity;
import ruby.bamboo.entity.arrow.TorchArrowEntity;
import ruby.bamboo.handler.FishCollectorHandler;
import ruby.bamboo.handler.KatanaAttackHandler;
import ruby.bamboo.item.Sack;
import ruby.bamboo.skill.SkillStorage;
import ruby.bamboo.skill.SkillType;

/**
 * BambooMod GameTest。
 * <ul>
 * <li>{@code done("名稱", ticks, ...)}：已完成功能，失敗代表真的壞了（required）。</li>
 * <li>{@code gap("名稱", ticks, ...)}：已知未移植的 1.20.1 行為，目前預期失敗（optional）；補完後改成 done。</li>
 * </ul>
 * test_instance JSON 由 Gradle 的 generateGameTestInstances 掃描本檔產生，
 * 所以名稱與 ticks 必須是同一行的字面值。
 */
public final class BambooGameTests {
    public static final DeferredRegister<Consumer<GameTestHelper>> FUNCTIONS =
            DeferredRegister.create(Registries.TEST_FUNCTION, BambooGameTestMod.MOD_ID);

    /** 測試場中央、地板上一格。 */
    private static final BlockPos C = new BlockPos(4, 1, 4);

    private BambooGameTests() {
    }

    private static void done(String name, int ticks, Consumer<GameTestHelper> body) {
        FUNCTIONS.register("done/" + name, () -> body);
    }

    private static void gap(String name, int ticks, Consumer<GameTestHelper> body) {
        FUNCTIONS.register("gap/" + name, () -> body);
    }

    static {
        BlockGameTests.init();
        DecorGameTests.init();
        // ---- 註冊與資源 ----
        done("meta/instances_match_functions", 20, BambooGameTests::instancesMatchFunctions);
        done("data/registry_counts", 20, BambooGameTests::registryCounts);
        done("data/all_blocks_have_loot_table", 20, BambooGameTests::allBlocksHaveLootTable);
        done("data/all_recipe_json_loaded", 20, BambooGameTests::allRecipeJsonLoaded);
        done("data/all_enchantments_loaded", 20, BambooGameTests::allEnchantmentsLoaded);
        done("data/vanilla_tags", 20, BambooGameTests::vanillaTags);
        done("assets/models_and_textures_resolve", 100, BambooGameTests::modelsResolve);
        done("assets/lang_keys_present", 20, BambooGameTests::langKeysPresent);
        done("assets/leaf_color_setting", 20, BambooGameTests::leafColorSetting);

        // ---- 全物件冒煙測試 ----
        done("smoke/place_every_block", 100, BambooGameTests::placeEveryBlock);
        done("smoke/use_every_block", 100, BambooGameTests::useEveryBlock);
        done("smoke/use_every_item", 200, BambooGameTests::useEveryItem);
        done("smoke/spawn_every_entity", 100, BambooGameTests::spawnEveryEntity);

        // ---- 機能方塊 ----
        done("campfire/cooks_and_consumes", 260, BambooGameTests::campfireCooks);
        done("campfire/ingredient_counts_respected", 20, BambooGameTests::campfireCounts);
        done("campfire/shaped_recipe_consumes_each_slot", 260, BambooGameTests::campfireShaped);
        done("campfire/fuel_and_containers", 40, BambooGameTests::campfireFuel);
        done("recipes/campfire_no_conflicts", 20, BambooGameTests::campfireNoConflicts);
        done("recipes/millstone_ratios", 20, BambooGameTests::millstoneRatios);
        done("recipes/capsule_color_decides_ball", 20, BambooGameTests::capsuleBalls);
        done("recipes/legacy_outputs_obtainable", 20, BambooGameTests::legacyOutputsObtainable);
        done("campfire/drops_contents", 20, h -> dropsContents(h, BambooBlocks.CAMPFIRE.get()));
        done("millstone/grinds_wheat", 460, BambooGameTests::millstoneGrinds);
        done("millstone/drops_contents", 20, h -> dropsContents(h, BambooBlocks.MILLSTONE.get()));
        done("jpchest/drops_contents", 20, h -> dropsContents(h, BambooBlocks.JPCHEST.get()));
        done("fish_trap/only_accepts_bait", 20, BambooGameTests::fishTrapBaitOnly);
        done("companion/llama_chest_has_15_slots", 20, BambooGameTests::llamaChest);
        done("companion/seats_match_vanilla", 20, BambooGameTests::companionSeats);
        done("fish_trap/catches_when_waterlogged", 20, BambooGameTests::fishTrapCatches);
        done("wall_shelf/store_take_and_drop", 20, BambooGameTests::wallShelf);
        done("bamboo_pot/plant_and_drop", 20, BambooGameTests::bambooPot);
        done("flower_bed/plant_and_drop", 20, BambooGameTests::flowerBed);
        done("menus/open_and_quick_move", 20, BambooGameTests::menusOpen);
        done("gacha/coin_is_consumed", 20, BambooGameTests::gachaCoin);
        done("miniature/place_and_hoe_pickup", 20, BambooGameTests::miniature);
        done("spring/dye_changes_color", 20, BambooGameTests::springDye);
        done("spring/red_gives_fire_resistance", 140, BambooGameTests::springSoak);
        done("slide_door/opens_both_halves", 20, BambooGameTests::slideDoor);
        done("huton/sit", 20, BambooGameTests::hutonSit);

        // ---- 農作與樹木 ----
        done("farming/rice_grows_on_paddy", 20, BambooGameTests::riceGrows);
        done("farming/paddy_water_spreads", 20, BambooGameTests::paddyWaterSpreads);
        done("trees/all_saplings_grow", 20, BambooGameTests::saplingsGrow);
        done("growth/bamboo_shoot_grows", 600, BambooGameTests::bambooShootGrows);
        done("growth/bamboo_grows_taller", 20, BambooGameTests::bambooGrows);
        done("growth/bamboo_needs_support", 20, BambooGameTests::bambooNeedsSupport);
        done("worldgen/biome_modifiers_loaded", 20, BambooGameTests::biomeModifiersLoaded);
        done("worldgen/biome_modifiers_applied", 20, BambooGameTests::biomeModifiersApplied);
        done("loot/grass_drops_mod_seeds", 20, BambooGameTests::grassDropsSeeds);
        done("growth/cutting_bamboo_fells_all", 20, BambooGameTests::bambooFells);
        done("farming/crop_drops", 20, BambooGameTests::cropDrops);
        done("loot/leaves_with_shears", 20, BambooGameTests::leavesWithShears);
        done("worldgen/all_trees_generate", 20, BambooGameTests::allTreesGenerate);
        done("villager/asobinin_has_trades", 20, h -> villagerTrades(h, "asobinin"));
        done("villager/fish_collector_has_trades", 20, h -> villagerTrades(h, "fish_collector"));
        done("worldgen/village_structure_loaded", 20, h -> registryHas(h, Registries.STRUCTURE, "village"));
        done("worldgen/autumn_forest_loaded", 20, h -> registryHas(h, Registries.BIOME, "autumn_forest"));
        done("dispenser/fires_firecracker", 40, BambooGameTests::dispenserFirecracker);
        done("villager/fish_collector_daily_reroll", 20, BambooGameTests::fishCollectorReroll);
        done("worldgen/village_templates_valid", 40, BambooGameTests::villageTemplatesValid);
        done("worldgen/village_layout_and_save", 40, BambooGameTests::villageLayout);
        done("worldgen/village_piece_places", 40, BambooGameTests::villagePiecePlaces);
        done("worldgen/autumn_forest_in_overworld", 40, BambooGameTests::autumnInOverworld);
        done("loot/village_chests", 20, BambooGameTests::villageChests);
        done("worldgen/features_in_biomes", 20, BambooGameTests::featuresInBiomes);
        done("spring/block_dams_water", 1200, BambooGameTests::springDam);
        done("spring/flows_recolors_and_dries", 1200, BambooGameTests::springFlows);

        // ---- 工具、投射物、實體 ----
        done("sack/collect_and_place", 20, BambooGameTests::sackCollect);
        done("firefly/bottle_capture", 20, BambooGameTests::fireflyCapture);
        done("capsule/ur_captures_mob", 120, BambooGameTests::capsuleCapture);
        done("figure/drops_with_entity_id", 20, BambooGameTests::figureDrops);
        done("shuriken/hurts_mob", 60, BambooGameTests::shurikenHurts);
        done("arrow/torch_arrow_places_torch", 60, BambooGameTests::torchArrow);
        done("firecracker/small_keeps_blocks", 60, BambooGameTests::firecrackerSmall);
        done("capsule/keeps_mob_data", 160, BambooGameTests::capsuleKeepsData);
        done("katana/special_drop_on_kill", 20, BambooGameTests::katanaDrop);
        done("katana/drop_tables_match_legacy", 40, BambooGameTests::katanaTables);
        done("loot/rare_item_in_vanilla_chests", 40, BambooGameTests::rareChest);
        done("maid/villager_equips", 20, BambooGameTests::maidEquip);

        // ---- 玩家資料 ----
        done("skill/xp_levels_and_persists", 20, BambooGameTests::skillPersists);
        done("transform/attachment_is_synced", 20, h -> attachmentSynced(h, "transform_data"));
        done("skill/attachment_is_synced", 20, h -> attachmentSynced(h, "skill_data"));

        LegacyParityTests.init();
        LegacyGameTests.init();
    }

    // ===== 共用工具 =====

    private static Identifier id(String path) {
        return Identifier.fromNamespaceAndPath(BambooMod.MOD_ID, path);
    }

    private static boolean isMod(Identifier id) {
        return id.getNamespace().equals(BambooMod.MOD_ID);
    }

    private static List<Block> modBlocks() {
        return BuiltInRegistries.BLOCK.stream().filter(b -> isMod(BuiltInRegistries.BLOCK.getKey(b))).toList();
    }

    private static List<Item> modItems() {
        return BuiltInRegistries.ITEM.stream().filter(i -> isMod(BuiltInRegistries.ITEM.getKey(i))).toList();
    }

    private static void noProblems(GameTestHelper h, String what, Set<String> problems) {
        if (!problems.isEmpty()) {
            BambooMod.LOGGER.error("[gametest] {}：{} 項\n  {}", what, problems.size(), String.join("\n  ", problems));
            h.fail(what + "：" + problems.size() + " 項，例如 "
                    + problems.stream().limit(4).collect(Collectors.joining("; ")));
        }
    }

    static ServerPlayer survivalPlayer(GameTestHelper h, BlockPos at) {
        ServerPlayer p = (ServerPlayer) h.makeMockServerPlayer(GameType.SURVIVAL);
        // ServerPlayer 的移動、音效與選單都會用到 connection；接一條不送出任何資料的假連線。
        // 不加入玩家清單：否則會觸發登入事件，其他模組（例如 Rechiseled）會對假玩家送封包而拋例外
        Connection connection = new Connection(PacketFlow.SERVERBOUND);
        new EmbeddedChannel(connection);
        new ServerGamePacketListenerImpl(h.getLevel().getServer(), connection, p,
                CommonListenerCookie.createInitial(p.getGameProfile(), false));
        p.snapTo(Vec3.atBottomCenterOf(h.absolutePos(at)));
        // 沒有這步的話，伺服器會把玩家當成還在載入而不受任何傷害
        p.connection.handleAcceptPlayerLoad(new net.minecraft.network.protocol.game.ServerboundPlayerLoadedPacket());
        return p;
    }

    static BlockHitResult hit(GameTestHelper h, BlockPos rel, Direction face, double dx, double dy, double dz) {
        BlockPos abs = h.absolutePos(rel);
        return new BlockHitResult(new Vec3(abs.getX() + dx, abs.getY() + dy, abs.getZ() + dz), face, abs, false);
    }

    private static int countItem(Player p, Item item) {
        int n = 0;
        for (int i = 0; i < p.getInventory().getContainerSize(); i++) {
            ItemStack s = p.getInventory().getItem(i);
            if (s.is(item)) {
                n += s.getCount();
            }
        }
        return n;
    }

    static BlockEntity reload(GameTestHelper h, BlockEntity be) {
        var reg = h.getLevel().registryAccess();
        BlockEntity copy = BlockEntity.loadStatic(be.getBlockPos(), be.getBlockState(), be.saveWithFullMetadata(reg), reg);
        h.assertTrue(copy != null, "BlockEntity 存讀檔後無法還原");
        return copy;
    }

    private static InputStream resource(String path) {
        return BambooMod.class.getClassLoader().getResourceAsStream(path);
    }

    private static JsonObject json(String path) throws Exception {
        try (InputStream in = resource(path)) {
            if (in == null) {
                return null;
            }
            String text = new String(in.readAllBytes(), StandardCharsets.UTF_8);
            return JsonParser.parseString(text.startsWith("\uFEFF") ? text.substring(1) : text).getAsJsonObject();
        }
    }

    // ===== 註冊與資源 =====

    private static void instancesMatchFunctions(GameTestHelper h) {
        Registry<?> instances = h.getLevel().registryAccess().lookupOrThrow(Registries.TEST_INSTANCE);
        Set<String> problems = new TreeSet<>();
        FUNCTIONS.getEntries().forEach(e -> {
            if (!instances.containsKey(e.getId())) {
                problems.add("沒有 test_instance JSON：" + e.getId());
            }
        });
        noProblems(h, "測試函式未產生實例", problems);
        h.succeed();
    }

    private static void registryCounts(GameTestHelper h) {
        h.assertValueEqual(modBlocks().size(), 149, "方塊數");
        h.assertValueEqual(modItems().size(), 271, "物品數");
        h.assertValueEqual((int) BuiltInRegistries.ENTITY_TYPE.keySet().stream().filter(BambooGameTests::isMod).count(), 17, "實體數");
        h.assertValueEqual((int) BuiltInRegistries.BLOCK_ENTITY_TYPE.keySet().stream().filter(BambooGameTests::isMod).count(), 13, "BlockEntity 數");
        h.succeed();
    }

    private static void allBlocksHaveLootTable(GameTestHelper h) {
        Set<String> problems = new TreeSet<>();
        for (Block b : modBlocks()) {
            var key = b.getLootTable();
            if (key.isPresent() && h.getLevel().getServer().reloadableRegistries().getLootTable(key.get()) == LootTable.EMPTY) {
                problems.add(BuiltInRegistries.BLOCK.getKey(b).toString());
            }
        }
        noProblems(h, "缺少掉落表的方塊", problems);
        h.succeed();
    }

    private static void allRecipeJsonLoaded(GameTestHelper h) {
        long n = h.getLevel().recipeAccess().getRecipes().stream().filter(r -> isMod(r.id().identifier())).count();
        h.assertTrue(n >= 225, "只載入 " + n + " 份配方，應至少 225（其餘解析失敗，見 log）");
        h.succeed();
    }

    private static void allEnchantmentsLoaded(GameTestHelper h) {
        long n = h.getLevel().registryAccess().lookupOrThrow(Registries.ENCHANTMENT).keySet().stream()
                .filter(BambooGameTests::isMod).count();
        h.assertValueEqual(n, 12L, "附魔數");
        h.succeed();
    }

    private static void vanillaTags(GameTestHelper h) {
        for (String wood : new String[]{"sakura", "maple", "ginkgo", "hinoki"}) {
            Block log = BuiltInRegistries.BLOCK.getValue(id(wood + "_log"));
            Block planks = BuiltInRegistries.BLOCK.getValue(id(wood + "_planks"));
            h.assertTrue(log.defaultBlockState().is(BlockTags.LOGS), wood + "_log 不在 #logs");
            h.assertTrue(new ItemStack(log).is(ItemTags.LOGS_THAT_BURN), wood + "_log 不在 #logs_that_burn");
            h.assertTrue(new ItemStack(planks).is(ItemTags.PLANKS), wood + "_planks 不在 #planks");
        }
        h.succeed();
    }

    private static void modelsResolve(GameTestHelper h) {
        Set<String> problems = new TreeSet<>();
        Set<String> models = new TreeSet<>();
        try {
            for (Block b : modBlocks()) {
                String name = BuiltInRegistries.BLOCK.getKey(b).getPath();
                JsonObject j = json("assets/bamboomod/blockstates/" + name + ".json");
                if (j == null) {
                    problems.add("缺 blockstate：" + name);
                } else {
                    collectModels(j, models);
                }
            }
            for (Item i : modItems()) {
                String name = BuiltInRegistries.ITEM.getKey(i).getPath();
                JsonObject j = json("assets/bamboomod/items/" + name + ".json");
                if (j == null) {
                    problems.add("缺 item model：" + name);
                } else {
                    collectModels(j, models);
                }
            }
            List<String> queue = new ArrayList<>(models);
            for (int i = 0; i < queue.size(); i++) {
                Identifier m = Identifier.parse(queue.get(i));
                if (!isMod(m)) {
                    continue;
                }
                JsonObject j = json("assets/bamboomod/models/" + m.getPath() + ".json");
                if (j == null) {
                    problems.add("缺 model：" + m);
                    continue;
                }
                if (j.has("parent")) {
                    String parent = Identifier.parse(j.get("parent").getAsString()).toString();
                    if (models.add(parent)) {
                        queue.add(parent);
                    }
                }
                if (j.has("textures")) {
                    j.getAsJsonObject("textures").entrySet().forEach(e -> {
                        if (!e.getValue().isJsonPrimitive() || e.getValue().getAsString().startsWith("#")) {
                            return;
                        }
                        Identifier t = Identifier.parse(e.getValue().getAsString());
                        if (isMod(t) && resource("assets/bamboomod/textures/" + t.getPath() + ".png") == null) {
                            problems.add("缺 texture：" + t + "（" + m + "）");
                        }
                    });
                }
            }
        } catch (Exception e) {
            h.fail("資源解析例外：" + e);
        }
        noProblems(h, "資源缺漏", problems);
        h.succeed();
    }

    private static void collectModels(JsonElement e, Set<String> out) {
        if (e.isJsonArray()) {
            e.getAsJsonArray().forEach(x -> collectModels(x, out));
        } else if (e.isJsonObject()) {
            e.getAsJsonObject().entrySet().forEach(en -> {
                if (en.getKey().equals("model") && en.getValue().isJsonPrimitive()) {
                    out.add(Identifier.parse(en.getValue().getAsString()).toString());
                } else {
                    collectModels(en.getValue(), out);
                }
            });
        }
    }

    private static void langKeysPresent(GameTestHelper h) {
        Set<String> problems = new TreeSet<>();
        try {
            for (String lang : new String[]{"en_us", "zh_tw", "ja_jp"}) {
                JsonObject j = json("assets/bamboomod/lang/" + lang + ".json");
                for (Item i : modItems()) {
                    if (!j.has(i.getDescriptionId())) {
                        problems.add(lang + " 缺 " + i.getDescriptionId());
                    }
                }
            }
        } catch (Exception e) {
            h.fail("lang 解析例外：" + e);
        }
        noProblems(h, "缺少翻譯", problems);
        h.succeed();
    }

    /** 葉色設定：預設原作色，六個物品圖示都跟著設定走，設定畫面的文字齊全。 */
    private static void leafColorSetting(GameTestHelper h) {
        var original = ruby.bamboo.core.config.LeafColorConfig.Style.ORIGINAL;
        var soft = ruby.bamboo.core.config.LeafColorConfig.Style.SOFT;
        h.assertTrue(ruby.bamboo.core.config.LeafColorConfig.LEAF_COLORS.getDefault() == original, "預設不是原作色");
        h.assertValueEqual(ruby.bamboo.block.LeafColor.MAPLE.rgb(original), 0xC80010, "楓的原作色");
        h.assertValueEqual(ruby.bamboo.block.LeafColor.GINKGO.rgb(original), 0xF5E600, "銀杏的原作色");
        h.assertValueEqual(ruby.bamboo.block.LeafColor.HINOKI.rgb(original), 0x3F9E55, "檜木的原作色");
        Set<String> problems = new TreeSet<>();
        try {
            for (var leaf : ruby.bamboo.block.LeafColor.values()) {
                if (leaf.rgb(original) == leaf.rgb(soft)) {
                    problems.add(leaf + " 的兩種顏色相同");
                }
                for (String kind : new String[]{"_leave", "_carpet"}) {
                    String name = leaf.name().toLowerCase(java.util.Locale.ROOT) + kind;
                    Block block = BuiltInRegistries.BLOCK.getValue(Identifier.fromNamespaceAndPath(BambooMod.MOD_ID, name));
                    if (ruby.bamboo.block.LeafColor.of(block) != leaf) {
                        problems.add(name + " 取不到葉色");
                    }
                    String tint = json("assets/bamboomod/items/" + name + ".json").getAsJsonObject("model")
                            .getAsJsonArray("tints").get(0).getAsJsonObject().get("type").getAsString();
                    if (!tint.equals("bamboomod:item_content")) {
                        problems.add(name + " 的圖示顏色寫死了");
                    }
                }
            }
            for (String lang : new String[]{"en_us", "zh_tw", "zh_cn", "ja_jp"}) {
                JsonObject j = json("assets/bamboomod/lang/" + lang + ".json");
                for (String key : new String[]{"section.bamboomod.leaves.toml", "leafColors", "leafColors.tooltip",
                        "leafColors.original", "leafColors.soft"}) {
                    if (!j.has("bamboomod.configuration." + key)) {
                        problems.add(lang + " 缺 " + key);
                    }
                }
            }
        } catch (Exception e) {
            h.fail("資源解析例外：" + e);
        }
        noProblems(h, "葉色設定", problems);
        h.succeed();
    }

    // ===== 冒煙測試 =====

    private static void placeEveryBlock(GameTestHelper h) {
        Set<String> problems = new TreeSet<>();
        BlockPos abs = h.absolutePos(C);
        for (Block b : modBlocks()) {
            String name = BuiltInRegistries.BLOCK.getKey(b).toString();
            try {
                for (BlockState s : b.getStateDefinition().getPossibleStates()) {
                    s.getShape(h.getLevel(), abs);
                    s.getCollisionShape(h.getLevel(), abs);
                }
                h.getLevel().setBlock(abs, b.defaultBlockState(), 2 | 16);
                if (b instanceof EntityBlock) {
                    BlockEntity be = h.getLevel().getBlockEntity(abs);
                    if (be == null) {
                        problems.add(name + "：沒有 BlockEntity");
                    } else {
                        reload(h, be);
                    }
                }
            } catch (RuntimeException e) {
                problems.add(name + "：" + e);
            }
            h.getLevel().setBlock(abs, Blocks.AIR.defaultBlockState(), 2 | 16);
        }
        noProblems(h, "方塊放置異常", problems);
        h.succeed();
    }

    /** 每個方塊用空手、木棒、蹲下空手各右鍵一次，只要求不拋例外。 */
    private static void useEveryBlock(GameTestHelper h) {
        Set<String> problems = new TreeSet<>();
        ServerPlayer p = survivalPlayer(h, C);
        for (Block b : modBlocks()) {
            try {
                for (int mode = 0; mode < 3; mode++) {
                    p.snapTo(Vec3.atBottomCenterOf(h.absolutePos(C.south(2))));
                    p.setShiftKeyDown(mode == 2);
                    p.setItemInHand(InteractionHand.MAIN_HAND, mode == 1 ? new ItemStack(Items.STICK) : ItemStack.EMPTY);
                    h.getLevel().setBlock(h.absolutePos(C), b.defaultBlockState(), 2 | 16);
                    h.useBlock(C, p, hit(h, C, Direction.UP, 0.5, 0.5, 0.5));
                }
            } catch (RuntimeException | LinkageError e) {
                problems.add(BuiltInRegistries.BLOCK.getKey(b) + "：" + e);
            }
            p.stopRiding();
            p.closeContainer();
            h.getLevel().setBlock(h.absolutePos(C), Blocks.AIR.defaultBlockState(), 2 | 16);
            h.killAllEntities();
        }
        noProblems(h, "方塊右鍵例外", problems);
        h.succeed();
    }

    private static void useEveryItem(GameTestHelper h) {
        Set<String> problems = new TreeSet<>();
        ServerPlayer p = survivalPlayer(h, C);
        for (Item item : modItems()) {
            p.snapTo(Vec3.atBottomCenterOf(h.absolutePos(new BlockPos(1, 1, 1))));
            ItemStack stack = new ItemStack(item);
            p.setItemInHand(InteractionHand.MAIN_HAND, stack);
            try {
                stack.getHoverName();
                stack.useOn(new UseOnContext(p, InteractionHand.MAIN_HAND, hit(h, C.below(), Direction.UP, 0.5, 1, 0.5)));
                p.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(item));
                p.getMainHandItem().use(h.getLevel(), p, InteractionHand.MAIN_HAND);
            } catch (RuntimeException | LinkageError e) {
                problems.add(BuiltInRegistries.ITEM.getKey(item) + "：" + e);
            }
            p.stopRiding();
            p.closeContainer();
            h.killAllEntities();
            h.getLevel().setBlock(h.absolutePos(C), Blocks.AIR.defaultBlockState(), 2 | 16);
        }
        noProblems(h, "物品使用例外", problems);
        h.succeed();
    }

    private static void spawnEveryEntity(GameTestHelper h) {
        Set<String> problems = new TreeSet<>();
        ServerLevel level = h.getLevel();
        for (EntityType<?> type : BuiltInRegistries.ENTITY_TYPE) {
            Identifier key = BuiltInRegistries.ENTITY_TYPE.getKey(type);
            if (!isMod(key)) {
                continue;
            }
            try {
                Entity e = type.create(level, EntitySpawnReason.COMMAND);
                if (e == null) {
                    problems.add(key + "：create 回傳 null");
                    continue;
                }
                e.setPos(Vec3.atBottomCenterOf(h.absolutePos(C)));
                level.addFreshEntity(e);
                e.tick();
                TagValueOutput out = TagValueOutput.createWithContext(ProblemReporter.DISCARDING, level.registryAccess());
                e.saveWithoutId(out);
                CompoundTag tag = out.buildResult();
                Entity copy = type.create(level, EntitySpawnReason.LOAD);
                copy.load(TagValueInput.create(ProblemReporter.DISCARDING, level.registryAccess(), tag));
                e.discard();
            } catch (RuntimeException ex) {
                problems.add(key + "：" + ex);
            }
        }
        noProblems(h, "實體生成／存讀檔異常", problems);
        h.succeed();
    }

    // ===== 機能方塊 =====

    /** 單一材料走原版熔爐配方：米 → 麥飯。 */
    private static void campfireCooks(GameTestHelper h) {
        h.setBlock(C, BambooBlocks.CAMPFIRE.get());
        CampfireBlockEntity be = h.getBlockEntity(C, CampfireBlockEntity.class);
        be.setItem(0, new ItemStack(BambooItems.RAW_RICE.get(), 2));
        be.setItem(9, new ItemStack(Items.COAL));
        h.runAfterDelay(230, () -> {
            h.assertTrue(BuiltInRegistries.ITEM.getKey(be.getItem(10).getItem()).equals(id("bamboofood_mugimesi")),
                    "麥飯未完成，結果格是 " + be.getItem(10));
            h.assertValueEqual(be.getItem(0).getCount(), 1, "剩餘米");
            h.assertTrue(be.getItem(9).isEmpty(), "燃料未消耗");
            h.succeed();
        });
    }

    /** 水車需要竹 4＋木板 4＋木棒 1，只放各 1 個不應成立。 */
    private static void campfireCounts(GameTestHelper h) {
        List<ItemStack> matrix = NonNullList.withSize(9, ItemStack.EMPTY);
        matrix.set(0, new ItemStack(BambooItems.BAMBOO.get()));
        matrix.set(1, new ItemStack(Items.OAK_PLANKS));
        h.assertTrue(CookingRecipe.find(matrix, h.getLevel()) == null, "竹1＋木板1 不應做得出東西");
        h.succeed();
    }

    /** 3×3 定型配方：完成後每格各少 1 個。 */
    private static void campfireShaped(GameTestHelper h) {
        h.setBlock(C, BambooBlocks.CAMPFIRE.get());
        CampfireBlockEntity be = h.getBlockEntity(C, CampfireBlockEntity.class);
        for (int i = 0; i < 9; i++) {
            be.setItem(i, i == 4 ? new ItemStack(Items.STICK, 2)
                    : i % 2 == 0 ? new ItemStack(Items.OAK_PLANKS, 2) : new ItemStack(BambooItems.BAMBOO.get(), 2));
        }
        be.setItem(9, new ItemStack(Items.COAL));
        h.runAfterDelay(230, () -> {
            h.assertTrue(be.getItem(10).is(BambooItems.WATERWHEEL.get()), "水車未完成，結果格是 " + be.getItem(10));
            for (int i = 0; i < 9; i++) {
                h.assertValueEqual(be.getItem(i).getCount(), 1, "第 " + i + " 格剩餘");
            }
            h.succeed();
        });
    }

    private static void campfireFuel(GameTestHelper h) {
        h.setBlock(C, BambooBlocks.CAMPFIRE.get());
        CampfireBlockEntity be = h.getBlockEntity(C, CampfireBlockEntity.class);
        be.setItem(9, new ItemStack(Items.LAVA_BUCKET));
        h.runAfterDelay(5, () -> {
            h.assertTrue(be.getItem(9).is(Items.BUCKET), "岩漿桶用完應留下桶，實際是 " + be.getItem(9));
            h.assertValueEqual(be.getFuelAmount(), Math.round(20000.0F / CampfireBlockEntity.MAX_FUEL * 100), "岩漿桶燃料量 %");
            h.succeed();
        });
    }

    /** 每份地爐配方照自己的材料擺放，都要做出自己的產物；做出別的代表配方互相衝突。 */
    private static void campfireNoConflicts(GameTestHelper h) {
        Set<String> problems = new TreeSet<>();
        for (var holder : h.getLevel().recipeAccess().recipeMap().byType(BambooRecipes.CAMPFIRE_TYPE.get())) {
            CookingRecipe recipe = holder.value();
            List<ItemStack> matrix = NonNullList.withSize(9, ItemStack.EMPTY);
            for (int i = 0; i < recipe.slots().size(); i++) {
                int slot = i / recipe.width() * 3 + i % recipe.width();
                recipe.slots().get(i).ifPresent(ing -> matrix.set(slot, new ItemStack(ing.items().findFirst().orElseThrow())));
            }
            CookingRecipe found = CookingRecipe.find(matrix, h.getLevel());
            if (found == null || !ItemStack.matches(found.output(), recipe.output())) {
                problems.add(holder.id().identifier() + " → " + (found == null ? "無" : found.output()));
            }
        }
        noProblems(h, "地爐配方衝突", problems);
        h.succeed();
    }

    private static void millstoneRatios(GameTestHelper h) {
        ServerLevel level = h.getLevel();
        h.assertTrue(GrindRecipe.find(new ItemStack(Items.WHEAT, 1), level) == null, "小麥 1 不應能研磨");
        GrindRecipe flour = GrindRecipe.find(new ItemStack(Items.WHEAT, 2), level);
        h.assertTrue(flour != null && flour.count() == 2 && flour.output().is(BambooItems.FLOUR.get())
                && flour.output().getCount() == 1, "小麥 2 → 麵粉 1");
        GrindRecipe dye = GrindRecipe.find(new ItemStack(Items.OAK_LEAVES, 4), level);
        h.assertTrue(dye != null && dye.output().is(Items.DYE.green()), "樹葉 4 → 綠色染料");
        GrindRecipe gravel = GrindRecipe.find(new ItemStack(Items.COBBLESTONE), level);
        h.assertTrue(gravel != null && gravel.hasBonus() && gravel.bonus().is(Items.SAND), "鵝卵石副產物是沙");
        h.succeed();
    }

    private static void capsuleBalls(GameTestHelper h) {
        String[][] cases = {{"red", "capsule_ball"}, {"blue", "capsule_ball_r"}, {"yellow", "capsule_ball_sr"}, {"rainbow", "capsule_ball_ur"}};
        for (String[] c : cases) {
            var input = CraftingInput.of(2, 1, List.of(GachaCapsuleItem.create(GachaCapsule.byId(c[0]), true), new ItemStack(Items.SLIME_BALL)));
            var unopened = CraftingInput.of(2, 1, List.of(GachaCapsuleItem.create(GachaCapsule.byId(c[0]), false), new ItemStack(Items.SLIME_BALL)));
            h.assertTrue(h.getLevel().recipeAccess().getRecipeFor(RecipeType.CRAFTING, unopened, h.getLevel()).isEmpty(), c[0] + " 未開封的膠囊不可拿來合成");
            var found = h.getLevel().recipeAccess().getRecipeFor(RecipeType.CRAFTING, input, h.getLevel());
            h.assertTrue(found.isPresent(), c[0] + " 膠囊＋黏液球沒有配方");
            h.assertValueEqual(BuiltInRegistries.ITEM.getKey(found.get().value().assemble(input).getItem()), id(c[1]), c[0] + " 膠囊產物");
        }
        h.succeed();
    }

    private static void millstoneGrinds(GameTestHelper h) {
        h.setBlock(C, BambooBlocks.MILLSTONE.get());
        MillStoneBlockEntity be = h.getBlockEntity(C, MillStoneBlockEntity.class);
        be.setItem(0, new ItemStack(Items.WHEAT, 2));
        h.runAfterDelay(MillStoneBlockEntity.MAX_GRINDTIME + 20, () -> {
            h.assertTrue(be.getItem(1).is(BambooItems.FLOUR.get()), "沒有磨出麵粉，輸出格是 " + be.getItem(1));
            h.succeed();
        });
    }

    private static void dropsContents(GameTestHelper h, Block block) {
        h.setBlock(C, block);
        Container box = (Container) h.getLevel().getBlockEntity(h.absolutePos(C));
        box.setItem(0, new ItemStack(Items.NETHER_STAR));
        h.destroyBlock(C);
        h.assertItemEntityPresent(Items.NETHER_STAR, C, 2.0D);
        h.succeed();
    }

    private static void fishTrapBaitOnly(GameTestHelper h) {
        BlockState state = BambooBlocks.FISH_TRAP.get().defaultBlockState().setValue(BlockStateProperties.WATERLOGGED, true);
        h.setBlock(C, state);
        FishTrapBlockEntity be = h.getBlockEntity(C, FishTrapBlockEntity.class);
        ServerPlayer p = survivalPlayer(h, C.south());
        p.getInventory().clearContent();
        p.getInventory().setItem(9, new ItemStack(BambooItems.LURE_DIAMOND.get()));
        p.getInventory().setItem(10, new ItemStack(Items.DIAMOND, 3));
        p.getInventory().setItem(11, new ItemStack(BambooItems.FISHING_BAIT.get(), 5));
        h.useBlock(C, p);
        AbstractContainerMenu menu = p.containerMenu;
        menu.quickMoveStack(p, 5);
        menu.quickMoveStack(p, 6);
        h.assertTrue(be.getItem(0).isEmpty(), "釣餌格收下了不是釣餌的東西：" + be.getItem(0));
        h.assertFalse(menu.getSlot(0).mayPlace(new ItemStack(BambooItems.LURE_WOOD.get())), "擬餌不可放進魚籠");
        menu.quickMoveStack(p, 7);
        h.assertValueEqual(be.getItem(0).getCount(), 5, "Shift 點擊放入的釣餌數");
        // 修正前就放進去的東西不可以被吃掉
        be.setItem(0, new ItemStack(BambooItems.LURE_DIAMOND.get()));
        for (int i = 0; i <= FishTrapBlockEntity.MAX_PROGRESS; i++) {
            FishTrapBlockEntity.tick(h.getLevel(), h.absolutePos(C), state, be);
        }
        h.assertTrue(be.getItem(0).is(BambooItems.LURE_DIAMOND.get()), "擬餌被魚籠吃掉了");
        p.closeContainer();
        h.setBlock(C, Blocks.AIR);
        h.succeed();
    }

    /** 許願召喚（不經過 finalizeSpawn）與指令召喚（讀過空的 NBT）都要有 15 格，存檔後物品還在。 */
    private static void llamaChest(GameTestHelper h) {
        ServerLevel level = h.getLevel();
        ServerPlayer p = survivalPlayer(h, C);
        var type = ruby.bamboo.core.init.BambooEntities.LLAMA_COMPANION.get();
        TagValueOutput saved = TagValueOutput.createWithContext(ProblemReporter.DISCARDING, level.registryAccess());
        for (String how : List.of("許願", "指令", "重新載入")) {
            var llama = type.create(level, new net.minecraft.world.entity.EntitySpawnRequest(net.minecraft.world.entity.EntitySpawnReason.EVENT, true));
            if (how.equals("指令")) {
                llama.load(TagValueInput.create(ProblemReporter.DISCARDING, level.registryAccess(), new net.minecraft.nbt.CompoundTag()));
            } else if (how.equals("重新載入")) {
                llama.load(TagValueInput.create(ProblemReporter.DISCARDING, level.registryAccess(), saved.buildResult()));
            }
            llama.snapTo(Vec3.atBottomCenterOf(h.absolutePos(C)));
            llama.tameForPlayer(p);
            llama.openCustomInventoryScreen(p);
            AbstractContainerMenu menu = p.containerMenu;
            // 鞍、地毯、箱子、玩家物品欄
            h.assertValueEqual(menu.slots.size(), 2 + 15 + 36, how + "：格數");
            if (how.equals("重新載入")) {
                h.assertTrue(menu.getSlot(16).getItem().is(Items.DIAMOND), "重新載入後最後一格的物品不見了");
            } else {
                menu.getSlot(16).setByPlayer(new ItemStack(Items.DIAMOND));
                h.assertTrue(menu.getSlot(16).getItem().is(Items.DIAMOND), how + "：最後一格放不進東西");
            }
            if (how.equals("許願")) {
                llama.saveWithoutId(saved);
            }
            p.closeContainer();
            llama.discard();
        }
        h.succeed();
    }

    /** 同伴的乘客位置與眼睛高度要和原版的駱馬、海豚相同（曾因沒寫座位而坐高半格）。 */
    private static void companionSeats(GameTestHelper h) {
        ServerPlayer p = survivalPlayer(h, C);
        sameSeat(h, p, ruby.bamboo.core.init.BambooEntities.LLAMA_COMPANION.get(), net.minecraft.world.entity.EntityTypes.LLAMA);
        sameSeat(h, p, ruby.bamboo.core.init.BambooEntities.DOLPHIN_COMPANION.get(), net.minecraft.world.entity.EntityTypes.DOLPHIN);
        h.succeed();
    }

    private static void sameSeat(GameTestHelper h, ServerPlayer p, net.minecraft.world.entity.EntityType<?> ours, net.minecraft.world.entity.EntityType<?> vanilla) {
        List<Vec3> seats = new java.util.ArrayList<>();
        List<Float> eyes = new java.util.ArrayList<>();
        for (var type : List.of(ours, vanilla)) {
            var mount = type.create(h.getLevel(), new net.minecraft.world.entity.EntitySpawnRequest(net.minecraft.world.entity.EntitySpawnReason.EVENT, true));
            mount.snapTo(Vec3.atBottomCenterOf(h.absolutePos(C)), 0.0F, 0.0F);
            seats.add(mount.getPassengerRidingPosition(p).subtract(mount.position()));
            eyes.add(mount.getEyeHeight());
            mount.discard();
        }
        h.assertTrue(seats.get(0).distanceTo(seats.get(1)) < 1.0E-4, ours + "：座位 " + seats.get(0) + "，原版 " + seats.get(1));
        h.assertTrue(Math.abs(eyes.get(0) - eyes.get(1)) < 1.0E-4, ours + "：眼睛高度 " + eyes.get(0) + "，原版 " + eyes.get(1));
    }

    private static void fishTrapCatches(GameTestHelper h) {
        BlockState state = BambooBlocks.FISH_TRAP.get().defaultBlockState().setValue(BlockStateProperties.WATERLOGGED, true);
        h.setBlock(C, state);
        FishTrapBlockEntity be = h.getBlockEntity(C, FishTrapBlockEntity.class);
        be.setItem(0, new ItemStack(BambooItems.FISHING_BAIT.get(), 64));
        BlockPos abs = h.absolutePos(C);
        // 直接快轉 20 個漁獲週期；60% 機率全落空的機率約 1e-8
        for (int i = 0; i < FishTrapBlockEntity.MAX_PROGRESS * 20; i++) {
            FishTrapBlockEntity.tick(h.getLevel(), abs, state, be);
        }
        h.assertFalse(be.getItem(1).isEmpty(), "20 個週期後沒有任何漁獲");
        h.assertTrue(be.getItem(0).getCount() < 64, "魚餌未消耗");
        h.setBlock(C, Blocks.AIR);
        h.succeed();
    }

    private static void wallShelf(GameTestHelper h) {
        h.setBlock(C, BambooBlocks.WALL_SHELF.get());
        ServerPlayer p = survivalPlayer(h, C.south());
        p.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(Items.DIAMOND));
        h.useBlock(C, p, hit(h, C, Direction.UP, 0.25, 0.4, 0.25));
        h.assertTrue(p.getMainHandItem().isEmpty(), "物品沒有放上棚架");
        h.useBlock(C, p, hit(h, C, Direction.UP, 0.25, 0.4, 0.25));
        h.assertItemEntityPresent(Items.DIAMOND, C, 2.0D);
        h.getBlockEntity(C, WallShelfBlockEntity.class).setItem(WallShelfBlockEntity.SLOT_LEFT, new ItemStack(Items.EMERALD));
        h.destroyBlock(C);
        h.assertItemEntityPresent(Items.EMERALD, C, 2.0D);
        h.succeed();
    }

    private static void flowerBed(GameTestHelper h) {
        h.setBlock(C, BambooBlocks.FLOWER_BED.get());
        ServerPlayer p = survivalPlayer(h, C.south());
        p.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(Items.POPPY));
        h.useBlock(C, p, hit(h, C, Direction.UP, 0.5, 1.0, 0.5));
        h.assertValueEqual(h.getBlockEntity(C, FlowerBedBlockEntity.class).getPlantCount(), 1, "花壇植物數");
        h.destroyBlock(C);
        h.assertItemEntityPresent(Items.POPPY, C, 2.0D);
        h.succeed();
    }

    /** 四種容器都能開啟自己的選單，且 Shift 點擊每一格都不會增減物品。 */
    private static void menusOpen(GameTestHelper h) {
        Set<String> problems = new TreeSet<>();
        ServerPlayer p = survivalPlayer(h, C);
        for (Block b : List.of(BambooBlocks.CAMPFIRE.get(), BambooBlocks.MILLSTONE.get(),
                BambooBlocks.JPCHEST.get(), BambooBlocks.FISH_TRAP.get())) {
            String name = BuiltInRegistries.BLOCK.getKey(b).toString();
            p.snapTo(Vec3.atBottomCenterOf(h.absolutePos(C.south())));
            p.getInventory().clearContent();
            p.getInventory().setItem(9, new ItemStack(Items.WHEAT, 5));
            p.getInventory().setItem(10, new ItemStack(Items.COAL, 5));
            h.setBlock(C, b);
            h.useBlock(C, p);
            if (p.containerMenu == p.inventoryMenu) {
                problems.add(name + "：右鍵沒有開啟選單");
                continue;
            }
            AbstractContainerMenu menu = p.containerMenu;
            for (int i = 0; i < menu.slots.size(); i++) {
                menu.quickMoveStack(p, i);
            }
            int wheat = 0;
            int coal = 0;
            for (var slot : menu.slots) {
                wheat += slot.getItem().is(Items.WHEAT) ? slot.getItem().getCount() : 0;
                coal += slot.getItem().is(Items.COAL) ? slot.getItem().getCount() : 0;
            }
            if (wheat != 5 || coal != 5) {
                problems.add(name + "：Shift 點擊後小麥 " + wheat + "、煤炭 " + coal + "（應各為 5）");
            }
            p.closeContainer();
        }
        noProblems(h, "選單異常", problems);
        h.succeed();
    }

    private static void bambooPot(GameTestHelper h) {
        h.setBlock(C, BambooBlocks.BAMBOO_POT.get());
        ServerPlayer p = survivalPlayer(h, C.south());
        p.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(Items.POPPY));
        h.useBlock(C, p, hit(h, C, Direction.UP, 0.5, 0.45, 0.5));
        h.assertValueEqual(h.getBlockEntity(C, BambooPotBlockEntity.class).getPlantCount(), 1, "盆栽植物數");
        h.destroyBlock(C);
        h.assertItemEntityPresent(Items.POPPY, C, 2.0D);
        h.succeed();
    }

    private static void gachaCoin(GameTestHelper h) {
        h.setBlock(C, BambooBlocks.GACHA.get());
        ServerPlayer p = survivalPlayer(h, C.south());
        p.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(BambooItems.GACHA_COIN.get(), 2));
        h.useBlock(C, p);
        h.assertValueEqual(p.getMainHandItem().getCount(), 1, "剩餘硬幣");
        h.succeed();
    }

    private static void miniature(GameTestHelper h) {
        h.setBlock(C, BambooBlocks.MINIATURE.get());
        ServerPlayer p = survivalPlayer(h, C.south());
        p.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(Items.STONE));
        h.useBlock(C, p, hit(h, C, Direction.UP, 0.3, 0.0625, 0.3));
        h.assertFalse(((MiniatureBlockEntity) reload(h, h.getBlockEntity(C, MiniatureBlockEntity.class))).isEmpty(),
                "放入的方塊存讀檔後遺失");
        p.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(Items.IRON_HOE));
        h.useBlock(C, p);
        h.assertBlockPresent(Blocks.AIR, C);
        boolean kept = false;
        for (int i = 0; i < p.getInventory().getContainerSize(); i++) {
            kept |= p.getInventory().getItem(i).has(BambooDataComponents.MINIATURE_CELLS.get());
        }
        h.assertTrue(kept, "鋤頭回收後內容遺失");
        h.succeed();
    }

    private static void springDye(GameTestHelper h) {
        h.setBlock(C, BambooBlocks.SPRING_BLOCK.get());
        ServerPlayer p = survivalPlayer(h, C.south());
        p.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(Items.DYE.red()));
        h.useBlock(C, p);
        h.assertBlockProperty(C, SpringBlock.COLOR, SpringColor.RED);
        h.succeed();
    }

    private static void springSoak(GameTestHelper h) {
        for (BlockPos p : BlockPos.betweenClosed(3, 1, 3, 5, 2, 5)) {
            h.setBlock(p, Blocks.GLASS);
        }
        h.setBlock(C, BambooBlocks.SPRING_WATER.get());
        h.setBlock(C.above(), Blocks.AIR);
        h.setBlock(C.below(), BambooBlocks.SPRING_BLOCK.get().defaultBlockState()
                .setValue(SpringBlock.COLOR, SpringColor.RED).setValue(SpringBlock.ACTIVE, true));
        Mob pig = h.spawnWithNoFreeWill(EntityTypes.PIG, C);
        h.succeedWhen(() -> h.assertTrue(pig.hasEffect(MobEffects.FIRE_RESISTANCE), "泡紅色溫泉沒有得到抗火"));
    }

    /** 3×3 水池：右鍵開啟 → 全部注滿 → 丟染料整池變色 → 右鍵關閉 → 全部乾掉。 */
    /** 一格寬的水道：把方塊直接放進水裡，下游要乾掉，上游不受影響。 */
    private static void springDam(GameTestHelper h) {
        for (BlockPos p : BlockPos.betweenClosed(1, 0, 3, 7, 2, 5)) {
            boolean inside = p.getY() > 0 && p.getZ() == 4 && p.getX() > 1 && p.getX() < 7;
            h.setBlock(p, inside ? Blocks.AIR : Blocks.GLASS);
        }
        h.setBlock(new BlockPos(2, 0, 4), BambooBlocks.SPRING_BLOCK.get().defaultBlockState().setValue(SpringBlock.ACTIVE, true));
        BlockPos dam = new BlockPos(4, 1, 4);
        ServerPlayer p = survivalPlayer(h, new BlockPos(4, 4, 4));
        p.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(Items.STONE));
        h.startSequence()
                .thenWaitUntil(() -> h.assertBlockPresent(BambooBlocks.SPRING_WATER.get(), new BlockPos(6, 1, 4)))
                .thenExecute(() -> {
                    BlockPos floor = h.absolutePos(dam.below());
                    p.gameMode.useItemOn(p, h.getLevel(), p.getMainHandItem(), InteractionHand.MAIN_HAND,
                            new net.minecraft.world.phys.BlockHitResult(net.minecraft.world.phys.Vec3.atCenterOf(floor).add(0, 0.5, 0), Direction.UP, floor, false));
                    h.assertBlockPresent(Blocks.STONE, dam);
                })
                .thenWaitUntil(() -> {
                    h.assertBlockPresent(Blocks.AIR, new BlockPos(5, 1, 4));
                    h.assertBlockPresent(Blocks.AIR, new BlockPos(6, 1, 4));
                })
                .thenExecute(() -> h.assertBlockPresent(BambooBlocks.SPRING_WATER.get(), new BlockPos(3, 1, 4)))
                .thenSucceed();
    }

    private static void springFlows(GameTestHelper h) {
        for (BlockPos p : BlockPos.betweenClosed(2, 0, 2, 6, 2, 6)) {
            boolean inside = p.getY() > 0 && Math.abs(p.getX() - 4) < 2 && Math.abs(p.getZ() - 4) < 2;
            h.setBlock(p, inside ? Blocks.AIR : Blocks.GLASS);
        }
        BlockPos source = C.below();
        h.setBlock(source, BambooBlocks.SPRING_BLOCK.get());
        ServerPlayer p = survivalPlayer(h, C.above(3));
        h.useBlock(source, p);
        h.assertBlockProperty(source, SpringBlock.ACTIVE, true);
        List<BlockPos> pool = BlockPos.betweenClosedStream(3, 1, 3, 5, 1, 5).map(BlockPos::immutable).toList();
        h.startSequence()
                .thenWaitUntil(() -> pool.forEach(w -> {
                    h.assertBlockPresent(BambooBlocks.SPRING_WATER.get(), w);
                    h.assertTrue(SpringWaterBlock.amount(h.getBlockState(w)) >= 6, "水位沒有漲滿：" + h.getBlockState(w));
                }))
                .thenExecute(() -> {
                    h.assertBlockPresent(Blocks.AIR, C.above());
                    h.spawnItem(Items.DYE.lime(), C.getX() + 0.5F, C.getY() + 0.5F, C.getZ() + 0.5F);
                })
                .thenWaitUntil(() -> pool.forEach(w -> h.assertBlockProperty(w, SpringWaterBlock.COLOR, SpringColor.LIME)))
                .thenExecute(() -> {
                    h.assertBlockProperty(source, SpringBlock.COLOR, SpringColor.LIME);
                    h.useBlock(source, p);
                })
                .thenWaitUntil(() -> pool.forEach(w -> h.assertBlockPresent(Blocks.AIR, w)))
                .thenSucceed();
    }

    private static void slideDoor(GameTestHelper h) {
        BlockState lower = BambooBlocks.HUSUMA.get().defaultBlockState();
        h.setBlock(C, lower.setValue(DoorBlock.HALF, DoubleBlockHalf.LOWER), 2 | 16);
        h.setBlock(C.above(), lower.setValue(DoorBlock.HALF, DoubleBlockHalf.UPPER), 2 | 16);
        ServerPlayer p = survivalPlayer(h, C.south());
        h.useBlock(C, p);
        h.assertBlockProperty(C, DoorBlock.OPEN, true);
        h.assertBlockProperty(C.above(), DoorBlock.OPEN, true);
        h.useBlock(C.above(), p);
        h.assertBlockProperty(C, DoorBlock.OPEN, false);
        h.succeed();
    }

    private static void hutonSit(GameTestHelper h) {
        h.setBlock(C, BambooBlocks.HUTON.get().defaultBlockState(), 2 | 16);
        ServerPlayer p = survivalPlayer(h, C.south());
        h.useBlock(C, p);
        h.assertTrue(p.isPassenger(), "右鍵布團後沒有坐下");
        p.stopRiding();
        h.succeed();
    }

    // ===== 農作與樹木 =====

    private static void randomTicks(GameTestHelper h, BlockPos pos, int n) {
        BlockPos abs = h.absolutePos(pos);
        for (int i = 0; i < n; i++) {
            BlockState s = h.getLevel().getBlockState(abs);
            if (s.isRandomlyTicking()) {
                s.randomTick(h.getLevel(), abs, h.getLevel().getRandom());
            }
        }
    }

    private static void riceGrows(GameTestHelper h) {
        h.setBlock(C, BambooBlocks.PADDY_FIELD.get().defaultBlockState()
                .setValue(PaddyFieldBlock.WATERLOGGED, true).setValue(BlockStateProperties.MOISTURE, 7), 2 | 16);
        h.setBlock(C.above(2), Blocks.AIR);
        h.setBlock(C.north().above(), Blocks.GLOWSTONE);
        h.setBlock(C.above(), BambooBlocks.RICE_PLANT.get());
        h.startSequence().thenIdle(5).thenExecute(() -> {
            randomTicks(h, C.above(), 2000);
            BlockState s = h.getBlockState(C.above());
            h.assertTrue(s.getBlock() instanceof CropBlock crop && crop.isMaxAge(s), "2000 次 randomTick 後稻子未成熟：" + s);
        }).thenSucceed();
    }

    private static void paddyWaterSpreads(GameTestHelper h) {
        BlockState wet = BambooBlocks.PADDY_FIELD.get().defaultBlockState().setValue(PaddyFieldBlock.WATERLOGGED, true);
        h.setBlock(C, wet, 2 | 16);
        h.setBlock(C.east(), BambooBlocks.PADDY_FIELD.get());
        h.assertBlockProperty(C.east(), PaddyFieldBlock.WATERLOGGED, true);
        h.succeed();
    }

    private static void saplingsGrow(GameTestHelper h) {
        ServerLevel level = h.getLevel();
        Set<String> problems = new TreeSet<>();
        for (String wood : new String[]{"sakura", "maple", "ginkgo", "hinoki"}) {
            SaplingBlock sapling = (SaplingBlock) BuiltInRegistries.BLOCK.getValue(id(wood + "_sapling"));
            Block log = BuiltInRegistries.BLOCK.getValue(id(wood + "_log"));
            Block leaves = BuiltInRegistries.BLOCK.getValue(id(wood + "_leave"));
            h.setBlock(C.below(), Blocks.DIRT);
            h.setBlock(C, sapling.defaultBlockState().setValue(SaplingBlock.STAGE, 1));
            BlockPos abs = h.absolutePos(C);
            sapling.advanceTree(level, abs, level.getBlockState(abs), level.getRandom());
            int leafCount = 0;
            for (BlockPos p : BlockPos.betweenClosed(abs.offset(-4, 0, -4), abs.offset(4, 14, 4))) {
                if (level.getBlockState(p).is(leaves)) {
                    leafCount++;
                }
                if (!p.equals(abs) && !level.getBlockState(p).is(log)) {
                    level.setBlock(p, Blocks.AIR.defaultBlockState(), 2 | 16);
                }
            }
            if (!h.getBlockState(C).is(log) || !h.getBlockState(C.above()).is(log) || leafCount == 0) {
                problems.add(wood + "（葉 " + leafCount + "）");
            }
            for (int y = 0; y < 14; y++) {
                level.setBlock(abs.above(y), Blocks.AIR.defaultBlockState(), 2 | 16);
            }
        }
        h.killAllEntitiesOfClass(ItemEntity.class);
        noProblems(h, "樹苗沒有長成樹", problems);
        h.succeed();
    }

    // ===== 工具、投射物、實體 =====

    private static void sackCollect(GameTestHelper h) {
        ServerPlayer p = survivalPlayer(h, new BlockPos(1, 1, 1));
        ItemStack sack = new ItemStack(BambooItems.SACK.get());
        Sack.setContent(sack, Items.COBBLESTONE);
        Sack.setCount(sack, 1);
        // setCount(≥1) 會保留 setContent 的內容
        p.setItemInHand(InteractionHand.MAIN_HAND, sack);
        p.getInventory().setItem(9, new ItemStack(Items.COBBLESTONE, 64));
        sack.use(h.getLevel(), p, InteractionHand.MAIN_HAND);
        h.assertValueEqual(Sack.getCount(sack), 65, "袋內數量");
        h.assertValueEqual(countItem(p, Items.COBBLESTONE), 0, "背包剩餘");
        sack.useOn(new UseOnContext(p, InteractionHand.MAIN_HAND, hit(h, C.below(), Direction.UP, 0.5, 1, 0.5)));
        h.assertBlockPresent(Blocks.COBBLESTONE, C);
        h.assertValueEqual(Sack.getCount(sack), 64, "放置後袋內數量");
        h.succeed();
    }

    private static void fireflyCapture(GameTestHelper h) {
        Mob fly = h.spawnWithNoFreeWill(BambooEntities.FIREFLY.get(), C);
        ServerPlayer p = survivalPlayer(h, C.south());
        p.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(Items.GLASS_BOTTLE, 2));
        p.interactOn(fly, InteractionHand.MAIN_HAND, Vec3.ZERO);
        h.assertTrue(fly.isRemoved(), "螢火蟲還在");
        h.assertValueEqual(countItem(p, BambooItems.FIREFLY_BOTTLE.get()), 1, "螢火蟲瓶");
        h.assertValueEqual(countItem(p, Items.GLASS_BOTTLE), 1, "剩餘玻璃瓶");
        h.succeed();
    }

    private static void throwCapsuleAtPig(GameTestHelper h, String name) {
        Mob pig = h.spawnWithNoFreeWill(EntityTypes.PIG, C);
        if (name != null) {
            pig.setCustomName(net.minecraft.network.chat.Component.literal(name));
        }
        ServerPlayer p = survivalPlayer(h, new BlockPos(4, 1, 1));
        CapsuleBallEntity ball = new CapsuleBallEntity(h.getLevel(), p, new ItemStack(BambooItems.CAPSULE_BALL_UR.get()));
        ball.setPos(h.absoluteVec(new Vec3(4.5, 1.5, 2.5)));
        ball.setDeltaMovement(0, 0, 0.8);
        h.getLevel().addFreshEntity(ball);
    }

    private static ItemStack droppedFigure(GameTestHelper h) {
        for (ItemEntity e : h.getEntities(EntityTypes.ITEM, C, 5.0D)) {
            if (e.getItem().is(BambooItems.MONSTER_FIGURE.get())) {
                return e.getItem();
            }
        }
        throw h.assertionException(net.minecraft.network.chat.Component.literal("沒有掉落公仔"));
    }

    private static void capsuleCapture(GameTestHelper h) {
        throwCapsuleAtPig(h, null);
        h.succeedWhen(() -> {
            h.assertValueEqual(droppedFigure(h).get(BambooDataComponents.FIGURE_ENTITY_ID.get()), "minecraft:pig", "公仔種類");
            h.assertEntityNotPresent(EntityTypes.PIG);
        });
    }

    /** 捕獲 → 放置 → 存檔讀回 → 打掉回收，名字與年齡都要一路留著。 */
    private static void capsuleKeepsData(GameTestHelper h) {
        throwCapsuleAtPig(h, "BambooPig");
        ((net.minecraft.world.entity.AgeableMob) h.getEntities(EntityTypes.PIG, C, 5.0D).getFirst()).setAge(-12000);
        h.runAfterDelay(100, () -> {
            ServerLevel level = h.getLevel();
            ItemStack captured = droppedFigure(h).copy();
            h.getEntities(EntityTypes.ITEM, C, 5.0D).forEach(ItemEntity::discard);
            assertBambooPig(h, captured);

            ServerPlayer p = survivalPlayer(h, C.south());
            p.setItemInHand(InteractionHand.MAIN_HAND, captured.copy());
            BlockPos floor = h.absolutePos(C.below());
            captured.getItem().useOn(new net.minecraft.world.item.context.UseOnContext(p, InteractionHand.MAIN_HAND,
                    new net.minecraft.world.phys.BlockHitResult(Vec3.atCenterOf(floor), net.minecraft.core.Direction.UP, floor, false)));
            FigureEntity placed = h.getEntities(BambooEntities.FIGURE.get(), C, 5.0D).getFirst();
            TagValueOutput out = TagValueOutput.createWithContext(ProblemReporter.DISCARDING, level.registryAccess());
            placed.saveWithoutId(out);
            placed.discard();

            FigureEntity loaded = h.spawn(BambooEntities.FIGURE.get(), C);
            loaded.load(TagValueInput.create(ProblemReporter.DISCARDING, level.registryAccess(), out.buildResult()));
            loaded.hurtServer(level, level.damageSources().generic(), 1.0F);
            assertBambooPig(h, droppedFigure(h));
            h.succeed();
        });
    }

    private static void assertBambooPig(GameTestHelper h, ItemStack figure) {
        var data = figure.get(BambooDataComponents.FIGURE_DATA.get());
        h.assertTrue(data != null, "公仔沒有生物資料");
        Mob pig = EntityTypes.PIG.create(h.getLevel(), new net.minecraft.world.entity.EntitySpawnRequest(
                net.minecraft.world.entity.EntitySpawnReason.SPAWNER, true));
        pig.load(TagValueInput.create(ProblemReporter.DISCARDING, h.getLevel().registryAccess(), data.copyTag()));
        h.assertTrue(pig.getCustomName() != null && pig.getCustomName().getString().equals("BambooPig"), "名字遺失：" + data);
        h.assertTrue(pig.isBaby(), "幼年狀態遺失：" + data);
        h.assertFalse(data.contains("UUID") || data.contains("Pos"), "不應保留 UUID 與位置");
    }

    /** 豬只有一個候選（皮革 80%），平常不掉皮革；用刀殺 20 隻必有，用木棒或投擲物則沒有。 */
    private static void katanaDrop(GameTestHelper h) {
        ItemStack katana = new ItemStack(BambooItems.COMMON_KATANA.get());
        h.assertTrue(leatherFromPigs(h, katana, false) >= 5, "用刀殺豬沒有掉皮革");
        h.assertValueEqual(leatherFromPigs(h, new ItemStack(Items.STICK), false), 0, "木棒殺豬的皮革數");
        h.assertValueEqual(leatherFromPigs(h, katana, true), 0, "手持刀但用投擲物殺豬的皮革數");
        h.succeed();
    }

    private static int leatherFromPigs(GameTestHelper h, ItemStack weapon, boolean thrown) {
        ServerPlayer p = survivalPlayer(h, C.south());
        p.setItemInHand(InteractionHand.MAIN_HAND, weapon.copy());
        var sources = h.getLevel().damageSources();
        for (int i = 0; i < 20; i++) {
            Mob pig = h.spawnWithNoFreeWill(EntityTypes.PIG, C);
            var projectile = EntityTypes.SNOWBALL.create(h.getLevel(), new net.minecraft.world.entity.EntitySpawnRequest(
                    net.minecraft.world.entity.EntitySpawnReason.SPAWNER, true));
            pig.hurtServer(h.getLevel(), thrown ? sources.thrown(projectile, p) : sources.playerAttack(p), 1000.0F);
            pig.discard();
        }
        int leather = 0;
        for (ItemEntity e : h.getEntities(EntityTypes.ITEM, C, 5.0D)) {
            leather += e.getItem().is(Items.LEATHER) ? e.getItem().getCount() : 0;
            e.discard();
        }
        return leather;
    }

    /** 每種生物擲 3000 次，命中率要符合舊版（先平均選候選，再擲該候選的機率）。 */
    private static void katanaTables(GameTestHelper h) {
        java.util.Map<net.minecraft.world.entity.EntityType<? extends Mob>, Double> expected = new java.util.LinkedHashMap<>();
        expected.put(EntityTypes.ZOMBIE, (0.2 + 0.2 + 0.002) / 3);
        expected.put(EntityTypes.SKELETON, (0.002 + 0.001) / 2);
        expected.put(EntityTypes.CREEPER, (0.2 + 0.01 + 0.002) / 3);
        expected.put(EntityTypes.SPIDER, 0.1);
        expected.put(EntityTypes.GHAST, (0.5 * 3 + 0.2) / 4);
        expected.put(EntityTypes.ENDERMAN, (0.5 * 4 + 0.05 * 3) / 7);
        expected.put(EntityTypes.SILVERFISH, 0.5);
        expected.put(EntityTypes.BLAZE, 0.1);
        expected.put(EntityTypes.PIG, 0.8);
        expected.put(EntityTypes.SHEEP, 0.5);
        expected.put(EntityTypes.BAT, (0.5 + 0.01) / 2);
        expected.put(EntityTypes.WITCH, 0.5);
        expected.put(EntityTypes.CHICKEN, 0.25);
        expected.put(EntityTypes.WOLF, (0.5 * 7 + 0.3) / 8);
        expected.put(EntityTypes.CAT, (0.75 + 0.5) / 2);
        expected.put(EntityTypes.OCELOT, (0.75 + 0.5) / 2);
        expected.put(EntityTypes.COW, 0.0);
        Set<String> problems = new TreeSet<>();
        int rolls = 3000;
        expected.forEach((type, rate) -> {
            Mob mob = type.create(h.getLevel(), new net.minecraft.world.entity.EntitySpawnRequest(
                    net.minecraft.world.entity.EntitySpawnReason.SPAWNER, true));
            int hits = 0;
            for (int i = 0; i < rolls; i++) {
                hits += KatanaAttackHandler.rollDrop(h.getLevel(), mob, h.getLevel().damageSources().generic()).isEmpty() ? 0 : 1;
            }
            double tolerance = 5 * Math.sqrt(rolls * rate * (1 - rate)) + (rate > 0 ? 1 : 0);
            if (Math.abs(hits - rolls * rate) > tolerance) {
                problems.add(BuiltInRegistries.ENTITY_TYPE.getKey(type) + " " + hits + "/" + rolls + "，預期 " + Math.round(rolls * rate));
            }
        });
        noProblems(h, "武士刀掉落機率不符", problems);
        h.succeed();
    }

    /** 原版寶箱約 1% 多一件技能書或許願杖；村莊與地城各驗一份，並確認 14 種都抽得到。 */
    private static void rareChest(GameTestHelper h) {
        var registries = h.getLevel().getServer().reloadableRegistries();
        var params = new net.minecraft.world.level.storage.loot.LootParams.Builder(h.getLevel())
                .withParameter(net.minecraft.world.level.storage.loot.parameters.LootContextParams.ORIGIN, Vec3.atCenterOf(h.absolutePos(C)))
                .create(net.minecraft.world.level.storage.loot.parameters.LootContextParamSets.CHEST);
        for (String chest : List.of("chests/simple_dungeon", "chests/village/village_plains_house")) {
            LootTable table = registries.getLootTable(ResourceKey.create(Registries.LOOT_TABLE, Identifier.withDefaultNamespace(chest)));
            int hits = 0;
            for (int i = 0; i < 5000; i++) {
                hits += (int) table.getRandomItems(params).stream().filter(s -> isMod(BuiltInRegistries.ITEM.getKey(s.getItem()))).count();
            }
            h.assertTrue(hits >= 15 && hits <= 90, chest + " 5000 箱出現 " + hits + " 件，預期約 50");
        }
        LootTable rare = registries.getLootTable(ResourceKey.create(Registries.LOOT_TABLE, id("gameplay/rare_chest")));
        Set<String> seen = new TreeSet<>();
        for (int i = 0; i < 40000; i++) {
            rare.getRandomItems(params).forEach(s -> seen.add(s.getItem().toString()));
        }
        h.assertTrue(seen.size() == 14, "只抽到 " + seen);
        h.succeed();
    }

    private static void figureDrops(GameTestHelper h) {
        FigureEntity fig = h.spawn(BambooEntities.FIGURE.get(), C);
        fig.setStoredEntityId("minecraft:creeper");
        fig.hurtServer(h.getLevel(), h.getLevel().damageSources().generic(), 1.0F);
        h.assertValueEqual(droppedFigure(h).get(BambooDataComponents.FIGURE_ENTITY_ID.get()), "minecraft:creeper", "公仔種類");
        h.succeed();
    }

    private static void shurikenHurts(GameTestHelper h) {
        Mob pig = h.spawnWithNoFreeWill(EntityTypes.PIG, C);
        float before = pig.getHealth();
        ServerPlayer p = survivalPlayer(h, new BlockPos(4, 1, 1));
        ShurikenEntity s = new ShurikenEntity(h.getLevel(), p);
        s.setItemStack(new ItemStack(BambooItems.SHURIKEN_IRON.get()));
        s.setPos(h.absoluteVec(new Vec3(4.5, 1.5, 2.5)));
        s.setDeltaMovement(0, 0, 0.8);
        h.getLevel().addFreshEntity(s);
        h.succeedWhen(() -> h.assertTrue(pig.getHealth() < before, "手裏劍沒有造成傷害"));
    }

    private static void torchArrow(GameTestHelper h) {
        ServerPlayer p = survivalPlayer(h, new BlockPos(1, 1, 1));
        TorchArrowEntity a = new TorchArrowEntity(h.getLevel(), p, new ItemStack(BambooItems.BAMBOO_BOW.get()));
        a.setPos(h.absoluteVec(new Vec3(4.5, 4, 4.5)));
        a.setDeltaMovement(0, -1, 0);
        h.getLevel().addFreshEntity(a);
        h.succeedWhenBlockPresent(Blocks.TORCH, C);
    }

    private static void firecrackerSmall(GameTestHelper h) {
        h.setBlock(C.east(), Blocks.GLASS);
        ServerPlayer p = survivalPlayer(h, new BlockPos(1, 1, 1));
        FirecrackerEntity f = new FirecrackerEntity(h.getLevel(), p, new ItemStack(BambooItems.FIRECRACKER_S.get()));
        f.setPos(h.absoluteVec(new Vec3(4.5, 1.5, 4.5)));
        h.getLevel().addFreshEntity(f);
        h.runAfterDelay(40, () -> {
            h.assertTrue(f.isRemoved(), "小型鞭炮沒有引爆");
            h.assertBlockPresent(Blocks.GLASS, C.east());
            h.succeed();
        });
    }

    private static void maidEquip(GameTestHelper h) {
        Villager v = h.spawnWithNoFreeWill(EntityTypes.VILLAGER, C);
        ServerPlayer p = survivalPlayer(h, C.south());
        p.setShiftKeyDown(true);
        p.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(BambooItems.MAID_CLOTHES.get()));
        p.interactOn(v, InteractionHand.MAIN_HAND, Vec3.ZERO);
        h.assertTrue(v.getItemBySlot(EquipmentSlot.CHEST).is(BambooItems.MAID_CLOTHES.get()), "村民沒有穿上女僕裝");
        h.assertTrue(v.getBbHeight() < 1.6F, "碰撞箱沒有縮小");
        h.succeed();
    }

    // ===== 玩家資料 =====

    private static void skillPersists(GameTestHelper h) {
        ServerPlayer p = survivalPlayer(h, C);
        SkillStorage s = p.getData(BambooAttachments.SKILL_DATA.get());
        s.setLevel(SkillType.PICKAXE, 1);
        s.addXp(SkillType.PICKAXE, 5);
        int xp = s.getXp(SkillType.PICKAXE);
        TagValueOutput out = TagValueOutput.createWithContext(ProblemReporter.DISCARDING, h.getLevel().registryAccess());
        p.saveWithoutId(out);
        ServerPlayer q = survivalPlayer(h, C);
        q.load(TagValueInput.create(ProblemReporter.DISCARDING, h.getLevel().registryAccess(), out.buildResult()));
        SkillStorage t = q.getData(BambooAttachments.SKILL_DATA.get());
        h.assertValueEqual(t.getLevel(SkillType.PICKAXE), 1, "讀檔後等級");
        h.assertValueEqual(t.getXp(SkillType.PICKAXE), xp, "讀檔後經驗");
        h.succeed();
    }

    private static void withPlayer(GameTestHelper h, Consumer<ServerPlayer> body) {
        ServerPlayer p = survivalPlayer(h, C);
        p.snapTo(Vec3.atBottomCenterOf(h.absolutePos(C)));
        body.accept(p);
    }

    /** 渲染與 HUD 都在 client 讀取附件；沒有 syncHandler 時 client 永遠是預設值。 */
    private static void attachmentSynced(GameTestHelper h, String name) {
        try {
            var type = net.neoforged.neoforge.registries.NeoForgeRegistries.ATTACHMENT_TYPES.getValue(id(name));
            var f = net.neoforged.neoforge.attachment.AttachmentType.class.getDeclaredField("syncHandler");
            f.setAccessible(true);
            h.assertTrue(f.get(type) != null, name + " 沒有同步到 client");
        } catch (ReflectiveOperationException e) {
            h.fail("無法檢查 syncHandler：" + e);
        }
        h.succeed();
    }

    // ===== 已知缺口 =====

    /** 舊版每個配方產物，在新版都應有某個配方能產出。 */
    private static void legacyOutputsObtainable(GameTestHelper h) {
        Set<String> made = new TreeSet<>();
        var ctx = net.minecraft.world.item.crafting.display.SlotDisplayContext.fromLevel(h.getLevel());
        h.getLevel().recipeAccess().getRecipes().forEach(r -> r.value().display().forEach(d ->
                d.result().resolveForStacks(ctx).forEach(s -> made.add(BuiltInRegistries.ITEM.getKey(s.getItem()).toString()))));
        var recipes = h.getLevel().recipeAccess().recipeMap();
        recipes.byType(BambooRecipes.CAMPFIRE_TYPE.get()).forEach(r -> made.add(BuiltInRegistries.ITEM.getKey(r.value().output().getItem()).toString()));
        recipes.byType(BambooRecipes.MILLSTONE_TYPE.get()).forEach(r -> made.add(BuiltInRegistries.ITEM.getKey(r.value().output().getItem()).toString()));
        Set<String> missing = new TreeSet<>();
        try (var in = new java.io.BufferedReader(new InputStreamReader(
                BambooGameTests.class.getClassLoader().getResourceAsStream("bamboomodtest_legacy_outputs.txt"), StandardCharsets.UTF_8))) {
            in.lines().map(String::trim).filter(s -> !s.isEmpty() && !made.contains(s)).forEach(missing::add);
        } catch (java.io.IOException e) {
            h.fail("無法讀取舊版產物清單：" + e);
        }
        noProblems(h, "生存模式無法製作的舊版配方產物", missing);
        h.succeed();
    }

    private static void bambooShootGrows(GameTestHelper h) {
        h.setBlock(C.below(), Blocks.DIRT);
        h.setBlock(C.north(), Blocks.GLOWSTONE);
        h.setBlock(C, BambooBlocks.BAMBOO_SHOOT.get());
        h.assertTrue(BambooBlocks.BAMBOO_SHOOT.get() instanceof BonemealableBlock, "筍不吃骨粉");
        // 光照由另一條執行緒計算，忙碌時會晚幾個 tick 才到
        h.startSequence()
                .thenWaitUntil(() -> h.assertTrue(h.getLevel().getBrightness(net.minecraft.world.level.LightLayer.BLOCK, h.absolutePos(C)) > 7, "還沒有光"))
                .thenExecute(() -> randomTicks(h, C, 500))
                .thenExecute(() -> h.assertBlockPresent(BambooBlocks.BAMBOO.get(), C))
                .thenSucceed();
    }

    private static void bambooGrows(GameTestHelper h) {
        h.setBlock(C.below(), Blocks.DIRT);
        h.setBlock(C, BambooBlocks.BAMBOO.get());
        randomTicks(h, C, 500);
        h.assertBlockPresent(BambooBlocks.BAMBOO.get(), C.above());
        h.succeed();
    }

    private static void bambooFells(GameTestHelper h) {
        h.setBlock(C.below(), Blocks.DIRT);
        for (int y = 0; y < 4; y++) {
            h.setBlock(C.above(y), BambooBlocks.BAMBOO.get());
        }
        h.destroyBlock(C.above(2));
        h.getLevel().destroyBlock(h.absolutePos(C.above(1)), true);
        h.runAfterDelay(5, () -> {
            for (int y = 0; y < 4; y++) {
                h.assertBlockPresent(Blocks.AIR, C.above(y));
            }
            h.assertEntityPresent(EntityTypes.ITEM);
            h.succeed();
        });
    }

    private static Map<Item, Integer> drops(GameTestHelper h, BlockState state, ItemStack tool) {
        Map<Item, Integer> out = new HashMap<>();
        Block.getDrops(state, h.getLevel(), h.absolutePos(C), null, null, tool)
                .forEach(s -> out.merge(s.getItem(), s.getCount(), Integer::sum));
        return out;
    }

    /** 成熟作物必須比種下去的多，稻子還要有稻草；未成熟只還一顆種子。 */
    private static void cropDrops(GameTestHelper h) {
        Map<Block, Item> crops = Map.of(BambooBlocks.RICE_PLANT.get(), BambooItems.RICE_SEED.get(),
                BambooBlocks.BEAN_PLANT.get(), BambooItems.BEAN.get(), BambooBlocks.TOMATO_PLANT.get(), BambooItems.TOMATO.get());
        crops.forEach((block, seed) -> {
            CropBlock crop = (CropBlock) block;
            h.assertTrue(drops(h, crop.getStateForAge(0), ItemStack.EMPTY).equals(Map.of(seed, 1)), block + " 未成熟掉落不對");
            int seeds = 0;
            for (int i = 0; i < 200; i++) {
                var d = drops(h, crop.getStateForAge(crop.getMaxAge()), ItemStack.EMPTY);
                seeds += d.getOrDefault(seed, 0);
                h.assertTrue(block != BambooBlocks.RICE_PLANT.get() || d.getOrDefault(BambooItems.STRAW.get(), 0) == 1, "成熟稻子沒有稻草");
            }
            h.assertTrue(seeds > 600 && seeds < 800, block + " 成熟 200 次共掉 " + seeds + " 顆，預期約 700");
        });
        h.succeed();
    }

    private static void leavesWithShears(GameTestHelper h) {
        ItemStack shears = new ItemStack(Items.SHEARS);
        for (Block leaf : List.of(BambooBlocks.SAKURA_LEAVE.get(), BambooBlocks.MAPLE_LEAVE.get(),
                BambooBlocks.GINKGO_LEAVE.get(), BambooBlocks.HINOKI_LEAVE.get())) {
            h.assertTrue(drops(h, leaf.defaultBlockState(), shears).equals(Map.of(leaf.asItem(), 1)), leaf + " 用剪刀剪不下來");
        }
        h.succeed();
    }

    /** 8 種自然樹形都真的長得出來；同一 tick 內清掉，不影響鄰近測試場。 */
    private static void allTreesGenerate(GameTestHelper h) {
        var level = h.getLevel();
        var features = level.registryAccess().lookupOrThrow(Registries.FEATURE);
        BlockPos base = h.absolutePos(C);
        h.setBlock(C.below(), Blocks.DIRT);
        Set<String> problems = new TreeSet<>();
        for (String wood : List.of("sakura", "maple", "ginkgo", "hinoki")) {
            for (String suffix : List.of("", "_big")) {
                String name = wood + suffix;
                boolean placed = false;
                for (int i = 0; i < 10 && !placed; i++) {
                    placed = features.getValueOrThrow(ResourceKey.create(Registries.FEATURE, id(name)))
                            .place(level, level.getChunkSource().getGenerator(), level.getRandom(), base);
                }
                int logs = 0;
                int leaves = 0;
                for (BlockPos p : BlockPos.betweenClosed(base.offset(-8, 0, -8), base.offset(8, 20, 8))) {
                    String block = BuiltInRegistries.BLOCK.getKey(level.getBlockState(p).getBlock()).getPath();
                    if (block.equals(wood + "_log") || block.equals(wood + "_leave")) {
                        if (block.endsWith("_log")) {
                            logs++;
                        } else {
                            leaves++;
                        }
                        level.setBlock(p, Blocks.AIR.defaultBlockState(), 2 | 16);
                    }
                }
                if (!placed || logs < 3 || leaves < 10) {
                    problems.add(name + "：placed=" + placed + " 原木 " + logs + " 樹葉 " + leaves);
                }
            }
        }
        noProblems(h, "樹木無法生成", problems);
        h.succeed();
    }

    /** 各生態域實際拿到的特徵，而不只是 JSON 有載入。 */
    private static void featuresInBiomes(GameTestHelper h) {
        var biomes = h.getLevel().registryAccess().lookupOrThrow(Registries.BIOME);
        Map<String, Set<String>> expected = Map.of(
                "forest", Set.of("sakura", "hinoki", "bamboo", "sakura_ore"),
                "jungle", Set.of("bamboo", "sakura_ore"),
                "taiga", Set.of("maple_ore"),
                "grove", Set.of("maple", "ginkgo", "hinoki", "maple_ore"),
                "desert", Set.of("maple_ore", "ginkgo_ore", "sakura_ore"));
        expected.forEach((name, wanted) -> {
            Set<String> found = new TreeSet<>();
            biomes.getValueOrThrow(ResourceKey.create(Registries.BIOME, Identifier.withDefaultNamespace(name)))
                    .getGenerationSettings().features().forEach(set -> set.forEach(f -> f.unwrapKey()
                            .filter(k -> isMod(k.identifier())).ifPresent(k -> found.add(k.identifier().getPath()))));
            for (String w : wanted) {
                String key = w.endsWith("_ore") ? w : w.equals("bamboo") ? "bamboo_shoot_placed" : w + "_placed";
                h.assertTrue(found.contains(key), name + " 缺少 " + key + "，實際：" + found);
            }
            h.assertTrue(!name.equals("desert") || found.stream().noneMatch(f -> f.endsWith("_placed")), "沙漠不該長樹：" + found);
        });
        h.succeed();
    }

    private static void bambooNeedsSupport(GameTestHelper h) {
        h.setBlock(C.below(), Blocks.DIRT);
        h.setBlock(C, BambooBlocks.BAMBOO.get());
        h.setBlock(C.above(), BambooBlocks.BAMBOO.get());
        h.setBlock(C, Blocks.AIR);
        h.runAfterDelay(5, () -> {
            h.assertBlockPresent(Blocks.AIR, C.above());
            h.succeed();
        });
    }

    private static Villager villager(GameTestHelper h, String profession, int level) {
        Villager v = h.spawn(EntityTypes.VILLAGER, C);
        v.setVillagerData(v.getVillagerData().withLevel(level).withProfession(
                BuiltInRegistries.VILLAGER_PROFESSION.wrapAsHolder(BuiltInRegistries.VILLAGER_PROFESSION.getValue(id(profession)))));
        return v;
    }

    /** 每一級都要能實際產生交易。 */
    private static void villagerTrades(GameTestHelper h, String name) {
        for (int level = 1; level <= 5; level++) {
            Villager v = villager(h, name, level);
            int expected = name.equals("asobinin") ? 2 : 1;
            h.assertTrue(v.getOffers().size() == expected, name + " Lv" + level + " 有 " + v.getOffers().size() + " 個交易");
            if (level == 5) {
                h.assertTrue(v.getOffers().stream().allMatch(o -> o.getResult().is(BambooItems.GACHA_COIN.get())), name + " Lv5 應給扭蛋幣");
            }
            v.discard();
        }
        h.succeed();
    }

    private static void fishCollectorReroll(GameTestHelper h) {
        Villager v = villager(h, "fish_collector", 4);
        Set<String> seen = new TreeSet<>();
        for (int day = 0; day < 40; day++) {
            FishCollectorHandler.reroll(h.getLevel(), v, day);
            h.assertTrue(v.getOffers().size() == 4, "欄位數應等於等級 4：" + v.getOffers().size());
            v.getOffers().forEach(o -> seen.add(o.getCostA().getItem().toString()));
        }
        h.assertTrue(seen.size() == 4, "40 天只出現 " + seen);
        h.succeed();
    }

    /** NBT 內每個模組方塊狀態都必須存在於目前版本，否則會默默變成空氣或預設狀態。 */
    private static void villageTemplatesValid(GameTestHelper h) {
        Set<String> problems = new TreeSet<>();
        var resources = h.getLevel().getServer().getResourceManager()
                .listResources("structure", p -> isMod(p) && p.getPath().endsWith(".nbt"));
        h.assertTrue(resources.size() == 17, "結構檔有 " + resources.size() + " 份，應為 17");
        resources.forEach((file, resource) -> {
            try (var in = resource.open()) {
                var tag = net.minecraft.nbt.NbtIo.readCompressed(in, net.minecraft.nbt.NbtAccounter.unlimitedHeap());
                for (var t : tag.getListOrEmpty("palette")) {
                    var entry = t.asCompound().orElseThrow();
                    Identifier name = Identifier.parse(entry.getStringOr("Name", ""));
                    if (!isMod(name)) {
                        continue;
                    }
                    if (!BuiltInRegistries.BLOCK.containsKey(name)) {
                        problems.add(name + " 不存在");
                        continue;
                    }
                    var def = BuiltInRegistries.BLOCK.getValue(name).getStateDefinition();
                    var props = entry.getCompoundOrEmpty("Properties");
                    for (String key : props.keySet()) {
                        var p = def.getProperty(key);
                        String value = props.getStringOr(key, "");
                        if (p == null || p.getValue(value).isEmpty()) {
                            problems.add(name + "[" + key + "=" + value + "]");
                        }
                    }
                }
            } catch (java.io.IOException e) {
                problems.add(file + "：" + e);
            }
        });
        noProblems(h, "村莊 NBT 的方塊狀態無效", problems);
        h.succeed();
    }

    /** 排版 200 次：必有扭蛋機之家與神社、範圍合理，且存檔讀回後部件不變。 */
    private static void villageLayout(GameTestHelper h) {
        ServerLevel level = h.getLevel();
        var source = level.getChunkSource();
        var holder = level.registryAccess().lookupOrThrow(Registries.STRUCTURE)
                .getOrThrow(ResourceKey.create(Registries.STRUCTURE, id("village")));
        var context = net.minecraft.world.level.levelgen.structure.pieces.StructurePieceSerializationContext.fromLevel(level);
        int noko = 0;
        int shrine = 0;
        for (int i = 0; i < 200; i++) {
            var start = holder.value().generate(holder, level.dimension(), level.registryAccess(), source.getGenerator(),
                    source.getGenerator().getBiomeSource(),
                    source.randomState().createClimateSampler(SamplerContext.EMPTY_UNCACHED), source.randomState(), level.getServer().getStructureTemplateManager(), i,
                    new net.minecraft.world.level.ChunkPos(i, -i), level, b -> true);
            h.assertTrue(start != null && start.getPieces().size() >= 5, "第 " + i + " 次排版只有 " + start.getPieces().size() + " 個部件");
            var box = start.getBoundingBox();
            h.assertTrue(box.getXSpan() < 120 && box.getZSpan() < 120, "村莊過大：" + box);
            String all = start.getPieces().stream().map(p -> ((net.minecraft.world.level.levelgen.structure.TemplateStructurePiece) p)
                    .createTag(context).getStringOr("Template", "")).toList().toString();
            noko += all.contains("village_house_noko") ? 1 : 0;
            shrine += all.contains("village_shrine") ? 1 : 0;
            if (i < 20) {
                var tag = start.createTag(context, start.getChunkPos());
                var loaded = net.minecraft.world.level.levelgen.structure.StructureStart.load(context, tag, i, holder.value());
                h.assertTrue(loaded != null && loaded.createTag(context, start.getChunkPos()).equals(tag), "第 " + i + " 次排版存檔後不一致");
            }
        }
        h.assertTrue(noko >= 195 && shrine >= 180, "200 個村莊只有 " + noko + " 個扭蛋機之家、" + shrine + " 個神社");
        h.succeed();
    }

    /** 實際放置扭蛋機之家與神社：方塊、寶箱、村民與掛軸都要在。 */
    private static void villagePiecePlaces(GameTestHelper h) {
        ServerLevel level = h.getLevel();
        BlockPos at = h.absolutePos(C).above(30);
        for (String name : List.of("village_house_noko", "village_shrine")) {
            boolean house = name.endsWith("noko");
            var piece = new ruby.bamboo.worldgen.VillagePiece(level.getServer().getStructureTemplateManager(), id(name), at,
                    net.minecraft.world.level.block.Rotation.CLOCKWISE_90, true, house ? 1 : 0, false);
            var box = piece.getBoundingBox();
            var area = net.minecraft.world.phys.AABB.of(box).inflate(1);
            piece.postProcess(level, level.structureManager(), level.getChunkSource().getGenerator(), level.getRandom(), box,
                    level.getChunkAt(at).getPos(), at);
            Set<Block> blocks = BlockPos.betweenClosedStream(box).map(p -> level.getBlockState(p).getBlock())
                    .collect(java.util.stream.Collectors.toSet());
            int villagers = level.getEntitiesOfClass(Villager.class, area).size();
            int scrolls = level.getEntitiesOfClass(ruby.bamboo.entity.KakezikuEntity.class, area).size();
            boolean loot = BlockPos.betweenClosedStream(box).anyMatch(p -> level.getBlockEntity(p)
                    instanceof net.minecraft.world.RandomizableContainer r && r.getLootTable() != null && isMod(r.getLootTable().identifier()));
            level.getEntitiesOfClass(net.minecraft.world.entity.Entity.class, area).forEach(net.minecraft.world.entity.Entity::discard);
            BlockPos.betweenClosed(box.minX(), box.minY() - 11, box.minZ(), box.maxX(), box.maxY(), box.maxZ())
                    .forEach(p -> level.setBlock(p, Blocks.AIR.defaultBlockState(), 2 | 16 | 32));
            h.assertTrue(loot, name + " 沒有帶戰利品表的寶箱");
            h.assertFalse(blocks.contains(Blocks.JIGSAW), name + " 殘留拼圖方塊");
            if (house) {
                h.assertTrue(blocks.contains(BambooBlocks.GACHA.get()), "扭蛋機之家沒有扭蛋機");
                h.assertTrue(villagers == 1, "村民數 " + villagers);
            } else {
                h.assertTrue(blocks.contains(Blocks.BELL), "神社沒有鐘");
                h.assertTrue(scrolls == 1, "神社掛軸數 " + scrolls);
            }
        }
        h.succeed();
    }

    private static void autumnInOverworld(GameTestHelper h) {
        var key = ResourceKey.create(Registries.BIOME, id("autumn_forest"));
        var forest = net.minecraft.world.level.biome.Biomes.FOREST;
        long[] n = new long[2];
        net.minecraft.world.level.biome.MultiNoiseBiomeSourceParameterList.knownPresets().forEach((preset, points) -> points.values().forEach(p -> {
            n[0] += p.getSecond().equals(key) ? 1 : 0;
            n[1] += p.getSecond().equals(forest) ? 1 : 0;
        }));
        h.assertTrue(n[0] > 0 && n[1] > n[0], "主世界氣候表：秋之森 " + n[0] + "、森林 " + n[1]);
        h.succeed();
    }

    private static void villageChests(GameTestHelper h) {
        for (String name : List.of("village_house", "village_house_small", "village_kura", "village_noko", "village_shrine")) {
            LootTable table = h.getLevel().getServer().reloadableRegistries().getLootTable(ResourceKey.create(Registries.LOOT_TABLE, id("chests/" + name)));
            var params = new net.minecraft.world.level.storage.loot.LootParams.Builder(h.getLevel())
                    .withParameter(net.minecraft.world.level.storage.loot.parameters.LootContextParams.ORIGIN, Vec3.atCenterOf(h.absolutePos(C)))
                    .create(net.minecraft.world.level.storage.loot.parameters.LootContextParamSets.CHEST);
            h.assertTrue(table != LootTable.EMPTY && !table.getRandomItems(params).isEmpty(), "寶箱是空的：" + name);
        }
        h.succeed();
    }

    private static <T> void registryHas(GameTestHelper h, ResourceKey<? extends Registry<T>> registry, String name) {
        h.assertTrue(h.getLevel().registryAccess().lookupOrThrow(registry).containsKey(id(name)),
                registry.identifier() + " 缺少 " + id(name));
        h.succeed();
    }

    /** 每個生態系：該有的地物都有，不該有的都沒有。 */
    private static void biomeModifiersApplied(GameTestHelper h) {
        var access = h.getLevel().registryAccess();
        int hits = 0;
        for (var modifier : access.lookupOrThrow(net.neoforged.neoforge.registries.NeoForgeRegistries.Keys.BIOME_MODIFIERS).listElements().toList()) {
            if (!(modifier.value() instanceof ruby.bamboo.worldgen.FilteredFeatures filter)) {
                continue;
            }
            for (var biome : access.lookupOrThrow(Registries.BIOME).listElements().toList()) {
                var steps = biome.value().getGenerationSettings().features();
                int step = filter.step().ordinal();
                for (var feature : filter.features()) {
                    boolean present = step < steps.size() && steps.get(step).contains(feature);
                    h.assertTrue(present == filter.matches(biome), modifier.key().identifier() + " 在 " + biome.key().identifier() + " 的結果不符：" + present);
                    hits += present ? 1 : 0;
                }
            }
        }
        h.assertTrue(hits > 50, "加入的地物太少：" + hits);
        h.succeed();
    }

    private static void biomeModifiersLoaded(GameTestHelper h) {
        long n = h.getLevel().registryAccess()
                .lookupOrThrow(net.neoforged.neoforge.registries.NeoForgeRegistries.Keys.BIOME_MODIFIERS)
                .keySet().stream().filter(BambooGameTests::isMod).count();
        h.assertTrue(n >= 7, "biome_modifier 只有 " + n + " 份，舊版有 7 份（礦石、樹、筍、螢火蟲）");
        h.succeed();
    }

    private static void grassDropsSeeds(GameTestHelper h) {
        BlockPos abs = h.absolutePos(C);
        for (int i = 0; i < 3000; i++) {
            for (ItemStack s : Block.getDrops(Blocks.SHORT_GRASS.defaultBlockState(), h.getLevel(), abs, null, null, ItemStack.EMPTY)) {
                if (isMod(BuiltInRegistries.ITEM.getKey(s.getItem()))) {
                    h.succeed();
                    return;
                }
            }
        }
        h.fail("割草 3000 次沒有掉任何竹模組種子（稻、番茄、豆）");
    }

    private static void dispenserFirecracker(GameTestHelper h) {
        h.setBlock(C, Blocks.DISPENSER.defaultBlockState().setValue(BlockStateProperties.FACING, Direction.UP));
        ((Container) h.getLevel().getBlockEntity(h.absolutePos(C))).setItem(0, new ItemStack(BambooItems.FIRECRACKER_S.get()));
        h.setBlock(C.east(), Blocks.REDSTONE_BLOCK);
        // 往上飛得很快，會超出測試場高度
        h.succeedWhen(() -> {
            var shot = h.getLevel().getEntitiesOfClass(FirecrackerEntity.class,
                    new net.minecraft.world.phys.AABB(h.absolutePos(C)).expandTowards(0, 30, 0).inflate(1));
            h.assertTrue(shot.size() == 1 && shot.getFirst().getDeltaMovement().y > 0.5, "發射器沒有射出鞭炮：" + shot);
        });
    }
}
