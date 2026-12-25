package ruby.bamboo.block;

import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.stats.Stats;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.SimpleMenuProvider;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.CartographyTableMenu;
import net.minecraft.world.inventory.ContainerLevelAccess;
import net.minecraft.world.inventory.CraftingMenu;
import net.minecraft.world.inventory.LoomMenu;
import net.minecraft.world.inventory.SmithingMenu;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.level.storage.loot.LootParams;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.jspecify.annotations.Nullable;
import ruby.bamboo.block.entity.CutBlockEntity;
import ruby.bamboo.block.entity.CutPart;
import ruby.bamboo.item.CutBlockItem;

/** 切塊。挖掘與操作都只針對準心指著的那一塊。 */
public class CutBlock extends BaseEntityBlock {
    public static final EnumProperty<Direction> FACING = BlockStateProperties.HORIZONTAL_FACING;

    public CutBlock(BlockBehaviour.Properties props) {
        super(props);
        this.registerDefaultState(this.stateDefinition.any().setValue(FACING, Direction.NORTH));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(FACING);
    }

    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new CutBlockEntity(pos, state);
    }

    @Override
    protected RenderShape getRenderShape(BlockState state) {
        return RenderShape.INVISIBLE;
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return level.getBlockEntity(pos) instanceof CutBlockEntity be ? be.getShape() : Shapes.empty();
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
    protected BlockState rotate(BlockState state, Rotation rot) {
        return state.setValue(FACING, rot.rotate(state.getValue(FACING)));
    }

    // ===== 準心指著的那一塊 =====

    public static @Nullable CutPart target(CutBlockEntity be, BlockHitResult hit) {
        Direction face = hit.getDirection();
        Vec3 inside = hit.getLocation().subtract(Vec3.atLowerCornerOf(be.getBlockPos())).subtract(face.getUnitVec3().scale(0.005D));
        return be.getParts().stream().filter(p -> p.contains(inside)).findFirst().orElse(null);
    }

    private static @Nullable CutPart target(BlockGetter level, BlockPos pos, Player player) {
        return level.getBlockEntity(pos) instanceof CutBlockEntity be
                && player.pick(player.blockInteractionRange(), 1.0F, false) instanceof BlockHitResult hit
                && hit.getType() == HitResult.Type.BLOCK && hit.getBlockPos().equals(pos) ? target(be, hit) : null;
    }

    // ===== 挖掘 =====

    /** 不論工具與材質都是一秒，避免一次誤拆整格。 */
    @Override
    protected float getDestroyProgress(BlockState state, Player player, BlockGetter level, BlockPos pos) {
        return target(level, pos, player) != null ? 0.05F : 0.0F;
    }

    @Override
    public BlockState playerWillDestroy(Level level, BlockPos pos, BlockState state, Player player) {
        CutPart part = target(level, pos, player);
        if (part != null) {
            level.levelEvent(player, 2001, pos, Block.getId(part.state()));
        }
        return state;
    }

    /** 還有其他塊時只拿掉一塊，方塊本身留著。 */
    @Override
    public boolean onDestroyedByPlayer(BlockState state, Level level, BlockPos pos, Player player, ItemStack tool,
            boolean willHarvest, FluidState fluid) {
        if (!(level.getBlockEntity(pos) instanceof CutBlockEntity be) || be.getParts().isEmpty()) {
            return super.onDestroyedByPlayer(state, level, pos, player, tool, willHarvest, fluid);
        }
        CutPart part = target(level, pos, player);
        if (part == null || level.isClientSide()) {
            return false;
        }
        if (!player.getAbilities().instabuild) {
            Block.popResource(level, pos, CutBlockItem.of(part));
            player.awardStat(Stats.BLOCK_MINED.get(this));
            player.causeFoodExhaustion(0.005F);
        }
        if (be.getParts().size() == 1) {
            level.removeBlock(pos, false);
        } else {
            be.remove(part);
        }
        return false;
    }

    /** 爆炸等非玩家破壞時，每一塊各自掉落。 */
    @Override
    protected List<ItemStack> getDrops(BlockState state, LootParams.Builder params) {
        return params.getOptionalParameter(LootContextParams.BLOCK_ENTITY) instanceof CutBlockEntity be
                ? be.getParts().stream().map(CutBlockItem::of).toList() : List.of();
    }

    @Override
    public ItemStack getCloneItemStack(LevelReader level, BlockPos pos, BlockState state, boolean includeData, Player player) {
        CutPart part = target(level, pos, player);
        return part == null ? ItemStack.EMPTY : CutBlockItem.of(part);
    }

    // ===== 右鍵 =====

    @Override
    protected InteractionResult useItemOn(ItemStack held, BlockState state, Level level, BlockPos pos, Player player,
            InteractionHand hand, BlockHitResult hit) {
        if (!(level.getBlockEntity(pos) instanceof CutBlockEntity be)) {
            return InteractionResult.PASS;
        }
        if (held.is(ItemTags.HOES)) {
            if (!level.isClientSide()) {
                ItemStack stack = CutBlockItem.of(be.getParts());
                if (!player.addItem(stack)) {
                    Block.popResource(level, pos, stack);
                }
                level.removeBlock(pos, false);
                level.playSound(null, pos, SoundEvents.ITEM_PICKUP, SoundSource.BLOCKS, 1.0F, 1.0F);
            }
            return InteractionResult.SUCCESS;
        }
        // 手拿切塊時一律交給物品去擺，不開介面
        return held.getItem() instanceof CutBlockItem ? InteractionResult.PASS : InteractionResult.TRY_WITH_EMPTY_HAND;
    }

    /** 切下來的工作台類方塊仍然可以使用。 */
    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
        if (!(level.getBlockEntity(pos) instanceof CutBlockEntity be)) {
            return InteractionResult.PASS;
        }
        CutPart part = target(be, hit);
        if (part == null) {
            return InteractionResult.PASS;
        }
        Block inner = part.state().getBlock();
        MenuFactory factory = menuFor(inner);
        if (factory == null) {
            return part.state().useWithoutItem(level, player, hit);
        }
        if (!level.isClientSide()) {
            Component title = inner == Blocks.CRAFTING_TABLE ? Component.translatable("container.crafting") : inner.getName();
            player.openMenu(new SimpleMenuProvider(
                    (id, inventory, p) -> factory.create(id, inventory, ContainerLevelAccess.create(level, pos)), title));
        }
        return InteractionResult.SUCCESS;
    }

    private interface MenuFactory {
        AbstractContainerMenu create(int id, Inventory inventory, ContainerLevelAccess access);
    }

    private static boolean stillThere(ContainerLevelAccess access, Player player, Block inner) {
        return access.evaluate((level, pos) -> player.isWithinBlockInteractionRange(pos, 4.0D)
                && level.getBlockEntity(pos) instanceof CutBlockEntity be
                && be.getParts().stream().anyMatch(p -> p.state().is(inner)), true);
    }

    /** 原版選單會檢查該位置是不是原方塊，所以要換掉有效性判斷。 */
    private static @Nullable MenuFactory menuFor(Block inner) {
        if (inner == Blocks.CRAFTING_TABLE) {
            return (id, inv, access) -> new CraftingMenu(id, inv, access) {
                @Override
                public boolean stillValid(Player player) {
                    return stillThere(access, player, inner);
                }
            };
        }
        if (inner == Blocks.LOOM) {
            return (id, inv, access) -> new LoomMenu(id, inv, access) {
                @Override
                public boolean stillValid(Player player) {
                    return stillThere(access, player, inner);
                }
            };
        }
        if (inner == Blocks.CARTOGRAPHY_TABLE) {
            return (id, inv, access) -> new CartographyTableMenu(id, inv, access) {
                @Override
                public boolean stillValid(Player player) {
                    return stillThere(access, player, inner);
                }
            };
        }
        if (inner == Blocks.SMITHING_TABLE) {
            return (id, inv, access) -> new SmithingMenu(id, inv, access) {
                @Override
                public boolean stillValid(Player player) {
                    return stillThere(access, player, inner);
                }
            };
        }
        return null;
    }
}
