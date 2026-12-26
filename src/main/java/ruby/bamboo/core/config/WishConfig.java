package ruby.bamboo.core.config;

import net.neoforged.neoforge.common.ModConfigSpec;

public class WishConfig {
    public static final ModConfigSpec COMMON_SPEC;
    public static final Common COMMON;

    static {
        ModConfigSpec.Builder b = new ModConfigSpec.Builder();
        COMMON = new Common(b);
        COMMON_SPEC = b.build();
    }

    public static class Common {
        public final ModConfigSpec.BooleanValue enabled;
        public final ModConfigSpec.IntValue chance;
        public final ModConfigSpec.IntValue cooldownTicks;
        public final ModConfigSpec.BooleanValue allowCreative;
        public final ModConfigSpec.ConfigValue<String> fallbackMode;
        public final ModConfigSpec.IntValue wishTimeoutTicks;
        public final ModConfigSpec.BooleanValue punishGreed;
        public final ModConfigSpec.IntValue overenchantChance;

        public Common(ModConfigSpec.Builder b) {
            b.push("wish");
            enabled = b.comment("Enable wish feature")
                    .define("enabled", true);
            chance = b.comment("Trigger chance 1/chance per bamboo break with axe")
                    .defineInRange("chance", 2048, 1, 1_000_000);
            cooldownTicks = b.comment("Cooldown ticks per player")
                    .defineInRange("cooldownTicks", 6000, 0, 72000);
            allowCreative = b.comment("Allow creative mode to trigger")
                    .define("allowCreative", true);
            fallbackMode = b.comment("Fallback mode: random / nothing / iron")
                    .define("fallbackMode", "random", o -> o instanceof String s
                            && (s.equalsIgnoreCase("random") || s.equalsIgnoreCase("nothing") || s.equalsIgnoreCase("iron")));
            // 選單要慢慢看，舊預設 20 秒不夠。超出範圍的值會被更正到下限，所以下限等於預設，舊設定檔的 400 也會變 5 分鐘
            wishTimeoutTicks = b.comment("Pending timeout ticks for wish request")
                    .defineInRange("wishTimeoutTicks", 6000, 6000, 72000);
            punishGreed = b.comment("Enable greed punishment")
                    .define("punishGreed", true);
            overenchantChance = b.comment("Chance 1/overenchantChance that one enchantment on a wished tool exceeds its max level by 1 (0 to disable)")
                    .defineInRange("overenchantChance", 10, 0, 1000);
            b.pop();
        }
    }
}
