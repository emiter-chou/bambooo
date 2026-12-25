package ruby.bamboo.item;

import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.Nullable;
import ruby.bamboo.block.CutBlock;
import ruby.bamboo.block.entity.CutBlockEntity;
import ruby.bamboo.block.entity.CutPart;
import ruby.bamboo.core.init.BambooBlocks;
import ruby.bamboo.core.init.BambooDataComponents;
import ruby.bamboo.core.init.BambooItems;
import ruby.bamboo.util.BlockSounds;

public class CutBlockItem extends BlockItem {
    public CutBlockItem(Block block, Item.Properties props) {
        super(block, props);
    }

    /** 單獨一塊；同材質同大小的可以堆疊，與原本擺在哪個角落無關。 */
    public static ItemStack of(CutPart part) {
        CutPart.Size size = part.size();
        return of(List.of(size == null ? part : size.of(part.state())));
    }

    /** 整格原封不動帶走。只有一塊時等同單獨一塊。 */
    public static ItemStack of(List<CutPart> parts) {
        if (parts.size() == 1 && parts.getFirst().size() != null) {
            parts = List.of(parts.getFirst().size().of(parts.getFirst().state()));
        }
        ItemStack stack = new ItemStack(BambooItems.CUT_BLOCK.get());
        stack.set(BambooDataComponents.CUT_PARTS.get(), List.copyOf(parts));
        return stack;
    }

    public static List<CutPart> parts(ItemStack stack) {
        return stack.getOrDefault(BambooDataComponents.CUT_PARTS.get(), List.of());
    }

    public static @Nullable CutPart single(ItemStack stack) {
        List<CutPart> parts = parts(stack);
        return parts.size() == 1 ? parts.getFirst() : null;
    }

    public record Placement(BlockPos pos, List<CutPart> parts) {
    }

    /** 會擺到哪裡；預覽框與實際放置共用。 */
    public static @Nullable Placement placement(ItemStack stack, BlockPlaceContext context, BlockHitResult hit) {
        List<CutPart> parts = parts(stack);
        if (parts.isEmpty()) {
            return null;
        }
        Level level = context.getLevel();
        Direction face = hit.getDirection();
        Vec3 at = hit.getLocation().add(face.getUnitVec3().scale(0.005D));
        CutPart single = single(stack);
        CutPart.Size size = single == null ? null : single.size();
        if (size != null) {
            for (BlockPos pos : List.of(hit.getBlockPos(), hit.getBlockPos().relative(face))) {
                if (level.getBlockEntity(pos) instanceof CutBlockEntity be) {
                    CutPart placed = CutPart.place(single.state(), size, be.getParts(), at.subtract(Vec3.atLowerCornerOf(pos)), face);
                    if (placed != null) {
                        return new Placement(pos, List.of(placed));
                    }
                }
            }
        }
        BlockPos pos = context.getClickedPos();
        if (!context.canPlace() || level.getBlockEntity(pos) instanceof CutBlockEntity) {
            return null;
        }
        if (size == null) {
            return new Placement(pos, parts);
        }
        CutPart placed = CutPart.place(single.state(), size, List.of(), at.subtract(Vec3.atLowerCornerOf(pos)), face);
        return placed == null ? null : new Placement(pos, List.of(placed));
    }

    @Override
    public InteractionResult useOn(UseOnContext context) {
        Level level = context.getLevel();
        ItemStack stack = context.getItemInHand();
        BlockHitResult hit = new BlockHitResult(context.getClickLocation(), context.getClickedFace(), context.getClickedPos(), context.isInside());
        Placement placement = placement(stack, new BlockPlaceContext(context), hit);
        if (placement == null) {
            return InteractionResult.FAIL;
        }
        BlockPos pos = placement.pos();
        if (placement.parts().stream().anyMatch(p -> !level.isUnobstructed(null, p.shape().move(Vec3.atLowerCornerOf(pos))))) {
            return InteractionResult.FAIL;
        }
        if (level.isClientSide()) {
            return InteractionResult.SUCCESS;
        }
        if (level.getBlockEntity(pos) instanceof CutBlockEntity be) {
            be.add(placement.parts().getFirst());
        } else {
            BlockState state = BambooBlocks.CUT_BLOCK.get().defaultBlockState()
                    .setValue(CutBlock.FACING, context.getHorizontalDirection().getOpposite());
            level.setBlock(pos, state, Block.UPDATE_ALL);
            if (level.getBlockEntity(pos) instanceof CutBlockEntity be) {
                be.setParts(placement.parts());
            }
        }
        BlockState sound = placement.parts().getFirst().state();
        level.playSound(null, pos, BlockSounds.place(level, pos, sound), SoundSource.BLOCKS, 1.0F, 1.0F);
        Player player = context.getPlayer();
        if (player == null || !player.getAbilities().instabuild) {
            stack.shrink(1);
        }
        return InteractionResult.SUCCESS;
    }

    @Override
    public Component getName(ItemStack stack) {
        List<CutPart> parts = parts(stack);
        if (parts.isEmpty()) {
            return super.getName(stack);
        }
        Component base = parts.getFirst().state().getBlock().getName();
        if (parts.size() > 1) {
            return Component.translatable("item.bamboomod.cut_block.mixed", base, parts.size());
        }
        CutPart.Size size = parts.getFirst().size();
        return size == null ? base : Component.translatable("item.bamboomod.cut_block." + size.name().toLowerCase(java.util.Locale.ROOT), base);
    }
}
