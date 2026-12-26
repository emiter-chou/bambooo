package ruby.bamboo.gametest;

import java.util.Set;
import java.util.TreeSet;
import java.util.function.Consumer;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.locale.Language;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.npc.villager.Villager;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.SpawnEggItem;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.ChestBlockEntity;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.event.entity.player.AttackEntityEvent;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;
import net.neoforged.neoforge.common.NeoForge;
import ruby.bamboo.BambooMod;
import ruby.bamboo.core.init.BambooEntities;
import ruby.bamboo.core.init.BambooItems;
import ruby.bamboo.core.init.BambooVillagers;
import ruby.bamboo.core.wish.WishEntry;
import ruby.bamboo.core.wish.WishHelper;
import ruby.bamboo.core.wish.WishManager;
import ruby.bamboo.handler.WishEventHandler;
import ruby.bamboo.item.SkillBookItem;
import ruby.bamboo.skill.SkillHelper;
import ruby.bamboo.skill.SkillType;
import ruby.bamboo.transform.TransformHelper;
import ruby.bamboo.transform.TransformRegistry;

/** 對照 1.20.1 行為的測試；登錄方式與 {@link BambooGameTests} 相同。 */
public final class LegacyParityTests {
    private static final BlockPos C = new BlockPos(4, 1, 4);

    private LegacyParityTests() {
    }

    /** 觸發 static 區塊，把測試登錄進去。 */
    static void init() {
    }

    private static void done(String name, int ticks, Consumer<GameTestHelper> body) {
        BambooGameTests.FUNCTIONS.register("done/" + name, () -> body);
    }

    static {
        done("villager/job_wears_maid_clothes", 20, LegacyParityTests::jobWearsMaid);
        done("villager/profession_textures_exist", 20, LegacyParityTests::professionTextures);
        done("katana/legacy_fixed_damage", 20, LegacyParityTests::katanaDamage);
        done("enchant/legacy_levels_and_ex_name", 20, LegacyParityTests::enchantments);
        done("wish/entries_loaded", 20, LegacyParityTests::wishEntries);
        done("wish/legacy_summon_wish", 20, LegacyParityTests::wishSummon);
        done("wish/items_spawner_egg_book_chest", 40, LegacyParityTests::wishItems);
        done("wish/item_name_search", 20, LegacyParityTests::wishItemSearch);
        done("wish/menu_choices_valid", 20, LegacyParityTests::wishMenu);
        done("wish/chinese_keywords", 20, LegacyParityTests::wishChinese);
        done("wish/short_input_not_misread", 20, LegacyParityTests::wishShortInput);
        done("transform/all_races_valid", 60, LegacyParityTests::racesValid);
        done("transform/wish_and_attributes", 20, LegacyParityTests::transformAttributes);
        done("transform/damage_rules", 20, LegacyParityTests::transformDamage);
        done("transform/chicken_eats_seeds", 60, LegacyParityTests::transformEat);
        done("skill/book_reading", 140, LegacyParityTests::skillBook);
        done("skill/growth_and_effects", 20, LegacyParityTests::skillGrowth);
    }

    private static ServerPlayer player(GameTestHelper h) {
        ServerPlayer p = BambooGameTests.survivalPlayer(h, C);
        p.snapTo(Vec3.atBottomCenterOf(h.absolutePos(C)));
        return p;
    }

    private static void wish(ServerPlayer p, String text) {
        WishManager.resolveAndExecute(p, text);
    }

    /** 許願給的東西從頭上 10 格掉下來。 */
    private static ItemStack fallen(GameTestHelper h, java.util.function.Predicate<ItemStack> test) {
        return h.getLevel().getEntitiesOfClass(ItemEntity.class, new AABB(h.absolutePos(C)).inflate(3, 16, 3)).stream()
                .map(ItemEntity::getItem).filter(test).findFirst().orElse(ItemStack.EMPTY);
    }

    private static void jobWearsMaid(GameTestHelper h) {
        for (var job : Set.of(BambooVillagers.ASOBININ, BambooVillagers.FISH_COLLECTOR)) {
            Villager v = h.spawnWithNoFreeWill(EntityTypes.VILLAGER, C);
            Holder<net.minecraft.world.entity.npc.villager.VillagerProfession> holder =
                    BuiltInRegistries.VILLAGER_PROFESSION.wrapAsHolder(job.get());
            v.setVillagerData(v.getVillagerData().withProfession(holder));
            h.assertTrue(v.getItemBySlot(EquipmentSlot.CHEST).is(BambooItems.MAID_CLOTHES.get()), "就職後沒有穿女僕裝：" + job.getId());
            h.assertTrue(v.getBbHeight() < 1.6F, "碰撞箱沒有縮小");
            v.discard();
        }
        h.succeed();
    }

