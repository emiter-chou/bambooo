package ruby.bamboo.core.init;

import net.minecraft.core.registries.Registries;
import net.minecraft.world.flag.FeatureFlags;
import net.minecraft.world.inventory.MenuType;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;
import ruby.bamboo.BambooMod;
import ruby.bamboo.gui.CampfireMenu;
import ruby.bamboo.gui.FishTrapMenu;
import ruby.bamboo.gui.MillStoneMenu;
import ruby.bamboo.gui.SackMenu;

public final class BambooMenus {
    public static final DeferredRegister<MenuType<?>> MENUS =
            DeferredRegister.create(Registries.MENU, BambooMod.MOD_ID);

    public static final DeferredHolder<MenuType<?>, MenuType<CampfireMenu>> CAMPFIRE =
            MENUS.register("campfire", () -> new MenuType<>(CampfireMenu::new, FeatureFlags.DEFAULT_FLAGS));

    public static final DeferredHolder<MenuType<?>, MenuType<MillStoneMenu>> MILL_STONE =
            MENUS.register("mill_stone", () -> new MenuType<>(MillStoneMenu::new, FeatureFlags.DEFAULT_FLAGS));

    public static final DeferredHolder<MenuType<?>, MenuType<FishTrapMenu>> FISH_TRAP =
            MENUS.register("fish_trap", () -> new MenuType<>(FishTrapMenu::new, FeatureFlags.DEFAULT_FLAGS));

    public static final DeferredHolder<MenuType<?>, MenuType<SackMenu>> SACK =
            MENUS.register("sack", () -> new MenuType<>(SackMenu::new, FeatureFlags.DEFAULT_FLAGS));

    private BambooMenus() {
    }
}
