package ruby.bamboo.block;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.attribute.BedRule;
import net.minecraft.world.attribute.EnvironmentAttribute;
import net.minecraft.world.attribute.EnvironmentAttributes;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.AbstractBedBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BedPart;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.jspecify.annotations.Nullable;
import ruby.bamboo.core.init.BambooEntities;
import ruby.bamboo.entity.ChairEntity;
import ruby.bamboo.util.Sky;

/** 棉被：晚上睡覺，白天坐著時每五秒快轉一分鐘。 */
public class HutonBlock extends AbstractBedBlock {
    private static final VoxelShape SHAPE = Block.box(0.0D, 0.0D, 0.0D, 16.0D, 4.0D, 16.0D);
    private static final int SKIP_INTERVAL = 100;
    private static final int SKIP_TICKS = 1200;

    public HutonBlock(BlockBehaviour.Properties properties) {
        super(properties);
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(FACING, PART, OCCUPIED);
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return SHAPE;
    }

    @Override
    protected EnvironmentAttribute<BedRule> getBedEnvironmentAttribute() {
        return EnvironmentAttributes.BED_RULE;
    }

    /** 不能睡覺的維度只顯示訊息，不會爆炸。 */
    @Override
    protected InteractionResult destroyOnUse(BlockState state, Level level, BlockPos pos, Player player) {
        return InteractionResult.SUCCESS_SERVER;
    }

    @Override
    protected void destroyOnLeave(Level level, BlockPos pos) {
    }

    private static boolean hasFloor(LevelReader level, BlockPos pos) {
        return level.getBlockState(pos.below()).isFaceSturdy(level, pos.below(), Direction.UP);
    }

    @Override
    protected boolean canSurvive(BlockState state, LevelReader level, BlockPos pos) {
        return hasFloor(level, pos);
    }

    @Override
    public @Nullable BlockState getStateForPlacement(BlockPlaceContext context) {
        BlockState state = super.getStateForPlacement(context);
        return state != null && hasFloor(context.getLevel(), context.getClickedPos().relative(state.getValue(FACING))) ? state : null;
    }

    @Override
    public void setPlacedBy(Level level, BlockPos pos, BlockState state, @Nullable LivingEntity placer, ItemStack stack) {
        super.setPlacedBy(level, pos, state, placer, stack);
        if (!level.isClientSide()) {
            level.setBlock(pos.relative(state.getValue(FACING)), state.setValue(PART, BedPart.HEAD), 3);
            level.updateNeighborsAt(pos, Blocks.AIR);
            state.updateNeighbourShapes(level, pos, 3);
        }
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
        if (state.getValue(OCCUPIED) || !level.isBrightOutside()) {
            return super.useWithoutItem(state, level, pos, player, hit);
        }
        if (!level.isClientSide() && !player.isPassenger()) {
            BlockPos foot = state.getValue(PART) == BedPart.FOOT ? pos : pos.relative(state.getValue(FACING).getOpposite());
            ChairEntity chair = new ChairEntity(BambooEntities.HUTON_CHAIR.get(), level);
            chair.setPos(foot.getX() + 0.5D, foot.getY(), foot.getZ() + 0.5D);
            chair.setListener(HutonBlock::skipTime);
            level.addFreshEntity(chair);
            player.startRiding(chair);
        }
        return InteractionResult.SUCCESS;
    }

    private static void skipTime(ServerLevel level, ChairEntity chair) {
        if (chair.tickCount % SKIP_INTERVAL != 0 || level.dimensionType().defaultClock().isEmpty()) {
            return;
        }
        long time = Sky.dayTime(level) + SKIP_TICKS;
        level.clockManager().setTotalTicks(level.dimensionType().defaultClock().get(), time);
        var weather = level.getWeatherData();
        if (weather.isRaining() && weather.getRainTime() > SKIP_TICKS) {
            weather.setRainTime(weather.getRainTime() - SKIP_TICKS);
        }
        if (weather.isThundering() && weather.getThunderTime() > SKIP_TICKS) {
            weather.setThunderTime(weather.getThunderTime() - SKIP_TICKS);
        }
        if (chair.getFirstPassenger() instanceof Player player) {
            long clock = (time + 6000L) % 24000L;
            MutableComponent text = Component.literal(String.format("%d:%02d", clock / 1000L, clock % 1000L * 60L / 1000L));
            if (weather.isRaining()) {
                text.append(" ").append(Component.translatable("message.bamboomod.huton.rain", weather.getRainTime()));
            }
            if (weather.isThundering()) {
                text.append(" ").append(Component.translatable("message.bamboomod.huton.thunder", weather.getThunderTime()));
            }
            player.sendOverlayMessage(text);
        }
    }
}
