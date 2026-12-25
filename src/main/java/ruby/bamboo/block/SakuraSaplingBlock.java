package ruby.bamboo.block;

import net.minecraft.core.BlockPos;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.Registries;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.DyeItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.feature.TreeFeature;
import net.minecraft.world.level.levelgen.feature.stateproviders.BlockStateProvider;
import net.minecraft.world.phys.BlockHitResult;
import ruby.bamboo.core.init.BambooBlocks;

/** 櫻花樹苗：用染料點擊會立刻長成該顏色的櫻花樹。 */
public class SakuraSaplingBlock extends BambooSaplingBlock {
    public SakuraSaplingBlock(BlockBehaviour.Properties properties) {
        super("sakura", BambooBlocks.SAKURA_LOG, BambooBlocks.SAKURA_LEAVE, properties);
    }

    @Override
    protected InteractionResult useItemOn(ItemStack held, BlockState state, Level level, BlockPos pos,
            Player player, InteractionHand hand, BlockHitResult hit) {
        DyeColor dye = held.getItem() instanceof DyeItem ? held.get(DataComponents.DYE) : null;
        SakuraLeaveColor color = dye == null ? null : SakuraLeaveColor.fromDye(dye);
        if (color == null) {
            return InteractionResult.TRY_WITH_EMPTY_HAND;
        }
        if (!(level instanceof ServerLevel server)) {
            return InteractionResult.SUCCESS;
        }
        String name = server.getRandom().nextInt(10) == 0 ? "sakura_big" : "sakura";
        if (!(server.registryAccess().lookupOrThrow(Registries.FEATURE).getOrThrow(feature(name)).value() instanceof TreeFeature tree)) {
            return InteractionResult.FAIL;
        }
        BlockState leaves = BambooBlocks.SAKURA_LEAVE.get().defaultBlockState().setValue(SakuraLeaveBlock.COLOR, color);
        TreeFeature colored = new TreeFeature(tree.trunkProvider(), tree.trunkPlacer(), BlockStateProvider.holderOf(leaves),
                tree.foliagePlacer(), tree.rootPlacer(), tree.minimumSize(), tree.decorators(), tree.ignoreVines(), tree.belowTrunkProvider());
        level.setBlock(pos, Blocks.AIR.defaultBlockState(), 260);
        if (!colored.place(server, server.getChunkSource().getGenerator(), server.getRandom(), pos)) {
            level.setBlock(pos, state, 260);
            return InteractionResult.FAIL;
        }
        held.consume(1, player);
        return InteractionResult.SUCCESS;
    }
}