    private static void professionTextures(GameTestHelper h) {
        for (String folder : Set.of("villager", "zombie_villager")) {
            for (String job : Set.of("asobinin", "fish_collector")) {
                String path = "/assets/bamboomod/textures/entity/" + folder + "/profession/" + job + ".png";
                h.assertTrue(BambooMod.class.getResource(path) != null, "缺少貼圖 " + path);
            }
        }
        h.succeed();
    }

    private static void katanaDamage(GameTestHelper h) {
        ServerPlayer p = player(h);
        ItemStack katana = new ItemStack(BambooItems.COMMON_KATANA.get());
        p.setItemInHand(InteractionHand.MAIN_HAND, katana);
        check(h, p, EntityTypes.PIG, 13.0F);
        check(h, p, EntityTypes.ZOMBIE, 9.0F);
        check(h, p, EntityTypes.SKELETON, 7.0F);
        check(h, p, EntityTypes.VILLAGER, 5.0F);
        h.assertValueEqual(katana.getDamageValue(), 0, "攻擊不應消耗耐久");
        h.succeed();
    }

    private static <T extends Mob> void check(GameTestHelper h, ServerPlayer p, net.minecraft.world.entity.EntityType<T> type, float expected) {
        T mob = h.spawnWithNoFreeWill(type, C);
        mob.getAttribute(Attributes.MAX_HEALTH).setBaseValue(50.0D);
        mob.getAttribute(Attributes.ARMOR).setBaseValue(0.0D);
        mob.setHealth(50.0F);
        p.attack(mob);
        float dealt = 50.0F - mob.getHealth();
        mob.discard();
        h.assertTrue(Math.abs(dealt - expected) < 0.01F, "對 " + type + " 應造成 " + expected + "，實際 " + dealt);
    }

    private static void enchantments(GameTestHelper h) {
        var reg = h.getLevel().registryAccess().lookupOrThrow(Registries.ENCHANTMENT);
        for (String[] e : new String[][] {{"critical_throw", "5"}, {"power_throw", "5"}, {"quick_throw", "5"},
                {"double_throw", "1"}, {"triple_throw", "1"}, {"flame_throw", "1"}, {"infinity_throw", "1"},
                {"poison_throw", "3"}, {"snipe_throw", "3"}, {"economy_bracelet", "5"}, {"unbreaking_bracelet", "5"},
                {"pickpocket", "5"}}) {
            Holder<Enchantment> holder = reg.getOrThrow(ResourceKey.create(Registries.ENCHANTMENT,
                    Identifier.fromNamespaceAndPath("bamboomod", e[0])));
            int max = Integer.parseInt(e[1]);
            h.assertValueEqual(holder.value().getMaxLevel(), max, e[0] + " 最高等級");
            String key = ((net.minecraft.network.chat.contents.TranslatableContents)
                    Enchantment.getFullname(holder, max).getContents()).getKey();
            h.assertValueEqual(key, "enchantment.bamboomod." + e[0] + "_ex", "滿級名稱");
        }
        var twice = reg.getOrThrow(ResourceKey.create(Registries.ENCHANTMENT, Identifier.fromNamespaceAndPath("bamboomod", "double_throw")));
        var thrice = reg.getOrThrow(ResourceKey.create(Registries.ENCHANTMENT, Identifier.fromNamespaceAndPath("bamboomod", "triple_throw")));
        h.assertFalse(Enchantment.areCompatible(twice, thrice), "二連與三連應互斥");
        h.succeed();
    }

