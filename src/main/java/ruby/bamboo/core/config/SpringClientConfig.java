package ruby.bamboo.core.config;

import net.neoforged.neoforge.common.ModConfigSpec;

/** 溫泉的顯示設定；只影響自己的畫面，不由伺服器決定。 */
public final class SpringClientConfig {
    public enum ShaderMaterial {
        WATER, STAINED_GLASS
    }

    public static final ModConfigSpec CLIENT_SPEC;
    public static final ModConfigSpec.EnumValue<ShaderMaterial> SHADER_MATERIAL;

    static {
        ModConfigSpec.Builder b = new ModConfigSpec.Builder();
        SHADER_MATERIAL = b.comment("How shader packs (Iris) treat hot spring water.",
                "WATER: like water; whether the dye color shows depends on the shader pack.",
                "STAINED_GLASS: dyed water is treated like stained glass, so the color always shows but there are no waves.")
                .defineEnum("shaderMaterial", ShaderMaterial.WATER);
        CLIENT_SPEC = b.build();
    }

    private SpringClientConfig() {
    }
}
