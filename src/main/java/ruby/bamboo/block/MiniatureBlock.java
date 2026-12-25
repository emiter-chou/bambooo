package ruby.bamboo.block;

import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.Containers;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.BucketItem;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.level.material.Fluids;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.jspecify.annotations.Nullable;
import ruby.bamboo.block.entity.MiniatureBlockEntity;
import ruby.bamboo.block.entity.MiniatureCell;
import ruby.bamboo.core.init.BambooDataComponents;
import ruby.bamboo.core.init.BambooItems;

public class MiniatureBlock extends BaseEntityBlock {
    public static final BooleanProperty ENABLED = BlockStateProperties.ENABLED;

    public MiniatureBlock(BlockBehaviour.Properties props) {
        super(props);
        this.registerDefaultState(this.stateDefinition.any().setValue(ENABLED, false));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        super.createBlockStateDefinition(builder);
        builder.add(ENABLED);
    }

    @Override
    protected RenderShape getRenderShape(BlockState state) {
        return state.getValue(ENABLED) ? RenderShape.INVISIBLE : RenderShape.MODEL;
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        if (level.getBlockEntity(pos) instanceof MiniatureBlockEntity be) {
            return be.getOrBuildShape();
        }
        return MiniatureBlockEntity.BASE_SHAPE;
    }

    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new MiniatureBlockEntity(pos, state);
    }

    @Override
    public void setPlacedBy(Level level, BlockPos pos, BlockState state, @Nullable LivingEntity placer, ItemStack stack) {
        super.setPlacedBy(level, pos, state, placer, stack);
        if (level.getBlockEntity(pos) instanceof MiniatureBlockEntity be) {
            Integer sz = stack.get(BambooDataComponents.MINIATURE_SIZE.get());
            if (sz != null) {
                be.setSize(sz);
            }
            List<MiniatureCell> cells = stack.get(BambooDataComponents.MINIATURE_CELLS.get());
            if (cells != null && !cells.isEmpty()) {
                be.loadCellList(cells);
                level.setBlock(pos, state.setValue(ENABLED, true), 3);
            }
        }
    }

    public static BlockPos calcHitPos(BlockPos pos, Vec3 hitVec, Direction face, int size) {
        Vec3 rel = hitVec.subtract(Vec3.atLowerCornerOf(pos));
        double step = (1.0D / size) * 0.5D;
        Vec3 off = rel.add(face.getStepX() * step, face.getStepY() * step, face.getStepZ() * step);
        double cell = 1.0D / size;
        return new BlockPos(
                (int) Math.floor(off.x / cell),
                (int) Math.floor(off.y / cell),
                (int) Math.floor(off.z / cell));
    }

    public static BlockHitResult raycastForPlayer(Player player, Level level) {
        double reach = player.isCreative() ? 5.0D : 4.5D;
        Vec3 eye = player.getEyePosition(1.0F);
        Vec3 end = eye.add(player.getViewVector(1.0F).scale(reach));
        return level.clip(new ClipContext(eye, end, ClipContext.Block.OUTLINE, ClipContext.Fluid.NONE, player));
    }

    public static ItemStack createItemStack(MiniatureBlockEntity be) {
        ItemStack stack = new ItemStack(BambooItems.MINIATURE.get());
        stack.set(BambooDataComponents.MINIATURE_SIZE.get(), be.getSize());
        List<MiniatureCell> cells = be.toCellList();
        if (!cells.isEmpty()) {
            stack.set(BambooDataComponents.MINIATURE_CELLS.get(), cells);
        }
        return stack;
    }

    @Override
    protected InteractionResult useItemOn(ItemStack held, BlockState state, Level level, BlockPos pos,
            Player player, InteractionHand hand, BlockHitResult hit) {
        if (level.isClientSide()) {
            return InteractionResult.SUCCESS;
        }
        if (!(level.getBlockEntity(pos) instanceof MiniatureBlockEntity be)) {
            return InteractionResult.TRY_WITH_EMPTY_HAND;
        }
        int size = be.getSize();
        BlockPos targetPos = calcHitPos(pos, hit.getLocation(), hit.getDirection().getOpposite(), size);
        BlockPos hitPos = calcHitPos(pos, hit.getLocation(), hit.getDirection(), size);

        // 1) Hoe: pick up entire miniature (preserving contents)
        if (held.is(ItemTags.HOES)) {
            ItemStack drop = createItemStack(be);
            if (!player.getInventory().add(drop)) {
                Containers.dropItemStack(level, pos.getX() + 0.5D, pos.getY() + 0.5D, pos.getZ() + 0.5D, drop);
            }
            level.removeBlock(pos, false);
            level.playSound(null, pos, SoundEvents.ITEM_PICKUP, SoundSource.BLOCKS, 1.0F, 1.0F);
            return InteractionResult.SUCCESS;
        }

        // 2) Miniature item: clone non-empty miniature
        if (held.is(BambooItems.MINIATURE.get())) {
            if (!be.isEmpty()) {
                ItemStack copy = createItemStack(be);
                if (!player.getAbilities().instabuild) {
                    held.shrink(1);
                }
                if (!player.getInventory().add(copy)) {
                    Containers.dropItemStack(level, pos.getX() + 0.5D, pos.getY() + 0.5D, pos.getZ() + 0.5D, copy);
                }
                level.playSound(null, pos, SoundEvents.ITEM_PICKUP, SoundSource.BLOCKS, 0.8F, 1.2F);
                return InteractionResult.SUCCESS;
            }
            return InteractionResult.TRY_WITH_EMPTY_HAND;
        }

        // 3) Bucket: place / scoop water or lava
        if (held.getItem() instanceof BucketItem bucket) {
            Fluid fluid = bucket.getContent();
            if (fluid == Fluids.EMPTY) {
                BlockPos pick = !be.getCell(targetPos).getFluidState().isEmpty() ? targetPos
                        : (!be.getCell(hitPos).getFluidState().isEmpty() ? hitPos : null);
                if (pick != null) {
                    boolean lava = be.getCell(pick).is(Blocks.LAVA);
                    be.setCell(pick, Blocks.AIR.defaultBlockState());
                    if (be.isEmpty()) {
                        level.setBlock(pos, state.setValue(ENABLED, false), 3);
                    }
                    exchangeBucket(player, hand, held, new ItemStack(lava ? Items.LAVA_BUCKET : Items.WATER_BUCKET));
                    level.playSound(null, pos, SoundEvents.BUCKET_FILL, SoundSource.BLOCKS, 1.0F, 1.0F);
                    return InteractionResult.SUCCESS;
                }
            } else if (fluid == Fluids.WATER || fluid == Fluids.LAVA) {
                BlockPos place = be.isInRange(hitPos.getX(), hitPos.getY(), hitPos.getZ()) && be.getCell(hitPos).isAir()
                        ? hitPos : (be.isInRange(targetPos.getX(), targetPos.getY(), targetPos.getZ()) && be.getCell(targetPos).isAir() ? targetPos : null);
                if (place != null) {
                    be.setCell(place, (fluid == Fluids.LAVA ? Blocks.LAVA : Blocks.WATER).defaultBlockState());
                    if (!state.getValue(ENABLED)) {
                        level.setBlock(pos, state.setValue(ENABLED, true), 3);
                    }
                    exchangeBucket(player, hand, held, new ItemStack(Items.BUCKET));
                    level.playSound(null, pos, SoundEvents.BUCKET_EMPTY, SoundSource.BLOCKS, 1.0F, 1.0F);
                    return InteractionResult.SUCCESS;
                }
            }
            return InteractionResult.TRY_WITH_EMPTY_HAND;
        }

        // 4) Place regular block into miniature cell
        if (held.getItem() instanceof BlockItem blockItem) {
            Block block = blockItem.getBlock();
            if (block instanceof MiniatureBlock) {
                return InteractionResult.TRY_WITH_EMPTY_HAND;
            }
            BlockPos placePos;
            if (be.isEmpty()) {
                Vec3 rel = hit.getLocation().subtract(Vec3.atLowerCornerOf(pos));
                int cx = Math.max(0, Math.min(size - 1, (int) Math.floor(rel.x * size)));
                int cz = Math.max(0, Math.min(size - 1, (int) Math.floor(rel.z * size)));
                placePos = new BlockPos(cx, 0, cz);
            } else if (be.isInRange(hitPos.getX(), hitPos.getY(), hitPos.getZ()) && be.getCell(hitPos).isAir()) {
                placePos = hitPos;
            } else {
                return InteractionResult.TRY_WITH_EMPTY_HAND;
            }
            BlockState placed = block.defaultBlockState();
            if (placed.hasProperty(BlockStateProperties.HORIZONTAL_FACING)) {
                placed = placed.setValue(BlockStateProperties.HORIZONTAL_FACING, player.getDirection().getOpposite());
            }
            be.setCell(placePos, placed);
            if (!state.getValue(ENABLED)) {
                level.setBlock(pos, state.setValue(ENABLED, true), 3);
            }
            if (!player.getAbilities().instabuild) {
                held.shrink(1);
            }
            level.playSound(null, pos, SoundEvents.ITEM_PICKUP, SoundSource.BLOCKS, 0.7F, 1.2F);
            return InteractionResult.SUCCESS;
        }

        return InteractionResult.TRY_WITH_EMPTY_HAND;
    }

    private static void exchangeBucket(Player player, InteractionHand hand, ItemStack held, ItemStack result) {
        if (player.getAbilities().instabuild) {
            return;
        }
        if (held.getCount() == 1) {
            player.setItemInHand(hand, result);
        } else {
            held.shrink(1);
            if (!player.getInventory().add(result)) {
                Containers.dropItemStack(player.level(), player.getX(), player.getY(), player.getZ(), result);
            }
        }
    }
}
