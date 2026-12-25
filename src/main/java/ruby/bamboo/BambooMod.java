package ruby.bamboo;

import com.mojang.logging.LogUtils;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.config.ModConfig;
import org.slf4j.Logger;
import ruby.bamboo.worldgen.FilteredFeatures;
import ruby.bamboo.core.config.ColoredLightConfig;
import ruby.bamboo.core.config.LeafColorConfig;
import ruby.bamboo.core.config.MiniatureConfig;
import ruby.bamboo.core.config.SpringClientConfig;
import ruby.bamboo.core.config.SpringConfig;
import ruby.bamboo.core.config.WishConfig;
import ruby.bamboo.core.init.BambooAttachments;
import ruby.bamboo.core.init.BambooBlockEntities;
import ruby.bamboo.core.init.BambooBlocks;
import ruby.bamboo.core.init.BambooCreativeTabs;
import ruby.bamboo.core.init.BambooDataComponents;
import ruby.bamboo.core.init.BambooEntities;
import ruby.bamboo.core.init.BambooItems;
import ruby.bamboo.core.init.BambooMenus;
import ruby.bamboo.core.init.BambooParticles;
import ruby.bamboo.core.init.BambooStructures;
import ruby.bamboo.core.init.BambooVillagers;
import ruby.bamboo.core.init.SpringFluids;
import ruby.bamboo.crafting.BambooRecipes;

@Mod(BambooMod.MOD_ID)
public class BambooMod {
    public static final String MOD_ID = "bamboomod";
    public static final Logger LOGGER = LogUtils.getLogger();

    public BambooMod(IEventBus modEventBus, ModContainer modContainer) {
        modContainer.registerConfig(ModConfig.Type.CLIENT, ColoredLightConfig.CLIENT_SPEC, "bamboomod-coloredlight.toml");
        modContainer.registerConfig(ModConfig.Type.CLIENT, MiniatureConfig.CLIENT_SPEC, "bamboomod-miniature.toml");
        modContainer.registerConfig(ModConfig.Type.SYNCED, SpringConfig.COMMON_SPEC, "bamboomod-spring.toml");
        modContainer.registerConfig(ModConfig.Type.CLIENT, SpringClientConfig.CLIENT_SPEC, "bamboomod-springclient.toml");
        modContainer.registerConfig(ModConfig.Type.CLIENT, LeafColorConfig.CLIENT_SPEC, "bamboomod-leaves.toml");
        modContainer.registerConfig(ModConfig.Type.SYNCED, WishConfig.COMMON_SPEC, "bamboomod-wish.toml");

        BambooBlocks.BLOCKS.register(modEventBus);
        SpringFluids.FLUIDS.register(modEventBus);
        BambooDataComponents.DATA_COMPONENTS.register(modEventBus);
        BambooEntities.DATA_SERIALIZERS.register(modEventBus);
        BambooAttachments.ATTACHMENTS.register(modEventBus);
        BambooParticles.PARTICLES.register(modEventBus);
        BambooItems.ITEMS.register(modEventBus);
        BambooBlockEntities.BLOCK_ENTITIES.register(modEventBus);
        BambooEntities.ENTITIES.register(modEventBus);
        BambooMenus.MENUS.register(modEventBus);
        BambooVillagers.POI_TYPES.register(modEventBus);
        BambooVillagers.PROFESSIONS.register(modEventBus);
        BambooStructures.STRUCTURE_TYPES.register(modEventBus);
        BambooStructures.STRUCTURE_PIECES.register(modEventBus);
        BambooCreativeTabs.CREATIVE_TABS.register(modEventBus);
        BambooRecipes.register(modEventBus);
        FilteredFeatures.SERIALIZERS.register(modEventBus);
        LOGGER.info("BambooMod 26.4.1 NeoForge initialized ({} blocks, {} items, {} BEs, {} entities, {} menus, {} particles)",
                BambooBlocks.BLOCKS.getEntries().size(),
                BambooItems.ITEMS.getEntries().size(),
                BambooBlockEntities.BLOCK_ENTITIES.getEntries().size(),
                BambooEntities.ENTITIES.getEntries().size(),
                BambooMenus.MENUS.getEntries().size(),
                BambooParticles.PARTICLES.getEntries().size());
    }
}
