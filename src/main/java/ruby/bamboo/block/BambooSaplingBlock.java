package ruby.bamboo.block;

import java.util.function.Supplier;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.BonemealSource;
import net.minecraft.world.level.block.LeavesBlock;
import net.minecraft.world.level.block.SaplingBlock;
import net.minecraft.world.level.block.grower.TreeGrower;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;

public class BambooSaplingBlock extends SaplingBlock {
    private final Supplier<? extends Block> logSupplier;
    private final Supplier<? extends Block> leafSupplier;
    private final boolean isSakura;

    public BambooSaplingBlock(Supplier<? extends Block> logSupplier, Supplier<? extends Block> leafSupplier,
            boolean isSakura, BlockBehaviour.Properties props) {
        super(TreeGrower.OAK, props);
        this.logSupplier = logSupplier;
        this.leafSupplier = leafSupplier;
        this.isSakura = isSakura;
    }

    @Override
    public boolean isValidBonemealTarget(LevelReader level, BlockPos pos, BlockState state, BonemealSource source) {
        for (int y = 1; y <= 5; y++) {
            BlockPos check = pos.above(y);
            if (!level.isInsideBuildHeight(check)) {
                return false;
            }
            BlockState s = level.getBlockState(check);
            if (!s.isAir() && !s.canBeReplaced() && !(s.getBlock() instanceof LeavesBlock)) {
                return false;
            }
        }
        return true;
    }

    @Override
    public void advanceTree(ServerLevel level, BlockPos pos, BlockState state, RandomSource random) {
        if (state.getValue(STAGE) == 0) {
            level.setBlock(pos, state.cycle(STAGE), 260);
            return;
        }
        boolean big = random.nextInt(5) == 0;
        int height = big ? 7 + random.nextInt(3) : 4 + random.nextInt(3);

        BlockState logState = logSupplier.get().defaultBlockState();
        BlockState leafState = leafSupplier.get().defaultBlockState();
        if (leafState.hasProperty(LeavesBlock.PERSISTENT)) {
            leafState = leafState.setValue(LeavesBlock.PERSISTENT, false);
        }
        if (isSakura && leafState.hasProperty(SakuraLeaveBlock.COLOR)) {
            SakuraLeaveColor color = random.nextBoolean() ? SakuraLeaveColor.PINK : SakuraLeaveColor.WHITE;
            leafState = leafState.setValue(SakuraLeaveBlock.COLOR, color);
        }

        // Remove sapling before placing trunk
        level.removeBlock(pos, false);

        // Canopy around top
        int canopyRadius = big ? 3 : 2;
        int canopyStart = height - (big ? 4 : 2);
        for (int dy = canopyStart; dy <= height + 1; dy++) {
            int layer = dy - canopyStart;
            int r;
            if (dy == height + 1) {
                r = 1;
            } else if (dy == height) {
                r = big ? 2 : 1;
            } else {
                r = canopyRadius - (layer == 0 && big ? 1 : 0);
            }
            for (int dx = -r; dx <= r; dx++) {
                for (int dz = -r; dz <= r; dz++) {
                    if (Math.abs(dx) == r && Math.abs(dz) == r && (dy >= height || random.nextInt(2) == 0)) {
                        continue;
                    }
                    BlockPos lp = pos.offset(dx, dy, dz);
                    if (canReplace(level, lp)) {
                        level.setBlock(lp, leafState, 3);
                    }
                }
            }
        }

        // Trunk
        for (int y = 0; y < height; y++) {
            BlockPos tp = pos.above(y);
            if (canReplace(level, tp)) {
                level.setBlock(tp, logState, 3);
            }
        }

        // Optional simple branches for big trees
        if (big) {
            int[][] dirs = {{1, 0}, {-1, 0}, {0, 1}, {0, -1}};
            for (int[] d : dirs) {
                if (random.nextBoolean()) {
                    BlockPos bp = pos.offset(d[0], height - 2, d[1]);
                    if (canReplace(level, bp)) {
                        level.setBlock(bp, logState, 3);
                    }
                }
            }
        }
    }

    private static boolean canReplace(ServerLevel level, BlockPos pos) {
        if (!level.isInsideBuildHeight(pos)) {
            return false;
        }
        BlockState s = level.getBlockState(pos);
        return s.isAir() || s.canBeReplaced() || s.getBlock() instanceof LeavesBlock;
    }
}
