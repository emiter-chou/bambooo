package ruby.bamboo.worldgen;

import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.List;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderSet;
import net.minecraft.core.RegistryAccess;
import net.minecraft.core.registries.Registries;
import net.minecraft.tags.TagKey;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.levelgen.GenerationStep.Decoration;
import net.minecraft.world.level.levelgen.placement.PlacedFeature;
import net.neoforged.neoforge.common.world.BiomeModifier;
import net.neoforged.neoforge.common.world.ModifiableBiomeInfo;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.neoforged.neoforge.registries.NeoForgeRegistries;
import ruby.bamboo.BambooMod;

/**
 * 依多個生態系標籤的組合加入地物。
 * 不用 neoforge:or／and／not：它們會在平行解析時對同一個標籤登記監聽器，該清單不是執行緒安全的，
 * 偶爾會丟例外而讓世界無法載入（NeoForge 26.4.1.4-beta）。
 */
public record FilteredFeatures(List<TagKey<Biome>> anyOf, List<TagKey<Biome>> allOf, List<TagKey<Biome>> noneOf,
        HolderSet<PlacedFeature> features, Decoration step) implements BiomeModifier {
    public static final MapCodec<FilteredFeatures> CODEC = RecordCodecBuilder.mapCodec(i -> i.group(
            TagKey.hashedCodec(Registries.BIOME).listOf(1, Integer.MAX_VALUE).fieldOf("any_of").forGetter(FilteredFeatures::anyOf),
            TagKey.hashedCodec(Registries.BIOME).listOf().optionalFieldOf("all_of", List.of()).forGetter(FilteredFeatures::allOf),
            TagKey.hashedCodec(Registries.BIOME).listOf().optionalFieldOf("none_of", List.of()).forGetter(FilteredFeatures::noneOf),
            PlacedFeature.LIST_CODEC.fieldOf("features").forGetter(FilteredFeatures::features),
            Decoration.CODEC.fieldOf("step").forGetter(FilteredFeatures::step)
    ).apply(i, FilteredFeatures::new));

    public static final DeferredRegister<MapCodec<? extends BiomeModifier>> SERIALIZERS =
            DeferredRegister.create(NeoForgeRegistries.Keys.BIOME_MODIFIER_SERIALIZERS, BambooMod.MOD_ID);
    private static final DeferredHolder<MapCodec<? extends BiomeModifier>, MapCodec<FilteredFeatures>> TYPE =
            SERIALIZERS.register("filtered_features", () -> CODEC);

    public boolean matches(Holder<Biome> biome) {
        return anyOf.stream().anyMatch(biome::is) && allOf.stream().allMatch(biome::is) && noneOf.stream().noneMatch(biome::is);
    }

    @Override
    public void modify(RegistryAccess registries, Holder<Biome> biome, Phase phase, ModifiableBiomeInfo.BiomeInfo.Builder builder) {
        if (phase == Phase.ADD && matches(biome)) {
            features.forEach(feature -> builder.getGenerationSettings().addFeature(step, feature));
        }
    }

    @Override
    public MapCodec<? extends BiomeModifier> codec() {
        return TYPE.get();
    }
}
