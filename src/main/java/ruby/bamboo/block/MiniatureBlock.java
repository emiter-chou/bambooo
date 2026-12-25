package ruby.bamboo.block;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Stream;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.stats.Stats;
import net.minecraft.tags.ItemTags;
import net.minecraft.util.Prediction;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.BucketItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ItemUtils;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.StandingAndWallBlockItem;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.BonemealableBlock;
import net.minecraft.world.level.block.CropBlock;
import net.minecraft.world.level.block.Mirror;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.SaplingBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BedPart;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.DoubleBlockHalf;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.level.material.Fluids;
import net.minecraft.world.level.storage.loot.LootParams;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.jspecify.annotations.Nullable;
import ruby.bamboo.block.entity.MiniatureBlockEntity;
import ruby.bamboo.block.entity.MiniatureCell;
import ruby.bamboo.core.init.BambooBlockEntities;
import ruby.bamboo.core.init.BambooDataComponents;
import ruby.bamboo.core.init.BambooItems;
import ruby.bamboo.util.BlockSounds;

/** 微縮模型：把方塊放進縮小的格子裡。 */
public class MiniatureBlock extends BaseEntityBlock {
    public static final EnumProperty<Direction> FACING = BlockStateProperties.FACING;
    /** 裡面有沒有東西；沒有時是貼在牆上的薄板。 */
    public static final BooleanProperty ENABLED = BlockStateProperties.ENABLED;

    private static final Map<Direction, VoxelShape> PLATE = Map.of(
            Direction.DOWN, Block.box(0, 0, 0, 16, 0.1, 16),
            Direction.UP, Block.box(0, 15.9, 0, 16, 16, 16),
            Direction.NORTH, Block.box(0, 0, 0, 16, 16, 0.1),
            Direction.SOUTH, Block.box(0, 0, 15.9, 16, 16, 16),
            Direction.WEST, Block.box(0, 0, 0, 0.1, 16, 16),
            Direction.EAST, Block.box(15.9, 0, 0, 16, 16, 16));

