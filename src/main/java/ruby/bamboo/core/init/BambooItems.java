package ruby.bamboo.core.init;

import net.minecraft.world.item.DoubleHighBlockItem;
import ruby.bamboo.item.CutBlockItem;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.neoforged.neoforge.registries.DeferredBlock;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;
import ruby.bamboo.BambooMod;
import ruby.bamboo.block.IndLightBlock;
import ruby.bamboo.capsule.CapsuleTier;
import ruby.bamboo.entity.ZabutonColor;
import ruby.bamboo.item.BambooBowItem;
import ruby.bamboo.item.BambooFoodItem;
import ruby.bamboo.item.BambooFoods;
import ruby.bamboo.item.BambooRodItem;
import ruby.bamboo.item.BlackjackItem;
import ruby.bamboo.item.CapsuleBallItem;
import ruby.bamboo.item.ClimbingClawItem;
import ruby.bamboo.item.CommonKatana;
import ruby.bamboo.item.DaifugoItem;
import ruby.bamboo.item.FirecrackerItem;
import ruby.bamboo.item.FishingBaitItem;
import ruby.bamboo.item.FoldingFan;
import ruby.bamboo.item.FreeCellItem;
import ruby.bamboo.item.GachaCapsuleItem;
import ruby.bamboo.item.GachaCoinItem;
import ruby.bamboo.item.GardenSpadeItem;
import ruby.bamboo.item.ItemMagnetItem;
import ruby.bamboo.item.KakezikuItem;
import ruby.bamboo.item.LureItem;
import ruby.bamboo.item.MaidClothesItem;
import ruby.bamboo.item.MonsterFigureItem;
import ruby.bamboo.item.NinjaBraceletItem;
import ruby.bamboo.item.PaddyFieldHoeItem;
import ruby.bamboo.item.Sack;
import ruby.bamboo.item.ShurikenItem;
import ruby.bamboo.item.SkillBookItem;
import ruby.bamboo.item.SolitaireItem;
import ruby.bamboo.item.StatusBookItem;
import ruby.bamboo.item.WaterWalkerItem;
import ruby.bamboo.item.WishWandItem;
import ruby.bamboo.item.ZabutonItem;
import ruby.bamboo.skill.SkillType;
import ruby.bamboo.item.arrow.BambooArrowItem;
import ruby.bamboo.item.arrow.ExplodeArrowItem;
import ruby.bamboo.item.arrow.LightArrowItem;
import ruby.bamboo.item.arrow.TorchArrowItem;

public final class BambooItems {
    public static final DeferredRegister.Items ITEMS = DeferredRegister.createItems(BambooMod.MOD_ID);

    private static DeferredItem<DoubleHighBlockItem> doorItem(DeferredBlock<?> block) {
        return ITEMS.registerItem(block.getId().getPath(), p -> new DoubleHighBlockItem(block.get(), p.useBlockDescriptionPrefix()));
    }

    private static DeferredItem<BlockItem> blockItem(DeferredBlock<?> block) {
        return ITEMS.registerSimpleBlockItem(block);
    }

    // === Building Blocks & Slabs (Stage 5 MVP) ===
    public static final DeferredItem<BlockItem> PLASTER = blockItem(BambooBlocks.PLASTER);
    public static final DeferredItem<BlockItem> NAMAKO = blockItem(BambooBlocks.NAMAKO);
    public static final DeferredItem<BlockItem> CHECKERED_OAK = blockItem(BambooBlocks.CHECKERED_OAK);
    public static final DeferredItem<BlockItem> CHECKERED_PINE = blockItem(BambooBlocks.CHECKERED_PINE);
    public static final DeferredItem<BlockItem> CHECKERED_BIRCH = blockItem(BambooBlocks.CHECKERED_BIRCH);
    public static final DeferredItem<BlockItem> KAWARA = blockItem(BambooBlocks.KAWARA);
    public static final DeferredItem<BlockItem> KAYA = blockItem(BambooBlocks.KAYA);
    public static final DeferredItem<BlockItem> SAKURA_PLANKS = blockItem(BambooBlocks.SAKURA_PLANKS);
    public static final DeferredItem<BlockItem> YOROIITA = blockItem(BambooBlocks.YOROIITA);