    private static void wishEntries(GameTestHelper h) {
        Set<String> bad = new TreeSet<>();
        for (WishEntry e : WishManager.getEntries()) {
            if (e.message != null && !Language.getInstance().has(e.message)) {
                bad.add(e.id + " 缺少語言鍵 " + e.message);
            }
            e.effects.forEach(effect -> {
                for (String name : new String[] {"item", "entity", "effect"}) {
                    if (effect.args.has(name)) {
                        Identifier id = Identifier.parse(effect.args.get(name).getAsString());
                        boolean ok = switch (name) {
                            case "item" -> BuiltInRegistries.ITEM.containsKey(id);
                            case "entity" -> BuiltInRegistries.ENTITY_TYPE.containsKey(id);
                            default -> BuiltInRegistries.MOB_EFFECT.containsKey(id);
                        };
                        if (!ok) {
                            bad.add(e.id + " 指向不存在的 " + id);
                        }
                    }
                }
            });
        }
        h.assertTrue(WishManager.getEntries().size() > 150, "許願只載入 " + WishManager.getEntries().size() + " 條");
        h.assertTrue(bad.isEmpty(), bad.toString());
        ServerPlayer p = player(h);
        h.assertFalse(WishEventHandler.validateAndConsumePending(p), "沒有觸發也能許願");
        WishEventHandler.triggerForWand(p);
        h.assertTrue(WishEventHandler.validateAndConsumePending(p), "許願棒沒有觸發");
        h.assertFalse(WishEventHandler.validateAndConsumePending(p), "一次觸發許了兩次");
        h.succeed();
    }

    private static void wishSummon(GameTestHelper h) {
        ServerPlayer p = player(h);
        wish(p, "dolphin");
        wish(p, "駱馬");
        var near = new AABB(h.absolutePos(C)).inflate(6);
        h.assertTrue(!h.getLevel().getEntitiesOfClass(LivingEntity.class, near, e -> e.getType() == BambooEntities.DOLPHIN_COMPANION.get()).isEmpty(), "沒有召喚海豚夥伴");
        h.assertTrue(!h.getLevel().getEntitiesOfClass(LivingEntity.class, near, e -> e.getType() == BambooEntities.LLAMA_COMPANION.get()).isEmpty(), "沒有召喚駱馬夥伴");
        h.assertValueEqual(WishHelper.getCount(p), 2, "成功次數");
        h.getLevel().getEntitiesOfClass(LivingEntity.class, near, e -> e != p).forEach(LivingEntity::discard);
        h.succeed();
    }

    private static String firstToken(String id) {
        return WishManager.getEntries().stream().filter(e -> e.id.equals(id)).findFirst().orElseThrow().pattern.split("\\|")[0];
    }

    private static void wishItems(GameTestHelper h) {
        ServerPlayer p = player(h);
        wish(p, firstToken("wish/spawner"));
        // 種類是隨機的，多許幾次確認每一種都拿得到
        for (int i = 0; i < 300; i++) {
            wish(p, firstToken("wish/monster_egg"));
            ItemStack egg = fallen(h, s -> s.getItem() instanceof SpawnEggItem);
            h.assertValueEqual(egg.getCount(), 10, "第 " + i + " 次許願的生怪蛋數量；附近有 " + h.getLevel().getEntitiesOfClass(ItemEntity.class, new AABB(h.absolutePos(C)).inflate(8, 32, 8)).stream().map(ItemEntity::getItem).toList());
            h.getLevel().getEntitiesOfClass(ItemEntity.class, new AABB(h.absolutePos(C)).inflate(3, 16, 3), e -> e.getItem().getItem() instanceof SpawnEggItem).forEach(ItemEntity::discard);
        }
        wish(p, firstToken("wish/skill"));
        wish(p, "寶箱");
        ItemStack spawner = fallen(h, s -> s.is(Blocks.SPAWNER.asItem()));
        h.assertTrue(spawner.has(DataComponents.BLOCK_ENTITY_DATA), "生怪磚沒有內容：" + spawner);
        h.assertFalse(fallen(h, s -> s.getItem() instanceof SkillBookItem).isEmpty(), "沒有技能書");
        boolean chest = BlockPos.betweenClosedStream(new AABB(h.absolutePos(C)).inflate(4))
                .anyMatch(pos -> h.getLevel().getBlockEntity(pos) instanceof ChestBlockEntity c && c.getLootTable() != null);
        h.assertTrue(chest, "沒有出現寶箱");
        h.succeed();
    }

    private static void wishItemSearch(GameTestHelper h) {
        ServerPlayer p = player(h);
        // 依遊戲目前的語言找物品名稱
        wish(p, "item " + new ItemStack(Items.IRON_SWORD).getHoverName().getString());
        ItemStack sword = fallen(h, s -> s.is(Items.IRON_SWORD));
        h.assertTrue(sword.isEnchanted(), "許願的工具應帶附魔：" + sword);
        boolean over = sword.getEnchantments().entrySet().stream()
                .anyMatch(e -> e.getIntValue() == e.getKey().value().getMaxLevel() + 1);
        h.assertTrue(over, "工具應有一個超過上限的附魔：" + sword.getEnchantments());
        h.succeed();
    }

