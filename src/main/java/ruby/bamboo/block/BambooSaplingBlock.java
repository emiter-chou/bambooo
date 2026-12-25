package ruby.bamboo.block;

import java.util.function.Supplier;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.util.random.Weighted;
import net.minecraft.util.random.WeightedList;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SaplingBlock;
import net.minecraft.world.level.block.grower.TreeGrower;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.feature.Feature;
import org.jspecify.annotations.Nullable;
import ruby.bamboo.BambooMod;
import ruby.bamboo.worldgen.GiantTreeGen;

/** 樹苗：一般 9 成、大樹 1 成（與世界生成同一份設定）；十字形種 5 株時，中央那株會長成巨木。 */
public class BambooSaplingBlock extends SaplingBlock {
    private final @Nullable Supplier<? extends Block> giantLog;
    private final @Nullable Supplier<? extends Block> giantLeaves;

    /** @param giantLog 巨木的原木；不能長成巨木時為 null */
    public BambooSaplingBlock(String tree, @Nullable Supplier<? extends Block> giantLog,
            @Nullable Supplier<? extends Block> giantLeaves, BlockBehaviour.Properties props) {
        super(grower(tree), props);
        this.giantLog = giantLog;
        this.giantLeaves = giantLeaves;
    }

    static ResourceKey<Feature> feature(String name) {
        return ResourceKey.create(Registries.FEATURE, Identifier.fromNamespaceAndPath(BambooMod.MOD_ID, name));
    }

    private static TreeGrower grower(String tree) {
        return new TreeGrower(
                WeightedList.of(new Weighted<>(feature(tree), 9), new Weighted<>(feature(tree + "_big"), 1)),
                WeightedList.of(), WeightedList.of(), feature(tree));
    }

    @Override
    public void advanceTree(ServerLevel level, BlockPos pos, BlockState state, RandomSource random) {
        if (state.getValue(STAGE) != 0 && this.giantLog != null && this.giantLeaves != null) {
            if (GiantTreeGen.isLargeTree(level, pos, state)) {
                if (GiantTreeGen.generate(level, pos, random, this.giantLog.get().defaultBlockState(), this.giantLeaves.get().defaultBlockState())) {
                    return;
                }
            } else if (GiantTreeGen.hasNextSapling(level, pos, state)) {
                return;
            }
        }
        super.advanceTree(level, pos, state, random);
    }
}