    public static final DeferredItem<BlockItem> PLASTER_SLAB = blockItem(BambooBlocks.PLASTER_SLAB);
    public static final DeferredItem<BlockItem> NAMAKO_SLAB = blockItem(BambooBlocks.NAMAKO_SLAB);
    public static final DeferredItem<BlockItem> CHECKERED_OAK_SLAB = blockItem(BambooBlocks.CHECKERED_OAK_SLAB);
    public static final DeferredItem<BlockItem> CHECKERED_PINE_SLAB = blockItem(BambooBlocks.CHECKERED_PINE_SLAB);
    public static final DeferredItem<BlockItem> CHECKERED_BIRCH_SLAB = blockItem(BambooBlocks.CHECKERED_BIRCH_SLAB);
    public static final DeferredItem<BlockItem> KAWARA_SLAB = blockItem(BambooBlocks.KAWARA_SLAB);
    public static final DeferredItem<BlockItem> KAYA_SLAB = blockItem(BambooBlocks.KAYA_SLAB);
    public static final DeferredItem<BlockItem> SAKURA_SLAB = blockItem(BambooBlocks.SAKURA_SLAB);
    public static final DeferredItem<BlockItem> YOROIITA_SLAB = blockItem(BambooBlocks.YOROIITA_SLAB);

    public static final DeferredItem<BlockItem> KAYA_STAIRS = blockItem(BambooBlocks.KAYA_STAIRS);
    public static final DeferredItem<BlockItem> DECO_CARPET = blockItem(BambooBlocks.DECO_CARPET);

    // === Wave 1: Additional Deco Blocks, Slabs & Stairs ===
    public static final DeferredItem<BlockItem> WARA = blockItem(BambooBlocks.WARA);
    public static final DeferredItem<BlockItem> WARA_SLAB = blockItem(BambooBlocks.WARA_SLAB);
    public static final DeferredItem<BlockItem> WARA_STAIRS = blockItem(BambooBlocks.WARA_STAIRS);
    public static final DeferredItem<BlockItem> STRAW_BLOCK = blockItem(BambooBlocks.STRAW_BLOCK);
    public static final DeferredItem<BlockItem> STRAW_SLAB = blockItem(BambooBlocks.STRAW_SLAB);
    public static final DeferredItem<BlockItem> STRAW_STAIRS = blockItem(BambooBlocks.STRAW_STAIRS);
    public static final DeferredItem<BlockItem> CBIRCH = blockItem(BambooBlocks.CBIRCH);
    public static final DeferredItem<BlockItem> CBIRCH_SLAB = blockItem(BambooBlocks.CBIRCH_SLAB);
    public static final DeferredItem<BlockItem> CBIRCH_STAIRS = blockItem(BambooBlocks.CBIRCH_STAIRS);
    public static final DeferredItem<BlockItem> COAK = blockItem(BambooBlocks.COAK);
    public static final DeferredItem<BlockItem> COAK_SLAB = blockItem(BambooBlocks.COAK_SLAB);
    public static final DeferredItem<BlockItem> COAK_STAIRS = blockItem(BambooBlocks.COAK_STAIRS);
    public static final DeferredItem<BlockItem> CPINE = blockItem(BambooBlocks.CPINE);
    public static final DeferredItem<BlockItem> CPINE_SLAB = blockItem(BambooBlocks.CPINE_SLAB);
    public static final DeferredItem<BlockItem> CPINE_STAIRS = blockItem(BambooBlocks.CPINE_STAIRS);
    public static final DeferredItem<BlockItem> PLASTER_STAIRS = blockItem(BambooBlocks.PLASTER_STAIRS);
    public static final DeferredItem<BlockItem> NAMAKO_STAIRS = blockItem(BambooBlocks.NAMAKO_STAIRS);
    public static final DeferredItem<BlockItem> KAWARA_STAIRS = blockItem(BambooBlocks.KAWARA_STAIRS);
    public static final DeferredItem<BlockItem> CHECKERED_OAK_STAIRS = blockItem(BambooBlocks.CHECKERED_OAK_STAIRS);
    public static final DeferredItem<BlockItem> CHECKERED_BIRCH_STAIRS = blockItem(BambooBlocks.CHECKERED_BIRCH_STAIRS);
    public static final DeferredItem<BlockItem> CHECKERED_PINE_STAIRS = blockItem(BambooBlocks.CHECKERED_PINE_STAIRS);
    public static final DeferredItem<BlockItem> BRICK_ORANGE = blockItem(BambooBlocks.BRICK_ORANGE);
    public static final DeferredItem<BlockItem> BRICK_ORANGE_SLAB = blockItem(BambooBlocks.BRICK_ORANGE_SLAB);
    public static final DeferredItem<BlockItem> BRICK_ORANGE_STAIRS = blockItem(BambooBlocks.BRICK_ORANGE_STAIRS);
    public static final DeferredItem<BlockItem> BRICK_WHITE = blockItem(BambooBlocks.BRICK_WHITE);
    public static final DeferredItem<BlockItem> BRICK_WHITE_SLAB = blockItem(BambooBlocks.BRICK_WHITE_SLAB);
    public static final DeferredItem<BlockItem> BRICK_WHITE_STAIRS = blockItem(BambooBlocks.BRICK_WHITE_STAIRS);
    public static final DeferredItem<BlockItem> BRICK_BROWN = blockItem(BambooBlocks.BRICK_BROWN);
    public static final DeferredItem<BlockItem> BRICK_BROWN_SLAB = blockItem(BambooBlocks.BRICK_BROWN_SLAB);
    public static final DeferredItem<BlockItem> BRICK_BROWN_STAIRS = blockItem(BambooBlocks.BRICK_BROWN_STAIRS);

