package ruby.bamboo.gametest;

import java.util.List;
import ruby.bamboo.core.init.BambooItems;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.neoforged.fml.ModList;
import ruby.bamboo.block.SpringBlock;
import ruby.bamboo.block.SpringColor;
import ruby.bamboo.block.entity.CampfireBlockEntity;
import net.minecraft.world.item.component.CustomData;
import ruby.bamboo.client.gui.FigurePoseScreen;
import ruby.bamboo.entity.FigureEntity;
import ruby.bamboo.gacha.GachaCapsule;
import ruby.bamboo.item.GachaCapsuleItem;
import ruby.bamboo.item.MonsterFigureItem;
import ruby.bamboo.daifugo.DaifugoManager;
import ruby.bamboo.skill.SkillHelper;
import ruby.bamboo.transform.TransformHelper;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayDeque;
import java.util.Deque;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.function.Consumer;

import net.minecraft.client.CameraType;
import net.minecraft.client.Minecraft;
import net.minecraft.client.Screenshot;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.permissions.PermissionSet;
import net.minecraft.world.level.GameType;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.loading.FMLPaths;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.common.NeoForge;

import ruby.bamboo.BambooMod;
import ruby.bamboo.client.BambooClientScreens;
import ruby.bamboo.core.init.BambooAttachments;
import ruby.bamboo.core.init.BambooBlocks;
import ruby.bamboo.skill.SkillType;

/**
 * 實機自動驗證。遊戲目錄有 config/bamboomodtest-autorun 時才啟用：
 * 進入世界後建展示場、逐一截圖（screenshots/bamboomodtest/）、執行全部測試，最後自動關閉遊戲。
 * 會改變世界內容，只能用在存檔複本。
 */
@Mod(value = BambooGameTestMod.MOD_ID, dist = Dist.CLIENT)
public final class BambooAutoRun {
    private record Step(int delay, Runnable action) {
    }

    private final Deque<Step> steps = new ArrayDeque<>();
    /** 還沒跑完的伺服器端工作；產生地形很久，做完才開始等待與截圖。 */
    private static final AtomicInteger PENDING = new AtomicInteger();
    private boolean started;
    private int wait;
    private int testTimeout;
    private int expected;
    private BlockPos origin;

    public BambooAutoRun() {
        if (Files.exists(FMLPaths.CONFIGDIR.get().resolve("bamboomodtest-autorun"))) {
            NeoForge.EVENT_BUS.addListener(this::tick);
        }
    }

    private void tick(ClientTickEvent.Post event) {
        Minecraft mc = Minecraft.getInstance();
        mc.options.pauseOnLostFocus = false;
        if (mc.level == null || mc.player == null || mc.getSingleplayerServer() == null) {
            return;
        }
        if (!started) {
            started = true;
            plan(mc);
        }
        if (PENDING.get() > 0) {
            return;
        }
        if (wait > 0) {
            wait--;
            return;
        }
        Step step = steps.poll();
        if (step != null) {
            try {
                step.action.run();
            } catch (RuntimeException | LinkageError e) {
                BambooMod.LOGGER.error("[autorun] 步驟失敗", e);
            }
            wait = step.delay;
        } else if (BambooGameTestMod.REPORTED.get() >= expected || --testTimeout <= 0) {
            BambooMod.LOGGER.info("[autorun] 結束：{}/{} 個測試有回報", BambooGameTestMod.REPORTED.get(), expected);
            mc.stop();
        }
    }

