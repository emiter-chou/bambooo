package ruby.bamboo.gametest;

import java.util.List;
import java.util.function.Consumer;
import net.minecraft.commands.arguments.EntityAnchorArgument;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.inventory.CraftingMenu;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.CraftingInput;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.WallTorchBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.DoubleBlockHalf;
import net.minecraft.world.phys.Vec3;
import ruby.bamboo.block.entity.CutBlockEntity;
import ruby.bamboo.block.entity.CutPart;
import ruby.bamboo.block.entity.MiniatureBlockEntity;
import ruby.bamboo.core.init.BambooBlocks;
import ruby.bamboo.core.init.BambooItems;
import ruby.bamboo.item.CutBlockItem;

/** 切塊、微縮模型與其他方塊，對照 1.20.1 的行為。 */
public final class BlockGameTests {
    private static final BlockPos C = new BlockPos(4, 1, 4);

    private BlockGameTests() {
    }

    static void init() {
    }

    private static void done(String name, int ticks, Consumer<GameTestHelper> body) {
        BambooGameTests.FUNCTIONS.register("done/" + name, () -> body);
    }

    static {
        done("cut_block/craft_place_mine", 20, BlockGameTests::cutBlock);
        done("cut_block/hoe_keeps_all_and_rotates", 20, BlockGameTests::cutWhole);
        done("cut_block/crafting_table_usable", 20, BlockGameTests::cutTable);
        done("miniature/connections_and_support", 20, BlockGameTests::miniConnections);
        done("miniature/doors_buckets_bonemeal", 20, BlockGameTests::miniInteractions);
        done("miniature/mine_one_cell", 20, BlockGameTests::miniMine);
    }

    private static ServerPlayer player(GameTestHelper h, BlockPos at) {
        ServerPlayer p = BambooGameTests.survivalPlayer(h, at);
        p.snapTo(Vec3.atBottomCenterOf(h.absolutePos(at)));
        return p;
    }

    private static void hold(ServerPlayer p, ItemStack stack) {
        p.setItemInHand(InteractionHand.MAIN_HAND, stack);
    }

    private static void look(GameTestHelper h, ServerPlayer p, BlockPos rel, double x, double y, double z) {
        p.lookAt(EntityAnchorArgument.Anchor.EYES, Vec3.atLowerCornerOf(h.absolutePos(rel)).add(x, y, z));
    }

    private static ItemStack craft(GameTestHelper h, ItemStack material) {
        CraftingInput input = CraftingInput.of(2, 1, List.of(new ItemStack(BambooItems.COMMON_KATANA.get()), material));
        var recipe = h.getLevel().getServer().getRecipeManager().getRecipeFor(RecipeType.CRAFTING, input, h.getLevel());
        h.assertTrue(recipe.isPresent(), "沒有切割配方：" + material);
        h.assertTrue(recipe.get().value().getRemainingItems(input).getFirst().is(BambooItems.COMMON_KATANA.get()), "刀被消耗了");
        return recipe.get().value().assemble(input);
    }

    private static void cutBlock(GameTestHelper h) {
        ItemStack half = craft(h, new ItemStack(Items.GOLD_BLOCK));
        ItemStack eighth = craft(h, half);
        ItemStack quarter = craft(h, eighth);
        h.assertValueEqual(half.getCount(), 2, "半塊數量");
        h.assertValueEqual(eighth.getCount(), 4, "八分之一數量");
        h.assertValueEqual(quarter.getCount(), 4, "四分之一數量");
        h.setBlock(C.below(), Blocks.STONE);
        ServerPlayer p = player(h, C.south(2));
        hold(p, half);
        h.useBlock(C.below(), p, BambooGameTests.hit(h, C.below(), Direction.UP, 0.5, 1, 0.5));
        CutBlockEntity be = h.getBlockEntity(C, CutBlockEntity.class);
        h.assertValueEqual(be.getParts(), List.of(new CutPart(Blocks.GOLD_BLOCK.defaultBlockState(), 0, 0, 0, 16, 8, 16)), "半塊應貼著地面");
        hold(p, eighth);
        h.useBlock(C, p, BambooGameTests.hit(h, C, Direction.UP, 0.25, 0.5, 0.25));
        h.assertValueEqual(be.getParts().size(), 2, "同一格應能再放一塊");
        h.assertValueEqual(((CutBlockEntity) BambooGameTests.reload(h, be)).getParts(), be.getParts(), "存讀檔後的切塊");
        // 只挖掉準心指著的那一塊
        hold(p, ItemStack.EMPTY);
        look(h, p, C, 0.25, 0.75, 0.25);
        p.gameMode.destroyBlock(h.absolutePos(C));
        h.assertValueEqual(be.getParts().size(), 1, "應只挖掉一塊");
        h.assertBlockPresent(BambooBlocks.CUT_BLOCK.get(), C);
        h.assertItemEntityPresent(BambooItems.CUT_BLOCK.get(), C, 2.0D);
        h.succeed();
    }