    // === Sakura, Maple, Ginkgo, Hinoki & Bamboo ===
    public static final DeferredItem<BlockItem> SAKURA_LOG = blockItem(BambooBlocks.SAKURA_LOG);
    public static final DeferredItem<BlockItem> SAKURA_LEAVE = blockItem(BambooBlocks.SAKURA_LEAVE);
    public static final DeferredItem<BlockItem> SAKURA_SAPLING = blockItem(BambooBlocks.SAKURA_SAPLING);
    public static final DeferredItem<BlockItem> SAKURA_CARPET = blockItem(BambooBlocks.SAKURA_CARPET);

    public static final DeferredItem<BlockItem> MAPLE_PLANKS = blockItem(BambooBlocks.MAPLE_PLANKS);
    public static final DeferredItem<BlockItem> MAPLE_SLAB = blockItem(BambooBlocks.MAPLE_SLAB);
    public static final DeferredItem<BlockItem> MAPLE_STAIRS = blockItem(BambooBlocks.MAPLE_STAIRS);
    public static final DeferredItem<BlockItem> MAPLE_LOG = blockItem(BambooBlocks.MAPLE_LOG);
    public static final DeferredItem<BlockItem> MAPLE_LEAVE = blockItem(BambooBlocks.MAPLE_LEAVE);
    public static final DeferredItem<BlockItem> MAPLE_SAPLING = blockItem(BambooBlocks.MAPLE_SAPLING);
    public static final DeferredItem<BlockItem> MAPLE_CARPET = blockItem(BambooBlocks.MAPLE_CARPET);

    public static final DeferredItem<BlockItem> GINKGO_PLANKS = blockItem(BambooBlocks.GINKGO_PLANKS);
    public static final DeferredItem<BlockItem> GINKGO_SLAB = blockItem(BambooBlocks.GINKGO_SLAB);
    public static final DeferredItem<BlockItem> GINKGO_STAIRS = blockItem(BambooBlocks.GINKGO_STAIRS);
    public static final DeferredItem<BlockItem> GINKGO_LOG = blockItem(BambooBlocks.GINKGO_LOG);
    public static final DeferredItem<BlockItem> GINKGO_LEAVE = blockItem(BambooBlocks.GINKGO_LEAVE);
    public static final DeferredItem<BlockItem> GINKGO_SAPLING = blockItem(BambooBlocks.GINKGO_SAPLING);
    public static final DeferredItem<BlockItem> GINKGO_CARPET = blockItem(BambooBlocks.GINKGO_CARPET);