    private void plan(Minecraft mc) {
        Path dir = mc.gameDirectory.toPath().resolve("screenshots/bamboomodtest");
        dir.toFile().mkdirs();
        if (mode().equals("fix")) {
            planFixes(mc);
            return;
        }
        if (mode().equals("cards")) {
            planCards(mc);
            return;
        }
        if (mode().equals("leaf")) {
            planLeaves(mc);
            return;
        }
        if (mode().equals("travel")) {
            planTravel(mc);
            return;
        }
        if (mode().equals("wish")) {
            planWish(mc);
            return;
        }
        if (mode().equals("gui")) {
            planBooks(mc);
            return;
        }
        step(60, () -> onServer(mc, p -> {
            p.setGameMode(GameType.CREATIVE);
            command(p, "time set noon");
            command(p, "weather clear");
            origin = Gallery.build(p);
            Gallery.buildLiving((ServerLevel) p.level(), origin);
            Gallery.buildFigures((ServerLevel) p.level(), origin);
            Gallery.buildShowcase((ServerLevel) p.level(), origin);
        }));
        step(5, () -> {
            if (!mc.gui.hud.isHidden()) {
                mc.gui.hud.toggle();
            }
        });
        if (ModList.get().isLoaded("jei")) {
            planCompat(mc);
            return;
        }
        // 方塊每 3 列一張，再拍物品牆與實體
        for (int i = 0; i < 4; i++) {
            int row = i * 3;
            view(mc, "blocks_" + i, 22.5, 7, row * 3 + 13, 180, 42);
        }
        view(mc, "blocks_last_left", 12, 3, 36, 180, 25);
        view(mc, "blocks_last_right", 34, 3, 36, 180, 25);
        BlockPos gacha = Gallery.offsetOf(BambooBlocks.GACHA.get());
        view(mc, "close_gacha", gacha.getX() + 2, 1, gacha.getZ() + 4, 180, 10);
        view(mc, "items_left", 14.5, 4, 5.5, 180, 0);
        view(mc, "items_right", 29.5, 4, 5.5, 180, 0);
        view(mc, "entities_left", 11, 3, 41, 180, 12);
        view(mc, "entities_right", 33, 3, 41, 180, 12);

        // 開場就啟動的溫泉，此時應已流滿；旁邊是由 randomTick 長成的竹子
        view(mc, "living_springs", -10, 7, 22, 180, 45);
        view(mc, "living_bamboo", -10, 3, 34, 180, -5);

        view(mc, "figures_with_data", -10, 0, 29, 0, 32);
        screen(mc, "gui_figure", () -> mc.level.getEntitiesOfClass(FigureEntity.class, mc.player.getBoundingBox().inflate(16)).stream()
                .filter(f -> f.getStoredEntityId().equals("minecraft:zombie")).findFirst()
                .ifPresent(f -> mc.gui.setScreen(new FigurePoseScreen(f))));

        view(mc, "show_wall_left", 57.5, 0.5, 5, 180, 5);
        view(mc, "show_wall_right", 69.5, 0.5, 6, 180, 15);
        view(mc, "show_plants", 55.5, 1.2, 9.2, 180, 35);
        view(mc, "show_cut_and_miniature", 64, 1.2, 9, 180, 35);
        view(mc, "show_maids", 56.5, 0.3, 15, 180, 5);
        view(mc, "show_maids_back", 56.5, 0.3, 8.5, 0, 10);
        view(mc, "show_villagers_and_companions", 67, 0.3, 15.5, 180, 5);
        // 白天會自動減弱彩色燈光，要在半夜看
        step(60, () -> onServer(mc, p -> command(p, "time set midnight")));
        view(mc, "show_colored_lights", 59.5, 0.5, 23, 180, 5);
        view(mc, "show_firefly_night", 68.5, 0.3, 4, 180, 15);
        step(20, () -> onServer(mc, p -> command(p, "time set noon")));
        step(5, () -> BambooMod.LOGGER.info("[autorun] FPS（展示場）：{}", mc.getFps()));

        // 變身：伺服器端設定後，client 應看到狐狸而不是玩家
        step(40, () -> onServer(mc, p -> TransformHelper.setTransform(p, "minecraft:fox")));
        step(20, () -> {
            mc.options.setCameraType(CameraType.THIRD_PERSON_FRONT);
            BambooMod.LOGGER.info("[autorun] 變身：server=FOX，client={}",
                    TransformHelper.getId(mc.player));
        });
        shot(mc, "transform_fox");
        step(5, () -> {
            mc.options.setCameraType(CameraType.FIRST_PERSON);
            onServer(mc, p -> TransformHelper.clearTransform(p));
        });

        screen(mc, "gui_wish", BambooClientScreens::openWish);
        // 技能：伺服器端加經驗後，client 的技能畫面應看到等級
        step(20, () -> onServer(mc, p -> {
            SkillHelper.get(p).orElseThrow().setLevel(SkillType.PICKAXE, 7);
            SkillHelper.sync(p);
        }));
        step(1, () -> BambooMod.LOGGER.info("[autorun] 技能：client PICKAXE Lv.{}",
                mc.player.getData(BambooAttachments.SKILL_DATA.get()).getLevel(SkillType.PICKAXE)));
        screen(mc, "gui_skill", BambooClientScreens::openSkillStatus);
        screen(mc, "gui_solitaire", BambooClientScreens::openSolitaire);
        screen(mc, "gui_freecell", BambooClientScreens::openFreeCell);
        screen(mc, "gui_blackjack", BambooClientScreens::openBlackjack);
        // 大富豪：伺服器開房並開局，畫面由封包打開
        step(20, () -> onServer(mc, p -> DaifugoManager.joinOrCreate(p.level().getServer(), p)));
        shot(mc, "gui_daifugo_lobby");
        step(60, () -> onServer(mc, p -> DaifugoManager.start(p.level().getServer(), p)));
        shot(mc, "gui_daifugo");
        // 不離開的話，輪到別人出牌時畫面又會打開
        step(20, () -> onServer(mc, p -> DaifugoManager.leave(p.level().getServer(), p)));
        step(5, () -> mc.gui.setScreen(null));

        // 公仔與膠囊在物品欄裡的樣子
        step(20, () -> onServer(mc, p -> {
            int slot = 9;
            for (String id : List.of("minecraft:zombie", "minecraft:chicken", "minecraft:horse", "minecraft:ghast", "minecraft:axolotl", "minecraft:villager")) {
                p.getInventory().setItem(slot++, MonsterFigureItem.create(id, CustomData.EMPTY, MonsterFigureItem.defaultScale(id), CustomData.EMPTY));
            }
            slot = 18;
            for (GachaCapsule capsule : GachaCapsule.values()) {
                p.getInventory().setItem(slot++, GachaCapsuleItem.create(capsule, false));
                p.getInventory().setItem(slot++, GachaCapsuleItem.create(capsule, true));
            }
            p.getInventory().setItem(27, new ItemStack(BambooItems.CAPSULE_BALL.get()));
            p.getInventory().setItem(28, new ItemStack(BambooItems.CAPSULE_BALL_R.get()));
            p.getInventory().setItem(29, new ItemStack(BambooItems.CAPSULE_BALL_SR.get()));
            p.getInventory().setItem(30, new ItemStack(BambooItems.CAPSULE_BALL_UR.get()));
            p.getInventory().setItem(31, new ItemStack(BambooItems.MONSTER_FIGURE.get()));
            p.getInventory().setItem(32, new ItemStack(BambooBlocks.BAMBOO_POT.get()));
            p.setItemInHand(InteractionHand.MAIN_HAND, MonsterFigureItem.create("minecraft:creeper", CustomData.EMPTY, 0.3F, CustomData.EMPTY));
        }));
        screen(mc, "gui_inventory", () -> mc.gui.setScreen(new net.minecraft.client.gui.screens.inventory.CreativeModeInventoryScreen(mc.player, mc.level.enabledFeatures(), false)));

        // 真實地形：產生新區塊、統計模組方塊，再拍最近的一棵樹
        step(100, () -> onServer(mc, p -> WorldgenSurvey.run(p, "bamboomod:autumn_forest")));
        shot(mc, "worldgen_autumn");
        // 自然生成的村莊，兩個角度
        for (int i = 0; i < 2; i++) {
            int index = i;
            step(120, () -> onServer(mc, p -> WorldgenSurvey.village(p, index)));
            shot(mc, "village_" + i);
            step(60, () -> onServer(mc, WorldgenSurvey::villageTop));
            shot(mc, "village_" + i + "_top");
        }

        step(20, () -> onServer(mc, p -> {
            expected = (int) p.level().registryAccess().lookupOrThrow(Registries.TEST_INSTANCE).listElementIds()
                    .filter(k -> k.identifier().getNamespace().equals(BambooGameTestMod.MOD_ID)).count();
            testTimeout = 20 * 90;
            command(p, "test run " + BambooGameTestMod.MOD_ID + ":*");
        }));
        expected = Integer.MAX_VALUE;
        testTimeout = 20 * 90;
    }

