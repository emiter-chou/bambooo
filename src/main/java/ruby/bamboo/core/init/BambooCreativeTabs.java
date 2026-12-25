package ruby.bamboo.core.init;

import ruby.bamboo.item.GachaCapsuleItem;
import ruby.bamboo.gacha.GachaCapsule;
import ruby.bamboo.block.entity.MiniatureBlockEntity;
import net.minecraft.world.item.enchantment.EnchantmentInstance;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.Item;
import java.util.List;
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
                    .displayItems(BambooCreativeTabs::fill)
                    .build());

    /** 方塊在前、物品在後，最後是附魔書；微縮模型有四種格數，膠囊每種各一。 */
    private static void fill(CreativeModeTab.ItemDisplayParameters params, CreativeModeTab.Output output) {
        List<Item> blocks = BambooBlocks.BLOCKS.getEntries().stream().map(b -> b.get().asItem()).toList();
        blocks.forEach(item -> add(item, output));
        BambooItems.ITEMS.getEntries().stream().map(i -> (Item) i.get()).filter(i -> !blocks.contains(i)).forEach(item -> add(item, output));
        params.holders().lookupOrThrow(Registries.ENCHANTMENT).listElements()
                .filter(e -> e.key().identifier().getNamespace().equals(BambooMod.MOD_ID))
                .forEach(e -> output.accept(EnchantmentHelper.createBook(new EnchantmentInstance(e, e.value().getMaxLevel()))));
    }

    private static void add(Item item, CreativeModeTab.Output output) {
        if (item == Items.AIR || item == BambooItems.CUT_BLOCK.get() || item == BambooItems.FLOWER_BED.get()) {
            return;
        }
        if (item == BambooItems.MINIATURE.get()) {
            for (int size : new int[] {4, 8, 12, 16}) {
                ItemStack stack = new ItemStack(item);
                if (size != MiniatureBlockEntity.DEFAULT_SIZE) {
                    stack.set(BambooDataComponents.MINIATURE_SIZE.get(), size);
                }
                output.accept(stack);
            }
        } else if (item == BambooItems.GACHA_CAPSULE.get()) {
            for (GachaCapsule capsule : GachaCapsule.values()) {
                output.accept(GachaCapsuleItem.create(capsule, false));
            }
        } else {
            output.accept(item);
        }
    }

    private BambooCreativeTabs() {
    }
}