    private static void cutWhole(GameTestHelper h) {
        h.setBlock(C, BambooBlocks.CUT_BLOCK.get());
        CutBlockEntity be = h.getBlockEntity(C, CutBlockEntity.class);
        CutPart part = new CutPart(Blocks.STONE.defaultBlockState(), 0, 0, 0, 4, 4, 4);
        be.setParts(List.of(part, new CutPart(Blocks.DIRT.defaultBlockState(), 8, 0, 8, 16, 8, 16)));
        CutPart turned = part.rotate(Rotation.CLOCKWISE_90);
        h.assertValueEqual(turned.x0() + "," + turned.z0(), "12,0", "順時針轉 90 度後的位置");
        ServerPlayer p = player(h, C.south(2));
        hold(p, new ItemStack(Items.IRON_HOE));
        h.useBlock(C, p);
        h.assertBlockPresent(Blocks.AIR, C);
        ItemStack kept = p.getInventory().getNonEquipmentItems().stream().filter(s -> s.is(BambooItems.CUT_BLOCK.get())).findFirst().orElse(ItemStack.EMPTY);
        h.assertValueEqual(CutBlockItem.parts(kept).size(), 2, "鋤頭應整格帶走");
        h.succeed();
    }

    private static void cutTable(GameTestHelper h) {
        h.setBlock(C, BambooBlocks.CUT_BLOCK.get());
        CutBlockEntity be = h.getBlockEntity(C, CutBlockEntity.class);
        be.setParts(List.of(CutPart.Size.HALF.of(Blocks.CRAFTING_TABLE.defaultBlockState())));
        ServerPlayer p = player(h, C.south(2));
        h.useBlock(C, p, BambooGameTests.hit(h, C, Direction.UP, 0.25, 1, 0.5));
        h.assertTrue(p.containerMenu instanceof CraftingMenu && p.containerMenu.stillValid(p), "切開的工作台打不開");
        h.succeed();
    }

    // ===== 微縮模型 =====

    private static MiniatureBlockEntity mini(GameTestHelper h) {
        h.setBlock(C, BambooBlocks.MINIATURE.get());
        return h.getBlockEntity(C, MiniatureBlockEntity.class);
    }

    /** 對著某一格的某一面使用手上的物品。 */
    private static void use(GameTestHelper h, ServerPlayer p, Item item, int x, int y, int z, Direction face) {
        hold(p, new ItemStack(item));
        double u = 1.0D / 8;
        h.useBlock(C, p, BambooGameTests.hit(h, C, face,
                (x + 0.5D + face.getStepX() * 0.5D) * u, (y + 0.5D + face.getStepY() * 0.5D) * u, (z + 0.5D + face.getStepZ() * 0.5D) * u));
    }

    private static BlockState cell(MiniatureBlockEntity be, int x, int y, int z) {
        return be.getCell(new BlockPos(x, y, z));
    }

