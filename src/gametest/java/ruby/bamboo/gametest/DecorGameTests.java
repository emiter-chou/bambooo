package ruby.bamboo.gametest;

import java.util.Collection;
import java.util.List;
import java.util.Set;
import java.util.TreeSet;
import java.util.function.Consumer;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.npc.villager.Villager;
import net.minecraft.world.entity.projectile.arrow.AbstractArrow;
import net.minecraft.world.inventory.TransientCraftingContainer;
import net.minecraft.world.inventory.CraftingMenu;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.DoubleBlockHalf;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.event.EventHooks;
import ruby.bamboo.block.BambooPotBlock;
import ruby.bamboo.block.BambooPotColor;
import ruby.bamboo.block.GachaBlock;
import ruby.bamboo.block.PaddyFieldBlock;
import ruby.bamboo.block.SakuraLeaveBlock;
import ruby.bamboo.block.SakuraLeaveColor;
import ruby.bamboo.block.entity.MillStoneBlockEntity;
import ruby.bamboo.block.entity.PlantedBlockEntity;
import ruby.bamboo.block.entity.WallShelfBlockEntity;
import ruby.bamboo.core.init.BambooBlocks;
import ruby.bamboo.core.init.BambooCreativeTabs;
import ruby.bamboo.core.init.BambooEntities;
import ruby.bamboo.core.init.BambooItems;
import ruby.bamboo.entity.KakezikuEntity;
import ruby.bamboo.entity.ZabutonEntity;
import ruby.bamboo.item.Sack;

/** 家具、植栽與雜項，對照 1.20.1 的行為。 */
public final class DecorGameTests {
    private static final BlockPos C = new BlockPos(4, 1, 4);

    private DecorGameTests() {
    }

    static void init() {
    }

    private static void done(String name, int ticks, Consumer<GameTestHelper> body) {
        BambooGameTests.FUNCTIONS.register("done/" + name, () -> body);
    }

    static {
        done("huton/place_and_break_drops_one", 20, DecorGameTests::huton);
        done("zabuton/place_sit_throw_break", 20, DecorGameTests::zabuton);
        done("kakeziku/hang_and_break", 20, DecorGameTests::kakeziku);
        done("folding_fan/blows_leaves", 60, DecorGameTests::fan);
        done("slide_door/item_places_and_drops_one", 20, DecorGameTests::slideDoor);
        done("bamboo_pot/dye_grid_and_limit", 20, DecorGameTests::pot);
        done("flower_bed/grid_and_limit", 20, DecorGameTests::bed);
        done("wall_shelf/hopper", 60, DecorGameTests::shelfHopper);
        done("containers/other_mods_can_access", 20, DecorGameTests::capabilities);
        done("trees/dyed_sakura", 20, DecorGameTests::dyedSakura);
        done("millstone/bonus_output", 20, DecorGameTests::millBonus);
        done("maid/clothes_wearable", 20, DecorGameTests::maidClothes);
        done("creative/tab_contents", 20, DecorGameTests::creativeTab);
        done("katana/counter", 20, DecorGameTests::counter);
        done("sack/release_by_crafting", 20, DecorGameTests::sackRelease);
        done("loot/ground_blocks_and_gacha", 20, DecorGameTests::groundLoot);
        done("farming/paddy_water_drains", 20, DecorGameTests::paddyDrains);
        done("items/stack_size_and_durability", 20, DecorGameTests::itemLimits);
        done("tools/spade_and_paddy_hoe", 20, DecorGameTests::groundTools);
        done("blocks/strength_matches_legacy", 20, DecorGameTests::strength);
    }

    private static ServerPlayer holding(GameTestHelper h, BlockPos at, ItemStack stack) {
        ServerPlayer p = BambooGameTests.survivalPlayer(h, at);
        p.setItemInHand(InteractionHand.MAIN_HAND, stack);
        return p;
    }

    private static int dropped(GameTestHelper h, Item item) {
        return h.getEntities(EntityTypes.ITEM).stream().map(ItemEntity::getItem).filter(s -> s.is(item)).mapToInt(ItemStack::getCount).sum();
    }

    private static void floor(GameTestHelper h) {
        for (BlockPos p : BlockPos.betweenClosed(C.offset(-3, -1, -3), C.offset(3, -1, 3))) {
            h.setBlock(p, Blocks.STONE);
        }
    }

