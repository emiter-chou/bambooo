package ruby.bamboo.block;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.RandomSource;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.ScheduledTickAccess;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;
import ruby.bamboo.api.ILightColor;

public class IndLightBlock extends Block implements ILightColor {
    public static final EnumProperty<Direction> FACING = BlockStateProperties.FACING;
    public static final BooleanProperty NORTH = BooleanProperty.create("north");
    public static final BooleanProperty EAST = BooleanProperty.create("east");
    public static final BooleanProperty SOUTH = BooleanProperty.create("south");
    public static final BooleanProperty WEST = BooleanProperty.create("west");

    private static final VoxelShape UP_AABB = Block.box(0, 14, 0, 16, 16, 16);
    private static final VoxelShape DOWN_AABB = Block.box(0, 0, 0, 16, 2, 16);
    private static final VoxelShape NORTH_AABB = Block.box(0, 0, 0, 16, 16, 2);
    private static final VoxelShape SOUTH_AABB = Block.box(0, 0, 14, 16, 16, 16);
    private static final VoxelShape WEST_AABB = Block.box(0, 0, 0, 2, 16, 16);
    private static final VoxelShape EAST_AABB = Block.box(14, 0, 0, 16, 16, 16);

    public final DyeColor color;

    public enum DyeColor {
        WHITE("white", 0xEDEDED), ORANGE("orange", 0xDB7D3E), MAGENTA("magenta", 0xB350BC),
        LIGHT_BLUE("light_blue", 0x6B8AC9), YELLOW("yellow", 0xC1B324), LIME("lime", 0x41AE38),
        PINK("pink", 0xD08499), GRAY("gray", 0x404040),
        SILVER("silver", 0x9AA1A1), CYAN("cyan", 0x2E6E89), PURPLE("purple", 0x7E3DB5),
        BLUE("blue", 0x2E409A), BROWN("brown", 0x5C4428), GREEN("green", 0x4C7F39),
        RED("red", 0xAE3936), BLACK("black", 0x181414);

        public final String name;
        public final int mapColor;

        DyeColor(String name, int mapColor) {
            this.name = name;
            this.mapColor = mapColor;
        }
    }

    public IndLightBlock(DyeColor color, BlockBehaviour.Properties props) {
        super(props);
        this.color = color;
        this.registerDefaultState(this.stateDefinition.any()
                .setValue(FACING, Direction.UP)
                .setValue(NORTH, false).setValue(EAST, false)
                .setValue(SOUTH, false).setValue(WEST, false));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(FACING, NORTH, EAST, SOUTH, WEST);
    }

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        return this.defaultBlockState().setValue(FACING, context.getClickedFace().getOpposite());
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext ctx) {
        return switch (state.getValue(FACING)) {
            case DOWN -> DOWN_AABB;
            case UP -> UP_AABB;
            case NORTH -> NORTH_AABB;
            case SOUTH -> SOUTH_AABB;
            case WEST -> WEST_AABB;
            case EAST -> EAST_AABB;
        };
    }

    @Override
    protected BlockState updateShape(BlockState state, LevelReader level, ScheduledTickAccess ticks,
            BlockPos pos, Direction dir, BlockPos neighborPos, BlockState neighborState, RandomSource random) {
        Direction facing = state.getValue(FACING);
        return state
                .setValue(NORTH, connects(state, level.getBlockState(pos.relative(planeDir(facing, PlaneDir.UP)))))
                .setValue(SOUTH, connects(state, level.getBlockState(pos.relative(planeDir(facing, PlaneDir.DOWN)))))
                .setValue(EAST, connects(state, level.getBlockState(pos.relative(planeDir(facing, PlaneDir.RIGHT)))))
                .setValue(WEST, connects(state, level.getBlockState(pos.relative(planeDir(facing, PlaneDir.LEFT)))));
    }

    private enum PlaneDir {
        UP, DOWN, RIGHT, LEFT
    }

    private static Direction planeDir(Direction facing, PlaneDir plane) {
        return switch (facing) {
            case UP -> switch (plane) {
                case UP -> Direction.NORTH;
                case DOWN -> Direction.SOUTH;
                case RIGHT -> Direction.EAST;
                case LEFT -> Direction.WEST;
            };
            case DOWN -> switch (plane) {
                case UP -> Direction.SOUTH;
                case DOWN -> Direction.NORTH;
                case RIGHT -> Direction.EAST;
                case LEFT -> Direction.WEST;
            };
            case NORTH -> switch (plane) {
                case UP -> Direction.UP;
                case DOWN -> Direction.DOWN;
                case RIGHT -> Direction.WEST;
                case LEFT -> Direction.EAST;
            };
            case SOUTH -> switch (plane) {
                case UP -> Direction.UP;
                case DOWN -> Direction.DOWN;
                case RIGHT -> Direction.EAST;
                case LEFT -> Direction.WEST;
            };
            case EAST -> switch (plane) {
                case UP -> Direction.UP;
                case DOWN -> Direction.DOWN;
                case RIGHT -> Direction.NORTH;
                case LEFT -> Direction.SOUTH;
            };
            case WEST -> switch (plane) {
                case UP -> Direction.UP;
                case DOWN -> Direction.DOWN;
                case RIGHT -> Direction.SOUTH;
                case LEFT -> Direction.NORTH;
            };
        };
    }

    private boolean connects(BlockState state, BlockState target) {
        if (!(target.getBlock() instanceof IndLightBlock other)) {
            return false;
        }
        return other.color == this.color && target.getValue(FACING) == state.getValue(FACING);
    }

    @Override
    public int getLightColor(BlockState state, BlockGetter level, BlockPos pos) {
        return this.color.mapColor;
    }
}
