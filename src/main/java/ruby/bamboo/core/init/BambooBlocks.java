package ruby.bamboo.core.init;

import net.minecraft.world.level.block.state.properties.NoteBlockInstrument;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Supplier;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.CarpetBlock;
import net.minecraft.world.level.block.RotatedPillarBlock;
import net.minecraft.world.level.block.SlabBlock;
import net.minecraft.world.level.block.StairBlock;
import net.minecraft.world.level.block.sounds.BlockSoundSets;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.MapColor;
import net.minecraft.world.level.material.PushReaction;
import net.neoforged.neoforge.registries.DeferredBlock;
import net.neoforged.neoforge.registries.DeferredRegister;
import ruby.bamboo.BambooMod;
import ruby.bamboo.block.AndonBlock;
import ruby.bamboo.block.BambooBlock;
import ruby.bamboo.block.BambooPaneBlock;
import ruby.bamboo.block.BambooPotBlock;
import ruby.bamboo.block.BambooShootBlock;
import ruby.bamboo.block.BeanPlantBlock;
import ruby.bamboo.block.BlindBlock;
import ruby.bamboo.block.BroomBlock;
import ruby.bamboo.block.CampfireBlock;
import ruby.bamboo.block.CutBlock;
import ruby.bamboo.block.FireflyBottleBlock;
import ruby.bamboo.block.FishTrapBlock;
import ruby.bamboo.block.FlowerBedBlock;
import ruby.bamboo.block.GachaBlock;
import ruby.bamboo.block.GinkgoLeaveBlock;
import ruby.bamboo.block.GinkgoSaplingBlock;
import ruby.bamboo.block.HiganOreBlock;
import ruby.bamboo.block.HinokiLeaveBlock;
import ruby.bamboo.block.HinokiSaplingBlock;
import ruby.bamboo.block.HutonBlock;
import ruby.bamboo.block.IndLightBlock;
import ruby.bamboo.block.JPChestBlock;
import ruby.bamboo.block.KagaribiBlock;
import ruby.bamboo.block.KitunebiBlock;
import ruby.bamboo.block.LeafCarpetBlock;
import ruby.bamboo.block.MapleLeaveBlock;
import ruby.bamboo.block.MapleSaplingBlock;
import ruby.bamboo.block.MillBlock;
import ruby.bamboo.block.MillStoneBlock;
import ruby.bamboo.block.MiniatureBlock;
import ruby.bamboo.block.NorenBlock;
import ruby.bamboo.block.PaddyFieldBlock;
import ruby.bamboo.block.RicePlantBlock;
import ruby.bamboo.block.SakuraLeaveBlock;
import ruby.bamboo.block.SakuraSaplingBlock;
import ruby.bamboo.block.ShokudaiBlock;
import ruby.bamboo.block.SlideDoorBlock;
import ruby.bamboo.block.SpringBlock;
import ruby.bamboo.block.SpringWaterBlock;
import ruby.bamboo.block.TatamiBlock;
import ruby.bamboo.block.TatamiSlabBlock;
import ruby.bamboo.block.TomatoPlantBlock;
import ruby.bamboo.block.WallLanternBlock;
import ruby.bamboo.block.WallShelfBlock;

public final class BambooBlocks {
    public static final DeferredRegister.Blocks BLOCKS = DeferredRegister.createBlocks(BambooMod.MOD_ID);

    private static BlockBehaviour.Properties wood() {
        return BlockBehaviour.Properties.of().mapColor(MapColor.WOOD).sound(BlockSoundSets.WOOD).strength(2.0F);
    }

    private static BlockBehaviour.Properties woodColor(MapColor color) {
        return BlockBehaviour.Properties.of().mapColor(color).sound(BlockSoundSets.WOOD).strength(1.0F, 3.0F);
    }

    /** 建材：好挖，但很耐爆炸。 */
    private static BlockBehaviour.Properties stone(MapColor color) {
        return BlockBehaviour.Properties.of().mapColor(color).sound(BlockSoundSets.STONE).strength(0.5F, 300.0F);
    }

    private static BlockBehaviour.Properties brick(MapColor color) {
        return BlockBehaviour.Properties.of().mapColor(color).sound(BlockSoundSets.STONE).strength(1.5F, 6.0F).requiresCorrectToolForDrops();
    }

    /** 建材的半磚和樓梯。 */
    private static BlockBehaviour.Properties stoneShape(MapColor color) {
        return stone(color).instrument(NoteBlockInstrument.BASEDRUM);
    }

