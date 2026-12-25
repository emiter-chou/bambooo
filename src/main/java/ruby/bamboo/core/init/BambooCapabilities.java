package ruby.bamboo.core.init;

import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.capabilities.RegisterCapabilitiesEvent;
import net.neoforged.neoforge.transfer.item.VanillaContainerWrapper;
import net.neoforged.neoforge.transfer.item.WorldlyContainerWrapper;
import ruby.bamboo.BambooMod;

/** 讓其他模組的管線也能存取容器，規則和漏斗相同。 */
@EventBusSubscriber(modid = BambooMod.MOD_ID)
public final class BambooCapabilities {
    private BambooCapabilities() {
    }

    @SubscribeEvent
    public static void register(RegisterCapabilitiesEvent event) {
        event.registerBlockEntity(Capabilities.Item.BLOCK, BambooBlockEntities.CAMPFIRE_BE.get(), WorldlyContainerWrapper::new);
        event.registerBlockEntity(Capabilities.Item.BLOCK, BambooBlockEntities.MILL_STONE_BE.get(), WorldlyContainerWrapper::new);
        event.registerBlockEntity(Capabilities.Item.BLOCK, BambooBlockEntities.FISH_TRAP_BE.get(), WorldlyContainerWrapper::new);
        event.registerBlockEntity(Capabilities.Item.BLOCK, BambooBlockEntities.WALL_SHELF_BE.get(), WorldlyContainerWrapper::new);
        event.registerBlockEntity(Capabilities.Item.BLOCK, BambooBlockEntities.JP_CHEST_BE.get(), (chest, _) -> VanillaContainerWrapper.of(chest));
    }
}