    /** 旗標檔內容為 gui 時，只檢查書本畫面（約 40 秒）。 */
    private static String mode() {
        try {
            return Files.readString(FMLPaths.CONFIGDIR.get().resolve("bamboomodtest-autorun")).trim();
        } catch (java.io.IOException e) {
            return "";
        }
    }

    /** 旗標檔內容為 cards：全部牌面、四種牌局、狀態書與駱馬箱子。 */
    private void planCards(Minecraft mc) {
        screen(mc, "cards_all", () -> mc.gui.setScreen(new net.minecraft.client.gui.screens.Screen(net.minecraft.network.chat.Component.empty()) {
            @Override
            public void extractRenderState(net.minecraft.client.gui.GuiGraphicsExtractor g) {
                var ranks = ruby.bamboo.client.gui.trump.TrumpRank.values();
                var suits = ruby.bamboo.client.gui.trump.TrumpSuit.values();
                int cw = Math.min(this.width / 14, (int) (this.height / 4 / 1.45F));
                int ch = ruby.bamboo.client.gui.trump.TrumpCardRenderer.heightFor(cw) + 2;
                for (int s = 0; s < 4; s++) {
                    for (int i = 0; i < 13; i++) {
                        ruby.bamboo.client.gui.trump.TrumpCardRenderer.renderCard(g, this.font, i * (cw + 1), s * ch, cw, ranks[i], suits[s], false);
                    }
                }
                ruby.bamboo.client.gui.trump.TrumpCardRenderer.renderCard(g, this.font, 13 * (cw + 1), 0, cw, ruby.bamboo.client.gui.trump.TrumpRank.JOKER, suits[0], false);
                ruby.bamboo.client.gui.trump.TrumpCardRenderer.renderCard(g, this.font, 13 * (cw + 1), ch, cw, ranks[0], suits[0], true);
            }
        }));
        step(40, BambooClientScreens::openSolitaire);
        shot(mc, "gui_solitaire_menu");
        step(40, () -> press(mc, 0));
        shot(mc, "gui_solitaire");
        step(40, BambooClientScreens::openFreeCell);
        shot(mc, "gui_freecell");
        step(5, BambooClientScreens::openBlackjack);
        step(60, () -> press(mc, 0));
        shot(mc, "gui_blackjack");
        step(5, () -> mc.gui.setScreen(null));
        step(20, () -> onServer(mc, p -> DaifugoManager.joinOrCreate(p.level().getServer(), p)));
        step(80, () -> onServer(mc, p -> DaifugoManager.start(p.level().getServer(), p)));
        shot(mc, "gui_daifugo");
        step(20, () -> onServer(mc, p -> DaifugoManager.leave(p.level().getServer(), p)));
        screen(mc, "gui_status_book", BambooClientScreens::openSkillStatus);
        step(20, () -> onServer(mc, p -> {
            command(p, "summon bamboomod:llama_companion ~ ~ ~");
            p.level().getEntitiesOfClass(ruby.bamboo.entity.companion.LlamaCompanionEntity.class, p.getBoundingBox().inflate(8)).forEach(l -> {
                l.tameForPlayer(p);
                l.openCustomInventoryScreen(p);
            });
        }));
        shot(mc, "gui_llama");
        step(5, () -> mc.gui.setScreen(null));
        expected = 0;
    }

