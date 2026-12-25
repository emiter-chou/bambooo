package ruby.bamboo.block;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.DyeItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Mirror;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;
import ruby.bamboo.block.entity.BambooPotBlockEntity;

/** 竹盆：長條形，可染色；植物座標跟著盆的方向轉，蹲下時沿中線排列。 */
public class BambooPotBlock extends PlantedBlock {
    public static final VoxelShape SHAPE_NS = box(0.0D, 0.0D, 4.0D, 16.0D, 7.0D, 12.0D);
    public static final VoxelShape SHAPE_EW = box(4.0D, 0.0D, 0.0D, 12.0D, 7.0D, 16.0D);

    public static final EnumProperty<Direction> FACING = BlockStateProperties.HORIZONTAL_FACING;
    public static final EnumProperty<BambooPotColor> COLOR = EnumProperty.create("color", BambooPotColor.class);

    public BambooPotBlock(BlockBehaviour.Properties props) {
        super(props);
        this.registerDefaultState(this.stateDefinition.any()
                .setValue(ATTACHED, false)
                .setValue(FACING, Direction.NORTH)
                .setValue(COLOR, BambooPotColor.BROWN));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        super.createBlockStateDefinition(builder);
        builder.add(FACING, COLOR);
    }

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext ctx) {
        return this.defaultBlockState().setValue(FACING, ctx.getHorizontalDirection().getOpposite());
    }

    @Override
    protected BlockState rotate(BlockState state, Rotation rot) {
        return state.setValue(FACING, rot.rotate(state.getValue(FACING)));
    }

    @Override
    protected BlockState mirror(BlockState state, Mirror mirror) {
        return state.rotate(mirror.getRotation(state.getValue(FACING)));
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext ctx) {
        return state.getValue(FACING).getAxis() == Direction.Axis.X ? SHAPE_EW : SHAPE_NS;
    }

    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new BambooPotBlockEntity(pos, state);
    }

    @Override
    protected float[] toLocal(BlockState state, float x, float z) {
        return switch (state.getValue(FACING)) {
            case EAST -> new float[] {-z, x};
            case SOUTH -> new float[] {-x, -z};
            case WEST -> new float[] {z, -x};
            default -> new float[] {x, z};
        };
    }

    @Override
    public float[] toWorld(BlockState state, float x, float z) {
        return switch (state.getValue(FACING)) {
            case EAST -> new float[] {z, -x};
            case SOUTH -> new float[] {-x, -z};
            case WEST -> new float[] {-z, x};
            default -> new float[] {x, z};
        };
    }

    @Override
    protected float[] plantPosition(BlockState state, float x, float z, boolean grid) {
        float[] local = this.toLocal(state, x, z);
        return grid ? new float[] {Math.clamp(Math.round(local[0] * 8.0F) / 8.0F, -0.375F, 0.375F), 0.0F}
                : new float[] {Math.clamp(local[0], -0.40F, 0.40F), Math.clamp(local[1], -0.18F, 0.18F)};
    }

    @Override
    public float plantHeight() {
        return 6.0F / 16.0F;
    }

    @Override
    protected InteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos,
            Player player, InteractionHand hand, BlockHitResult hit) {
        DyeColor dye = stack.getItem() instanceof DyeItem ? stack.get(DataComponents.DYE) : null;
        BambooPotColor color = dye == null ? null : BambooPotColor.fromDye(dye);
        if (color == null) {
            return super.useItemOn(stack, state, level, pos, player, hand, hit);
        }
        if (state.getValue(COLOR) == color) {
            return InteractionResult.FAIL;
        }
        if (!level.isClientSide()) {
            level.setBlock(pos, state.setValue(COLOR, color), 3);
            stack.consume(1, player);
        }
        return InteractionResult.SUCCESS;
    }
}
