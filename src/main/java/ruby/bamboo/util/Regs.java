package ruby.bamboo.util;

import net.minecraft.core.Registry;
import net.minecraft.resources.Identifier;
import org.jspecify.annotations.Nullable;

/** 查不到時回傳 null 的登錄查詢（原版對物品等會改回傳預設值）。 */
public final class Regs {
    private Regs() {
    }

    public static <T> @Nullable T get(Registry<T> registry, @Nullable Identifier id) {
        return id == null ? null : registry.getOptional(id).orElse(null);
    }
}