    /** 旗標檔內容為 travel：從兩個遠處出發（一個在地底），檢查所有原版生態域的落點，最後拍蘑菇地。 */
    private void planTravel(Minecraft mc) {
        // 所有原版生態域，含自己寫才能到的地獄、終界與地下洞窟
        for (BlockPos from : List.of(new BlockPos(30000, 80, -30000), new BlockPos(60000, -20, -60000))) {
            step(1, () -> onServer(mc, p -> p.level().registryAccess().lookupOrThrow(Registries.BIOME).listElementIds()
                    .map(k -> k.identifier().toString()).filter(id -> id.startsWith("minecraft:") && !id.endsWith(":the_void"))
                    .forEach(id -> WorldgenSurvey.landing(p, id, from))));
        }
        step(60, () -> onServer(mc, p -> {
            p.setGameMode(GameType.CREATIVE);
            command(p, "time set noon");
            p.teleportTo(30000, 100, -30000);
            ruby.bamboo.handler.WishEventHandler.triggerForWand(p);
            ruby.bamboo.network.WishChoicePacket.accept(p, "travel/mushroom_fields");
        }));
        step(60, () -> mc.gui.setScreen(null));
        shot(mc, "travel_mushroom");
        expected = 0;
    }

    /** 旗標檔內容為 wish：許願選單各頁，並實際點選「變身 → 貓 → 許願」。 */
    private void planWish(Minecraft mc) {
        step(40, () -> onServer(mc, p -> ruby.bamboo.handler.WishEventHandler.triggerForWand(p)));
        step(80, () -> { });
        shot(mc, "wish_home");
        for (int i = 0; i < 8; i++) {
            int index = i;
            step(10, BambooClientScreens::openWish);
            step(20, () -> press(mc, index));
            shot(mc, "wish_page_" + i);
        }
        step(10, BambooClientScreens::openWish);
        step(10, () -> press(mc, 1));
        step(20, () -> press(mc, 1));
        shot(mc, "wish_selected");
        step(40, () -> mc.gui.screen().children().stream().filter(net.minecraft.client.gui.components.Button.class::isInstance)
                .map(net.minecraft.client.gui.components.Button.class::cast)
                .filter(b -> b.getMessage().equals(net.minecraft.network.chat.Component.translatable("bamboomod.wish.button")))
                .findFirst().ifPresent(b -> b.onPress(new net.minecraft.client.input.KeyEvent(32, 0, 0, false))));
        step(1, () -> BambooMod.LOGGER.info("[autorun] 許願選單：client 變身={}，畫面={}", TransformHelper.getId(mc.player), mc.gui.screen()));
        shot(mc, "wish_result");
        // 主世界沒有地獄的生態域：應退還機會並重新打開選單
        step(40, () -> onServer(mc, p -> ruby.bamboo.core.wish.WishManager.resolveAndExecute(p, "緋紅森林", true)));
        shot(mc, "wish_retry");
        step(5, () -> mc.gui.setScreen(null));
        step(20, () -> onServer(mc, p -> TransformHelper.clearTransform(p)));
        expected = 0;
    }