    private static void miniConnections(GameTestHelper h) {
        MiniatureBlockEntity be = mini(h);
        ServerPlayer p = player(h, C.south(2));
        use(h, p, Items.OAK_FENCE, 3, -1, 3, Direction.UP);
        use(h, p, Items.OAK_FENCE, 4, -1, 3, Direction.UP);
        h.assertTrue(cell(be, 3, 0, 3).getValue(BlockStateProperties.EAST), "柵欄沒有相連：" + cell(be, 3, 0, 3));
        be.setCell(new BlockPos(4, 0, 3), Blocks.AIR.defaultBlockState());
        h.assertFalse(cell(be, 3, 0, 3).getValue(BlockStateProperties.EAST), "移除後柵欄應斷開");
        use(h, p, Items.STONE, 6, -1, 6, Direction.UP);
        use(h, p, Items.TORCH, 6, 0, 6, Direction.WEST);
        BlockState torch = cell(be, 5, 0, 6);
        h.assertTrue(torch.is(Blocks.WALL_TORCH) && torch.getValue(WallTorchBlock.FACING) == Direction.WEST, "火把應掛在牆上：" + torch);
        be.setCell(new BlockPos(6, 0, 6), Blocks.AIR.defaultBlockState());
        h.assertTrue(cell(be, 5, 0, 6).isAir(), "失去支撐的火把應消失");
        h.succeed();
    }

    private static void miniInteractions(GameTestHelper h) {
        h.setBlock(C.below(), Blocks.STONE);
        MiniatureBlockEntity be = mini(h);
        ServerPlayer p = player(h, C.south(2));
        use(h, p, Items.OAK_DOOR, 2, -1, 2, Direction.UP);
        h.assertTrue(cell(be, 2, 1, 2).getValue(BlockStateProperties.DOUBLE_BLOCK_HALF) == DoubleBlockHalf.UPPER, "門沒有上半部");
        use(h, p, Items.STICK, 2, 0, 2, Direction.SOUTH);
        h.assertTrue(cell(be, 2, 0, 2).getValue(BlockStateProperties.OPEN) && cell(be, 2, 1, 2).getValue(BlockStateProperties.OPEN), "門沒有整扇打開");
        use(h, p, Items.WATER_BUCKET, 6, -1, 2, Direction.UP);
        h.assertTrue(cell(be, 6, 0, 2).is(Blocks.WATER) && p.getMainHandItem().is(Items.BUCKET), "倒水失敗");
        use(h, p, Items.BUCKET, 6, 0, 2, Direction.UP);
        h.assertTrue(cell(be, 6, 0, 2).isAir() && p.getMainHandItem().is(Items.WATER_BUCKET), "撈水失敗");
        use(h, p, Items.DIRT, 4, -1, 5, Direction.UP);
        use(h, p, Items.OAK_SAPLING, 4, 0, 5, Direction.UP);
        use(h, p, Items.BONE_MEAL, 4, 1, 5, Direction.UP);
        use(h, p, Items.BONE_MEAL, 4, 1, 5, Direction.UP);
        h.assertTrue(cell(be, 4, 1, 5).is(Blocks.OAK_LOG) && cell(be, 5, 5, 5).is(Blocks.OAK_LEAVES), "樹苗沒有長成樹");
        h.succeed();
    }

    private static void miniMine(GameTestHelper h) {
        MiniatureBlockEntity be = mini(h);
        ServerPlayer p = player(h, C.south(2));
        use(h, p, Items.STONE, 4, -1, 4, Direction.UP);
        use(h, p, Items.DIRT, 4, 0, 4, Direction.UP);
        hold(p, ItemStack.EMPTY);
        look(h, p, C, 4.5 / 8, 1.5 / 8, 5.0 / 8);
        p.gameMode.destroyBlock(h.absolutePos(C));
        h.assertTrue(cell(be, 4, 1, 4).isAir() && cell(be, 4, 0, 4).is(Blocks.STONE), "應只挖掉準心指著的泥土");
        h.assertItemEntityPresent(Items.DIRT, C, 2.0D);
        h.assertTrue(((MiniatureBlockEntity) BambooGameTests.reload(h, be)).getCount() == 1, "存讀檔後格數不符");
        h.succeed();
    }
}