    public static final DeferredItem<BlockItem> HINOKI_PLANKS = blockItem(BambooBlocks.HINOKI_PLANKS);
    public static final DeferredItem<BlockItem> HINOKI_SLAB = blockItem(BambooBlocks.HINOKI_SLAB);
    public static final DeferredItem<BlockItem> HINOKI_STAIRS = blockItem(BambooBlocks.HINOKI_STAIRS);
    public static final DeferredItem<BlockItem> HINOKI_LOG = blockItem(BambooBlocks.HINOKI_LOG);
    public static final DeferredItem<BlockItem> HINOKI_LEAVE = blockItem(BambooBlocks.HINOKI_LEAVE);
    public static final DeferredItem<BlockItem> HINOKI_SAPLING = blockItem(BambooBlocks.HINOKI_SAPLING);
    public static final DeferredItem<BlockItem> HINOKI_CARPET = blockItem(BambooBlocks.HINOKI_CARPET);

    public static final DeferredItem<BlockItem> BAMBOO = blockItem(BambooBlocks.BAMBOO);
    public static final DeferredItem<BlockItem> BAMBOO_SHOOT = blockItem(BambooBlocks.BAMBOO_SHOOT);

    // === Tatami ===
    public static final DeferredItem<BlockItem> TATAMI = blockItem(BambooBlocks.TATAMI);
    public static final DeferredItem<BlockItem> TATAMI_NON_BORDER = blockItem(BambooBlocks.TATAMI_NON_BORDER);
    public static final DeferredItem<BlockItem> TATAMI_TAN = blockItem(BambooBlocks.TATAMI_TAN);
    public static final DeferredItem<BlockItem> TATAMI_TAN_NON_BORDER = blockItem(BambooBlocks.TATAMI_TAN_NON_BORDER);
    public static final DeferredItem<BlockItem> TATAMI_SLAB = blockItem(BambooBlocks.TATAMI_SLAB);
    public static final DeferredItem<BlockItem> TATAMI_TAN_SLAB = blockItem(BambooBlocks.TATAMI_TAN_SLAB);

    // === Panes, Blind & Noren ===
    public static final DeferredItem<BlockItem> BAMBOO_PANE = blockItem(BambooBlocks.BAMBOO_PANE);
    public static final DeferredItem<BlockItem> BAMBOO_PANE2 = blockItem(BambooBlocks.BAMBOO_PANE2);
    public static final DeferredItem<BlockItem> BAMBOO_PANE3 = blockItem(BambooBlocks.BAMBOO_PANE3);
    public static final DeferredItem<BlockItem> RANMA = blockItem(BambooBlocks.RANMA);
    public static final DeferredItem<BlockItem> BLIND = blockItem(BambooBlocks.BLIND);
    public static final DeferredItem<BlockItem> NOREN_BLUE = blockItem(BambooBlocks.NOREN_BLUE);
    public static final DeferredItem<BlockItem> NOREN_PURPLE = blockItem(BambooBlocks.NOREN_PURPLE);

    // === Lighting, Garden Deco & Furniture ===
    public static final DeferredItem<BlockItem> ANDON = blockItem(BambooBlocks.ANDON);
    public static final DeferredItem<BlockItem> KITUNEBI = blockItem(BambooBlocks.KITUNEBI);
    public static final DeferredItem<BlockItem> HUTON = blockItem(BambooBlocks.HUTON);
    public static final DeferredItem<BlockItem> BROOM_STRAIGHT = blockItem(BambooBlocks.BROOM_STRAIGHT);
    public static final DeferredItem<BlockItem> BROOM_CURVE = blockItem(BambooBlocks.BROOM_CURVE);
    public static final DeferredItem<BlockItem> KAGARIBI = blockItem(BambooBlocks.KAGARIBI);
    public static final DeferredItem<BlockItem> SHOKUDAI = blockItem(BambooBlocks.SHOKUDAI);
    public static final DeferredItem<BlockItem> WALL_LANTERN = blockItem(BambooBlocks.WALL_LANTERN);

    public static final List<DeferredItem<BlockItem>> INDLIGHTS = registerIndLightItems();

