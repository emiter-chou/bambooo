package ruby.bamboo.core.config;

import java.util.Locale;
import net.minecraft.network.chat.Component;
import net.neoforged.neoforge.common.ModConfigSpec;
import net.neoforged.neoforge.common.TranslatableEnum;

/** 楓、銀杏、檜木的葉色；只影響自己的畫面，不寫進存檔。 */
public final class LeafColorConfig {
    public enum Style implements TranslatableEnum {
        ORIGINAL, SOFT;

        @Override
        public Component getTranslatedName() {
            return Component.translatable("bamboomod.configuration.leafColors." + this.name().toLowerCase(Locale.ROOT));
        }
    }

    public static final ModConfigSpec CLIENT_SPEC;
    public static final ModConfigSpec.EnumValue<Style> LEAF_COLORS;

    static {
        ModConfigSpec.Builder b = new ModConfigSpec.Builder();
        LEAF_COLORS = b.comment("Colors of maple, ginkgo and hinoki leaves. Display only; worlds are not changed.",
                "ORIGINAL: the original BambooMod colors.",
                "SOFT: less saturated colors, closer to vanilla leaves.")
                .defineEnum("leafColors", Style.ORIGINAL);
        CLIENT_SPEC = b.build();
    }

    private LeafColorConfig() {
    }

    /** 專用伺服器不載入顯示設定，一律回傳原作色。 */
    public static Style current() {
        return CLIENT_SPEC.isLoaded() ? LEAF_COLORS.get() : Style.ORIGINAL;
    }
}