    /** 選單的每一項都要有圖示、文字與可執行的願望；代號無效時不消耗機會。 */
    private static void wishMenu(GameTestHelper h) {
        Set<String> bad = new TreeSet<>();
        Set<String> ids = new java.util.HashSet<>();
        WishManager.getEntries().forEach(e -> ids.add(e.id));
        var biomes = h.getLevel().registryAccess().lookupOrThrow(Registries.BIOME);
        int count = 0;
        for (var category : ruby.bamboo.core.wish.WishMenu.CATEGORIES) {
            checkText(bad, category.id(), category.label());
            for (var c : category.choices()) {
                count++;
                checkText(bad, c.key(), c.label());
                checkText(bad, c.key(), c.sentence());
                if (!BuiltInRegistries.ITEM.containsKey(Identifier.parse(c.icon()))) {
                    bad.add(c.key() + " 沒有圖示 " + c.icon());
                }
                boolean ok = c.biome() != null
                        ? biomes.containsKey(ResourceKey.create(Registries.BIOME, Identifier.parse(c.biome())))
                        : ids.contains(c.entryId());
                if (!ok || ruby.bamboo.core.wish.WishMenu.byKey(c.key()) != c) {
                    bad.add(c.key() + " 無法執行");
                }
            }
        }
        h.assertTrue(count > 100, "選單只有 " + count + " 項");
        h.assertTrue(bad.isEmpty(), bad.toString());

        ServerPlayer p = player(h);
        h.assertFalse(ruby.bamboo.network.WishChoicePacket.accept(p, "transform/pig"), "沒有觸發也能許願");
        WishEventHandler.triggerForWand(p);
        h.assertFalse(ruby.bamboo.network.WishChoicePacket.accept(p, "no/such"), "接受了無效的代號");
        h.assertTrue(ruby.bamboo.network.WishChoicePacket.accept(p, "transform/pig"), "無效代號消耗了許願機會");
        h.assertValueEqual(TransformHelper.getId(p), "minecraft:pig", "選單變身");
        h.assertFalse(ruby.bamboo.network.WishChoicePacket.accept(p, "transform/cow"), "一次機會許了兩次");
        TransformHelper.clearTransform(p);

        // 測試世界沒有蘑菇地：選單與打字都要退還機會，且不算成功次數、不移動玩家
        Vec3 before = p.position();
        WishEventHandler.triggerForWand(p);
        h.assertTrue(ruby.bamboo.network.WishChoicePacket.accept(p, "travel/mushroom_fields"), "選單旅行沒有執行");
        h.assertTrue(WishEventHandler.validateAndConsumePending(p), "找不到地點時沒有退還機會");
        h.assertTrue(WishEventHandler.pollWand(p.getUUID()), "退還後忘了是許願杖觸發的");
        wish(p, "蘑菇島");
        h.assertTrue(WishEventHandler.validateAndConsumePending(p), "打字許願沒有退還機會");
        h.assertFalse(WishEventHandler.pollWand(p.getUUID()), "砍竹觸發的被當成許願杖");
        h.assertValueEqual(WishHelper.getCount(p), 0, "找不到地點卻算成功");
        h.assertTrue(p.position().equals(before), "找不到地點卻被移動");
        h.succeed();
    }

    private static void checkText(Set<String> bad, String owner, net.minecraft.network.chat.Component text) {
        String key = ((net.minecraft.network.chat.contents.TranslatableContents) text.getContents()).getKey();
        if (!Language.getInstance().has(key)) {
            bad.add(owner + " 缺少語言鍵 " + key);
        }
    }

