package ruby.bamboo.block;

import java.util.ArrayDeque;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.InsideBlockEffectApplier;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.DyeItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.ScheduledTickAccess;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.LiquidBlock;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.level.material.FlowingFluid;
import net.minecraft.world.level.redstone.Orientation;
import org.jspecify.annotations.Nullable;
import ruby.bamboo.core.config.SpringConfig;
import ruby.bamboo.core.init.BambooBlocks;
import ruby.bamboo.core.init.SpringFluids;
import net.minecraft.world.level.material.FluidState;

/**
 * 溫泉水。不使用原版的流體擴散：每格以 PARENT_DIR 指向供水來源，沿著它可以走回溫泉源。
 * 源頭開啟時擴散並漲水，走不回開啟中的源頭時逐格乾掉。水位穩定後不再排程，由鄰格變化喚醒。
 * <p>
 * 水量 1～7（7 為滿）存在原版的 LEVEL：滿水是 0（源頭高度），其餘是 8 - 水量。
 */
public class SpringWaterBlock extends LiquidBlock {
    public static final EnumProperty<Direction> PARENT_DIR = EnumProperty.create("parent_dir", Direction.class);
    /** 水色跟著源頭走；存在方塊狀態裡，client 不必回頭找源頭。 */
    public static final EnumProperty<SpringColor> COLOR = SpringBlock.COLOR;
    private static final int FULL = 7;

    private record Source(BlockPos pos, BlockState state, int depth) {
    }

    public SpringWaterBlock(FlowingFluid fluid, BlockBehaviour.Properties props) {
        super(fluid, props);
        this.registerDefaultState(this.defaultBlockState().setValue(PARENT_DIR, Direction.DOWN).setValue(COLOR, SpringColor.DEFAULT));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        super.createBlockStateDefinition(builder);
        builder.add(PARENT_DIR, COLOR);
    }

    @Override
    protected FluidState getFluidState(BlockState state) {
        SpringColor color = state.getValue(COLOR);
        return super.getFluidState(state).setValue(SpringFluids.SpringFluid.DYED, color != SpringColor.DEFAULT && color != SpringColor.VANILLA);
    }

    static BlockState fresh(Direction parent, SpringColor color) {
        return withAmount(BambooBlocks.SPRING_WATER.get().defaultBlockState(), 1).setValue(PARENT_DIR, parent).setValue(COLOR, color);
    }

    public static int amount(BlockState state) {
        int level = state.getValue(LEVEL);
        return level == 0 ? FULL : Math.clamp(8 - level, 1, FULL);
    }

    private static BlockState withAmount(BlockState state, int amount) {
        return state.setValue(LEVEL, amount >= FULL ? 0 : 8 - amount);
    }

    /** 沿供水方向走回溫泉源；斷掉時回傳 null。 */
    @Nullable
    private Source findSource(LevelReader level, BlockPos pos, BlockState state) {
        BlockPos.MutableBlockPos cur = pos.mutable();
        int limit = SpringConfig.COMMON.maxSpreadRadius.get() + 1;
        for (int depth = 0; depth <= limit; depth++) {
            cur.move(state.getValue(PARENT_DIR));
            if (!level.hasChunkAt(cur)) {
                return null;
            }
            state = level.getBlockState(cur);
            if (state.getBlock() instanceof SpringBlock) {
                return new Source(cur.immutable(), state, depth);
            }
            if (!state.is(this)) {
                return null;
            }
        }
        return null;
    }