    private static void press(Minecraft mc, int index) {
        mc.gui.screen().children().stream().filter(net.minecraft.client.gui.components.Button.class::isInstance)
                .map(net.minecraft.client.gui.components.Button.class::cast).filter(net.minecraft.client.gui.components.Button::isActive).skip(index)
                .findFirst().ifPresent(b -> b.onPress(new net.minecraft.client.input.KeyEvent(32, 0, 0, false)));
    }

    /** 旗標檔內容為 leaf：從設定畫面切換葉色，切換前後從同一個角度截圖。 */
    private void planLeaves(Minecraft mc) {
        step(60, () -> onServer(mc, p -> {
            p.setGameMode(GameType.CREATIVE);
            command(p, "time set noon");
            command(p, "weather clear");
            ServerLevel level = p.level();
            origin = p.blockPosition().offset(60, 0, 60).atY(200);
            for (BlockPos b : BlockPos.betweenClosed(origin.offset(-14, -1, -12), origin.offset(14, -1, 10))) {
                level.setBlock(b, net.minecraft.world.level.block.Blocks.GRASS_BLOCK.defaultBlockState(), 2);
            }
            // 三種樹葉，加上原版橡樹與雲杉當對照
            var leaves = List.of(BambooBlocks.MAPLE_LEAVE.get(), BambooBlocks.GINKGO_LEAVE.get(), BambooBlocks.HINOKI_LEAVE.get(),
                    net.minecraft.world.level.block.Blocks.OAK_LEAVES, net.minecraft.world.level.block.Blocks.SPRUCE_LEAVES);
            for (int i = 0; i < leaves.size(); i++) {
                BlockPos c = origin.offset(i * 4 - 8, 2, -6);
                var state = leaves.get(i).defaultBlockState().setValue(net.minecraft.world.level.block.LeavesBlock.PERSISTENT, true);
                BlockPos.betweenClosed(c.offset(-1, -1, -1), c.offset(1, 1, 1)).forEach(b -> level.setBlock(b, state, 2));
            }
            var carpets = List.of(BambooBlocks.MAPLE_CARPET.get(), BambooBlocks.GINKGO_CARPET.get(), BambooBlocks.HINOKI_CARPET.get());
            for (int i = 0; i < carpets.size(); i++) {
                BlockPos c = origin.offset(i * 4 - 8, 0, -3);
                level.setBlock(c, carpets.get(i).defaultBlockState(), 2);
                level.setBlock(c.east(), carpets.get(i).defaultBlockState(), 2);
            }
            // 微縮模型（會快取顏色）與切塊
            BlockPos mini = origin.offset(3, 0, -3);
            level.setBlock(mini, BambooBlocks.MINIATURE.get().defaultBlockState(), 3);
            var world = (ruby.bamboo.block.entity.MiniatureBlockEntity) level.getBlockEntity(mini);
            for (int i = 0; i < 3; i++) {
                for (BlockPos b : BlockPos.betweenClosed(i * 3, 0, 2, Math.min(7, i * 3 + 1), 4, 4)) {
                    world.putCell(b.immutable(), leaves.get(i).defaultBlockState());
                }
            }
            world.syncToClient();
            BlockPos cut = origin.offset(6, 0, -3);
            level.setBlock(cut, BambooBlocks.CUT_BLOCK.get().defaultBlockState(), 3);
            ((ruby.bamboo.block.entity.CutBlockEntity) level.getBlockEntity(cut)).setParts(List.of(
                    new ruby.bamboo.block.entity.CutPart(leaves.get(0).defaultBlockState(), 0, 0, 0, 16, 8, 16),
                    new ruby.bamboo.block.entity.CutPart(leaves.get(1).defaultBlockState(), 0, 8, 0, 8, 16, 16),
                    new ruby.bamboo.block.entity.CutPart(leaves.get(2).defaultBlockState(), 8, 8, 0, 16, 16, 16)));
            p.getInventory().clearContent();
            for (int i = 0; i < 3; i++) {
                p.getInventory().setItem(i, new ItemStack(leaves.get(i)));
                p.getInventory().setItem(i + 3, new ItemStack(carpets.get(i)));
            }
        }));
        view(mc, "leaf_warmup", 0.5, 2, 4.5, 180, 12);
        step(100, () -> logLeafColor("起始"));
        shot(mc, "leaf_1_start");
        leafScreen(mc, "leaf_2_screen", "原作色");
        shot(mc, "leaf_3_soft");
        leafScreen(mc, "leaf_4_screen", "柔和色");
        shot(mc, "leaf_5_back");
        expected = 0;
    }

