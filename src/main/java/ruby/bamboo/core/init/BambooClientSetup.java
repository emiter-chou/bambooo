package ruby.bamboo.core.init;

import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.renderer.entity.LlamaRenderer;
import ruby.bamboo.client.renderer.CampfireItemRenderer;
import ruby.bamboo.client.renderer.DolphinCompanionRenderer;
import ruby.bamboo.client.renderer.FireflyRenderer;
import ruby.bamboo.client.renderer.CutBlockItemRenderer;
import ruby.bamboo.client.renderer.FigureItemRenderer;
import net.minecraft.client.core.registries.BuiltInClientRegistries;
import net.minecraft.core.Direction;
import ruby.bamboo.block.BambooPotBlock;
import ruby.bamboo.client.BambooItemTint;
import net.minecraft.world.entity.player.Player;
import ruby.bamboo.client.renderer.FirecrackerRenderer;
import ruby.bamboo.client.renderer.ShurikenRenderer;
import java.util.List;
import java.util.Set;
import net.minecraft.client.color.block.BlockTintSource;
import net.minecraft.client.core.registries.ClientRegistries;
import net.minecraft.client.gui.screens.MenuScreens;
import net.minecraft.client.particle.ParticleResources;
import net.minecraft.client.renderer.block.BlockAndTintGetter;
import net.minecraft.client.renderer.block.FluidModel;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.ThrownItemRenderer;
import net.minecraft.client.resources.model.sprite.Material;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.Identifier;
import net.minecraft.util.ARGB;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.Property;
import net.minecraft.world.level.material.FluidState;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.RegisterColorHandlersEvent;
import net.neoforged.neoforge.client.event.RegisterFluidModelsEvent;
import net.neoforged.neoforge.client.fluid.FluidTintSource;
import net.minecraft.client.entity.ClientAvatarEntity;
import net.minecraft.client.renderer.entity.state.AvatarRenderState;
import net.minecraft.world.entity.Avatar;
import net.neoforged.neoforge.client.renderstate.AvatarRenderStateModifier;
import net.neoforged.neoforge.client.renderstate.RegisterRenderStateModifiersEvent;
import net.neoforged.neoforge.registries.DeferredBlock;
import net.neoforged.neoforge.registries.RegisterEvent;
import ruby.bamboo.BambooMod;
import ruby.bamboo.block.LeafColor;
import ruby.bamboo.block.IndLightBlock;
import ruby.bamboo.block.SakuraLeaveBlock;
import ruby.bamboo.block.SpringColor;
import ruby.bamboo.block.SpringWaterBlock;
import ruby.bamboo.block.entity.PlantedBlockRenderer;
import ruby.bamboo.block.entity.CampfireBlockRenderer;
import ruby.bamboo.block.entity.CutBlockRenderer;
import ruby.bamboo.block.entity.FireflyBottleRenderer;
import ruby.bamboo.block.entity.GachaBlockRenderer;
import ruby.bamboo.block.entity.MillBlockRenderer;
import ruby.bamboo.block.entity.MillStoneBlockRenderer;
import ruby.bamboo.block.entity.MiniatureBlockRenderer;
import ruby.bamboo.block.entity.SlideDoorBlockRenderer;
import ruby.bamboo.block.entity.WallShelfBlockRenderer;
import ruby.bamboo.client.particle.PetalParticle;
import ruby.bamboo.client.renderer.BambooArrowRenderer;
import ruby.bamboo.client.renderer.EmptyEntityRenderer;
import ruby.bamboo.client.renderer.FigureRenderer;
import ruby.bamboo.client.renderer.FishingBobberRenderer;
import ruby.bamboo.client.renderer.KaginawaHookRenderer;
import ruby.bamboo.client.renderer.KakezikuRenderer;
import ruby.bamboo.client.renderer.TransformRenderHandler;
import ruby.bamboo.client.renderer.ZabutonRenderer;
import ruby.bamboo.core.config.SpringConfig;
import ruby.bamboo.gui.CampfireMenu;
import ruby.bamboo.gui.CampfireScreen;
import ruby.bamboo.gui.FishTrapMenu;
import ruby.bamboo.gui.FishTrapScreen;
import ruby.bamboo.gui.MillStoneMenu;
import ruby.bamboo.gui.MillStoneScreen;
import ruby.bamboo.gui.SackMenu;
import ruby.bamboo.gui.SackScreen;

