package ruby.bamboo.core.init;

import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;
import ruby.bamboo.BambooMod;

public final class BambooCreativeTabs {
    public static final DeferredRegister<CreativeModeTab> CREATIVE_TABS =
            DeferredRegister.create(Registries.CREATIVE_MODE_TAB, BambooMod.MOD_ID);

    public static final DeferredHolder<CreativeModeTab, CreativeModeTab> BAMBOO_TAB = CREATIVE_TABS.register(
            "bamboo_tab",
            () -> CreativeModeTab.builder()
                    .title(Component.translatable("itemGroup.bamboomod"))
                    .icon(() -> new ItemStack(BambooItems.BAMBOO.get()))
                    .displayItems((params, output) -> BambooItems.ITEMS.getEntries().forEach(entry -> output.accept(entry.get())))
                    .build());

    private BambooCreativeTabs() {
    }
}
