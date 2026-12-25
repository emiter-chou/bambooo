package ruby.bamboo.gametest;

import java.util.List;
import ruby.bamboo.core.init.BambooItems;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.neoforged.fml.ModList;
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
        if (guiOnly()) {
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
    private static boolean guiOnly() {
        try {
            return Files.readString(FMLPaths.CONFIGDIR.get().resolve("bamboomodtest-autorun")).trim().equals("gui");
        } catch (java.io.IOException e) {
            return false;
        }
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
