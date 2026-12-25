package ruby.bamboo.core.config;

import net.neoforged.neoforge.common.ModConfigSpec;

public class MiniatureConfig {
    public static final ModConfigSpec CLIENT_SPEC;
    public static final Client CLIENT;

    static {
        ModConfigSpec.Builder b = new ModConfigSpec.Builder();
        CLIENT = new Client(b);
        CLIENT_SPEC = b.build();
    }

    public static class Client {
        public final ModConfigSpec.DoubleValue maxRenderDistance;
        public final ModConfigSpec.EnumValue<PlaceholderMode> placeholderMode;

        public Client(ModConfigSpec.Builder b) {
            b.push("miniature");
            b.push("render");
            maxRenderDistance = b
                    .comment("Max distance from camera to render miniature detail (blocks).")
                    .defineInRange("maxRenderDistance", 48.0, 4.0, 128.0);
            placeholderMode = b
                    .comment("How to render miniatures beyond the distance: WIREFRAME or HIDDEN")
                    .defineEnum("placeholderMode", PlaceholderMode.WIREFRAME);
            b.pop();
            b.pop();
        }
    }

    public enum PlaceholderMode {
        WIREFRAME,
        HIDDEN
    }
}