    private static List<DeferredItem<BlockItem>> registerIndLightItems() {
        List<DeferredItem<BlockItem>> list = new ArrayList<>();
        for (DeferredBlock<IndLightBlock> block : BambooBlocks.INDLIGHTS) {
            list.add(blockItem(block));
        }
        return List.copyOf(list);
    }

    // === Higan Ores ===
    public static final DeferredItem<BlockItem> MAPLE_ORE = blockItem(BambooBlocks.MAPLE_ORE);
    public static final DeferredItem<BlockItem> GINKGO_ORE = blockItem(BambooBlocks.GINKGO_ORE);
    public static final DeferredItem<BlockItem> SAKURA_ORE = blockItem(BambooBlocks.SAKURA_ORE);
    public static final DeferredItem<BlockItem> DEEPSLATE_MAPLE_ORE = blockItem(BambooBlocks.DEEPSLATE_MAPLE_ORE);
    public static final DeferredItem<BlockItem> DEEPSLATE_GINKGO_ORE = blockItem(BambooBlocks.DEEPSLATE_GINKGO_ORE);
    public static final DeferredItem<BlockItem> DEEPSLATE_SAKURA_ORE = blockItem(BambooBlocks.DEEPSLATE_SAKURA_ORE);

    // === Farming ===
    public static final DeferredItem<BlockItem> PADDY_FIELD = blockItem(BambooBlocks.PADDY_FIELD);

    // === Sliding Doors ===
    public static final DeferredItem<DoubleHighBlockItem> HUSUMA = doorItem(BambooBlocks.HUSUMA);
    public static final DeferredItem<DoubleHighBlockItem> SHOJI = doorItem(BambooBlocks.SHOJI);
    public static final DeferredItem<DoubleHighBlockItem> SHOJI_YOKOGUMI = doorItem(BambooBlocks.SHOJI_YOKOGUMI);
    public static final DeferredItem<DoubleHighBlockItem> SHOJI_TATEGUMI = doorItem(BambooBlocks.SHOJI_TATEGUMI);
    public static final DeferredItem<DoubleHighBlockItem> GLASSDOOR = doorItem(BambooBlocks.GLASSDOOR);
    public static final DeferredItem<DoubleHighBlockItem> GLASSDOOR_GRID = doorItem(BambooBlocks.GLASSDOOR_GRID);
    public static final DeferredItem<DoubleHighBlockItem> SHOJI_YUKIMI = doorItem(BambooBlocks.SHOJI_YUKIMI);
    public static final DeferredItem<DoubleHighBlockItem> AMADO = doorItem(BambooBlocks.AMADO);

    // === BlockEntity Blocks ===
    public static final DeferredItem<BlockItem> JPCHEST = blockItem(BambooBlocks.JPCHEST);
    public static final DeferredItem<BlockItem> CAMPFIRE = blockItem(BambooBlocks.CAMPFIRE);
    public static final DeferredItem<BlockItem> WATERWHEEL = blockItem(BambooBlocks.WATERWHEEL);
    public static final DeferredItem<BlockItem> WINDMILL = blockItem(BambooBlocks.WINDMILL);
    public static final DeferredItem<BlockItem> WINDMILL_CLOTH = blockItem(BambooBlocks.WINDMILL_CLOTH);

    // === Wave 2: Interactive Utility & Decor BE Items ===
    public static final DeferredItem<BlockItem> MILLSTONE = blockItem(BambooBlocks.MILLSTONE);
    public static final DeferredItem<BlockItem> BAMBOO_POT = blockItem(BambooBlocks.BAMBOO_POT);
    public static final DeferredItem<BlockItem> FLOWER_BED = blockItem(BambooBlocks.FLOWER_BED);
    public static final DeferredItem<BlockItem> WALL_SHELF = blockItem(BambooBlocks.WALL_SHELF);
    public static final DeferredItem<BlockItem> FIREFLY_BOTTLE = blockItem(BambooBlocks.FIREFLY_BOTTLE);
    public static final DeferredItem<BlockItem> FISH_TRAP = blockItem(BambooBlocks.FISH_TRAP);
    public static final DeferredItem<BlockItem> SPRING_BLOCK = blockItem(BambooBlocks.SPRING_BLOCK);
    public static final DeferredItem<ruby.bamboo.item.MiniatureItem> MINIATURE = ITEMS.registerItem("miniature", p -> new ruby.bamboo.item.MiniatureItem(BambooBlocks.MINIATURE.get(), p.useBlockDescriptionPrefix()));
    public static final DeferredItem<CutBlockItem> CUT_BLOCK = ITEMS.registerItem(
            "cut_block", p -> new CutBlockItem(BambooBlocks.CUT_BLOCK.get(), p.useBlockDescriptionPrefix()));
    public static final DeferredItem<GardenSpadeItem> GARDEN_SPADE = ITEMS.registerItem("garden_spade", GardenSpadeItem::new);