    /** 繁中與簡中的說法都要對到預期的願望，而且不能同時落到別的願望。 */
    private static void wishChinese(GameTestHelper h) {
        String[][] cases = {
                {"變成殭屍", "wish/zh_transform_zombie"}, {"变成僵尸", "wish/zh_cn_transform_zombie"},
                {"变成僵尸猪灵", "wish/zh_cn_transform_zombified_piglin"}, {"变回人类", "wish/zh_cn_untransform"},
                {"鑽石", "wish/zh_diamond"}, {"钻石", "wish/zh_cn_diamond"},
                {"鑽石鋤", "wish/diamond_hoe"}, {"钻石锄", "wish/diamond_hoe"},
                {"駱馬", "wish/zh_llama"}, {"骆马", "wish/zh_cn_llama"},
                {"夜視", "wish/potion_night"}, {"夜视", "wish/potion_night"}, {"抗火", "wish/potion_fireproof"},
                {"跳躍", "wish/potion_jump"}, {"力量", "wish/potion_strength"}, {"加速", "wish/potion_speed"},
                {"好運", "wish/potion_luck"}, {"抗性", "wish/potion_tough"}, {"水下呼吸", "wish/potion_breath"},
                {"我想飛", "wish/fly"}, {"我想飞", "wish/fly"}, {"鞘翅", "wish/elytra"}, {"技能", "wish/skill"},
                {"生怪磚", "wish/spawner"}, {"刷怪笼", "wish/spawner"}, {"生怪蛋", "wish/monster_egg"},
                {"豬", "wish/mob_pig"}, {"猪", "wish/mob_pig"}, {"豬肉", "wish/pork"}, {"雞", "wish/mob_chicken"},
                {"貓", "wish/friend_cat"}, {"熊貓", "wish/friend_panda"}, {"熊猫", "wish/friend_panda"},
                {"殭屍", "wish/mob_zombie"}, {"村民", "wish/mob_villager"}, {"殭屍村民", null}, {"凋零骷髏", null},
                {"櫻花", "wish/zh_sakura"}, {"櫻花樹林", null}, {"海洋", null}, {"防具", null}, {"绿宝石", null},
        };
        Set<String> bad = new TreeSet<>();
        for (String[] c : cases) {
            String text = ruby.bamboo.util.WishNormalizer.normalize(c[0]);
            var hits = WishManager.getEntries().stream().filter(e -> e.matches(text)).toList();
            if (hits.stream().anyMatch(e -> e.priority)) {
                hits = hits.stream().filter(e -> e.priority).toList();
            }
            var ids = hits.stream().map(e -> e.id).toList();
            if (!ids.equals(c[1] == null ? java.util.List.of() : java.util.List.of(c[1]))) {
                bad.add(c[0] + " → " + ids);
            }
        }
        for (String[] c : new String[][] {{"我要去沙漠", "desert"}, {"丛林", "jungle"}, {"櫻花樹林", "cherry_grove"},
                {"黑森林", "dark_forest"}, {"寒冷深海", "deep_cold_ocean"}, {"末地", "the_end"}, {"下界", "nether_wastes"}}) {
            Identifier found = ruby.bamboo.util.WishBiomeSearch.findBest(c[0], h.getLevel());
            if (found == null || !found.getPath().equals(c[1])) {
                bad.add(c[0] + " → " + found);
            }
        }
        h.assertTrue(bad.isEmpty(), "對應錯誤：" + bad);

        ServerPlayer p = player(h);
        // 測試環境的物品名稱是英文，這裡只確認前綴有作用
        wish(p, "物品 " + new ItemStack(Items.IRON_SWORD).getHoverName().getString());
        h.assertFalse(fallen(h, s -> s.is(Items.IRON_SWORD)).isEmpty(), "「物品」前綴沒有作用");
        wish(p, "弩");
        h.assertFalse(fallen(h, s -> s.is(Items.CROSSBOW)).isEmpty(), "「弩」沒有得到弩");
        h.succeed();
    }

    /** 對不到任何願望的短字不能被當成「最接近」的願望，尤其不能致死。 */
    private static void wishShortInput(GameTestHelper h) {
        ServerPlayer p = player(h);
        for (int i = 0; i < 100; i++) {
            p.setHealth(p.getMaxHealth());
            wish(p, "鴨");
            wish(p, "蚊蠅");
            h.assertTrue(p.isAlive(), "第 " + i + " 次許願致死");
        }
        h.assertValueEqual(WishHelper.getCount(p), 0, "無關的字被當成願望");
        wish(p, "死");
        h.assertFalse(p.isAlive(), "明確許願死亡仍應生效");
        h.succeed();
    }

    private static void racesValid(GameTestHelper h) {
        Set<String> bad = new TreeSet<>();
        int races = 0;
        for (WishEntry e : WishManager.getEntries()) {
            if (e.effects.getFirst().type.equals("transform")) {
                races++;
                String id = e.effects.getFirst().args.get("entity").getAsString();
                if (!TransformRegistry.isLivingId(id, h.getLevel()) || !TransformRegistry.isAdopted(id)) {
                    bad.add(id);
                }
            }
        }
        h.assertTrue(races > 100, "變身願望只有 " + races);
        h.assertTrue(bad.isEmpty(), "不能變身：" + bad);
        h.succeed();
    }