    private static void huton(GameTestHelper h) {
        floor(h);
        Item item = BambooBlocks.HUTON.get().asItem();
        // 拆頭或拆腳都只掉一個
        for (boolean head : new boolean[] {true, false}) {
            int before = dropped(h, item);
            ServerPlayer p = holding(h, C.south(2), new ItemStack(item));
            h.useBlock(C.below(), p, BambooGameTests.hit(h, C.below(), Direction.UP, 0.5, 1, 0.5));
            h.assertBlockPresent(BambooBlocks.HUTON.get(), C);
            Direction facing = h.getBlockState(C).getValue(BlockStateProperties.HORIZONTAL_FACING);
            BlockPos other = C.relative(facing);
            h.assertBlockPresent(BambooBlocks.HUTON.get(), other);
            p.gameMode.destroyBlock(h.absolutePos(head ? other : C));
            h.assertBlockPresent(Blocks.AIR, C);
            h.assertBlockPresent(Blocks.AIR, other);
            h.assertValueEqual(dropped(h, item) - before, 1, "棉被掉落數");
        }
        h.succeed();
    }

    private static void zabuton(GameTestHelper h) {
        floor(h);
        Item item = BambooItems.ZABUTONS.get(3).get();
        ServerPlayer p = holding(h, C.south(2), new ItemStack(item, 2));
        h.useBlock(C.below(), p, BambooGameTests.hit(h, C.below(), Direction.UP, 0.5, 1, 0.5));
        ZabutonEntity seat = h.getEntities(BambooEntities.ZABUTON.get()).getFirst();
        h.assertValueEqual(seat.getColor().ordinal(), 3, "座墊顏色");
        p.interactOn(seat, InteractionHand.MAIN_HAND, seat.position());
        h.assertTrue(p.getVehicle() == seat, "沒有坐上座墊");
        p.stopRiding();
        p.attack(seat);
        h.assertTrue(seat.isRemoved(), "座墊沒有被打掉");
        h.assertValueEqual(dropped(h, item), 1, "座墊掉落數");
        item.use(h.getLevel(), p, InteractionHand.MAIN_HAND);
        h.assertValueEqual(h.getEntities(BambooEntities.ZABUTON.get()).size(), 1, "丟出的座墊數");
        h.assertTrue(p.getMainHandItem().isEmpty(), "丟出後應少一個");
        h.succeed();
    }

    private static void kakeziku(GameTestHelper h) {
        for (int y = 0; y < 3; y++) {
            h.setBlock(C.above(y), Blocks.STONE);
        }
        ServerPlayer p = holding(h, C.south(3), new ItemStack(BambooItems.KAKEZIKU.get()));
        h.useBlock(C.above(2), p, BambooGameTests.hit(h, C.above(2), Direction.SOUTH, 0.5, 0.5, 1));
        List<KakezikuEntity> hung = h.getEntities(BambooEntities.KAKEZIKU.get());
        h.assertValueEqual(hung.size(), 1, "掛軸數");
        h.assertTrue(p.getMainHandItem().isEmpty(), "掛上後應消耗");
        // 牆拆掉也不掉落
        h.setBlock(C.above(1), Blocks.AIR);
        h.assertTrue(hung.getFirst().survives(), "牆被拆掉時掛軸應留著");
        p.attack(hung.getFirst());
        h.assertTrue(hung.getFirst().isRemoved(), "掛軸沒有被打掉");
        h.assertValueEqual(dropped(h, BambooItems.KAKEZIKU.get()), 1, "掛軸掉落數");
        h.succeed();
    }

    private static void fan(GameTestHelper h) {
        BlockPos leaf = C.north(2).above();
        h.setBlock(leaf, Blocks.OAK_LEAVES.defaultBlockState().setValue(BlockStateProperties.PERSISTENT, true));
        ServerPlayer p = holding(h, C.south(), new ItemStack(BambooItems.FOLDING_FAN.get()));
        p.snapTo(p.getX(), p.getY(), p.getZ(), 180.0F, 0.0F);
        BambooItems.FOLDING_FAN.get().use(h.getLevel(), p, InteractionHand.MAIN_HAND);
        h.assertValueEqual(p.getMainHandItem().getDamageValue(), 1, "折扇耐久消耗");
        h.succeedWhen(() -> h.assertBlockPresent(Blocks.AIR, leaf));
    }