    private static BlockBehaviour.Properties waraProps() {
        return BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_YELLOW).sound(BlockSoundSets.GRASS).strength(0.5F, 300.0F);
    }

    private static BlockBehaviour.Properties tatamiSlab(MapColor color) {
        return BlockBehaviour.Properties.of().mapColor(color).sound(BlockSoundSets.GRASS).strength(0.5F);
    }

    /** 木板一族，比原版木板脆弱。 */
    private static BlockBehaviour.Properties planks(MapColor color) {
        return BlockBehaviour.Properties.of().mapColor(color).sound(BlockSoundSets.WOOD).strength(0.2F, 1.0F);
    }

    private static BlockBehaviour.Properties pane() {
        return BlockBehaviour.Properties.of().sound(BlockSoundSets.BAMBOO_WOOD).strength(0.3F).noOcclusion();
    }

    private static BlockBehaviour.Properties mill() {
        return BlockBehaviour.Properties.of().mapColor(MapColor.WOOD).sound(BlockSoundSets.WOOD).strength(1.0F).noOcclusion()
                .isSuffocating((s, l, p) -> false).isViewBlocking((s, l, p, a) -> false);
    }

    private static BlockBehaviour.Properties tatamiProps() {
        return BlockBehaviour.Properties.of().sound(BlockSoundSets.GRASS).strength(0.5F).noOcclusion();
    }

    private static BlockBehaviour.Properties slideDoorProps(boolean glass) {
        return BlockBehaviour.Properties.of()
                .mapColor(MapColor.WOOD)
                .sound(glass ? BlockSoundSets.GLASS : BlockSoundSets.WOOD)
                .strength(1.0F)
                .noOcclusion()
                .isSuffocating((s, l, p) -> false)
                .isViewBlocking((s, l, p, a) -> false);
    }

    private static BlockBehaviour.Properties leafProps() {
        return BlockBehaviour.Properties.of()
                .mapColor(MapColor.PLANT)
                .sound(BlockSoundSets.GRASS)
                .strength(0.2F)
                .randomTicks()
                .noOcclusion()
                .lightLevel(s -> 9)
                .isSuffocating((s, l, p) -> false)
                .isViewBlocking((s, l, p, a) -> false)
                .pushReaction(PushReaction.POPPED);
    }

    private static BlockBehaviour.Properties saplingProps() {
        return BlockBehaviour.Properties.of()
                .mapColor(MapColor.PLANT)
                .sound(BlockSoundSets.GRASS)
                .noCollision()
                .randomTicks()
                .instabreak()
                .pushReaction(PushReaction.POPPED);
    }

    private static BlockBehaviour.Properties leafCarpetProps(MapColor color) {
        return BlockBehaviour.Properties.of()
                .mapColor(color)
                .sound(BlockSoundSets.GRASS)
                .strength(0.2F)
                .noOcclusion()
                .isSuffocating((s, l, p) -> false)
                .isViewBlocking((s, l, p, a) -> false);
    }

    private static BlockBehaviour.Properties cropProps() {
        return BlockBehaviour.Properties.of()
                .mapColor(MapColor.PLANT)
                .sound(BlockSoundSets.CROP)
                .noCollision()
                .randomTicks()
                .instabreak()
                .pushReaction(PushReaction.POPPED);
    }

    private static Supplier<BlockBehaviour.Properties> oreProps(boolean deepslate) {
        return () -> BlockBehaviour.Properties.of()
                .mapColor(deepslate ? MapColor.DEEPSLATE : MapColor.STONE)
                .instrument(NoteBlockInstrument.BASEDRUM)
                .sound(deepslate ? BlockSoundSets.DEEPSLATE : BlockSoundSets.STONE)
                .strength(deepslate ? 4.5F : 3.0F, 3.0F)
                .requiresCorrectToolForDrops();
    }

    // === Building Blocks & Slabs (Stage 5 MVP) ===
    public static final DeferredBlock<Block> PLASTER = BLOCKS.registerSimpleBlock("plaster", () -> stone(MapColor.QUARTZ));
    public static final DeferredBlock<Block> NAMAKO = BLOCKS.registerSimpleBlock("namako", () -> stone(MapColor.DEEPSLATE));
    public static final DeferredBlock<Block> CHECKERED_OAK = BLOCKS.registerSimpleBlock("checkered_oak", () -> woodColor(MapColor.WOOD));
    public static final DeferredBlock<Block> CHECKERED_PINE = BLOCKS.registerSimpleBlock("checkered_pine", () -> woodColor(MapColor.TERRACOTTA_BROWN));
    public static final DeferredBlock<Block> CHECKERED_BIRCH = BLOCKS.registerSimpleBlock("checkered_birch", () -> woodColor(MapColor.SAND));
    public static final DeferredBlock<Block> KAWARA = BLOCKS.registerSimpleBlock("kawara", () -> stone(MapColor.COLOR_GRAY));
    public static final DeferredBlock<Block> KAYA = BLOCKS.registerSimpleBlock("kaya", () -> stone(MapColor.COLOR_BROWN));
    public static final DeferredBlock<RotatedPillarBlock> SAKURA_PLANKS = BLOCKS.registerBlock("sakura_planks", RotatedPillarBlock::new, () -> planks(MapColor.COLOR_PINK));
    public static final DeferredBlock<Block> YOROIITA = BLOCKS.registerSimpleBlock("yoroiita", BambooBlocks::wood);

    public static final DeferredBlock<SlabBlock> PLASTER_SLAB = BLOCKS.registerBlock("plaster_slab", SlabBlock::new, () -> stoneShape(MapColor.QUARTZ));
    public static final DeferredBlock<SlabBlock> NAMAKO_SLAB = BLOCKS.registerBlock("namako_slab", SlabBlock::new, () -> stoneShape(MapColor.DEEPSLATE));
    public static final DeferredBlock<SlabBlock> CHECKERED_OAK_SLAB = BLOCKS.registerBlock("checkered_oak_slab", SlabBlock::new, () -> woodColor(MapColor.WOOD));
    public static final DeferredBlock<SlabBlock> CHECKERED_PINE_SLAB = BLOCKS.registerBlock("checkered_pine_slab", SlabBlock::new, () -> woodColor(MapColor.TERRACOTTA_BROWN));
    public static final DeferredBlock<SlabBlock> CHECKERED_BIRCH_SLAB = BLOCKS.registerBlock("checkered_birch_slab", SlabBlock::new, () -> woodColor(MapColor.SAND));
    public static final DeferredBlock<SlabBlock> KAWARA_SLAB = BLOCKS.registerBlock("kawara_slab", SlabBlock::new, () -> stoneShape(MapColor.COLOR_GRAY));
    public static final DeferredBlock<SlabBlock> KAYA_SLAB = BLOCKS.registerBlock("kaya_slab", SlabBlock::new, () -> stoneShape(MapColor.COLOR_BROWN));
    public static final DeferredBlock<SlabBlock> SAKURA_SLAB = BLOCKS.registerBlock("sakura_slab", SlabBlock::new, () -> wood().mapColor(MapColor.COLOR_PINK));
    public static final DeferredBlock<SlabBlock> YOROIITA_SLAB = BLOCKS.registerBlock("yoroiita_slab", SlabBlock::new, BambooBlocks::wood);

    public static final DeferredBlock<StairBlock> KAYA_STAIRS = BLOCKS.registerBlock(
            "kaya_stairs", p -> new StairBlock(KAYA.get().defaultBlockState(), p), () -> stoneShape(MapColor.COLOR_BROWN));
    public static final DeferredBlock<CarpetBlock> DECO_CARPET = BLOCKS.registerBlock(
            "deco_carpet", CarpetBlock::new,
            () -> BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_GREEN).sound(BlockSoundSets.GRASS).strength(0.2F).noOcclusion());

    // === Wave 1: Additional Deco Blocks, Slabs & Stairs ===
    public static final DeferredBlock<Block> WARA = BLOCKS.registerSimpleBlock("wara", () -> stone(MapColor.COLOR_YELLOW));
    public static final DeferredBlock<SlabBlock> WARA_SLAB = BLOCKS.registerBlock("wara_slab", SlabBlock::new, () -> stoneShape(MapColor.COLOR_YELLOW));
    public static final DeferredBlock<StairBlock> WARA_STAIRS = BLOCKS.registerBlock(
            "wara_stairs", p -> new StairBlock(WARA.get().defaultBlockState(), p), () -> stoneShape(MapColor.COLOR_YELLOW));

    public static final DeferredBlock<Block> STRAW_BLOCK = BLOCKS.registerSimpleBlock("straw_block", BambooBlocks::waraProps);
    public static final DeferredBlock<SlabBlock> STRAW_SLAB = BLOCKS.registerBlock("straw_slab", SlabBlock::new, BambooBlocks::waraProps);
    public static final DeferredBlock<StairBlock> STRAW_STAIRS = BLOCKS.registerBlock(
            "straw_stairs", p -> new StairBlock(STRAW_BLOCK.get().defaultBlockState(), p), BambooBlocks::waraProps);

    public static final DeferredBlock<Block> CBIRCH = BLOCKS.registerSimpleBlock("cbirch", () -> stone(MapColor.SAND));
    public static final DeferredBlock<SlabBlock> CBIRCH_SLAB = BLOCKS.registerBlock("cbirch_slab", SlabBlock::new, () -> stoneShape(MapColor.SAND));
    public static final DeferredBlock<StairBlock> CBIRCH_STAIRS = BLOCKS.registerBlock(
            "cbirch_stairs", p -> new StairBlock(CBIRCH.get().defaultBlockState(), p), () -> stoneShape(MapColor.SAND));

    public static final DeferredBlock<Block> COAK = BLOCKS.registerSimpleBlock("coak", () -> stone(MapColor.WOOD));
    public static final DeferredBlock<SlabBlock> COAK_SLAB = BLOCKS.registerBlock("coak_slab", SlabBlock::new, () -> stoneShape(MapColor.WOOD));
    public static final DeferredBlock<StairBlock> COAK_STAIRS = BLOCKS.registerBlock(
            "coak_stairs", p -> new StairBlock(COAK.get().defaultBlockState(), p), () -> stoneShape(MapColor.WOOD));

    public static final DeferredBlock<Block> CPINE = BLOCKS.registerSimpleBlock("cpine", () -> stone(MapColor.TERRACOTTA_BROWN));
    public static final DeferredBlock<SlabBlock> CPINE_SLAB = BLOCKS.registerBlock("cpine_slab", SlabBlock::new, () -> stoneShape(MapColor.TERRACOTTA_BROWN));
    public static final DeferredBlock<StairBlock> CPINE_STAIRS = BLOCKS.registerBlock(
            "cpine_stairs", p -> new StairBlock(CPINE.get().defaultBlockState(), p), () -> stoneShape(MapColor.TERRACOTTA_BROWN));

    public static final DeferredBlock<StairBlock> PLASTER_STAIRS = BLOCKS.registerBlock(
            "plaster_stairs", p -> new StairBlock(PLASTER.get().defaultBlockState(), p), () -> stoneShape(MapColor.QUARTZ));
    public static final DeferredBlock<StairBlock> NAMAKO_STAIRS = BLOCKS.registerBlock(
            "namako_stairs", p -> new StairBlock(NAMAKO.get().defaultBlockState(), p), () -> stoneShape(MapColor.DEEPSLATE));
    public static final DeferredBlock<StairBlock> KAWARA_STAIRS = BLOCKS.registerBlock(
            "kawara_stairs", p -> new StairBlock(KAWARA.get().defaultBlockState(), p), () -> stoneShape(MapColor.COLOR_GRAY));

    public static final DeferredBlock<StairBlock> CHECKERED_OAK_STAIRS = BLOCKS.registerBlock(
            "checkered_oak_stairs", p -> new StairBlock(CHECKERED_OAK.get().defaultBlockState(), p), () -> woodColor(MapColor.WOOD));
    public static final DeferredBlock<StairBlock> CHECKERED_BIRCH_STAIRS = BLOCKS.registerBlock(
            "checkered_birch_stairs", p -> new StairBlock(CHECKERED_BIRCH.get().defaultBlockState(), p), () -> woodColor(MapColor.SAND));
    public static final DeferredBlock<StairBlock> CHECKERED_PINE_STAIRS = BLOCKS.registerBlock(
            "checkered_pine_stairs", p -> new StairBlock(CHECKERED_PINE.get().defaultBlockState(), p), () -> woodColor(MapColor.TERRACOTTA_BROWN));

    public static final DeferredBlock<Block> BRICK_ORANGE = BLOCKS.registerSimpleBlock("brick_orange", () -> brick(MapColor.TERRACOTTA_ORANGE));
    public static final DeferredBlock<SlabBlock> BRICK_ORANGE_SLAB = BLOCKS.registerBlock("brick_orange_slab", SlabBlock::new, () -> brick(MapColor.TERRACOTTA_ORANGE));
    public static final DeferredBlock<StairBlock> BRICK_ORANGE_STAIRS = BLOCKS.registerBlock(
            "brick_orange_stairs", p -> new StairBlock(BRICK_ORANGE.get().defaultBlockState(), p), () -> brick(MapColor.TERRACOTTA_ORANGE));

    public static final DeferredBlock<Block> BRICK_WHITE = BLOCKS.registerSimpleBlock("brick_white", () -> brick(MapColor.QUARTZ));
    public static final DeferredBlock<SlabBlock> BRICK_WHITE_SLAB = BLOCKS.registerBlock("brick_white_slab", SlabBlock::new, () -> brick(MapColor.QUARTZ));
    public static final DeferredBlock<StairBlock> BRICK_WHITE_STAIRS = BLOCKS.registerBlock(
            "brick_white_stairs", p -> new StairBlock(BRICK_WHITE.get().defaultBlockState(), p), () -> brick(MapColor.QUARTZ));

    public static final DeferredBlock<Block> BRICK_BROWN = BLOCKS.registerSimpleBlock("brick_brown", () -> brick(MapColor.TERRACOTTA_BROWN));
    public static final DeferredBlock<SlabBlock> BRICK_BROWN_SLAB = BLOCKS.registerBlock("brick_brown_slab", SlabBlock::new, () -> brick(MapColor.TERRACOTTA_BROWN));
    public static final DeferredBlock<StairBlock> BRICK_BROWN_STAIRS = BLOCKS.registerBlock(
            "brick_brown_stairs", p -> new StairBlock(BRICK_BROWN.get().defaultBlockState(), p), () -> brick(MapColor.TERRACOTTA_BROWN));

    // === Sakura & Bamboo ===
    public static final DeferredBlock<RotatedPillarBlock> SAKURA_LOG = BLOCKS.registerBlock("sakura_log", RotatedPillarBlock::new, BambooBlocks::wood);
    public static final DeferredBlock<SakuraLeaveBlock> SAKURA_LEAVE = BLOCKS.registerBlock(
            "sakura_leave", SakuraLeaveBlock::new, () -> leafProps());
    public static final DeferredBlock<SakuraSaplingBlock> SAKURA_SAPLING = BLOCKS.registerBlock(
            "sakura_sapling", SakuraSaplingBlock::new, BambooBlocks::saplingProps);
    public static final DeferredBlock<LeafCarpetBlock> SAKURA_CARPET = BLOCKS.registerBlock(
            "sakura_carpet", LeafCarpetBlock::new, () -> leafCarpetProps(MapColor.COLOR_PINK));

    // === Wave 1: Maple / Ginkgo / Hinoki Trees & Leaf Carpets ===
    public static final DeferredBlock<Block> MAPLE_PLANKS = BLOCKS.registerSimpleBlock("maple_planks", () -> planks(MapColor.SAND));
    public static final DeferredBlock<SlabBlock> MAPLE_SLAB = BLOCKS.registerBlock("maple_slab", SlabBlock::new, () -> planks(MapColor.SAND));
    public static final DeferredBlock<StairBlock> MAPLE_STAIRS = BLOCKS.registerBlock(
            "maple_stairs", p -> new StairBlock(MAPLE_PLANKS.get().defaultBlockState(), p), () -> planks(MapColor.SAND));
    public static final DeferredBlock<RotatedPillarBlock> MAPLE_LOG = BLOCKS.registerBlock("maple_log", RotatedPillarBlock::new, BambooBlocks::wood);
    public static final DeferredBlock<MapleLeaveBlock> MAPLE_LEAVE = BLOCKS.registerBlock(
            "maple_leave", MapleLeaveBlock::new, () -> leafProps());
    public static final DeferredBlock<MapleSaplingBlock> MAPLE_SAPLING = BLOCKS.registerBlock(
            "maple_sapling", MapleSaplingBlock::new, BambooBlocks::saplingProps);
    public static final DeferredBlock<LeafCarpetBlock> MAPLE_CARPET = BLOCKS.registerBlock(
            "maple_carpet", LeafCarpetBlock::new, () -> leafCarpetProps(MapColor.COLOR_RED));

    public static final DeferredBlock<Block> GINKGO_PLANKS = BLOCKS.registerSimpleBlock("ginkgo_planks", () -> planks(MapColor.COLOR_YELLOW));
    public static final DeferredBlock<SlabBlock> GINKGO_SLAB = BLOCKS.registerBlock("ginkgo_slab", SlabBlock::new, () -> planks(MapColor.COLOR_YELLOW));
    public static final DeferredBlock<StairBlock> GINKGO_STAIRS = BLOCKS.registerBlock(
            "ginkgo_stairs", p -> new StairBlock(GINKGO_PLANKS.get().defaultBlockState(), p), () -> planks(MapColor.COLOR_YELLOW));
    public static final DeferredBlock<RotatedPillarBlock> GINKGO_LOG = BLOCKS.registerBlock("ginkgo_log", RotatedPillarBlock::new, BambooBlocks::wood);
    public static final DeferredBlock<GinkgoLeaveBlock> GINKGO_LEAVE = BLOCKS.registerBlock(
            "ginkgo_leave", GinkgoLeaveBlock::new, () -> leafProps());
    public static final DeferredBlock<GinkgoSaplingBlock> GINKGO_SAPLING = BLOCKS.registerBlock(
            "ginkgo_sapling", GinkgoSaplingBlock::new, BambooBlocks::saplingProps);
    public static final DeferredBlock<LeafCarpetBlock> GINKGO_CARPET = BLOCKS.registerBlock(
            "ginkgo_carpet", LeafCarpetBlock::new, () -> leafCarpetProps(MapColor.COLOR_YELLOW));

    public static final DeferredBlock<Block> HINOKI_PLANKS = BLOCKS.registerSimpleBlock("hinoki_planks", () -> planks(MapColor.TERRACOTTA_WHITE));
    public static final DeferredBlock<SlabBlock> HINOKI_SLAB = BLOCKS.registerBlock("hinoki_slab", SlabBlock::new, () -> planks(MapColor.TERRACOTTA_WHITE));
    public static final DeferredBlock<StairBlock> HINOKI_STAIRS = BLOCKS.registerBlock(
            "hinoki_stairs", p -> new StairBlock(HINOKI_PLANKS.get().defaultBlockState(), p), () -> planks(MapColor.TERRACOTTA_WHITE));
    public static final DeferredBlock<RotatedPillarBlock> HINOKI_LOG = BLOCKS.registerBlock("hinoki_log", RotatedPillarBlock::new, BambooBlocks::wood);
    public static final DeferredBlock<HinokiLeaveBlock> HINOKI_LEAVE = BLOCKS.registerBlock(
            "hinoki_leave", HinokiLeaveBlock::new, () -> leafProps());
    public static final DeferredBlock<HinokiSaplingBlock> HINOKI_SAPLING = BLOCKS.registerBlock(
            "hinoki_sapling", HinokiSaplingBlock::new, BambooBlocks::saplingProps);
    public static final DeferredBlock<LeafCarpetBlock> HINOKI_CARPET = BLOCKS.registerBlock(
            "hinoki_carpet", LeafCarpetBlock::new, () -> leafCarpetProps(MapColor.PLANT));

    public static final DeferredBlock<BambooBlock> BAMBOO = BLOCKS.registerBlock(
            "bamboo", BambooBlock::new,
            () -> BlockBehaviour.Properties.of()
                    .mapColor(MapColor.PLANT)
                    .sound(BlockSoundSets.BAMBOO)
                    .strength(0.75F, 1.0F)
                    .randomTicks()
                    .noOcclusion()
                    .dynamicShape()
                    .offsetType(BlockBehaviour.OffsetType.XZ)
                    .pushReaction(PushReaction.POPPED));
    public static final DeferredBlock<BambooShootBlock> BAMBOO_SHOOT = BLOCKS.registerBlock(
            "bamboo_shoot", BambooShootBlock::new,
            () -> BlockBehaviour.Properties.of()
                    .mapColor(MapColor.PLANT)
                    .sound(BlockSoundSets.CROP)
                    .strength(0.05F)
                    .randomTicks()
                    .noCollision()
                    .pushReaction(PushReaction.POPPED));

    // === Tatami ===
    public static final DeferredBlock<TatamiBlock> TATAMI = BLOCKS.registerBlock("tatami", TatamiBlock::new, BambooBlocks::tatamiProps);
    public static final DeferredBlock<TatamiBlock> TATAMI_NON_BORDER = BLOCKS.registerBlock("tatami_non_border", TatamiBlock::new, BambooBlocks::tatamiProps);
    public static final DeferredBlock<TatamiBlock> TATAMI_TAN = BLOCKS.registerBlock("tatami_tan", TatamiBlock::new, BambooBlocks::tatamiProps);
    public static final DeferredBlock<TatamiBlock> TATAMI_TAN_NON_BORDER = BLOCKS.registerBlock("tatami_tan_non_border", TatamiBlock::new, BambooBlocks::tatamiProps);
    public static final DeferredBlock<TatamiSlabBlock> TATAMI_SLAB = BLOCKS.registerBlock("tatami_slab", TatamiSlabBlock::new, () -> tatamiSlab(MapColor.SAND));
    public static final DeferredBlock<TatamiSlabBlock> TATAMI_TAN_SLAB = BLOCKS.registerBlock("tatami_tan_slab", TatamiSlabBlock::new, () -> tatamiSlab(MapColor.TERRACOTTA_BROWN));

    // === Panes, Blind & Noren ===
    public static final DeferredBlock<BambooPaneBlock> BAMBOO_PANE = BLOCKS.registerBlock(
            "bamboo_pane", BambooPaneBlock::new, () -> pane());
    public static final DeferredBlock<BambooPaneBlock> BAMBOO_PANE2 = BLOCKS.registerBlock(
            "bamboo_pane2", BambooPaneBlock::new, () -> pane());
    public static final DeferredBlock<BambooPaneBlock> BAMBOO_PANE3 = BLOCKS.registerBlock(
            "bamboo_pane3", BambooPaneBlock::new, () -> pane());
    public static final DeferredBlock<BambooPaneBlock> RANMA = BLOCKS.registerBlock(
            "ranma", BambooPaneBlock::new, () -> pane());
    public static final DeferredBlock<BlindBlock> BLIND = BLOCKS.registerBlock(
            "blind", BlindBlock::new, () -> BlockBehaviour.Properties.of().sound(BlockSoundSets.WOOD).strength(0.5F).noOcclusion().noCollision());
    public static final DeferredBlock<NorenBlock> NOREN_BLUE = BLOCKS.registerBlock(
            "noren_blue", NorenBlock::new,
            () -> BlockBehaviour.Properties.of().sound(BlockSoundSets.WOOL).strength(0.3F).noOcclusion().noCollision());
    public static final DeferredBlock<NorenBlock> NOREN_PURPLE = BLOCKS.registerBlock(
            "noren_purple", NorenBlock::new,
            () -> BlockBehaviour.Properties.of().sound(BlockSoundSets.WOOL).strength(0.3F).noOcclusion().noCollision());

    // === Lighting, Garden Deco & Furniture ===
    public static final DeferredBlock<AndonBlock> ANDON = BLOCKS.registerBlock(
            "andon", AndonBlock::new,
            () -> BlockBehaviour.Properties.of().mapColor(MapColor.NONE).sound(BlockSoundSets.WOOD).strength(0.3F, 300.0F)
                    .lightLevel(s -> 14).noOcclusion().isSuffocating((s, l, p) -> false).isViewBlocking((s, l, p, a) -> false));
    public static final DeferredBlock<KitunebiBlock> KITUNEBI = BLOCKS.registerBlock(
            "kitunebi", KitunebiBlock::new,
            () -> BlockBehaviour.Properties.of().mapColor(MapColor.NONE).sound(BlockSoundSets.WOOL).instabreak()
                    .lightLevel(s -> 15).noCollision().noOcclusion().isSuffocating((s, l, p) -> false).isViewBlocking((s, l, p, a) -> false));
    public static final DeferredBlock<HutonBlock> HUTON = BLOCKS.registerBlock(
            "huton", HutonBlock::new,
            () -> BlockBehaviour.Properties.of().mapColor(MapColor.NONE).sound(BlockSoundSets.WOOL).strength(0.5F, 300.0F).noOcclusion()
                    .isSuffocating((s, l, p) -> false).isViewBlocking((s, l, p, a) -> false));

    public static final DeferredBlock<BroomBlock> BROOM_STRAIGHT = BLOCKS.registerBlock(
            "broom_straight", BroomBlock::new,
            () -> BlockBehaviour.Properties.of().mapColor(MapColor.SAND).sound(BlockSoundSets.SAND).strength(0.5F));
    public static final DeferredBlock<BroomBlock> BROOM_CURVE = BLOCKS.registerBlock(
            "broom_curve", BroomBlock::new,
            () -> BlockBehaviour.Properties.of().mapColor(MapColor.SAND).sound(BlockSoundSets.SAND).strength(0.5F));
    public static final DeferredBlock<KagaribiBlock> KAGARIBI = BLOCKS.registerBlock(
            "kagaribi", KagaribiBlock::new,
            () -> BlockBehaviour.Properties.of().mapColor(MapColor.FIRE).sound(BlockSoundSets.WOOD).strength(0.5F)
                    .lightLevel(s -> 15).noOcclusion().noCollision()
                    .isSuffocating((s, l, p) -> false).isViewBlocking((s, l, p, a) -> false));
    public static final DeferredBlock<ShokudaiBlock> SHOKUDAI = BLOCKS.registerBlock(
            "shokudai", ShokudaiBlock::new,
            () -> BlockBehaviour.Properties.of().mapColor(MapColor.WOOD).sound(BlockSoundSets.WOOD).instabreak()
                    .lightLevel(s -> 14).noOcclusion().noCollision()
                    .isSuffocating((s, l, p) -> false).isViewBlocking((s, l, p, a) -> false));
    public static final DeferredBlock<WallLanternBlock> WALL_LANTERN = BLOCKS.registerBlock(
            "wall_lantern", WallLanternBlock::new,
            () -> BlockBehaviour.Properties.of().mapColor(MapColor.NONE).sound(BlockSoundSets.LANTERN).strength(0.3F, 300.0F)
                    .lightLevel(s -> 15).noOcclusion()
                    .isSuffocating((s, l, p) -> false).isViewBlocking((s, l, p, a) -> false));

    public static final List<DeferredBlock<IndLightBlock>> INDLIGHTS = registerIndLights();

    private static List<DeferredBlock<IndLightBlock>> registerIndLights() {
        List<DeferredBlock<IndLightBlock>> list = new ArrayList<>();
        for (IndLightBlock.DyeColor color : IndLightBlock.DyeColor.values()) {
            list.add(BLOCKS.registerBlock(
                    "indlight_" + color.name,
                    p -> new IndLightBlock(color, p),
                    () -> BlockBehaviour.Properties.of()
                            .sound(BlockSoundSets.STONE)
                            .strength(0.3F, 300.0F)
                            .lightLevel(s -> 15)
                            .noOcclusion()));
        }
        return List.copyOf(list);
    }

    // === Higan Ores ===
    public static final DeferredBlock<HiganOreBlock> MAPLE_ORE = BLOCKS.registerBlock("maple_ore", HiganOreBlock::new, oreProps(false));
    public static final DeferredBlock<HiganOreBlock> GINKGO_ORE = BLOCKS.registerBlock("ginkgo_ore", HiganOreBlock::new, oreProps(false));
    public static final DeferredBlock<HiganOreBlock> SAKURA_ORE = BLOCKS.registerBlock("sakura_ore", HiganOreBlock::new, oreProps(false));
    public static final DeferredBlock<HiganOreBlock> DEEPSLATE_MAPLE_ORE = BLOCKS.registerBlock("deepslate_maple_ore", HiganOreBlock::new, oreProps(true));
    public static final DeferredBlock<HiganOreBlock> DEEPSLATE_GINKGO_ORE = BLOCKS.registerBlock("deepslate_ginkgo_ore", HiganOreBlock::new, oreProps(true));
    public static final DeferredBlock<HiganOreBlock> DEEPSLATE_SAKURA_ORE = BLOCKS.registerBlock("deepslate_sakura_ore", HiganOreBlock::new, oreProps(true));

    // === Farming ===
    public static final DeferredBlock<PaddyFieldBlock> PADDY_FIELD = BLOCKS.registerBlock(
            "paddy_field", PaddyFieldBlock::new,
            () -> BlockBehaviour.Properties.of().mapColor(MapColor.DIRT).sound(BlockSoundSets.GRAVEL).strength(0.6F).randomTicks());
    public static final DeferredBlock<RicePlantBlock> RICE_PLANT = BLOCKS.registerBlock("rice_plant", RicePlantBlock::new, BambooBlocks::cropProps);
    public static final DeferredBlock<TomatoPlantBlock> TOMATO_PLANT = BLOCKS.registerBlock("tomato_plant", TomatoPlantBlock::new, BambooBlocks::cropProps);
    public static final DeferredBlock<BeanPlantBlock> BEAN_PLANT = BLOCKS.registerBlock("bean_plant", BeanPlantBlock::new, BambooBlocks::cropProps);

    // === Sliding Doors (incl. Q7-2 amado + Wave 1 yokogumi/tategumi) ===
    public static final DeferredBlock<SlideDoorBlock> HUSUMA = BLOCKS.registerBlock("husuma", SlideDoorBlock::new, () -> slideDoorProps(false));
    public static final DeferredBlock<SlideDoorBlock> SHOJI = BLOCKS.registerBlock("shoji", SlideDoorBlock::new, () -> slideDoorProps(false));
    public static final DeferredBlock<SlideDoorBlock> SHOJI_YOKOGUMI = BLOCKS.registerBlock("shoji_yokogumi", SlideDoorBlock::new, () -> slideDoorProps(false));
    public static final DeferredBlock<SlideDoorBlock> SHOJI_TATEGUMI = BLOCKS.registerBlock("shoji_tategumi", SlideDoorBlock::new, () -> slideDoorProps(false));
    public static final DeferredBlock<SlideDoorBlock> GLASSDOOR = BLOCKS.registerBlock("glassdoor", SlideDoorBlock::new, () -> slideDoorProps(true));
    public static final DeferredBlock<SlideDoorBlock> GLASSDOOR_GRID = BLOCKS.registerBlock("glassdoor_grid", SlideDoorBlock::new, () -> slideDoorProps(true));
    public static final DeferredBlock<SlideDoorBlock> SHOJI_YUKIMI = BLOCKS.registerBlock("shoji_yukimi", SlideDoorBlock::new, () -> slideDoorProps(true));
    public static final DeferredBlock<SlideDoorBlock> AMADO = BLOCKS.registerBlock("amado", SlideDoorBlock::new, () -> slideDoorProps(false));

    // === BlockEntity Blocks ===
    public static final DeferredBlock<JPChestBlock> JPCHEST = BLOCKS.registerBlock(
            "jpchest", JPChestBlock::new,
            () -> BlockBehaviour.Properties.of().mapColor(MapColor.WOOD).sound(BlockSoundSets.WOOD).strength(3.0F, 10.0F));
    public static final DeferredBlock<CampfireBlock> CAMPFIRE = BLOCKS.registerBlock(
            "campfire", CampfireBlock::new,
            () -> BlockBehaviour.Properties.of().mapColor(MapColor.NONE).sound(BlockSoundSets.WOOD).strength(1.0F, 300.0F).noOcclusion().lightLevel(s -> 13).pushReaction(PushReaction.IMMOVEABLE));
    public static final DeferredBlock<MillBlock> WATERWHEEL = BLOCKS.registerBlock(
            "waterwheel", p -> new MillBlock(MillBlock.Type.WATERWHEEL, p), () -> mill());
    public static final DeferredBlock<MillBlock> WINDMILL = BLOCKS.registerBlock(
            "windmill", p -> new MillBlock(MillBlock.Type.WINDMILL, p), () -> mill());
    public static final DeferredBlock<MillBlock> WINDMILL_CLOTH = BLOCKS.registerBlock(
            "windmill_cloth", p -> new MillBlock(MillBlock.Type.WINDMILL_CLOTH, p), () -> mill());

    // === Wave 2: Interactive Utility & Decor BE Blocks ===
    public static final DeferredBlock<MillStoneBlock> MILLSTONE = BLOCKS.registerBlock(
            "millstone", MillStoneBlock::new,
            () -> BlockBehaviour.Properties.of().mapColor(MapColor.STONE).sound(BlockSoundSets.STONE).strength(1.0F, 300.0F).noOcclusion());
    public static final DeferredBlock<BambooPotBlock> BAMBOO_POT = BLOCKS.registerBlock(
            "bamboo_pot", BambooPotBlock::new,
            () -> BlockBehaviour.Properties.of().mapColor(MapColor.WOOD).sound(BlockSoundSets.WOOD).strength(0.5F).noOcclusion()
                    .isSuffocating((s, l, p) -> false).isViewBlocking((s, l, p, a) -> false));
    public static final DeferredBlock<FlowerBedBlock> FLOWER_BED = BLOCKS.registerBlock(
            "flower_bed", FlowerBedBlock::new,
            () -> BlockBehaviour.Properties.of().mapColor(MapColor.DIRT).sound(BlockSoundSets.GRAVEL).strength(0.6F));
    public static final DeferredBlock<WallShelfBlock> WALL_SHELF = BLOCKS.registerBlock(
            "wall_shelf", WallShelfBlock::new,
            () -> BlockBehaviour.Properties.of().mapColor(MapColor.WOOD).sound(BlockSoundSets.WOOD).strength(1.5F).noOcclusion()
                    .isSuffocating((s, l, p) -> false).isViewBlocking((s, l, p, a) -> false));
    public static final DeferredBlock<FireflyBottleBlock> FIREFLY_BOTTLE = BLOCKS.registerBlock(
            "firefly_bottle", FireflyBottleBlock::new,
            () -> BlockBehaviour.Properties.of().mapColor(MapColor.NONE).sound(BlockSoundSets.GLASS).strength(0.3F)
                    .lightLevel(s -> 9).noOcclusion().isSuffocating((s, l, p) -> false).isViewBlocking((s, l, p, a) -> false));
    public static final DeferredBlock<FishTrapBlock> FISH_TRAP = BLOCKS.registerBlock(
            "fish_trap", FishTrapBlock::new,
            () -> BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_BROWN).sound(BlockSoundSets.BAMBOO).strength(1.0F, 3.0F)
                    .noOcclusion().isSuffocating((s, l, p) -> false).isViewBlocking((s, l, p, a) -> false));
    public static final DeferredBlock<SpringBlock> SPRING_BLOCK = BLOCKS.registerBlock(
            "spring_block", SpringBlock::new,
            () -> BlockBehaviour.Properties.of().mapColor(MapColor.STONE).sound(BlockSoundSets.STONE).strength(1.0F, 300.0F));
    public static final DeferredBlock<SpringWaterBlock> SPRING_WATER = BLOCKS.registerBlock(
            "spring_water", p -> new SpringWaterBlock(SpringFluids.SPRING_WATER_SOURCE.get(), p),
            () -> BlockBehaviour.Properties.of().mapColor(MapColor.WATER).noCollision().strength(100.0F).noLootTable().noOcclusion());
    public static final DeferredBlock<MiniatureBlock> MINIATURE = BLOCKS.registerBlock(
            "miniature", MiniatureBlock::new,
            () -> BlockBehaviour.Properties.of().mapColor(MapColor.WOOD).strength(1.0F, 3.0F).noOcclusion()
                    .isSuffocating((s, l, p) -> false).isViewBlocking((s, l, p, a) -> false).isRedstoneConductor((s, l, p) -> false)
                    .pushReaction(PushReaction.IMMOVEABLE));
    public static final DeferredBlock<CutBlock> CUT_BLOCK = BLOCKS.registerBlock(
            "cut_block", CutBlock::new,
            () -> BlockBehaviour.Properties.of().mapColor(MapColor.WOOD).strength(1.0F, 3.0F).noOcclusion().dynamicShape()
                    .isSuffocating((s, l, p) -> false).isViewBlocking((s, l, p, a) -> false).isRedstoneConductor((s, l, p) -> false)
                    .pushReaction(PushReaction.IMMOVEABLE));

    // === Wave 5: Gacha Machines ===
    public static final DeferredBlock<GachaBlock> GACHA = BLOCKS.registerBlock(
            "gacha", GachaBlock::new,
            () -> BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_RED).sound(BlockSoundSets.METAL).strength(1.5F, 1200.0F).pushReaction(PushReaction.POPPED).noOcclusion());
    public static final DeferredBlock<GachaBlock> GACHA_BLUE = BLOCKS.registerBlock(
            "gacha_blue", GachaBlock::new,
            () -> BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_RED).sound(BlockSoundSets.METAL).strength(1.5F, 1200.0F).pushReaction(PushReaction.POPPED).noOcclusion());

    private BambooBlocks() {
    }
}
