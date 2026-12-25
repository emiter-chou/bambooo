package ruby.bamboo.block;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.DyeItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.level.redstone.Orientation;
import net.minecraft.world.phys.BlockHitResult;
import org.jspecify.annotations.Nullable;
import ruby.bamboo.core.config.SpringConfig;
import ruby.bamboo.core.init.BambooBlocks;

/** 溫泉源。右鍵開關；開啟後從正上方湧出溫泉水，關閉後水會逐漸乾掉。染料可改變水色。 */
public class SpringBlock extends Block {
    public static final BooleanProperty ACTIVE = BooleanProperty.create("active");
    public static final EnumProperty<SpringColor> COLOR = EnumProperty.create("color", SpringColor.class);

    public SpringBlock(BlockBehaviour.Properties props) {
        super(props);
        this.registerDefaultState(this.stateDefinition.any().setValue(ACTIVE, false).setValue(COLOR, SpringColor.DEFAULT));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        super.createBlockStateDefinition(builder);
        builder.add(ACTIVE, COLOR);
    }

    /** 換色並立刻套用到這個源頭供應的所有水；黑色等於還原。 */
    static boolean dye(Level level, BlockPos pos, BlockState state, @Nullable DyeColor dye) {
        SpringColor color = dye == null ? null : dye == DyeColor.BLACK ? SpringColor.DEFAULT : SpringColor.fromDye(dye);
        if (color == null || state.getValue(COLOR) == color) {
            return false;
        }
        level.setBlock(pos, state.setValue(COLOR, color), 3);
        SpringWaterBlock.recolor(level, pos, color);
        level.playSound(null, pos, SoundEvents.DYE_USE, SoundSource.BLOCKS, 0.8F, 1.0F);
        return true;
    }

    @Override
    protected InteractionResult useItemOn(ItemStack held, BlockState state, Level level, BlockPos pos,
            Player player, InteractionHand hand, BlockHitResult hit) {
        if (held.getItem() instanceof DyeItem) {
            if (!level.isClientSide() && dye(level, pos, state, held.get(DataComponents.DYE))) {
                held.consume(1, player);
            }
            return InteractionResult.SUCCESS;
        }
        return InteractionResult.TRY_WITH_EMPTY_HAND;
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
        if (!level.isClientSide()) {
            // 水的 updateShape 會被喚醒，發現源頭關閉後自行蒸發
            level.setBlock(pos, state.cycle(ACTIVE), 3);
        }
        return InteractionResult.SUCCESS;
    }

    @Override
    protected void onPlace(BlockState state, Level level, BlockPos pos, BlockState oldState, boolean movedByPiston) {
        super.onPlace(state, level, pos, oldState, movedByPiston);
        schedule(state, level, pos);
    }

    @Override
    protected void neighborChanged(BlockState state, Level level, BlockPos pos, Block block, @Nullable Orientation orientation,
            boolean movedByPiston) {
        super.neighborChanged(state, level, pos, block, orientation, movedByPiston);
        schedule(state, level, pos);
    }

    private void schedule(BlockState state, Level level, BlockPos pos) {
        if (!level.isClientSide() && state.getValue(ACTIVE)) {
            level.scheduleTick(pos, this, SpringConfig.COMMON.sourceTickDelay.get());
        }
    }

    @Override
    protected void tick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
        if (!state.getValue(ACTIVE)) {
            return;
        }
        BlockPos above = pos.above();
        // 已有水時由水自己漲到滿；被其他方塊堵住則關閉
        if (level.isEmptyBlock(above)) {
            level.setBlock(above, SpringWaterBlock.fresh(Direction.DOWN, state.getValue(COLOR)), 3);
        } else if (!level.getBlockState(above).is(BambooBlocks.SPRING_WATER.get())) {
            level.setBlock(pos, state.setValue(ACTIVE, false), 3);
        }
    }

    @Override
    public void animateTick(BlockState state, Level level, BlockPos pos, RandomSource rand) {
        if (rand.nextInt(3) == 0 && level.isEmptyBlock(pos.above())) {
            double x = pos.getX() + 0.2D + rand.nextDouble() * 0.6D;
            double y = pos.getY() + 1.05D;
            double z = pos.getZ() + 0.2D + rand.nextDouble() * 0.6D;
            level.addParticle(ParticleTypes.CLOUD, x, y, z, 0.0D, 0.05D, 0.0D);
        }
    }
}