    /** 照玩家的操作：開設定畫面、進「樹葉（顯示）」、按一下目前的值，再逐層關閉。 */
    private void leafScreen(Minecraft mc, String name, String current) {
        step(20, () -> mc.gui.setScreen(new net.neoforged.neoforge.client.gui.ConfigurationScreen(
                ModList.get().getModContainerById(BambooMod.MOD_ID).orElseThrow(), null)));
        shot(mc, name + "_list");
        step(20, () -> pressLabel(mc, "樹葉"));
        step(20, () -> pressLabel(mc, current));
        shot(mc, name);
        step(20, () -> mc.gui.screen().onClose());
        step(5, () -> {
            if (mc.gui.screen() != null) {
                mc.gui.screen().onClose();
            }
        });
        step(100, () -> logLeafColor("按過「" + current + "」之後"));
    }

    private static void logLeafColor(String when) {
        String file;
        try {
            file = Files.readString(FMLPaths.CONFIGDIR.get().resolve("bamboomod-leaves.toml")).lines()
                    .filter(l -> l.contains("=")).findFirst().orElse("?").trim();
        } catch (java.io.IOException e) {
            file = e.toString();
        }
        BambooMod.LOGGER.info("[autorun] 葉色{}：設定={}，檔案 {}", when, ruby.bamboo.core.config.LeafColorConfig.current(), file);
    }

    private static void pressLabel(Minecraft mc, String text) {
        var button = buttons(mc.gui.screen()).filter(b -> b.getMessage().getString().contains(text)).findFirst();
        if (button.isEmpty()) {
            BambooMod.LOGGER.error("[autorun] 找不到按鈕「{}」，現有：{}", text,
                    buttons(mc.gui.screen()).map(b -> b.getMessage().getString()).toList());
            return;
        }
        button.get().onPress(new net.minecraft.client.input.KeyEvent(32, 0, 0, false));
    }

    private static java.util.stream.Stream<net.minecraft.client.gui.components.AbstractButton> buttons(
            net.minecraft.client.gui.components.events.ContainerEventHandler parent) {
        return parent.children().stream().flatMap(c -> c instanceof net.minecraft.client.gui.components.AbstractButton b
                ? java.util.stream.Stream.of(b)
                : c instanceof net.minecraft.client.gui.components.events.ContainerEventHandler h ? buttons(h) : java.util.stream.Stream.empty());
    }

    private double markY;

