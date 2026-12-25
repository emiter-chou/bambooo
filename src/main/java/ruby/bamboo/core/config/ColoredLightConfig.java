package ruby.bamboo.core.config;

import net.neoforged.neoforge.common.ModConfigSpec;

public class ColoredLightConfig {
    public static final ModConfigSpec CLIENT_SPEC;
    public static final Client CLIENT;

    static {
        ModConfigSpec.Builder b = new ModConfigSpec.Builder();
        CLIENT = new Client(b);
        CLIENT_SPEC = b.build();
    }

    public static class Client {
        public final ModConfigSpec.BooleanValue daylightSuppressEnabled;
        public final ModConfigSpec.DoubleValue daylightSuppressRate;
        public final ModConfigSpec.IntValue daylightLevels;
        public final ModConfigSpec.IntValue sectionsPerTick;
        public final ModConfigSpec.IntValue dirtyRadius;

        public Client(ModConfigSpec.Builder b) {
            b.push("coloredlight");
            b.push("daylight");
            daylightSuppressEnabled = b
                    .comment("Weaken colored light where vanilla skylight is strong (daytime outdoors). Indoor/night stays full.")
                    .define("suppressEnabled", true);
            daylightSuppressRate = b
                    .comment("Suppression strength at full daylight (0.0-1.0). 0.75 leaves 0.25 at noon.")
                    .defineInRange("suppressRate", 0.75, 0.0, 1.0);
            daylightLevels = b
                    .comment("Quantized daylight levels.")
                    .defineInRange("levels", 8, 2, 32);
            sectionsPerTick = b
                    .comment("Max sections marked dirty per tick.")
                    .defineInRange("sectionsPerTick", 16, 1, 64);
            dirtyRadius = b
                    .comment("Section-dirty radius around each light in blocks.")
                    .defineInRange("dirtyRadius", 12, 4, 24);
            b.pop();
            b.pop();
        }
    }
}
