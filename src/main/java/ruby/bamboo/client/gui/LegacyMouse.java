package ruby.bamboo.client.gui;

import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.client.input.MouseButtonEvent;

/** 26.4.1 的滑鼠鍵編號變了（左鍵是 1）；畫面程式沿用舊編號：0 左、1 右、2 中。 */
public final class LegacyMouse {
    private LegacyMouse() {
    }

    public static int button(MouseButtonEvent event) {
        return switch (event.button()) {
            case InputConstants.MOUSE_BUTTON_LEFT -> 0;
            case InputConstants.MOUSE_BUTTON_RIGHT -> 1;
            case InputConstants.MOUSE_BUTTON_MIDDLE -> 2;
            default -> event.button();
        };
    }
}