    private static void transformAttributes(GameTestHelper h) {
        ServerPlayer p = player(h);
        wish(p, "ゾンビになりたい");
        h.assertValueEqual(TransformHelper.getId(p), "minecraft:zombie", "日文變身");
        wish(p, "我想變成雞");
        h.assertValueEqual(TransformHelper.getId(p), "minecraft:chicken", "中文變身");
        h.assertValueEqual(p.getMaxHealth(), 10.0F, "雞的最大生命");
        wish(p, "transformation horse");
        h.assertValueEqual(p.getMaxHealth(), 20.0F, "馬的最大生命");
        h.assertTrue(p.getAttributeValue(Attributes.MOVEMENT_SPEED) > 0.14D, "馬應該跑比較快");
        TransformHelper.clearTransform(p);
        h.assertTrue(p.getAttributeValue(Attributes.MOVEMENT_SPEED) < 0.11D, "解除後速度沒有復原");
        h.succeed();
    }

    private static void transformDamage(GameTestHelper h) {
        ServerLevel level = h.getLevel();
        ServerPlayer p = player(h);
        TransformHelper.setTransform(p, "minecraft:blaze");
        p.hurtServer(level, level.damageSources().inFire(), 4.0F);
        h.assertValueEqual(p.getHealth(), 20.0F, "烈焰使者應免疫火焰");
        TransformHelper.setTransform(p, "minecraft:skeleton");
        p.hurtServer(level, level.damageSources().magic(), 3.0F);
        h.assertValueEqual(p.getHealth(), 14.0F, "骷髏受到兩倍傷害");
        TransformHelper.setTransform(p, "minecraft:iron_golem");
        float before = p.getHealth();
        p.heal(4.0F);
        h.assertValueEqual(p.getHealth(), before, "鐵魔像不能自然回血");
        h.succeed();
    }

    private static void transformEat(GameTestHelper h) {
        ServerPlayer p = player(h);
        TransformHelper.setTransform(p, "minecraft:chicken");
        p.getFoodData().setFoodLevel(10);
        p.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(Items.WHEAT_SEEDS, 2));
        p.gameMode.useItem(p, h.getLevel(), p.getMainHandItem(), InteractionHand.MAIN_HAND);
        h.assertTrue(p.isUsingItem(), "雞沒有開始吃種子");
        h.assertTrue(p.getUseItemRemainingTicks() == 32, "進食時間 " + p.getUseItemRemainingTicks());
        h.onEachTick(() -> {
            if (p.isUsingItem()) {
                p.doTick();
            }
        });
        h.succeedWhen(() -> {
            h.assertValueEqual(p.getFoodData().getFoodLevel(), 11, "飽食度");
            h.assertValueEqual(p.getMainHandItem().getCount(), 1, "剩餘種子");
        });
    }

    private static void skillBook(GameTestHelper h) {
        ServerPlayer p = player(h);
        ItemStack book = new ItemStack(BambooItems.SKILL_BOOKS.getFirst().get());
        SkillType type = BambooItems.SKILL_BOOKS.getFirst().get().getSkill();
        h.assertValueEqual(book.getMaxDamage(), 5, "技能書耐久");
        SkillHelper.addXp(p, type, 50);
        h.assertValueEqual(SkillHelper.getLevel(p, type), 0, "沒讀過書不應累積經驗");
        p.setItemInHand(InteractionHand.MAIN_HAND, book);
        p.gameMode.useItem(p, h.getLevel(), book, InteractionHand.MAIN_HAND);
        h.onEachTick(() -> NeoForge.EVENT_BUS.post(new PlayerTickEvent.Post(p)));
        h.succeedWhen(() -> {
            h.assertValueEqual(SkillHelper.getLevel(p, type), 1, "讀完後等級");
            h.assertTrue(p.getInventory().hasAnyMatching(s -> s.is(BambooItems.STATUS_BOOK.get())), "首次習得應送狀態書");
        });
    }

    private static void skillGrowth(GameTestHelper h) {
        ServerPlayer p = player(h);
        var data = SkillHelper.get(p).orElseThrow();
        data.setLevel(SkillType.SPEED, 10);
        ruby.bamboo.skill.SkillEffects.applyPersistent(p);
        h.assertTrue(Math.abs(p.getAttributeValue(Attributes.MOVEMENT_SPEED) - 0.11D) < 0.001D, "速度 10 級應 +10%");
        data.setLevel(SkillType.SWORD, 1);
        SkillHelper.addXp(p, SkillType.SWORD, 1);
        h.assertValueEqual(data.getGrowth(SkillType.SWORD), 99, "獲得經驗後成長率遞減");
        h.succeed();
    }
}
