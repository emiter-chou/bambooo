package ruby.bamboo.block;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.tags.BlockItemTags;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.ItemTags;
import net.minecraft.util.Prediction;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.phys.BlockHitResult;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.minecraft.util.TriState;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;
import ruby.bamboo.block.entity.PlantedBlockEntity;
import ruby.bamboo.core.init.BambooBlocks;

/** 竹盆與花壇共用：右鍵插花、空手取回最近的一株；蹲下時對齊格線。 */
@EventBusSubscriber
public abstract class PlantedBlock extends BaseEntityBlock {
    public static final BooleanProperty ATTACHED = BlockStateProperties.ATTACHED;

    protected PlantedBlock(BlockBehaviour.Properties properties) {
        super(properties);
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(ATTACHED);
    }

    @Override
    protected RenderShape getRenderShape(BlockState state) {
        return RenderShape.MODEL;
    }

    /** 點擊位置轉成植物座標；{@code grid} 時對齊格線。 */
    protected abstract float[] plantPosition(BlockState state, float x, float z, boolean grid);

    /** 世界方向的偏移轉成植物座標。 */
    protected float[] toLocal(BlockState state, float x, float z) {
        return new float[] {x, z};
    }

    /** 植物座標轉回世界方向，描繪時使用。 */
    public float[] toWorld(BlockState state, float x, float z) {
        return new float[] {x, z};
    }

    /** 植物底部的高度。 */
    public abstract float plantHeight();

    private static float[] offset(BlockPos pos, BlockHitResult hit) {
        return new float[] {
                (float) Math.clamp(hit.getLocation().x - pos.getX(), 0.0D, 1.0D) - 0.5F,
                (float) Math.clamp(hit.getLocation().z - pos.getZ(), 0.0D, 1.0D) - 0.5F};
    }

    @Override
    protected InteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos,
            Player player, InteractionHand hand, BlockHitResult hit) {
        if (!(level.getBlockEntity(pos) instanceof PlantedBlockEntity be) || hit.getDirection() != Direction.UP || !isValidPlant(stack)) {
            return InteractionResult.TRY_WITH_EMPTY_HAND;
        }
        if (level.isClientSide()) {
            return InteractionResult.SUCCESS;
        }
        boolean grid = player.isShiftKeyDown();
        float[] at = offset(pos, hit);
        at = this.plantPosition(state, at[0], at[1], grid);
        float scale = (stack.is(Items.CACTUS) ? 0.30F : 0.63F) + (level.getRandom().nextFloat() - 0.5F) * (grid ? 0.02F : 0.06F);
        if (!be.addPlant(stack, at[0], at[1], scale, grid)) {
            return InteractionResult.FAIL;
        }
        stack.consume(1, player);
        level.setBlock(pos, state.setValue(ATTACHED, true), 3);
        return InteractionResult.SUCCESS;
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
        if (!(level.getBlockEntity(pos) instanceof PlantedBlockEntity be) || be.getPlantCount() == 0
                || hit.getDirection() != Direction.UP || !player.getMainHandItem().isEmpty()) {
            return InteractionResult.PASS;
        }
        if (!level.isClientSide()) {
            float[] at = offset(pos, hit);
            at = this.toLocal(state, at[0], at[1]);
            ItemStack taken = be.removeNearest(at[0], at[1]);
            if (!player.addItem(taken)) {
                player.drop(taken, false, Prediction.SERVER_ONLY);
            }
            level.setBlock(pos, state.setValue(ATTACHED, be.getPlantCount() > 0), 3);
        }
        return InteractionResult.SUCCESS;
    }

    /** 蹲下拿著方塊物品時原版會跳過方塊互動，這裡改成照樣交給方塊處理。 */
    @SubscribeEvent
    public static void onRightClick(PlayerInteractEvent.RightClickBlock event) {
        if (event.getEntity().isShiftKeyDown() && event.getHitVec().getDirection() == Direction.UP
                && event.getLevel().getBlockState(event.getPos()).getBlock() instanceof PlantedBlock && isValidPlant(event.getItemStack())) {
            event.setUseBlock(TriState.TRUE);
        }
    }

    public static boolean isValidPlant(ItemStack stack) {
        if (stack.is(BambooBlocks.BAMBOO_POT.get().asItem()) || stack.is(BambooBlocks.FLOWER_BED.get().asItem())) {
            return false;
        }
        if (stack.is(BlockItemTags.SMALL_FLOWERS.item()) || stack.is(BlockItemTags.FLOWERS.item()) || stack.is(ItemTags.SAPLINGS)
                || stack.is(Items.CACTUS) || stack.is(Items.DEAD_BUSH) || stack.is(Items.BROWN_MUSHROOM) || stack.is(Items.RED_MUSHROOM)
                || stack.is(Items.CRIMSON_FUNGUS) || stack.is(Items.WARPED_FUNGUS) || stack.is(Items.BAMBOO) || stack.is(Items.FERN)) {
            return true;
        }
        if (stack.getItem() instanceof BlockItem item) {
            BlockState plant = item.getBlock().defaultBlockState();
            return plant.is(BlockTags.SMALL_FLOWERS) || plant.is(BlockTags.FLOWERS) || plant.is(BlockTags.SAPLINGS);
        }
        return false;
    }
}