    private static void slideDoor(GameTestHelper h) {
        floor(h);
        Item item = BambooBlocks.SHOJI.get().asItem();
        for (int half = 0; half < 2; half++) {
            int before = dropped(h, item);
            ServerPlayer p = holding(h, C.south(2), new ItemStack(item));
            h.useBlock(C.below(), p, BambooGameTests.hit(h, C.below(), Direction.UP, 0.5, 1, 0.5));
            h.assertTrue(h.getBlockState(C.above()).getValueOrElse(BlockStateProperties.DOUBLE_BLOCK_HALF, DoubleBlockHalf.LOWER) == DoubleBlockHalf.UPPER, "拉門沒有上半");
            p.gameMode.destroyBlock(h.absolutePos(C.above(half)));
            h.assertBlockPresent(Blocks.AIR, C);
            h.assertBlockPresent(Blocks.AIR, C.above());
            h.assertValueEqual(dropped(h, item) - before, 1, "拉門掉落數");
        }
        h.succeed();
    }

    private static void pot(GameTestHelper h) {
        h.setBlock(C, BambooBlocks.BAMBOO_POT.get());
        ServerPlayer p = holding(h, C.south(2), new ItemStack(Items.DYE.pink(), 2));
        var top = BambooGameTests.hit(h, C, Direction.UP, 0.7, 0.44, 0.45);
        h.useBlock(C, p, top);
        h.assertValueEqual(h.getBlockState(C).getValue(BambooPotBlock.COLOR), BambooPotColor.PINK, "盆子顏色");
        h.useBlock(C, p, top);
        h.assertValueEqual(p.getMainHandItem().getCount(), 1, "同色不應再消耗染料");
        PlantedBlockEntity be = h.getBlockEntity(C, PlantedBlockEntity.class);
        be.addPlant(new ItemStack(Items.POPPY), 0.0F, 0.0F, 0.6F, false);
        p.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(Items.DANDELION, 32));
        p.setShiftKeyDown(true);
        h.useBlock(C, p, top);
        var plant = be.getPlants().getLast();
        h.assertTrue(plant.isGrid() && Math.abs(plant.offsetX() * 8 % 1) < 1.0E-4 && plant.offsetZ() == 0.0F, "潛行插花應對齊格線：" + plant);
        p.setShiftKeyDown(false);
        for (int i = 0; i < 18; i++) {
            h.useBlock(C, p, BambooGameTests.hit(h, C, Direction.UP, 0.12 + i * 0.04, 0.44, 0.5));
        }
        h.assertValueEqual(be.getPlantCount(), 16, "盆子上限");
        h.assertValueEqual(((PlantedBlockEntity) BambooGameTests.reload(h, be)).getPlantCount(), 16, "存讀檔後");
        h.succeed();
    }

    private static void bed(GameTestHelper h) {
        h.setBlock(C, BambooBlocks.FLOWER_BED.get());
        ServerPlayer p = holding(h, C.south(2), new ItemStack(Items.POPPY, 32));
        p.setShiftKeyDown(true);
        for (int i = 0; i < 20; i++) {
            h.useBlock(C, p, BambooGameTests.hit(h, C, Direction.UP, 0.125 + i % 4 * 0.25, 1, 0.125 + i / 4 % 4 * 0.25));
        }
        PlantedBlockEntity be = h.getBlockEntity(C, PlantedBlockEntity.class);
        h.assertValueEqual(be.getPlantCount(), 16, "花壇上限");
        h.assertValueEqual(be.getPlants().stream().map(e -> e.offsetX() + "," + e.offsetZ()).distinct().count(), 16L, "每格一株");
        h.assertValueEqual(p.getMainHandItem().getCount(), 16, "剩餘的花");
        p.setShiftKeyDown(false);
        p.setItemInHand(InteractionHand.MAIN_HAND, ItemStack.EMPTY);
        h.useBlock(C, p, BambooGameTests.hit(h, C, Direction.UP, 0.1, 1, 0.1));
        h.assertValueEqual(be.getPlantCount(), 15, "空手應拔起一株");
        h.succeed();
    }

    private static void shelfHopper(GameTestHelper h) {
        h.setBlock(C, BambooBlocks.WALL_SHELF.get());
        h.setBlock(C.above(), Blocks.HOPPER);
        h.getBlockEntity(C.above(), net.minecraft.world.level.block.entity.HopperBlockEntity.class).setItem(0, new ItemStack(Items.EMERALD, 2));
        h.succeedWhen(() -> h.assertTrue(!h.getBlockEntity(C, WallShelfBlockEntity.class).isEmpty(), "漏斗沒有放進壁架"));
    }

    private static void capabilities(GameTestHelper h) {
        Set<String> missing = new TreeSet<>();
        for (Block b : List.of(BambooBlocks.CAMPFIRE.get(), BambooBlocks.MILLSTONE.get(), BambooBlocks.FISH_TRAP.get(),
                BambooBlocks.WALL_SHELF.get(), BambooBlocks.JPCHEST.get())) {
            h.setBlock(C, b);
            if (h.getLevel().getCapability(Capabilities.Item.BLOCK, h.absolutePos(C), Direction.UP) == null) {
                missing.add(BuiltInRegistries.BLOCK.getKey(b).toString());
            }
        }
        h.assertTrue(missing.isEmpty(), "其他模組無法存取：" + missing);
        h.succeed();
    }

    private static void dyedSakura(GameTestHelper h) {
        h.setBlock(C.below(), Blocks.DIRT);
        h.setBlock(C, BambooBlocks.SAKURA_SAPLING.get());
        ServerPlayer p = holding(h, C.south(3), new ItemStack(Items.DYE.lightBlue()));
        h.useBlock(C, p);
        h.assertBlockPresent(BambooBlocks.SAKURA_LOG.get(), C);
        h.assertTrue(p.getMainHandItem().isEmpty(), "染料沒有消耗");
        BlockPos abs = h.absolutePos(C);
        int leaves = 0;
        for (BlockPos q : BlockPos.betweenClosed(abs.offset(-9, 0, -9), abs.offset(9, 24, 9))) {
            BlockState s = h.getLevel().getBlockState(q);
            if (s.is(BambooBlocks.SAKURA_LEAVE.get()) && s.getValue(SakuraLeaveBlock.COLOR) == SakuraLeaveColor.LIGHT_BLUE) {
                leaves++;
            }
        }
        h.assertTrue(leaves > 10, "淺藍色樹葉太少：" + leaves);
        h.succeed();
    }

    private static void millBonus(GameTestHelper h) {
        h.setBlock(C, BambooBlocks.MILLSTONE.get());
        MillStoneBlockEntity mill = h.getBlockEntity(C, MillStoneBlockEntity.class);
        mill.setItem(0, new ItemStack(Items.BONE, 12));
        BlockPos abs = h.absolutePos(C);
        for (int i = 0; i < (MillStoneBlockEntity.MAX_GRINDTIME + 2) * 12; i++) {
            MillStoneBlockEntity.tick(h.getLevel(), abs, h.getLevel().getBlockState(abs), mill);
        }
        h.assertValueEqual(mill.getItem(1).getCount(), 36, "骨粉產量");
        // 副產物機率一半，12 次全落空的機會是 1/4096
        h.assertTrue(mill.getItem(2).is(Items.BONE_MEAL), "沒有副產物");
        h.assertTrue(mill.getItem(0).isEmpty(), "材料沒有用完");
        h.succeed();
    }

    private static void maidClothes(GameTestHelper h) {
        ItemStack clothes = new ItemStack(BambooItems.MAID_CLOTHES.get());
        h.assertValueEqual(clothes.getMaxDamage(), 10000, "女僕裝耐久");
        h.assertValueEqual(clothes.get(DataComponents.EQUIPPABLE).slot(), EquipmentSlot.CHEST, "穿戴部位");
        ServerPlayer p = holding(h, C, clothes);
        clothes.use(h.getLevel(), p, InteractionHand.MAIN_HAND);
        h.assertTrue(p.getItemBySlot(EquipmentSlot.CHEST).is(BambooItems.MAID_CLOTHES.get()), "右鍵沒有穿上");
        Villager villager = h.spawn(EntityTypes.VILLAGER, C.south());
        p.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(BambooItems.MAID_CLOTHES.get()));
        p.setShiftKeyDown(true);
        p.interactOn(villager, InteractionHand.MAIN_HAND, villager.position());
        h.assertTrue(villager.getItemBySlot(EquipmentSlot.CHEST).is(BambooItems.MAID_CLOTHES.get()), "村民沒有穿上");
        h.assertTrue(villager.getBbHeight() < 1.6F, "女僕身高應為 1.5：" + villager.getBbHeight());
        h.succeed();
    }

    private static void creativeTab(GameTestHelper h) {
        ServerLevel level = h.getLevel();
        CreativeModeTab tab = BambooCreativeTabs.BAMBOO_TAB.get();
        tab.buildContents(new CreativeModeTab.ItemDisplayParameters(level.enabledFeatures(), true, level.registryAccess()));
        Collection<ItemStack> items = tab.getDisplayItems();
        h.assertValueEqual(items.stream().filter(s -> s.is(BambooItems.MINIATURE.get())).count(), 4L, "微縮模型種類");
        h.assertTrue(items.stream().noneMatch(s -> s.is(BambooItems.CUT_BLOCK.get()) || s.is(BambooItems.FLOWER_BED.get())), "切塊和花壇不應出現");
        long books = items.stream().filter(s -> s.is(Items.ENCHANTED_BOOK)).count();
        long enchantments = level.registryAccess().lookupOrThrow(Registries.ENCHANTMENT).listElementIds()
                .filter(k -> k.identifier().getNamespace().equals("bamboomod")).count();
        h.assertTrue(books > 0 && books == enchantments, "附魔書 " + books + " / " + enchantments);
        h.succeed();
    }

    private static void counter(GameTestHelper h) {
        ServerLevel level = h.getLevel();
        ServerPlayer p = holding(h, C, new ItemStack(BambooItems.COMMON_KATANA.get()));
        var zombie = h.spawnWithNoFreeWill(EntityTypes.HUSK, C.south(2));
        float hp = p.getHealth();
        float foe = zombie.getHealth();
        p.getCooldowns().addCooldown(p.getMainHandItem(), 5);
        p.hurtServer(level, level.damageSources().mobAttack(zombie), 6.0F);
        h.assertValueEqual(p.getHealth(), hp, "反擊時不應受傷");
        h.assertTrue(zombie.getHealth() < foe, "傷害沒有還給對方");
        AbstractArrow arrow = EntityTypes.ARROW.create(level, net.minecraft.world.entity.EntitySpawnReason.COMMAND);
        arrow.setPos(p.getX(), p.getY() + 1, p.getZ() + 1);
        arrow.setOwner(zombie);
        arrow.setDeltaMovement(new Vec3(0, 0, -1));
        p.hurtServer(level, level.damageSources().arrow(arrow, zombie), 6.0F);
        h.assertTrue(arrow.getOwner() == p, "箭沒有被彈回");
        h.assertValueEqual(p.getHealth(), hp, "彈箭時不應受傷");
        // 冷卻過了就不再反擊
        p.getCooldowns().removeCooldown(p.getCooldowns().getCooldownGroup(p.getMainHandItem()));
        p.hurtServer(level, level.damageSources().mobAttack(zombie), 6.0F);
        h.assertTrue(p.getHealth() < hp, "平時應會受傷");
        h.succeed();
    }

    private static void sackRelease(GameTestHelper h) {
        ItemStack sack = new ItemStack(BambooItems.SACK.get());
        Sack.setContent(sack, Items.COBBLESTONE);
        Sack.setCount(sack, 150);
        ServerPlayer p = holding(h, C, ItemStack.EMPTY);
        var menu = new CraftingMenu(1, p.getInventory());
        var grid = new TransientCraftingContainer(menu, 3, 3);
        grid.setItem(0, sack);
        EventHooks.firePlayerCraftingEvent(p, new ItemStack(BambooItems.SACK.get()), grid);
        h.assertFalse(Sack.hasContent(grid.getItem(0)), "麻袋沒有清空");
        h.assertValueEqual(dropped(h, Items.COBBLESTONE), 150, "倒出的數量");
        h.succeed();
    }

    private static void groundLoot(GameTestHelper h) {
        ServerLevel level = h.getLevel();
        BlockPos abs = h.absolutePos(C);
        for (Block b : List.of(BambooBlocks.FLOWER_BED.get(), BambooBlocks.PADDY_FIELD.get())) {
            List<ItemStack> drops = Block.getDrops(b.defaultBlockState(), level, abs, null, null, ItemStack.EMPTY);
            h.assertTrue(drops.size() == 1 && drops.getFirst().is(Items.DIRT), b + " 應掉泥土：" + drops);
        }
        for (GachaBlock b : List.of(BambooBlocks.GACHA.get(), BambooBlocks.GACHA_BLUE.get())) {
            BlockState natural = b.defaultBlockState();
            h.assertTrue(Block.getDrops(natural, level, abs, null, null, ItemStack.EMPTY).isEmpty(), "天然扭蛋機不應掉落");
            h.assertValueEqual(Block.getDrops(natural.setValue(GachaBlock.USER_PLACED, true), level, abs, null, null, ItemStack.EMPTY).size(), 1, "自己放的扭蛋機應掉落");
        }
        h.succeed();
    }

    private static void paddyDrains(GameTestHelper h) {
        BlockState wet = BambooBlocks.PADDY_FIELD.get().defaultBlockState().setValue(PaddyFieldBlock.WATERLOGGED, true);
        for (int i = 0; i < 4; i++) {
            h.getLevel().setBlock(h.absolutePos(C.east(i - 2)), wet, 2 | 16);
        }
        h.setBlock(C.east(-2), wet.setValue(PaddyFieldBlock.WATERLOGGED, false));
        for (int i = 0; i < 4; i++) {
            h.assertFalse(h.getBlockState(C.east(i - 2)).getValue(PaddyFieldBlock.WATERLOGGED), "第 " + i + " 格沒有跟著乾");
        }
        h.succeed();
    }

    private static void strength(GameTestHelper h) {
        record Expect(Block block, float hardness, float resistance) {
        }
        for (Expect e : List.of(new Expect(BambooBlocks.KAWARA.get(), 0.5F, 300.0F), new Expect(BambooBlocks.KAYA_STAIRS.get(), 0.5F, 300.0F),
                new Expect(BambooBlocks.CPINE_SLAB.get(), 0.5F, 300.0F), new Expect(BambooBlocks.SAKURA_PLANKS.get(), 0.2F, 1.0F),
                new Expect(BambooBlocks.CHECKERED_OAK.get(), 1.0F, 3.0F), new Expect(BambooBlocks.RANMA.get(), 0.3F, 0.3F),
                new Expect(BambooBlocks.WINDMILL.get(), 1.0F, 1.0F), new Expect(BambooBlocks.SPRING_BLOCK.get(), 1.0F, 300.0F))) {
            BlockState s = e.block.defaultBlockState();
            h.assertValueEqual(s.getDestroySpeed(h.getLevel(), h.absolutePos(C)), e.hardness, e.block + " 硬度");
            h.assertValueEqual(e.block.getExplosionResistance(), e.resistance, e.block + " 爆炸抗性");
        }
        h.assertValueEqual(BambooBlocks.ANDON.get().defaultBlockState().getLightEmission(), 14, "行燈亮度");
        h.succeed();
    }

    private static void itemLimits(GameTestHelper h) {
        for (Item item : List.of(BambooItems.STATUS_BOOK.get(), BambooItems.SOLITAIRE.get(), BambooItems.FREECELL.get(),
                BambooItems.BLACKJACK.get(), BambooItems.DAIFUGO.get(), BambooItems.MONSTER_FIGURE.get(), BambooItems.SACK.get())) {
            h.assertValueEqual(item.getDefaultMaxStackSize(), 1, item + " 堆疊上限");
        }
        h.assertValueEqual(BambooItems.GACHA_CAPSULE.get().getDefaultMaxStackSize(), 16, "膠囊堆疊上限");
        h.assertValueEqual(new ItemStack(BambooItems.WISH_WAND.get()).getMaxDamage(), 1, "許願杖耐久");
        h.succeed();
    }

    private static void groundTools(GameTestHelper h) {
        record Case(Item tool, Block ground, Block expected) {
        }
        Item spade = BambooItems.GARDEN_SPADE.get();
        Item hoe = BambooItems.PADDY_FIELD_HOE.get();
        for (Case c : List.of(new Case(spade, Blocks.GRASS_BLOCK, BambooBlocks.FLOWER_BED.get()), new Case(spade, Blocks.PODZOL, Blocks.PODZOL),
                new Case(hoe, Blocks.FARMLAND, BambooBlocks.PADDY_FIELD.get()), new Case(hoe, Blocks.DIRT, BambooBlocks.PADDY_FIELD.get()),
                new Case(hoe, Blocks.STONE, Blocks.STONE))) {
            h.setBlock(C, c.ground);
            h.useBlock(C, holding(h, C.south(2), new ItemStack(c.tool)), BambooGameTests.hit(h, C, Direction.UP, 0.5, 1, 0.5));
            h.assertBlockPresent(c.expected, C);
        }
        h.succeed();
    }
}