@EventBusSubscriber(modid = BambooMod.MOD_ID, value = Dist.CLIENT)
public final class BambooClientSetup {
    /** 每次建立網格時讀取設定，切換葉色後重繪即可生效。 */
    private static BlockTintSource leafTint(LeafColor leaf) {
        return new BlockTintSource() {
            @Override
            public int color(BlockState state) {
                return ARGB.opaque(leaf.rgb());
            }

            @Override
            public Set<Property<?>> relevantProperties() {
                return Set.of();
            }
        };
    }

    private static BlockTintSource constantTint(int rgb) {
        int opaque = ARGB.opaque(rgb);
        return new BlockTintSource() {
            @Override
            public int color(BlockState state) {
                return opaque;
            }

            @Override
            public Set<Property<?>> relevantProperties() {
                return Set.of();
            }
        };
    }

    @SubscribeEvent
    public static void registerItemTints(RegisterEvent event) {
        event.register(BuiltInClientRegistries.ITEM_TINT_SOURCE_TYPE.key(),
                Identifier.fromNamespaceAndPath(BambooMod.MOD_ID, "item_content"), () -> BambooItemTint.MAP_CODEC);
        event.register(BuiltInClientRegistries.SPECIAL_MODEL_RENDERER_TYPE.key(),
                Identifier.fromNamespaceAndPath(BambooMod.MOD_ID, "figure"), () -> FigureItemRenderer.Unbaked.MAP_CODEC);
        event.register(BuiltInClientRegistries.SPECIAL_MODEL_RENDERER_TYPE.key(),
                Identifier.fromNamespaceAndPath(BambooMod.MOD_ID, "campfire"), () -> CampfireItemRenderer.Unbaked.MAP_CODEC);
        event.register(BuiltInClientRegistries.SPECIAL_MODEL_RENDERER_TYPE.key(),
                Identifier.fromNamespaceAndPath(BambooMod.MOD_ID, "cut_block"), () -> CutBlockItemRenderer.Unbaked.MAP_CODEC);
    }

    @SubscribeEvent
    public static void registerBlockTints(RegisterColorHandlersEvent.BlockTintSources event) {
        event.register(List.of(new BlockTintSource() {
            @Override
            public int color(BlockState state) {
                return ARGB.opaque(state.getValue(SakuraLeaveBlock.COLOR).color);
            }

            @Override
            public Set<Property<?>> relevantProperties() {
                return Set.of(SakuraLeaveBlock.COLOR);
            }
        }), BambooBlocks.SAKURA_LEAVE.get());

        event.register(List.of(new BlockTintSource() {
            @Override
            public int color(BlockState state) {
                return ARGB.opaque(state.getValue(BambooPotBlock.COLOR).color);
            }

            @Override
            public Set<Property<?>> relevantProperties() {
                return Set.of(BambooPotBlock.COLOR);
            }
        }), BambooBlocks.BAMBOO_POT.get());

        event.register(List.of(leafTint(LeafColor.MAPLE)),
                BambooBlocks.MAPLE_LEAVE.get(), BambooBlocks.MAPLE_CARPET.get());
        event.register(List.of(leafTint(LeafColor.GINKGO)),
                BambooBlocks.GINKGO_LEAVE.get(), BambooBlocks.GINKGO_CARPET.get());
        event.register(List.of(leafTint(LeafColor.HINOKI)),
                BambooBlocks.HINOKI_LEAVE.get(), BambooBlocks.HINOKI_CARPET.get());

        for (DeferredBlock<IndLightBlock> block : BambooBlocks.INDLIGHTS) {
            event.register(List.of(constantTint(block.get().color.mapColor)), block.get());
        }
    }