    // === Wave 3: Weapons, Tools, Projectiles, Zabutons & Accessories ===
    public static final DeferredItem<FoldingFan> FOLDING_FAN = ITEMS.registerItem("foldingfan", p -> new FoldingFan(p.durability(100)));
    public static final DeferredItem<Sack> SACK = ITEMS.registerItem("sack", Sack::new);
    public static final DeferredItem<CommonKatana> COMMON_KATANA = ITEMS.registerItem("commonkatana", CommonKatana::new);
    public static final DeferredItem<ShurikenItem> SHURIKEN_STONE = ITEMS.registerItem("shuriken_stone", p -> new ShurikenItem(ShurikenItem.Tier.STONE, p.stacksTo(64), 2.0F));
    public static final DeferredItem<ShurikenItem> SHURIKEN_IRON = ITEMS.registerItem("shuriken_iron", p -> new ShurikenItem(ShurikenItem.Tier.IRON, p.stacksTo(64), 3.5F));
    public static final DeferredItem<ShurikenItem> SHURIKEN_DIAMOND = ITEMS.registerItem("shuriken_diamond", p -> new ShurikenItem(ShurikenItem.Tier.DIAMOND, p.stacksTo(64), 5.0F));
    public static final DeferredItem<NinjaBraceletItem> NINJA_BRACELET = ITEMS.registerItem("ninja_bracelet", p -> new NinjaBraceletItem(p.durability(384).enchantable(120)));

    public static final DeferredItem<BambooBowItem> BAMBOO_BOW = ITEMS.registerItem("bamboobow", p -> new BambooBowItem(p.durability(400)));
    public static final DeferredItem<BambooArrowItem> BAMBOO_ARROW = ITEMS.registerItem("bambooarrow", BambooArrowItem::new);
    public static final DeferredItem<TorchArrowItem> TORCH_ARROW = ITEMS.registerItem("torcharrow", TorchArrowItem::new);
    public static final DeferredItem<LightArrowItem> LIGHT_ARROW = ITEMS.registerItem("lightarrow", LightArrowItem::new);
    public static final DeferredItem<ExplodeArrowItem> EXPLODE_ARROW = ITEMS.registerItem("explodearrow", ExplodeArrowItem::new);

    public static final DeferredItem<FirecrackerItem> FIRECRACKER_S = ITEMS.registerItem("firecracker_s", p -> new FirecrackerItem(FirecrackerItem.Type.S, p.dispensed(FirecrackerItem.DISPENSE_BEHAVIOR)));
    public static final DeferredItem<FirecrackerItem> FIRECRACKER_M = ITEMS.registerItem("firecracker_m", p -> new FirecrackerItem(FirecrackerItem.Type.M, p.dispensed(FirecrackerItem.DISPENSE_BEHAVIOR)));
    public static final DeferredItem<FirecrackerItem> FIRECRACKER_L = ITEMS.registerItem("firecracker_l", p -> new FirecrackerItem(FirecrackerItem.Type.L, p.dispensed(FirecrackerItem.DISPENSE_BEHAVIOR)));
    public static final DeferredItem<FirecrackerItem> FIRECRACKER_M_STICKY = ITEMS.registerItem("firecracker_m_sticky", p -> new FirecrackerItem(FirecrackerItem.Type.M_STICKY, p.dispensed(FirecrackerItem.DISPENSE_BEHAVIOR)));
    public static final DeferredItem<FirecrackerItem> FIRECRACKER_L_STICKY = ITEMS.registerItem("firecracker_l_sticky", p -> new FirecrackerItem(FirecrackerItem.Type.L_STICKY, p.dispensed(FirecrackerItem.DISPENSE_BEHAVIOR)));