    /** 旗標檔內容為 fix：爬牆、滑翔、變身手臂、光影下的溫泉。 */
    private void planFixes(Minecraft mc) {
        step(60, () -> onServer(mc, p -> {
            p.setGameMode(GameType.SURVIVAL);
            command(p, "time set noon");
            command(p, "weather clear");
            command(p, "difficulty peaceful");
            ServerLevel level = p.level();
            origin = p.blockPosition().offset(60, 0, 60).atY(200);
            for (BlockPos b : BlockPos.betweenClosed(origin.offset(-10, -1, -10), origin.offset(20, -1, 14))) {
                level.setBlock(b, net.minecraft.world.level.block.Blocks.SMOOTH_STONE.defaultBlockState(), 2);
            }
            for (BlockPos b : BlockPos.betweenClosed(origin.offset(-2, 0, -4), origin.offset(2, 14, -4))) {
                level.setBlock(b, net.minecraft.world.level.block.Blocks.SMOOTH_STONE.defaultBlockState(), 2);
            }
            // 三池溫泉（原色、紅、藍）與一池普通的水
            SpringColor[] colors = {SpringColor.DEFAULT, SpringColor.RED, SpringColor.BLUE, null};
            for (int i = 0; i < 4; i++) {
                BlockPos c = origin.offset(4 + i * 4, -1, 4);
                for (BlockPos b : BlockPos.betweenClosed(c.offset(-2, -1, -2), c.offset(2, 0, 2))) {
                    boolean inside = b.getY() == c.getY() && Math.abs(b.getX() - c.getX()) < 2 && Math.abs(b.getZ() - c.getZ()) < 2;
                    level.setBlock(b, inside ? colors[i] == null ? net.minecraft.world.level.block.Blocks.WATER.defaultBlockState()
                            : net.minecraft.world.level.block.Blocks.AIR.defaultBlockState()
                            : net.minecraft.world.level.block.Blocks.SMOOTH_STONE.defaultBlockState(), 2);
                }
                if (colors[i] != null) {
                    level.setBlock(c.below(), BambooBlocks.SPRING_BLOCK.get().defaultBlockState()
                            .setValue(SpringBlock.COLOR, colors[i]).setValue(SpringBlock.ACTIVE, true), 3);
                }
            }
        }));
        move(mc, "", 0.5, 0, -2.2, 180, 0);
        move(mc, "minecraft:spider", 0.5, 0, -2.2, 180, 0);
        step(30, () -> mc.options.keyUp.setDown(true));
        step(5, () -> {
            BambooMod.LOGGER.info("[autorun] 蜘蛛爬牆 30 刻：上升 {} 格", mc.player.getY() - origin.getY());
            mc.options.keyUp.setDown(false);
        });
        for (boolean glide : new boolean[] {false, true}) {
            move(mc, "minecraft:bat", 0.5, 0, 0.5, 180, 0);
            step(10, () -> onServer(mc, p -> p.connection.teleport(origin.getX() + 0.5, origin.getY() + 40, origin.getZ() + 0.5, 180, 0)));
            step(2, () -> mc.options.keyJump.setDown(glide));
            step(2, () -> mc.options.keyJump.setDown(false));
            step(10, () -> markY = mc.player.getY());
            shot(mc, "glide_" + glide);
            step(60, () -> BambooMod.LOGGER.info("[autorun] 蝙蝠（按空白鍵={}）10 刻下降 {} 格", glide, markY - mc.player.getY()));
        }
        // 白天亡靈會著火、終界使者會瞬移
        step(40, () -> onServer(mc, p -> {
            p.getInventory().clearContent();
            command(p, "time set midnight");
        }));
        for (String id : List.of("", "zombie", "skeleton", "piglin", "enderman", "iron_golem", "evoker", "witch", "fox")) {
            move(mc, id.isEmpty() ? "" : "minecraft:" + id, 0.5, 0, 0.5, 90, 0);
            shot(mc, "arm_" + (id.isEmpty() ? "player" : id));
        }
        step(100, () -> onServer(mc, p -> {
            TransformHelper.clearTransform(p);
            command(p, "time set noon");
            p.setGameMode(GameType.CREATIVE);
        }));
        for (var material : ruby.bamboo.core.config.SpringClientConfig.ShaderMaterial.values()) {
            step(100, () -> {
                ruby.bamboo.core.config.SpringClientConfig.SHADER_MATERIAL.set(material);
                ruby.bamboo.core.config.SpringClientConfig.CLIENT_SPEC.save();
            });
            step(60, () -> onServer(mc, p -> {
                p.getAbilities().flying = true;
                p.onUpdateAbilities();
                p.connection.teleport(origin.getX() + 10.5, origin.getY() + 3, origin.getZ() + 9, 180, 45);
            }));
            shot(mc, "spring_" + material.name().toLowerCase(java.util.Locale.ROOT));
        }
        expected = 0;
    }

    private void move(Minecraft mc, String transform, double x, double y, double z, float yaw, float pitch) {
        step(40, () -> onServer(mc, p -> {
            TransformHelper.setTransform(p, transform);
            p.connection.teleport(origin.getX() + x, origin.getY() + y, origin.getZ() + z, yaw, pitch);
        }));
    }