    /** 溫泉水：用原版水的貼圖，顏色取自最近的溫泉源。 */
    @SubscribeEvent
    public static void registerFluidModels(RegisterFluidModelsEvent event) {
        event.register(SpringFluids.SPRING_WATER_SOURCE, new FluidModel.Unbaked(
                new Material(Identifier.withDefaultNamespace("block/water_still")),
                new Material(Identifier.withDefaultNamespace("block/water_flow")),
                new Material(Identifier.withDefaultNamespace("block/water_overlay")),
                new FluidTintSource() {
                    @Override
                    public int color(FluidState state) {
                        return springTint(SpringColor.DEFAULT);
                    }

                    @Override
                    public int colorInWorld(FluidState fluid, BlockState block, BlockAndTintGetter level, BlockPos pos) {
                        if (block.is(BambooBlocks.SPRING_WATER.get())) {
                            // 與相鄰的溫泉水平均，不同顏色的交界才不會是一條直線
                            int own = springTint(block.getValue(SpringWaterBlock.COLOR));
                            int r = ARGB.red(own);
                            int g = ARGB.green(own);
                            int b = ARGB.blue(own);
                            int count = 1;
                            for (Direction dir : Direction.Plane.HORIZONTAL) {
                                BlockState near = level.getBlockState(pos.relative(dir));
                                if (near.is(BambooBlocks.SPRING_WATER.get())) {
                                    int c = springTint(near.getValue(SpringWaterBlock.COLOR));
                                    r += ARGB.red(c);
                                    g += ARGB.green(c);
                                    b += ARGB.blue(c);
                                    count++;
                                }
                            }
                            return ARGB.color(r / count, g / count, b / count);
                        }
                        return color(fluid);
                    }

                    @Override
                    public Set<Property<?>> relevantProperties() {
                        return Set.of();
                    }
                }));
    }

    /** 染色後直接用染料色；未染色則是水色乘上設定檔的 tintColor。 */
    private static int springTint(SpringColor color) {
        if (color != SpringColor.DEFAULT && color != SpringColor.VANILLA) {
            return ARGB.opaque(color.color);
        }
        int tint = SpringConfig.COMMON_SPEC.isLoaded() ? SpringConfig.COMMON.tintColor.get() : 0xE0F8FF;
        return ARGB.multiply(ARGB.opaque(color.color), ARGB.opaque(tint));
    }

    @SubscribeEvent
    public static void registerRenderStateModifiers(RegisterRenderStateModifiersEvent event) {
        event.registerAvatarEntityModifier(new AvatarRenderStateModifier() {
            @Override
            public <T extends Avatar & ClientAvatarEntity> void accept(T avatar, AvatarRenderState renderState) {
                if (avatar instanceof Player player) {
                    renderState.setRenderData(TransformRenderHandler.DISGUISE, TransformRenderHandler.extract(player, renderState.partialTick));
                }
            }
        });
    }