    public MiniatureBlock(BlockBehaviour.Properties props) {
        super(props);
        this.registerDefaultState(this.stateDefinition.any().setValue(FACING, Direction.DOWN).setValue(ENABLED, false));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(FACING, ENABLED);
    }

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        return this.defaultBlockState().setValue(FACING, context.getClickedFace().getOpposite());
    }

    @Override
    protected BlockState rotate(BlockState state, Rotation rot) {
        return state.setValue(FACING, rot.rotate(state.getValue(FACING)));
    }

    @Override
    protected BlockState mirror(BlockState state, Mirror mirror) {
        return state.setValue(FACING, mirror.mirror(state.getValue(FACING)));
    }

    @Override
    protected RenderShape getRenderShape(BlockState state) {
        return state.getValue(ENABLED) ? RenderShape.INVISIBLE : RenderShape.MODEL;
    }

    @Override
    protected boolean propagatesSkylightDown(BlockState state) {
        return true;
    }

    @Override
    protected float getShadeBrightness(BlockState state, BlockGetter level, BlockPos pos) {
        return 1.0F;
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        if (state.getValue(ENABLED) && level.getBlockEntity(pos) instanceof MiniatureBlockEntity be && !be.isEmpty()) {
            return be.getOrBuildShape();
        }
        return PLATE.get(state.getValue(FACING));
    }

    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new MiniatureBlockEntity(pos, state);
    }

    @Override
    public <T extends BlockEntity> @Nullable BlockEntityTicker<T> getTicker(Level level, BlockState state, BlockEntityType<T> type) {
        return level.isClientSide() ? null : createTickerHelper(type, BambooBlockEntities.MINIATURE_BE.get(), MiniatureBlockEntity::serverTick);
    }

    @Override
    public void setPlacedBy(Level level, BlockPos pos, BlockState state, @Nullable LivingEntity placer, ItemStack stack) {
        super.setPlacedBy(level, pos, state, placer, stack);
        if (!level.isClientSide() && level.getBlockEntity(pos) instanceof MiniatureBlockEntity be) {
            be.setSize(stack.getOrDefault(BambooDataComponents.MINIATURE_SIZE.get(), MiniatureBlockEntity.DEFAULT_SIZE));
            be.loadCellList(stack.getOrDefault(BambooDataComponents.MINIATURE_CELLS.get(), List.of()));
        }
    }

    // ===== 準心對應的格子 =====

    public static BlockPos calcHitPos(BlockPos pos, Vec3 hitVec, Direction face, int size) {
        Vec3 off = hitVec.subtract(Vec3.atLowerCornerOf(pos)).add(face.getUnitVec3().scale(0.5D / size)).scale(size);
        return BlockPos.containing(off);
    }

    /** 準心指著的那一格；指到空格時回傳 null。 */
    private static @Nullable BlockPos target(MiniatureBlockEntity be, BlockHitResult hit) {
        for (Direction face : List.of(hit.getDirection().getOpposite(), hit.getDirection())) {
            BlockPos p = calcHitPos(be.getBlockPos(), hit.getLocation(), face, be.getSize());
            if (!be.getCell(p).isAir()) {
                return p;
            }
        }
        return null;
    }

    private static @Nullable BlockPos target(MiniatureBlockEntity be, Player player) {
        return player.pick(player.blockInteractionRange(), 1.0F, false) instanceof BlockHitResult hit
                && hit.getType() == HitResult.Type.BLOCK && hit.getBlockPos().equals(be.getBlockPos()) ? target(be, hit) : null;
    }

    /** 門、床這類兩格一組的另一半。 */
    private static @Nullable BlockPos partner(MiniatureBlockEntity be, BlockPos p, BlockState state) {
        BlockPos other = null;
        if (state.hasProperty(BlockStateProperties.DOUBLE_BLOCK_HALF)) {
            other = state.getValue(BlockStateProperties.DOUBLE_BLOCK_HALF) == DoubleBlockHalf.LOWER ? p.above() : p.below();
        } else if (state.hasProperty(BlockStateProperties.BED_PART) && state.hasProperty(BlockStateProperties.HORIZONTAL_FACING)) {
            Direction facing = state.getValue(BlockStateProperties.HORIZONTAL_FACING);
            other = p.relative(state.getValue(BlockStateProperties.BED_PART) == BedPart.FOOT ? facing : facing.getOpposite());
        }
        return other != null && be.getCell(other).is(state.getBlock()) ? other : null;
    }

    // ===== 挖掘：只拆裡面的一格，外框不會壞；整個收回要用鋤頭 =====

    @Override
    protected float getDestroyProgress(BlockState state, Player player, BlockGetter level, BlockPos pos) {
        if (level.getBlockEntity(pos) instanceof MiniatureBlockEntity be && !be.isEmpty()) {
            BlockPos p = target(be, player);
            return p == null ? 0.0F : be.getCell(p).getDestroyProgress(player, level, pos);
        }
        return super.getDestroyProgress(state, player, level, pos);
    }

    @Override
    public BlockState playerWillDestroy(Level level, BlockPos pos, BlockState state, Player player) {
        // 原尺寸的破壞粒子對微縮模型太大，所以不播
        return level.getBlockEntity(pos) instanceof MiniatureBlockEntity be && !be.isEmpty()
                ? state : super.playerWillDestroy(level, pos, state, player);
    }

    @Override
    public boolean onDestroyedByPlayer(BlockState state, Level level, BlockPos pos, Player player, ItemStack tool,
            boolean willHarvest, FluidState fluid) {
        if (!(level.getBlockEntity(pos) instanceof MiniatureBlockEntity be) || be.isEmpty()) {
            return super.onDestroyedByPlayer(state, level, pos, player, tool, willHarvest, fluid);
        }
        BlockPos p = target(be, player);
        if (p != null && level instanceof ServerLevel serverLevel) {
            breakCell(serverLevel, be, p, player, tool);
        }
        return false;
    }

    private static void breakCell(ServerLevel level, MiniatureBlockEntity be, BlockPos p, Player player, ItemStack tool) {
        BlockState inner = be.getCell(p);
        BlockPos other = partner(be, p, inner);
        BlockPos outer = be.getBlockPos();
        level.playSound(null, outer, BlockSounds.breaking(level, outer, inner), SoundSource.BLOCKS, 0.6F, 1.3F);
        if (!player.getAbilities().instabuild) {
            if (!inner.requiresCorrectToolForDrops() || tool.isCorrectToolForDrops(inner)) {
                Block.getDrops(inner, level, outer, null, player, tool).forEach(s -> Block.popResource(level, outer, s));
                if (other != null) {
                    Block.getDrops(be.getCell(other), level, outer, null, player, tool).forEach(s -> Block.popResource(level, outer, s));
                }
            }
            player.awardStat(Stats.BLOCK_MINED.get(inner.getBlock()));
            player.causeFoodExhaustion(0.005F);
        }
        if (other != null) {
            be.setCell(other, Blocks.AIR.defaultBlockState());
        }
        be.setCell(p, Blocks.AIR.defaultBlockState());
    }

    @Override
    protected List<ItemStack> getDrops(BlockState state, LootParams.Builder params) {
        return params.getOptionalParameter(LootContextParams.BLOCK_ENTITY) instanceof MiniatureBlockEntity be
                ? List.of(createItemStack(be)) : super.getDrops(state, params);
    }

    @Override
    protected ItemStack getCloneItemStack(LevelReader level, BlockPos pos, BlockState state, boolean includeData) {
        return level.getBlockEntity(pos) instanceof MiniatureBlockEntity be ? createItemStack(be) : super.getCloneItemStack(level, pos, state, includeData);
    }

    public static ItemStack createItemStack(MiniatureBlockEntity be) {
        ItemStack stack = new ItemStack(BambooItems.MINIATURE.get());
        if (be.getSize() != MiniatureBlockEntity.DEFAULT_SIZE) {
            stack.set(BambooDataComponents.MINIATURE_SIZE.get(), be.getSize());
        }
        List<MiniatureCell> cells = be.toCellList();
        if (!cells.isEmpty()) {
            stack.set(BambooDataComponents.MINIATURE_CELLS.get(), cells);
        }
        return stack;
    }

    // ===== 右鍵 =====

    @Override
    protected InteractionResult useItemOn(ItemStack held, BlockState state, Level level, BlockPos pos,
            Player player, InteractionHand hand, BlockHitResult hit) {
        if (level.isClientSide()) {
            return InteractionResult.SUCCESS;
        }
        if (!(level.getBlockEntity(pos) instanceof MiniatureBlockEntity be)) {
            return InteractionResult.PASS;
        }
        if (held.is(ItemTags.HOES)) {
            give(player, createItemStack(be));
            level.removeBlock(pos, false);
            level.playSound(null, pos, SoundEvents.ITEM_PICKUP, SoundSource.BLOCKS, 1.0F, 1.0F);
            return InteractionResult.SUCCESS;
        }
        // 拿著另一個微縮模型點：複製內容
        if (held.is(BambooItems.MINIATURE.get())) {
            if (!be.isEmpty()) {
                held.consume(1, player);
                give(player, createItemStack(be));
                level.playSound(null, pos, SoundEvents.ITEM_PICKUP, SoundSource.BLOCKS, 0.8F, 1.2F);
            }
            return InteractionResult.SUCCESS;
        }
        BlockPos inside = calcHitPos(pos, hit.getLocation(), hit.getDirection().getOpposite(), be.getSize());
        BlockPos outside = calcHitPos(pos, hit.getLocation(), hit.getDirection(), be.getSize());
        if (toggle(be, inside)) {
            level.playSound(null, pos, SoundEvents.STONE_BUTTON_CLICK_ON, SoundSource.BLOCKS, 0.3F, 1.4F);
            return InteractionResult.SUCCESS;
        }
        if (held.is(Items.BONE_MEAL) && fertilize(be, inside, level.getRandom())) {
            held.consume(1, player);
            level.playSound(null, pos, SoundEvents.BONE_MEAL_USE, SoundSource.BLOCKS, 1.0F, 1.0F);
            return InteractionResult.SUCCESS;
        }
        if (held.getItem() instanceof BucketItem bucket) {
            return bucket.getContent() == Fluids.EMPTY ? scoop(be, inside, outside, player, hand, held)
                    : pour(be, bucket.getContent(), inside, outside, player, hand, held);
        }
        if (held.getItem() instanceof BlockItem item) {
            BlockPos at = Stream.of(outside, inside)
                    .filter(p -> be.isInRange(p.getX(), p.getY(), p.getZ()) && be.getCell(p).isAir()).findFirst().orElse(null);
            if (at == null || !place(be, item, at, new BlockPlaceContext(level, player, hand, held, hit))) {
                return InteractionResult.FAIL;
            }
            level.playSound(null, pos, BlockSounds.place(level, pos, be.getCell(at)), SoundSource.BLOCKS, 0.7F, 1.2F);
            held.consume(1, player);
            return InteractionResult.SUCCESS;
        }
        return InteractionResult.PASS;
    }

    private static void give(Player player, ItemStack stack) {
        if (!player.addItem(stack)) {
            player.drop(stack, false, Prediction.SERVER_ONLY);
        }
    }

    /** 門、活板門、柵欄門、拉桿、按鈕與紅石燈可以切換；有方塊實體的不行。 */
    private static boolean toggle(MiniatureBlockEntity be, BlockPos p) {
        BlockState state = be.getCell(p);
        BooleanProperty property = state.hasProperty(BlockStateProperties.OPEN) ? BlockStateProperties.OPEN
                : state.is(Blocks.REDSTONE_LAMP) ? BlockStateProperties.LIT : BlockStateProperties.POWERED;
        if (state.hasBlockEntity() || !state.hasProperty(property)) {
            return false;
        }
        BlockPos other = partner(be, p, state);
        be.putCell(p, state.cycle(property));
        if (other != null) {
            be.putCell(other, be.getCell(other).setValue(property, !state.getValue(property)));
        }
        be.setCell(p, be.getCell(p));
        return true;
    }

    private static InteractionResult scoop(MiniatureBlockEntity be, BlockPos inside, BlockPos outside, Player player, InteractionHand hand, ItemStack held) {
        for (BlockPos p : List.of(inside, outside)) {
            BlockState cell = be.getCell(p);
            FluidState fluid = cell.getFluidState();
            if (!fluid.isEmpty()) {
                boolean logged = cell.getValueOrElse(BlockStateProperties.WATERLOGGED, false);
                be.setCell(p, logged ? cell.setValue(BlockStateProperties.WATERLOGGED, false) : Blocks.AIR.defaultBlockState());
                player.setItemInHand(hand, ItemUtils.createFilledResult(held, player, new ItemStack(BuiltInRegistries.ITEM.getOrThrow(fluid.getType().getBucket()))));
                be.getLevel().playSound(null, be.getBlockPos(), SoundEvents.BUCKET_FILL, SoundSource.BLOCKS, 1.0F, 1.0F);
                return InteractionResult.SUCCESS;
            }
        }
        return InteractionResult.FAIL;
    }

    private static InteractionResult pour(MiniatureBlockEntity be, Fluid fluid, BlockPos inside, BlockPos outside, Player player, InteractionHand hand, ItemStack held) {
        BlockPos at = null;
        BlockState placed = fluid.defaultFluidState().createLegacyBlock();
        for (BlockPos p : List.of(inside, outside)) {
            if (at == null && fluid == Fluids.WATER && !be.getCell(p).getValueOrElse(BlockStateProperties.WATERLOGGED, true)) {
                at = p;
                placed = be.getCell(p).setValue(BlockStateProperties.WATERLOGGED, true);
            }
        }
        for (BlockPos p : List.of(outside, inside)) {
            if (at == null && be.isInRange(p.getX(), p.getY(), p.getZ()) && be.getCell(p).isAir()) {
                at = p;
            }
        }
        if (at == null || placed.isAir()) {
            return InteractionResult.FAIL;
        }
        be.setCell(at, placed);
        player.setItemInHand(hand, ItemUtils.createFilledResult(held, player, new ItemStack(Items.BUCKET)));
        be.getLevel().playSound(null, be.getBlockPos(), SoundEvents.BUCKET_EMPTY, SoundSource.BLOCKS, 1.0F, 1.0F);
        return InteractionResult.SUCCESS;
    }

    // ===== 擺放 =====

    private static boolean place(MiniatureBlockEntity be, BlockItem item, BlockPos at, BlockPlaceContext context) {
        BlockState state = choose(be, item, at, context);
        if (state == null || state.is(Blocks.BARRIER) || state.is(Blocks.STRUCTURE_BLOCK) || state.is(Blocks.STRUCTURE_VOID)) {
            return false;
        }
        BlockPos otherPos = null;
        BlockState other = null;
        if (state.hasProperty(BlockStateProperties.DOUBLE_BLOCK_HALF)) {
            state = state.setValue(BlockStateProperties.DOUBLE_BLOCK_HALF, DoubleBlockHalf.LOWER);
            otherPos = at.above();
            other = state.setValue(BlockStateProperties.DOUBLE_BLOCK_HALF, DoubleBlockHalf.UPPER);
        } else if (state.hasProperty(BlockStateProperties.BED_PART)) {
            Direction facing = context.getHorizontalDirection();
            state = state.setValue(BlockStateProperties.BED_PART, BedPart.FOOT).setValue(BlockStateProperties.HORIZONTAL_FACING, facing);
            otherPos = at.relative(facing);
            other = state.setValue(BlockStateProperties.BED_PART, BedPart.HEAD);
        }
        if (otherPos != null) {
            if (!be.isInRange(otherPos.getX(), otherPos.getY(), otherPos.getZ()) || !be.getCell(otherPos).isAir()) {
                return false;
            }
            be.putCell(at, state);
            be.putCell(otherPos, other);
            be.setCell(otherPos, other);
        } else {
            be.setCell(at, state);
        }
        return true;
    }

    /** 以原版的放置規則決定朝向，再換成在微縮世界裡站得住的狀態；點牆面時火把優先掛牆。 */
    private static @Nullable BlockState choose(MiniatureBlockEntity be, BlockItem item, BlockPos at, BlockPlaceContext context) {
        Direction face = context.getClickedFace();
        List<BlockState> candidates = new ArrayList<>();
        BlockState normal = item.getBlock().getStateForPlacement(context);
        if (normal == null) {
            normal = item.getBlock().defaultBlockState();
        }
        if (item instanceof StandingAndWallBlockItem) {
            // 牆上的版本不公開，從物品對應的其他方塊裡找
            Block wall = wallVersion(item);
            if (wall != null) {
                facings(wall.defaultBlockState(), face, context).forEach(candidates::add);
            }
            candidates.add(face.getAxis().isHorizontal() ? candidates.size() : 0, normal);
        } else {
            candidates.add(normal);
            facings(normal, face, context).forEach(candidates::add);
        }
        return candidates.stream().filter(s -> be.canSurvive(s, at)).findFirst().orElse(null);
    }

    private static @Nullable Block wallVersion(BlockItem item) {
        return Item.BY_BLOCK.entrySet().stream()
                .filter(e -> e.getValue() == item && e.getKey() != item.getBlock()).map(Map.Entry::getKey).findFirst().orElse(null);
    }

    private static Stream<BlockState> facings(BlockState state, Direction first, BlockPlaceContext context) {
        EnumProperty<Direction> property = state.hasProperty(BlockStateProperties.HORIZONTAL_FACING) ? BlockStateProperties.HORIZONTAL_FACING
                : state.hasProperty(BlockStateProperties.FACING) ? BlockStateProperties.FACING : null;
        if (property == null) {
            return Stream.of(state);
        }
        return Stream.concat(Stream.of(first), Stream.of(context.getNearestLookingDirections()).map(Direction::getOpposite))
                .filter(property.getPossibleValues()::contains).map(d -> state.setValue(property, d));
    }

    // ===== 骨粉 =====

    private static boolean fertilize(MiniatureBlockEntity be, BlockPos p, RandomSource random) {
        BlockState state = be.getCell(p);
        if (state.getBlock() instanceof CropBlock crop) {
            if (crop.isMaxAge(state)) {
                return false;
            }
            be.setCell(p, crop.getStateForAge(Math.min(crop.getMaxAge(), crop.getAge(state) + 1 + random.nextInt(2))));
            return true;
        }
        if (state.getBlock() instanceof SaplingBlock) {
            if (state.getValue(BlockStateProperties.STAGE) == 0) {
                be.setCell(p, state.setValue(BlockStateProperties.STAGE, 1));
                return true;
            }
            return growTree(be, p, state);
        }
        if (state.getBlock() instanceof BonemealableBlock) {
            for (var property : state.getProperties()) {
                if (property instanceof IntegerProperty age && property.getName().equals("age")
                        && state.getValue(age) < java.util.Collections.max(age.getPossibleValues())) {
                    be.setCell(p, state.setValue(age, state.getValue(age) + 1));
                    return true;
                }
            }
        }
        return false;
    }

    /** 樹幹四格、樹冠五格寬的小樹；上方空間不足就長不出來。 */
    private static boolean growTree(MiniatureBlockEntity be, BlockPos p, BlockState sapling) {
        for (int y = 1; y <= 5; y++) {
            BlockPos up = p.above(y);
            if (!be.isInRange(up.getX(), up.getY(), up.getZ()) || y <= 4 && !be.getCell(up).isAir()) {
                return false;
            }
        }
        BlockState log = related(sapling, "_log", Blocks.OAK_LOG).defaultBlockState();
        BlockState leaves = related(sapling, "_leaves", related(sapling, "_leave", Blocks.OAK_LEAVES)).defaultBlockState()
                .trySetValue(BlockStateProperties.PERSISTENT, true);
        for (int y = 0; y < 4; y++) {
            be.putCell(p.above(y), log);
        }
        for (BlockPos leaf : BlockPos.betweenClosed(p.offset(-2, 3, -2), p.offset(2, 5, 2))) {
            int dx = Math.abs(leaf.getX() - p.getX());
            int dz = Math.abs(leaf.getZ() - p.getZ());
            if (dx + dz < 4 && be.getCell(leaf).isAir()) {
                be.putCell(leaf.immutable(), leaves);
            }
        }
        be.setCell(p, log);
        return true;
    }

    private static Block related(BlockState sapling, String suffix, Block fallback) {
        Identifier id = BuiltInRegistries.BLOCK.getKey(sapling.getBlock());
        return BuiltInRegistries.BLOCK.getOptional(id.withPath(id.getPath().replace("_sapling", suffix))).orElse(fallback);
    }
}