    private void planBooks(Minecraft mc) {
        step(20, () -> onServer(mc, p -> {
            for (SkillType type : SkillType.values()) {
                SkillHelper.get(p).orElseThrow().setLevel(type, 0);
            }
            SkillHelper.sync(p);
        }));
        screen(mc, "book_locked", BambooClientScreens::openSkillStatus);
        step(20, () -> onServer(mc, p -> {
            SkillHelper.get(p).orElseThrow().setLevel(SkillType.PICKAXE, 7);
            SkillHelper.sync(p);
        }));
        step(5, BambooClientScreens::openSkillStatus);
        for (int page = 1; page <= 3; page++) {
            shot(mc, "book_page" + page);
            step(5, () -> mc.gui.screen().children().stream().filter(net.minecraft.client.gui.components.Button.class::isInstance)
                    .map(net.minecraft.client.gui.components.Button.class::cast).filter(b -> b.getMessage().getString().equals(">"))
                    .findFirst().orElseThrow().onPress(new net.minecraft.client.input.KeyEvent(32, 0, 0, false)));
        }
        step(5, () -> mc.gui.setScreen(null));
        screen(mc, "book_reading", () -> mc.gui.setScreen(new ruby.bamboo.client.gui.ReadingScreen("pickaxe")));
        expected = 0;
    }

    /** 有裝 JEI 時只檢查相容外掛；一般檢查在沒裝的情況下進行。 */
    private void planCompat(Minecraft mc) {
        step(5, () -> mc.gui.hud.toggle());
        step(40, () -> onServer(mc, p -> {
            ServerLevel level = p.level();
            BlockPos fire = origin.offset(52 + 17, 0, 2);
            CampfireBlockEntity be = (CampfireBlockEntity) level.getBlockEntity(fire);
            be.setItem(9, new ItemStack(Items.LAVA_BUCKET));
            be.setItem(0, new ItemStack(Items.BEEF, 64));
        }));
        step(5, JeiProbe::report);
        for (String type : List.of("campfire", "millstone", "cut_block")) {
            screen(mc, "jei_" + type, () -> JeiProbe.show(type));
        }
        look(mc, "jade_campfire", 17, 0.3, 2);
        look(mc, "jade_millstone", 20, 0.5, 2);
        look(mc, "jade_wall_shelf", 2, 1.2, 1);
        // 地爐介面按「+」把材料放進去
        step(20, () -> {
            List<ItemStack> need = JeiProbe.sampleIngredients();
            onServer(mc, p -> {
                p.setGameMode(GameType.SURVIVAL);
                p.getInventory().clearContent();
                for (int i = 0; i < need.size(); i++) {
                    p.getInventory().setItem(9 + i, need.get(i).copy());
                }
                BlockPos fire = p.blockPosition().offset(1, 0, 0);
                p.level().setBlock(fire, BambooBlocks.CAMPFIRE.get().defaultBlockState(), 3);
                p.openMenu((CampfireBlockEntity) p.level().getBlockEntity(fire));
            });
        });
        step(20, JeiProbe::transfer);
        shot(mc, "jei_transfer");
        step(5, () -> onServer(mc, p -> JeiProbe.checkGrid(java.util.stream.IntStream.range(0, 9).mapToObj(i -> p.containerMenu.getSlot(i).getItem()).toList())));
        expected = 0;
    }

    private void look(Minecraft mc, String name, double x, double y, double z) {
        view(mc, name, 52 + x + 0.5, 0, z + 2.3, 180, (float) Math.toDegrees(Math.atan2(1.62 - y, 1.8)));
    }

    private void view(Minecraft mc, String name, double x, double y, double z, float yaw, float pitch) {
        step(50, () -> onServer(mc, p -> {
            p.getAbilities().flying = true;
            p.onUpdateAbilities();
            p.connection.teleport(origin.getX() + x, origin.getY() + y, origin.getZ() + z, yaw, pitch);
        }));
        shot(mc, name);
    }

    private void screen(Minecraft mc, String name, Runnable open) {
        step(15, open);
        shot(mc, name);
        step(5, () -> mc.gui.setScreen(null));
    }

    private void shot(Minecraft mc, String name) {
        step(5, () -> Screenshot.grab(mc.gameDirectory, "bamboomodtest/" + name + ".png", mc.gameRenderer.mainRenderTarget(), 1, m -> {
        }));
    }

    private void step(int delayAfter, Runnable action) {
        steps.add(new Step(delayAfter, action));
    }

    private static void onServer(Minecraft mc, Consumer<ServerPlayer> body) {
        var server = mc.getSingleplayerServer();
        var id = mc.player.getUUID();
        PENDING.incrementAndGet();
        server.execute(() -> {
            try {
                ServerPlayer p = server.getPlayerList().getPlayer(id);
                if (p != null) {
                    body.accept(p);
                }
            } finally {
                PENDING.decrementAndGet();
            }
        });
    }

    private static void command(ServerPlayer p, String command) {
        var server = p.level().getServer();
        server.getCommands().performPrefixedCommand(
                p.createCommandSourceStack().withPermission(PermissionSet.ALL_PERMISSIONS), command);
    }
}
