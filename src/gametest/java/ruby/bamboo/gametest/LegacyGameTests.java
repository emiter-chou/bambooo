package ruby.bamboo.gametest;

import java.util.EnumMap;
import java.util.function.Consumer;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.FloatTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.component.CustomData;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.Vec3;
import ruby.bamboo.blackjack.BlackjackGame;
import ruby.bamboo.blackjack.BlackjackManager;
import ruby.bamboo.block.GachaBlock;
import ruby.bamboo.core.fishing.FishSize;
import ruby.bamboo.core.fishing.FishingManager;
import ruby.bamboo.core.init.BambooBlocks;
import ruby.bamboo.core.init.BambooEntities;
import ruby.bamboo.core.init.BambooItems;
import ruby.bamboo.daifugo.DaifugoManager;
import ruby.bamboo.daifugo.DaifugoRoom;
import ruby.bamboo.entity.FigureEntity;
import ruby.bamboo.gacha.GachaCapsule;
import ruby.bamboo.gacha.GachaManager;
import ruby.bamboo.gacha.GachaRarity;
import ruby.bamboo.handler.FishingHandler;
import ruby.bamboo.item.GachaCapsuleItem;
import ruby.bamboo.item.MonsterFigureItem;
import ruby.bamboo.util.NbtUtil;

/** 扭蛋、釣魚、公仔與牌桌遊戲，對照 1.20.1 的行為。 */
public final class LegacyGameTests {
    private static final BlockPos C = new BlockPos(4, 1, 4);

    private LegacyGameTests() {
    }

    static void init() {
    }

    private static void done(String name, int ticks, Consumer<GameTestHelper> body) {
        BambooGameTests.FUNCTIONS.register("done/" + name, () -> body);
    }

    static {
        done("gacha/two_step_and_refund", 20, LegacyGameTests::gachaSteps);
        done("gacha/capsule_opens_to_prize", 60, LegacyGameTests::gachaOpen);
        done("gacha/rarity_tables", 20, LegacyGameTests::gachaRarity);
        done("fishing/cast_and_catch", 100, LegacyGameTests::fishingCatch);
        done("fishing/table_and_sizes", 20, LegacyGameTests::fishingTable);
        done("figure/size_and_pose_survive", 20, LegacyGameTests::figurePose);
        done("minigame/blackjack_chips", 20, LegacyGameTests::blackjack);
        done("minigame/daifugo_full_round", 40, LegacyGameTests::daifugo);
    }

    private static ServerPlayer player(GameTestHelper h) {
        ServerPlayer p = BambooGameTests.survivalPlayer(h, C);
        p.snapTo(Vec3.atBottomCenterOf(h.absolutePos(C)));
        return p;
    }

    private static int count(ServerPlayer p, net.minecraft.world.item.Item item) {
        return p.getInventory().countItem(item);
    }

    /** 投幣後要空手再點一次才會出膠囊；投了沒轉的硬幣在拆掉時退還。 */
    private static void gachaSteps(GameTestHelper h) {
        h.setBlock(C, BambooBlocks.GACHA.get().defaultBlockState().setValue(GachaBlock.USER_PLACED, true));
        ServerPlayer p = player(h);
        p.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(BambooItems.GACHA_COIN.get(), 2));
        h.useBlock(C, p);
        h.assertValueEqual(count(p, BambooItems.GACHA_COIN.get()), 1, "投幣後剩餘硬幣");
        h.assertValueEqual(count(p, BambooItems.GACHA_CAPSULE.get()), 0, "只投幣還不該出膠囊");
        h.useBlock(C, p);
        h.assertValueEqual(count(p, BambooItems.GACHA_COIN.get()), 1, "不能重複投幣");
        p.setItemInHand(InteractionHand.MAIN_HAND, ItemStack.EMPTY);
        h.useBlock(C, p);
        h.assertValueEqual(count(p, BambooItems.GACHA_CAPSULE.get()), 1, "轉動後的膠囊數");

