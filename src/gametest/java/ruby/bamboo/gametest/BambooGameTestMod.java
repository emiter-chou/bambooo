package ruby.bamboo.gametest;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.time.LocalDateTime;
import java.util.concurrent.atomic.AtomicInteger;

import net.minecraft.commands.CommandPermissionLevels;
import net.minecraft.commands.Commands;
import net.minecraft.gametest.framework.GameTestInfo;
import net.minecraft.gametest.framework.GameTestServer;
import net.minecraft.gametest.framework.GameTestTicker;
import net.minecraft.gametest.framework.GlobalTestReporter;
import net.minecraft.gametest.framework.TestReporter;
import net.minecraft.network.chat.Component;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.loading.FMLPaths;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.RegisterCommandsEvent;
import net.neoforged.neoforge.event.server.ServerStartingEvent;
import net.neoforged.neoforge.event.tick.ServerTickEvent;
import net.neoforged.neoforge.gametest.GameTestHooks;

import ruby.bamboo.BambooMod;

@Mod(BambooGameTestMod.MOD_ID)
public final class BambooGameTestMod {
    public static final String MOD_ID = "bamboomodtest";
    /** 在一般世界用 /test 執行時，已回報結果的測試數。 */
    static final AtomicInteger REPORTED = new AtomicInteger();

    public BambooGameTestMod(IEventBus modEventBus) {
        BambooGameTests.FUNCTIONS.register(modEventBus);
        NeoForge.EVENT_BUS.addListener(BambooGameTestMod::registerCommands);
        NeoForge.EVENT_BUS.addListener(BambooGameTestMod::serverStarting);
        // NeoForge 在正式環境不會推進 GameTestTicker，/test 會停在「正在啟動」；由這裡代為推進
        if (!GameTestHooks.isGametestEnabled()) {
            NeoForge.EVENT_BUS.addListener((ServerTickEvent.Post e) -> {
                if (e.getServer().tickRateManager().runsNormally()) {
                    GameTestTicker.SINGLETON.tick();
                }
            });
        }
    }

    private static void registerCommands(RegisterCommandsEvent event) {
        event.getDispatcher().register(Commands.literal("bambootest")
                .requires(Commands.hasPermission(CommandPermissionLevels.LEVEL_GAMEMASTERS))
                .then(Commands.literal("gallery").executes(c -> {
                    var player = c.getSource().getPlayerOrException();
                    Gallery.build(player);
                    c.getSource().sendSuccess(() -> Component.literal("展示場已建立在 y=" + Gallery.Y), false);
                    return 1;
                })));
    }

    /** headless 執行有 JUnit 報告；一般世界則把 /test 的結果逐行寫進 logs/bamboomodtest.txt。 */
    private static void serverStarting(ServerStartingEvent event) {
        if (event.getServer() instanceof GameTestServer) {
            return;
        }
        Path file = FMLPaths.GAMEDIR.get().resolve("logs/bamboomodtest.txt");
        append(file, "==== " + LocalDateTime.now() + " ====");
        GlobalTestReporter.replaceWith(new TestReporter() {
            @Override
            public void onTestFailed(GameTestInfo info) {
                String why = info.getError() == null ? "?" : info.getError().getMessage();
                append(file, (info.isRequired() ? "FAIL " : "GAP  ") + info.id() + "：" + why);
                REPORTED.incrementAndGet();
            }

            @Override
            public void onTestSuccess(GameTestInfo info) {
                append(file, "PASS " + info.id());
                REPORTED.incrementAndGet();
            }
        });
    }

    private static void append(Path file, String line) {
        try {
            Files.writeString(file, line + System.lineSeparator(), StandardCharsets.UTF_8,
                    StandardOpenOption.CREATE, StandardOpenOption.APPEND);
        } catch (IOException e) {
            BambooMod.LOGGER.error("[gametest] 無法寫入 {}", file, e);
        }
    }
}