    @SubscribeEvent
    @SuppressWarnings({"unchecked", "rawtypes"})
    public static void registerClientRenderers(RegisterEvent event) {
        event.register(ClientRegistries.BLOCK_ENTITY_RENDERER, helper -> {
            helper.register(BambooBlockEntities.SLIDE_DOOR_BE.getId(), (BlockEntityRendererProvider) SlideDoorBlockRenderer::new);
            helper.register(BambooBlockEntities.CAMPFIRE_BE.getId(), (BlockEntityRendererProvider) CampfireBlockRenderer::new);
            helper.register(BambooBlockEntities.MILL_BE.getId(), (BlockEntityRendererProvider) MillBlockRenderer::new);
            helper.register(BambooBlockEntities.MILL_STONE_BE.getId(), (BlockEntityRendererProvider) MillStoneBlockRenderer::new);
            helper.register(BambooBlockEntities.BAMBOO_POT_BE.getId(), (BlockEntityRendererProvider) PlantedBlockRenderer::new);
            helper.register(BambooBlockEntities.FLOWER_BED_BE.getId(), (BlockEntityRendererProvider) PlantedBlockRenderer::new);
            helper.register(BambooBlockEntities.WALL_SHELF_BE.getId(), (BlockEntityRendererProvider) WallShelfBlockRenderer::new);
            helper.register(BambooBlockEntities.FIREFLY_BOTTLE_BE.getId(), (BlockEntityRendererProvider) FireflyBottleRenderer::new);
            helper.register(BambooBlockEntities.GACHA_BE.getId(), (BlockEntityRendererProvider) GachaBlockRenderer::new);
            helper.register(BambooBlockEntities.MINIATURE_BE.getId(), (BlockEntityRendererProvider) MiniatureBlockRenderer::new);
            helper.register(BambooBlockEntities.CUT_BLOCK_BE.getId(), (BlockEntityRendererProvider) CutBlockRenderer::new);
        });
        event.register(ClientRegistries.MENU_SCREEN, helper -> {
            helper.register(BambooMenus.CAMPFIRE.getId(), (MenuScreens.ScreenConstructor<CampfireMenu, CampfireScreen>) CampfireScreen::new);
            helper.register(BambooMenus.MILL_STONE.getId(), (MenuScreens.ScreenConstructor<MillStoneMenu, MillStoneScreen>) MillStoneScreen::new);
            helper.register(BambooMenus.FISH_TRAP.getId(), (MenuScreens.ScreenConstructor<FishTrapMenu, FishTrapScreen>) FishTrapScreen::new);
            helper.register(BambooMenus.SACK.getId(), (MenuScreens.ScreenConstructor<SackMenu, SackScreen>) SackScreen::new);
        });
        event.register(ClientRegistries.ENTITY_RENDERER, helper -> {
            helper.register(BambooEntities.KAKEZIKU.getId(), (EntityRendererProvider) KakezikuRenderer::new);
            helper.register(BambooEntities.HUTON_CHAIR.getId(), (EntityRendererProvider) EmptyEntityRenderer::new);
            helper.register(BambooEntities.WIND.getId(), (EntityRendererProvider) EmptyEntityRenderer::new);
            helper.register(BambooEntities.KAGINAWA_HOOK.getId(), (EntityRendererProvider) KaginawaHookRenderer::new);
            helper.register(BambooEntities.BAMBOO_ARROW.getId(), (EntityRendererProvider) BambooArrowRenderer::new);
            helper.register(BambooEntities.TORCH_ARROW.getId(), (EntityRendererProvider) BambooArrowRenderer::new);
            helper.register(BambooEntities.LIGHT_ARROW.getId(), (EntityRendererProvider) BambooArrowRenderer::new);
            helper.register(BambooEntities.EXPLODE_ARROW.getId(), (EntityRendererProvider) BambooArrowRenderer::new);
            helper.register(BambooEntities.SHURIKEN.getId(), (EntityRendererProvider) ShurikenRenderer::new);
            helper.register(BambooEntities.FIRECRACKER.getId(), (EntityRendererProvider) FirecrackerRenderer::new);
            helper.register(BambooEntities.ZABUTON.getId(), (EntityRendererProvider) ZabutonRenderer::new);
            helper.register(BambooEntities.FISHING_BOBBER.getId(), (EntityRendererProvider) FishingBobberRenderer::new);
            helper.register(BambooEntities.CAPSULE_BALL.getId(), (EntityRendererProvider) ThrownItemRenderer::new);
            helper.register(BambooEntities.FIGURE.getId(), (EntityRendererProvider) FigureRenderer::new);
            helper.register(BambooEntities.FIREFLY.getId(), (EntityRendererProvider) FireflyRenderer::new);
            helper.register(BambooEntities.DOLPHIN_COMPANION.getId(), (EntityRendererProvider) DolphinCompanionRenderer::new);
            helper.register(BambooEntities.LLAMA_COMPANION.getId(), (EntityRendererProvider) ctx ->
                    new LlamaRenderer(ctx, ModelLayers.LLAMA, ModelLayers.LLAMA_BABY));
        });
        event.register(ClientRegistries.PARTICLE_PROVIDER, helper -> {
            helper.register(BambooParticles.PETAL_1.getId(),
                    ParticleResources.instantiateSpriteParticleRegistration(BambooParticles.PETAL_1.get(), PetalParticle.Provider::new));
            helper.register(BambooParticles.PETAL_2.getId(),
                    ParticleResources.instantiateSpriteParticleRegistration(BambooParticles.PETAL_2.get(), PetalParticle.Provider::new));
            helper.register(BambooParticles.PETAL_3.getId(),
                    ParticleResources.instantiateSpriteParticleRegistration(BambooParticles.PETAL_3.get(), PetalParticle.Provider::new));
        });
    }

    private BambooClientSetup() {
    }
}
