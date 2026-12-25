package ruby.bamboo.client.handler;

import net.minecraft.client.Minecraft;
import ruby.bamboo.client.gui.trump.FreeCellScreen;

/**
 * クライアント側 フリーセル画面の起動 (テスト用)。
 */
public final class ClientFreeCellHandler {

    private ClientFreeCellHandler() {
    }

    public static void open() {
        Minecraft mc = Minecraft.getInstance();
        mc.execute(() -> {
            if (mc.player == null) {
                return;
            }
            mc.gui.setScreen(new FreeCellScreen());
        });
    }
}