    public static final DeferredItem<ItemMagnetItem> ITEM_MAGNET = ITEMS.registerItem("item_magnet", p -> new ItemMagnetItem(p.stacksTo(1)));
    public static final DeferredItem<ClimbingClawItem> CLIMBING_CLAW = ITEMS.registerItem("climbing_claw", p -> new ClimbingClawItem(p.stacksTo(1)));
    public static final DeferredItem<WaterWalkerItem> WATER_WALKER = ITEMS.registerItem("water_walker", p -> new WaterWalkerItem(p.stacksTo(1)));
    public static final DeferredItem<MaidClothesItem> MAID_CLOTHES = ITEMS.registerItem("maid_clothes", MaidClothesItem::new);

    public static final List<DeferredItem<ZabutonItem>> ZABUTONS = registerZabutons();

    private static List<DeferredItem<ZabutonItem>> registerZabutons() {
        List<DeferredItem<ZabutonItem>> list = new ArrayList<>();
        for (ZabutonColor color : ZabutonColor.values()) {
            list.add(ITEMS.registerItem("zabuton_" + color.registryName(), p -> new ZabutonItem(color, p)));
        }
        return List.copyOf(list);
    }

    // === Entities ===
    public static final DeferredItem<KakezikuItem> KAKEZIKU = ITEMS.registerItem("kakeziku", KakezikuItem::new);

    // === Wave 1: Materials, Gems, Seeds & PaddyFieldHoe ===
    public static final DeferredItem<Item> STRAW = ITEMS.registerItem("straw", Item::new);
    public static final DeferredItem<Item> RAW_RICE = ITEMS.registerItem("rawrice", Item::new);
    public static final DeferredItem<Item> FLOUR = ITEMS.registerItem("flour", Item::new);
    public static final DeferredItem<Item> DOUGH = ITEMS.registerItem("dough", Item::new);
    public static final DeferredItem<Item> SEAWEED = ITEMS.registerItem("seaweed", Item::new);
    public static final DeferredItem<Item> MAPLE_GEM = ITEMS.registerItem("maple_gem", Item::new);
    public static final DeferredItem<Item> GINKGO_GEM = ITEMS.registerItem("ginkgo_gem", Item::new);
    public static final DeferredItem<Item> SAKURA_GEM = ITEMS.registerItem("sakura_gem", Item::new);
    public static final DeferredItem<Item> BAMBOO_EXTRACT = ITEMS.registerItem("bamboo_extract", Item::new);

    public static final DeferredItem<BlockItem> RICE_SEED = ITEMS.registerItem(
            "riceseed", props -> new BlockItem(BambooBlocks.RICE_PLANT.get(), props));
    public static final DeferredItem<BlockItem> TOMATO = ITEMS.registerItem(
            "tomato", props -> new BlockItem(BambooBlocks.TOMATO_PLANT.get(),
                    props.food(new FoodProperties.Builder().nutrition(3).saturationModifier(0.6F).build())));
    public static final DeferredItem<BlockItem> BEAN = ITEMS.registerItem(
            "bean", props -> new BlockItem(BambooBlocks.BEAN_PLANT.get(),
                    props.food(new FoodProperties.Builder().nutrition(2).saturationModifier(0.4F).build())));

    public static final DeferredItem<PaddyFieldHoeItem> PADDY_FIELD_HOE = ITEMS.registerItem("paddy_field_hoe", PaddyFieldHoeItem::new);

    // === Wave 1: 43 Bamboo Foods ===
    public static final List<DeferredItem<BambooFoodItem>> BAMBOO_FOODS = registerBambooFoods();

    private static List<DeferredItem<BambooFoodItem>> registerBambooFoods() {
        List<DeferredItem<BambooFoodItem>> list = new ArrayList<>();
        for (BambooFoods food : BambooFoods.values()) {
            list.add(ITEMS.registerItem(food.registryName(),
                    props -> new BambooFoodItem(props.food(food.foodProperties()))));
        }
        return List.copyOf(list);
    }

