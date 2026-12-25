package ruby.bamboo.core.init;

import com.google.common.collect.ImmutableSet;
import it.unimi.dsi.fastutil.ints.Int2ObjectMap;
import it.unimi.dsi.fastutil.ints.Int2ObjectOpenHashMap;
import java.util.Set;
import java.util.function.IntFunction;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.entity.ai.village.poi.PoiType;
import net.minecraft.world.entity.npc.villager.VillagerProfession;
import net.minecraft.world.item.trading.TradeSet;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;
import ruby.bamboo.BambooMod;

public final class BambooVillagers {
    public static final DeferredRegister<PoiType> POI_TYPES =
            DeferredRegister.create(Registries.POINT_OF_INTEREST_TYPE, BambooMod.MOD_ID);
    public static final DeferredRegister<VillagerProfession> PROFESSIONS =
            DeferredRegister.create(Registries.VILLAGER_PROFESSION, BambooMod.MOD_ID);

    public static final ResourceKey<PoiType> ASOBININ_POI_KEY = ResourceKey.create(
            Registries.POINT_OF_INTEREST_TYPE, Identifier.fromNamespaceAndPath(BambooMod.MOD_ID, "asobinin"));
    public static final DeferredHolder<PoiType, PoiType> ASOBININ_POI = POI_TYPES.register("asobinin",
            () -> new PoiType(gachaStates(), 1, 1));
    public static final DeferredHolder<VillagerProfession, VillagerProfession> ASOBININ = PROFESSIONS.register("asobinin",
            () -> new VillagerProfession(
                    Component.translatable("entity.minecraft.villager.bamboomod.asobinin"),
                    (Holder<PoiType> poi) -> poi.is(ASOBININ_POI_KEY),
                    (Holder<PoiType> poi) -> poi.is(ASOBININ_POI_KEY),
                    ImmutableSet.of(), ImmutableSet.of(), null, tradeSets(level -> "asobinin/level_" + level)));

    public static final ResourceKey<PoiType> FISH_COLLECTOR_POI_KEY = ResourceKey.create(
            Registries.POINT_OF_INTEREST_TYPE, Identifier.fromNamespaceAndPath(BambooMod.MOD_ID, "fish_collector"));
    public static final DeferredHolder<PoiType, PoiType> FISH_COLLECTOR_POI = POI_TYPES.register("fish_collector",
            () -> new PoiType(fishTrapStates(), 1, 1));
    public static final DeferredHolder<VillagerProfession, VillagerProfession> FISH_COLLECTOR = PROFESSIONS.register("fish_collector",
            () -> new VillagerProfession(
                    Component.translatable("entity.minecraft.villager.bamboomod.fish_collector"),
                    (Holder<PoiType> poi) -> poi.is(FISH_COLLECTOR_POI_KEY),
                    (Holder<PoiType> poi) -> poi.is(FISH_COLLECTOR_POI_KEY),
                    ImmutableSet.of(), ImmutableSet.of(), null, tradeSets(level -> "fish_collector")));

    private static Int2ObjectMap<ResourceKey<TradeSet>> tradeSets(IntFunction<String> path) {
        Int2ObjectMap<ResourceKey<TradeSet>> sets = new Int2ObjectOpenHashMap<>();
        for (int level = 1; level <= 5; level++) {
            sets.put(level, ResourceKey.create(Registries.TRADE_SET,
                    Identifier.fromNamespaceAndPath(BambooMod.MOD_ID, path.apply(level))));
        }
        return sets;
    }

    private static Set<BlockState> gachaStates() {
        ImmutableSet.Builder<BlockState> builder = ImmutableSet.builder();
        for (Block block : new Block[]{BambooBlocks.GACHA.get(), BambooBlocks.GACHA_BLUE.get()}) {
            builder.addAll(block.getStateDefinition().getPossibleStates());
        }
        return builder.build();
    }

    private static Set<BlockState> fishTrapStates() {
        return ImmutableSet.copyOf(BambooBlocks.FISH_TRAP.get().getStateDefinition().getPossibleStates());
    }

    private BambooVillagers() {
    }
}
