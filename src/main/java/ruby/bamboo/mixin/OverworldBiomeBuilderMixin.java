package ruby.bamboo.mixin;

import com.mojang.datafixers.util.Pair;
import java.util.function.Consumer;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.biome.Biomes;
import net.minecraft.world.level.biome.Climate;
import net.minecraft.world.level.biome.OverworldBiomeBuilder;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

/**
 * 把偏冷氣候的森林換成秋之森（約為全部森林氣候點的三分之一）。
 * 主世界的生態域配置寫死在程式裡，datapack 與 NeoForge 都沒有可用的插入點。
 * 舊版是照產生順序取前三分之一；改用溫度判斷，讓秋之森成片出現並夾在一般森林與寒帶之間。
 */
@Mixin(OverworldBiomeBuilder.class)
public abstract class OverworldBiomeBuilderMixin {
    @Unique
    private static final ResourceKey<Biome> bamboomod$AUTUMN_FOREST =
            ResourceKey.create(Registries.BIOME, Identifier.fromNamespaceAndPath("bamboomod", "autumn_forest"));

    /** 原版第二個溫度帶是 -0.45～-0.15。 */
    @Unique
    private static final long bamboomod$COOL = Climate.quantizeCoord(-0.15F);

    @ModifyVariable(method = "addBiomes", at = @At("HEAD"), argsOnly = true)
    private Consumer<Pair<Climate.ParameterPoint, ResourceKey<Biome>>> bamboomod$addAutumnForest(
            Consumer<Pair<Climate.ParameterPoint, ResourceKey<Biome>>> biomes) {
        return pair -> biomes.accept(pair.getSecond().equals(Biomes.FOREST) && pair.getFirst().temperature().max() <= bamboomod$COOL
                ? Pair.of(pair.getFirst(), bamboomod$AUTUMN_FOREST) : pair);
    }
}