    // === Wave 5: Gacha, Fishing, Wish, Capsule & Figure ===
    public static final DeferredItem<BlockItem> GACHA = blockItem(BambooBlocks.GACHA);
    public static final DeferredItem<BlockItem> GACHA_BLUE = blockItem(BambooBlocks.GACHA_BLUE);
    public static final DeferredItem<GachaCoinItem> GACHA_COIN = ITEMS.registerItem("gacha_coin", GachaCoinItem::new);
    public static final DeferredItem<GachaCapsuleItem> GACHA_CAPSULE = ITEMS.registerItem("gacha_capsule", p -> new GachaCapsuleItem(p.stacksTo(16)));

    public static final DeferredItem<BambooRodItem> BAMBOO_ROD = ITEMS.registerItem("bamboo_rod", p -> new BambooRodItem(p.durability(64).enchantable(15)));
    public static final DeferredItem<FishingBaitItem> FISHING_BAIT = ITEMS.registerItem("fishing_bait", FishingBaitItem::new);
    public static final DeferredItem<LureItem> LURE_WOOD = ITEMS.registerItem("lure_wood", p -> new LureItem(p.durability(32), 2));
    public static final DeferredItem<LureItem> LURE_IRON = ITEMS.registerItem("lure_iron", p -> new LureItem(p.durability(64), 4));
    public static final DeferredItem<LureItem> LURE_DIAMOND = ITEMS.registerItem("lure_diamond", p -> new LureItem(p.durability(128), 6));

    public static final DeferredItem<WishWandItem> WISH_WAND = ITEMS.registerItem("wish_wand", p -> new WishWandItem(p.durability(1)));

    public static final DeferredItem<CapsuleBallItem> CAPSULE_BALL = ITEMS.registerItem("capsule_ball", p -> new CapsuleBallItem(CapsuleTier.N, p.stacksTo(16)));
    public static final DeferredItem<CapsuleBallItem> CAPSULE_BALL_R = ITEMS.registerItem("capsule_ball_r", p -> new CapsuleBallItem(CapsuleTier.R, p.stacksTo(16)));
    public static final DeferredItem<CapsuleBallItem> CAPSULE_BALL_SR = ITEMS.registerItem("capsule_ball_sr", p -> new CapsuleBallItem(CapsuleTier.SR, p.stacksTo(16)));
    public static final DeferredItem<CapsuleBallItem> CAPSULE_BALL_UR = ITEMS.registerItem("capsule_ball_ur", p -> new CapsuleBallItem(CapsuleTier.UR, p.stacksTo(16)));
    public static final DeferredItem<MonsterFigureItem> MONSTER_FIGURE = ITEMS.registerItem("monster_figure", p -> new MonsterFigureItem(p.stacksTo(1)));

    // === Wave 6: Skills & Status Book ===
    public static final DeferredItem<StatusBookItem> STATUS_BOOK = ITEMS.registerItem("status_book", p -> new StatusBookItem(p.stacksTo(1)));
    public static final List<DeferredItem<SkillBookItem>> SKILL_BOOKS = registerSkillBooks();

    private static List<DeferredItem<SkillBookItem>> registerSkillBooks() {
        List<DeferredItem<SkillBookItem>> list = new ArrayList<>();
        for (SkillType type : SkillType.values()) {
            list.add(ITEMS.registerItem("skill_book_" + type.getId(), p -> new SkillBookItem(type, p.durability(5))));
        }
        return List.copyOf(list);
    }

    // === Wave 7: Card Minigames ===
    public static final DeferredItem<SolitaireItem> SOLITAIRE = ITEMS.registerItem("solitaire", p -> new SolitaireItem(p.stacksTo(1)));
    public static final DeferredItem<FreeCellItem> FREECELL = ITEMS.registerItem("freecell", p -> new FreeCellItem(p.stacksTo(1)));
    public static final DeferredItem<BlackjackItem> BLACKJACK = ITEMS.registerItem("blackjack", p -> new BlackjackItem(p.stacksTo(1)));
    public static final DeferredItem<DaifugoItem> DAIFUGO = ITEMS.registerItem("daifugo", p -> new DaifugoItem(p.stacksTo(1)));

    private BambooItems() {
    }
}