        p.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(BambooItems.GACHA_COIN.get()));
        h.useBlock(C, p);
        h.setBlock(C, Blocks.AIR);
        h.assertItemEntityPresent(BambooItems.GACHA_COIN.get(), C, 2.0D);
        h.succeed();
    }

    private static void gachaOpen(GameTestHelper h) {
        ServerPlayer p = player(h);
        ItemStack capsule = GachaCapsuleItem.create(GachaCapsule.RAINBOW, false);
        p.setItemInHand(InteractionHand.MAIN_HAND, capsule);
        ItemStack left = capsule.getItem().finishUsingItem(capsule, h.getLevel(), p);
        p.setItemInHand(InteractionHand.MAIN_HAND, left);
        int others = 0;
        boolean shell = false;
        for (int i = 0; i < p.getInventory().getContainerSize(); i++) {
            ItemStack s = p.getInventory().getItem(i);
            if (s.is(BambooItems.GACHA_CAPSULE.get()) && GachaCapsuleItem.isOpened(s)) {
                shell = true;
                h.assertTrue(GachaCapsuleItem.getCapsule(s) == GachaCapsule.RAINBOW, "空膠囊顏色改變");
            } else if (!s.isEmpty()) {
                others++;
            }
        }
        others += h.getEntities(net.minecraft.world.entity.EntityTypes.ITEM, C, 4.0D).size();
        h.assertTrue(shell, "開封後沒有留下空膠囊");
        h.assertTrue(others > 0, "開封後沒有獎品");
        h.succeed();
    }

    private static void gachaRarity(GameTestHelper h) {
        var random = h.getLevel().getRandom();
        for (GachaRarity rarity : GachaRarity.values()) {
            var seen = new java.util.HashSet<String>();
            for (int i = 0; i < 300; i++) {
                ItemStack s = GachaManager.rollEntry(rarity, random);
                h.assertFalse(s.isEmpty(), rarity + " 抽到空物品");
                seen.add(s.getItem().toString());
            }
            h.assertTrue(seen.size() > 2, rarity + " 只有 " + seen);
        }
        EnumMap<GachaCapsule, Integer> rolled = new EnumMap<>(GachaCapsule.class);
        for (int i = 0; i < 5000; i++) {
            rolled.merge(GachaCapsule.rollCapsule(random), 1, Integer::sum);
        }
        h.assertTrue(rolled.get(GachaCapsule.RED) > 2700 && rolled.get(GachaCapsule.RED) < 3300
                && rolled.getOrDefault(GachaCapsule.RAINBOW, 0) > 10, "膠囊比例應為 60/30/9/1，實得 " + rolled);
        h.succeed();
    }

    private static void fishingCatch(GameTestHelper h) {
        for (int x = 0; x < 8; x++) {
            for (int z = 0; z < 8; z++) {
                h.setBlock(new BlockPos(x, 1, z), Blocks.WATER);
            }
        }
        ServerPlayer p = player(h);
        p.snapTo(h.absoluteVec(new Vec3(4.5, 3.0, 1.0)), 0.0F, 45.0F);
        p.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(BambooItems.BAMBOO_ROD.get()));
        FishingHandler.handleCastRequest(p, 4);
        h.assertFalse(FishingHandler.hasPending(p.getUUID()), "沒有餌也能拋竿");
        p.setItemInHand(InteractionHand.OFF_HAND, new ItemStack(BambooItems.FISHING_BAIT.get(), 2));
        FishingHandler.handleCastRequest(p, 4);
        h.assertTrue(FishingHandler.hasPending(p.getUUID()), "拋竿沒有成立");
        h.assertEntityPresent(BambooEntities.FISHING_BOBBER.get());
        h.runAfterDelay(45, () -> {
            FishingHandler.handleResult(p, 0);
            h.assertValueEqual(p.getOffhandItem().getCount(), 1, "剩餘的餌");
            h.assertValueEqual(p.getMainHandItem().getDamageValue(), 1, "釣竿耗損");
            h.assertFalse(FishingHandler.hasPending(p.getUUID()), "收竿後狀態沒清掉");
            h.assertTrue(!h.getLevel().getEntitiesOfClass(ItemEntity.class, p.getBoundingBox().inflate(8)).isEmpty(), "沒有釣到東西");
            h.succeed();
        });
    }

    private static void fishingTable(GameTestHelper h) {
        ServerPlayer p = player(h);
        h.assertValueEqual(FishingManager.getEntries().size(), 12, "釣魚表項目數");
        var sizes = new java.util.HashSet<FishSize>();
        var kinds = new java.util.HashSet<String>();
        for (int i = 0; i < 3000; i++) {
            var roll = FishingManager.roll(p, h.getLevel(), p.blockPosition(), 10, 12, p.getRandom());
            h.assertTrue(roll != null, "沒有抽到結果");
            kinds.add(roll.entry.category.name());
            if (roll.entry.isFish()) {
                sizes.add(roll.size);
                ItemStack fish = FishingManager.createCatchStack(roll, p.getRandom());
                h.assertValueEqual(NbtUtil.tag(fish).getStringOr(FishSize.TAG_KEY, ""), roll.size.tagValue, "魚的品質標記");
            }
        }
        h.assertTrue(kinds.size() == 3, "應有魚、垃圾、寶物，實得 " + kinds);
        h.assertTrue(sizes.contains(FishSize.GOLD), "沒有金級魚，實得 " + sizes);
        h.succeed();
    }

    /** 調過大小與姿勢的公仔，打下來再放回去都要維持原樣。 */
    private static void figurePose(GameTestHelper h) {
        CompoundTag pose = new CompoundTag();
        ListTag angles = new ListTag();
        for (float f : new float[]{30.0F, 0.0F, -45.0F}) {
            angles.add(FloatTag.valueOf(f));
        }
        pose.put("right_arm", angles);
        FigureEntity figure = new FigureEntity(BambooEntities.FIGURE.get(), h.getLevel());
        figure.setFigure(new MonsterFigureItem.FigureData("minecraft:zombie", CustomData.EMPTY,
                MonsterFigureItem.defaultScale("minecraft:zombie"), CustomData.EMPTY));
        h.assertTrue(Math.abs(figure.getBbHeight() - 0.5F) < 0.01F, "預設高度應為半格，實得 " + figure.getBbHeight());
        figure.setFigureScale(1.0F);
        figure.setFigurePose(pose);
        h.assertTrue(figure.getBbHeight() > 1.9F, "放大後的高度 " + figure.getBbHeight());
        var data = MonsterFigureItem.read(figure.toStack());
        h.assertTrue(data != null && data.scale() == 1.0F, "收回後大小遺失");
        h.assertValueEqual(data.pose().copyTag(), pose, "收回後姿勢");
        h.succeed();
    }

    private static void blackjack(GameTestHelper h) {
        ServerPlayer p = player(h);
        var server = h.getLevel().getServer();
        p.getInventory().add(new ItemStack(Items.EMERALD, 3));
        BlackjackManager.bet(server, p, 5);
        h.assertFalse(BlackjackManager.active(p.getUUID()), "綠寶石不足仍能兌換籌碼");
        BlackjackManager.bet(server, p, 2);
        h.assertValueEqual(BlackjackManager.balance(p.getUUID()), 2000, "籌碼");
        BlackjackManager.settle(server, p, 200, BlackjackGame.Outcome.PLAYER_BLACKJACK.ordinal(), 1L);
        h.assertValueEqual(BlackjackManager.balance(p.getUUID()), 2300, "21 點賠 1.5 倍");
        BlackjackManager.settle(server, p, 200, BlackjackGame.Outcome.PLAYER_BLACKJACK.ordinal(), 1L);
        h.assertValueEqual(BlackjackManager.balance(p.getUUID()), 2300, "同一局不能重複結算");
        BlackjackManager.cashout(server, p);
        h.assertValueEqual(count(p, Items.EMERALD), 3, "兌現後的綠寶石");
        h.assertFalse(BlackjackManager.active(p.getUUID()), "兌現後應關閉籌碼");
        h.succeed();
    }

    /** 兩個玩家同桌，其餘補電腦；兩人都離席後由電腦接手，打完一局要排出四個名次。 */
    private static void daifugo(GameTestHelper h) {
        var server = h.getLevel().getServer();
        ServerPlayer a = player(h);
        ServerPlayer b = player(h);
        DaifugoRoom room = DaifugoManager.joinOrCreate(server, a);
        h.assertTrue(DaifugoManager.joinOrCreate(server, b) == room, "第二位玩家沒有進同一桌");
        h.assertValueEqual(room.humanCount(), 2, "同桌真人數");
        DaifugoManager.start(server, a);
        h.assertTrue(room.state == DaifugoRoom.State.PLAYING, "沒有開局：" + room.state);
        h.assertValueEqual(room.hands.stream().mapToInt(java.util.List::size).sum(), 52, "發出的牌數（54 張扣掉 2 張蓋牌）");
        // 首輪由持有方塊 3 的人先出，紀錄裡的 CPU 名字要帶標記，client 才能翻譯
        for (var seat : room.seats) {
            h.assertValueEqual(seat.displayName().startsWith(DaifugoRoom.CPU_NAME_PREFIX), !seat.isHuman(), "紀錄用的名字：" + seat.displayName());
        }
        h.assertTrue(room.snapshotFor(0).seats.stream().noneMatch(v -> v.name().contains(":")), "座位名稱不可帶標記");
        room.leaveInGame(room.seatOf(b.getUUID()));
        room.leaveInGame(room.seatOf(a.getUUID()));
        for (int i = 0; i < 40000 && room.state == DaifugoRoom.State.PLAYING; i++) {
            DaifugoManager.tick(server);
        }
        h.assertTrue(room.state != DaifugoRoom.State.PLAYING, "一局打不完");
        h.assertValueEqual(java.util.Arrays.stream(room.roundRank).sum(), 0 + 1 + 2 + 3, "四家名次應各不相同");
        DaifugoManager.leave(server, a);
        DaifugoManager.leave(server, b);
        h.succeed();
    }
}