    @Override
    protected void tick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
        Source source = findSource(level, pos, state);
        int amount = amount(state);
        if (source == null || !source.state.getValue(SpringBlock.ACTIVE)) {
            if (amount <= 1) {
                level.setBlock(pos, Blocks.AIR.defaultBlockState(), 3);
            } else {
                level.setBlock(pos, withAmount(state, amount - 1), 3);
                level.scheduleTick(pos, this, SpringConfig.COMMON.evaporationDelay.get());
            }
            return;
        }
        SpringColor color = source.state.getValue(SpringBlock.COLOR);
        BlockState updated = state.setValue(COLOR, color);
        if (amount < maxAmount(pos, source.pos)) {
            updated = withAmount(updated, amount + 1);
            level.scheduleTick(pos, this, SpringConfig.COMMON.waterTickDelay.get());
        }
        if (updated != state) {
            level.setBlock(pos, updated, 3);
        }
        if (amount > 1 && source.depth < SpringConfig.COMMON.maxSpreadRadius.get()) {
            spread(level, pos, source.pos, color);
        }
    }

    /** 往四周與下方擴散。可含水的方塊視為固體，不會被淹沒。 */
    private static void spread(ServerLevel level, BlockPos pos, BlockPos source, SpringColor color) {
        for (Direction dir : Direction.values()) {
            BlockPos to = pos.relative(dir);
            if (dir == Direction.UP || !level.isInsideBuildHeight(to) || !level.isLoaded(to)
                    || horizontalDistance(to, source) > SpringConfig.COMMON.maxSpreadRadius.get()) {
                continue;
            }
            BlockState there = level.getBlockState(to);
            if (there.is(BambooBlocks.SPRING_WATER.get()) || there.hasProperty(BlockStateProperties.WATERLOGGED)
                    || !there.isAir() && !there.canBeReplaced()) {
                continue;
            }
            level.setBlock(to, fresh(dir.getOpposite(), color), 3);
        }
    }

    private static int horizontalDistance(BlockPos a, BlockPos b) {
        return Math.abs(a.getX() - b.getX()) + Math.abs(a.getZ() - b.getZ());
    }

    /** 離源頭越遠水位越低：中心 7，到擴散半徑時為 1。 */
    private static int maxAmount(BlockPos pos, BlockPos source) {
        int radius = SpringConfig.COMMON.maxSpreadRadius.get();
        int distance = horizontalDistance(pos, source);
        return distance == 0 ? FULL : distance >= radius ? 1 : Math.max(1, FULL - distance * 6 / radius);
    }

    /** 只替換由這個源頭供水的水，不影響與其他溫泉相接的部分。 */
    static void recolor(Level level, BlockPos source, SpringColor color) {
        ArrayDeque<BlockPos> queue = new ArrayDeque<>();
        queue.add(source);
        while (!queue.isEmpty()) {
            BlockPos cur = queue.poll();
            for (Direction dir : Direction.values()) {
                BlockPos next = cur.relative(dir);
                if (!level.isLoaded(next)) {
                    continue;
                }
                BlockState state = level.getBlockState(next);
                if (state.is(BambooBlocks.SPRING_WATER.get()) && state.getValue(PARENT_DIR) == dir.getOpposite()
                        && state.getValue(COLOR) != color) {
                    level.setBlock(next, state.setValue(COLOR, color), 2 | 16);
                    queue.add(next);
                }
            }
        }
    }

    // 以下三個都不呼叫 super：原版會排程流體 tick，讓水自行流動

    @Override
    protected void onPlace(BlockState state, Level level, BlockPos pos, BlockState oldState, boolean movedByPiston) {
        if (!level.isClientSide()) {
            level.scheduleTick(pos, this, SpringConfig.COMMON.waterTickDelay.get());
        }
    }

    @Override
    protected BlockState updateShape(BlockState state, LevelReader level, ScheduledTickAccess ticks, BlockPos pos,
            Direction direction, BlockPos neighbourPos, BlockState neighbourState, RandomSource random) {
        ticks.scheduleTick(pos, this, SpringConfig.COMMON.waterTickDelay.get());
        return state;
    }

    @Override
    protected void neighborChanged(BlockState state, Level level, BlockPos pos, Block block, @Nullable Orientation orientation,
            boolean movedByPiston) {
    }

    /** 和舊版一樣：汲出普通的水，溫泉不會因此減少。 */
    @Override
    public ItemStack pickupBlock(@Nullable LivingEntity user, LevelAccessor level, BlockPos pos, BlockState state) {
        return new ItemStack(Items.WATER_BUCKET);
    }

    @Override
    protected void entityInside(BlockState state, Level level, BlockPos pos, Entity entity, InsideBlockEffectApplier applier, boolean intersects) {
        super.entityInside(state, level, pos, entity, applier, intersects);
        if (!level.isClientSide() && entity instanceof ItemEntity item && item.getItem().getItem() instanceof DyeItem) {
            Source source = findSource(level, pos, state);
            ItemStack stack = item.getItem().copy();
            if (source != null && SpringBlock.dye(level, source.pos, source.state, stack.get(DataComponents.DYE))) {
                stack.shrink(1);
                item.setItem(stack);
                if (stack.isEmpty()) {
                    item.discard();
                }
            }
        }
    }

    @Override
    public void animateTick(BlockState state, Level level, BlockPos pos, RandomSource rand) {
        if (rand.nextInt(20) == 0 && level.isEmptyBlock(pos.above())) {
            double x = pos.getX() + 0.2D + rand.nextDouble() * 0.6D;
            double z = pos.getZ() + 0.2D + rand.nextDouble() * 0.6D;
            level.addParticle(ParticleTypes.CLOUD, x, pos.getY() + 1.05D, z, 0.0D, 0.03D, 0.0D);
        }
    }
}
