package ruby.bamboo.gametest;

import net.minecraft.world.entity.EntitySpawnRequest;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.animal.sheep.Sheep;
import net.minecraft.world.entity.npc.villager.Villager;
import net.minecraft.world.entity.npc.villager.VillagerProfession;
import net.minecraft.world.entity.npc.villager.VillagerType;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.Items;
import ruby.bamboo.block.BambooPotBlock;
import ruby.bamboo.block.BambooPotColor;
import ruby.bamboo.block.entity.CutBlockEntity;
import ruby.bamboo.block.entity.CutPart;
import ruby.bamboo.block.entity.MillStoneBlockEntity;
import ruby.bamboo.block.entity.MiniatureBlockEntity;
import ruby.bamboo.block.entity.PlantedBlockEntity;
import ruby.bamboo.block.entity.WallShelfBlockEntity;
import ruby.bamboo.core.init.BambooItems;
import ruby.bamboo.core.init.BambooVillagers;
import ruby.bamboo.entity.KakezikuEntity;
import ruby.bamboo.core.init.BambooEntities;
import ruby.bamboo.entity.CapsuleBallEntity;
import ruby.bamboo.entity.FigureEntity;
import java.util.List;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.decoration.ItemFrame;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;

import ruby.bamboo.BambooMod;
import ruby.bamboo.block.SpringBlock;
import ruby.bamboo.block.SpringColor;
import ruby.bamboo.core.init.BambooBlocks;

/** 把所有方塊、物品與實體排在高空平台上，供人工或截圖檢查渲染。 */
final class Gallery {
    static final int Y = 220;
    static final int COLS = 15;
    static final int ITEM_COLS = 30;
    private static final int SPACING = 3;

    private Gallery() {
    }

    /** 平台西北角；以玩家所在位置決定，之後玩家移動也不影響已建立的平台。 */
    static BlockPos build(ServerPlayer player) {
        ServerLevel level = (ServerLevel) player.level();
        BlockPos o = new BlockPos(player.getBlockX() - 22, Y, player.getBlockZ() - 20);
        List<Block> blocks = BuiltInRegistries.BLOCK.stream().filter(b -> mine(BuiltInRegistries.BLOCK.getKey(b).getNamespace())).toList();
        List<Item> items = BuiltInRegistries.ITEM.stream().filter(i -> mine(BuiltInRegistries.ITEM.getKey(i).getNamespace())).toList();
        int rows = (blocks.size() + COLS - 1) / COLS;

        for (int x = -1; x <= COLS * SPACING; x++) {
            for (int z = -1; z <= rows * SPACING + 8; z++) {
                set(level, o.offset(x, -1, z), Blocks.SMOOTH_STONE);
            }
        }
        for (int i = 0; i < blocks.size(); i++) {
            set(level, o.offset(i % COLS * SPACING + 1, 0, i / COLS * SPACING + 1), blocks.get(i));
        }

        // 北側牆面：物品展示框
        int itemRows = (items.size() + ITEM_COLS - 1) / ITEM_COLS;
        for (int i = 0; i < itemRows * ITEM_COLS; i++) {
            set(level, o.offset(i % ITEM_COLS + 7, itemRows - i / ITEM_COLS, -4), Blocks.QUARTZ_BLOCK);
        }
        for (int i = 0; i < items.size(); i++) {
            ItemFrame frame = new ItemFrame(level, o.offset(i % ITEM_COLS + 7, itemRows - i / ITEM_COLS, -3), Direction.SOUTH);
            frame.setItem(new ItemStack(items.get(i)), false);
            level.addFreshEntity(frame);
        }

        // 南側：實體
        int n = 0;
        for (EntityType<?> type : BuiltInRegistries.ENTITY_TYPE) {
            var key = BuiltInRegistries.ENTITY_TYPE.getKey(type);
            if (!mine(key.getNamespace())) {
                continue;
            }
            Entity e = type.create(level, EntitySpawnReason.COMMAND);
            if (e != null) {
                e.snapTo(o.getX() + n * 2.6D + 1.5D, Y, o.getZ() + rows * SPACING + 4.5D, 0.0F, 0.0F);
                e.setNoGravity(true);
                e.setCustomName(Component.literal(key.getPath()));
                e.setCustomNameVisible(true);
                if (e instanceof Mob mob) {
                    mob.setNoAi(true);
                }
                level.addFreshEntity(e);
            }
            n++;
        }
        BambooMod.LOGGER.info("[gametest] 展示場：{} 方塊、{} 物品、{} 種實體，西北角 {}", blocks.size(), items.size(), n, o);
        return o;
    }

    /** 平台西側：兩座相接、不同顏色的溫泉，以及一片由 randomTick 長成的竹子。 */
    static void buildLiving(ServerLevel level, BlockPos o) {
        for (int x = -17; x <= -3; x++) {
            for (int z = 8; z <= 32; z++) {
                boolean pool = x > -17 && x < -3 && z > 8 && z < 19;
                set(level, o.offset(x, -2, z), Blocks.SMOOTH_STONE);
                set(level, o.offset(x, -1, z), z > 20 ? Blocks.GRASS_BLOCK : Blocks.SMOOTH_STONE);
                if (z < 20 && !pool) {
                    set(level, o.offset(x, 0, z), Blocks.STONE_BRICKS);
                }
            }
        }
        var spring = BambooBlocks.SPRING_BLOCK.get().defaultBlockState().setValue(SpringBlock.ACTIVE, true);
        level.setBlock(o.offset(-14, -1, 13), spring, 3);
        level.setBlock(o.offset(-6, -1, 13), spring.setValue(SpringBlock.COLOR, SpringColor.PINK), 3);
        for (int i = 0; i < 4; i++) {
            BlockPos base = o.offset(-15 + i * 3, 0, 24 + i % 2);
            level.setBlock(base, BambooBlocks.BAMBOO.get().defaultBlockState(), 3);
            for (int n = 0; n < 60 * (i + 1); n++) {
                BlockPos top = base;
                while (level.getBlockState(top.above()).is(BambooBlocks.BAMBOO.get())) {
                    top = top.above();
                }
                level.getBlockState(top).randomTick(level, top, level.getRandom());
            }
        }
    }

    /** 方塊在平台上相對於西北角的位置。 */
    /** 由左到右：沒有資料的羊、紅羊、小豬、雪原圖書管理員、全副武裝的殭屍。 */
    static void buildFigures(ServerLevel level, BlockPos o) {
        var request = new EntitySpawnRequest(EntitySpawnReason.SPAWNER, true);
        Sheep sheep = EntityTypes.SHEEP.create(level, request);
        sheep.setColor(DyeColor.RED);
        var pig = EntityTypes.PIG.create(level, request);
        pig.setBaby(true);
        Villager villager = EntityTypes.VILLAGER.create(level, request);
        villager.setVillagerData(villager.getVillagerData().withType(level.registryAccess(), VillagerType.SNOW)
                .withProfession(level.registryAccess(), VillagerProfession.LIBRARIAN));
        var zombie = EntityTypes.ZOMBIE.create(level, request);
        zombie.setItemSlot(EquipmentSlot.HEAD, new ItemStack(Items.DIAMOND_HELMET));
        zombie.setItemSlot(EquipmentSlot.CHEST, new ItemStack(Items.GOLDEN_CHESTPLATE));
        zombie.setItemSlot(EquipmentSlot.MAINHAND, new ItemStack(Items.IRON_SWORD));
        List<Mob> mobs = List.of(EntityTypes.SHEEP.create(level, request), sheep, pig, villager, zombie);
        for (int i = 0; i < mobs.size(); i++) {
            Mob mob = mobs.get(i);
            FigureEntity figure = new FigureEntity(BambooEntities.FIGURE.get(), level);
            figure.setPos(o.getX() - 8 - i, o.getY(), o.getZ() + 31);
            figure.setStoredEntityId(BuiltInRegistries.ENTITY_TYPE.getKey(mob.getType()).toString());
            if (i > 0) {
                figure.setStoredData(CapsuleBallEntity.capture(mob));
            }
            figure.setFigureYaw(180.0F);
            if (i == mobs.size() - 1) {
                // 殭屍舉起右手、歪頭，手上的劍要跟著動
                figure.setFigurePose(pose(java.util.Map.of("right_arm", new float[]{-60.0F, 0.0F, 40.0F}, "head", new float[]{0.0F, 30.0F, 20.0F})));
            }
            level.addFreshEntity(figure);
        }
    }

    /** 平台東側：擺好內容物的家具、植栽、切塊、微縮模型、女僕與夥伴，以及一間彩色燈光的暗房。 */
    static void buildShowcase(ServerLevel level, BlockPos o) {
        BlockPos s = o.offset(52, 0, 0);
        for (int x = -2; x <= 24; x++) {
            for (int z = -2; z <= 26; z++) {
                set(level, s.offset(x, -1, z), Blocks.SMOOTH_STONE);
            }
        }
        // 第一排：背牆、壁架、掛軸
        for (int x = 0; x <= 20; x++) {
            for (int y = 0; y < 4; y++) {
                set(level, s.offset(x, y, 0), BambooBlocks.PLASTER.get());
            }
        }
        BlockPos shelf = s.offset(2, 1, 1);
        set(level, shelf, BambooBlocks.WALL_SHELF.get());
        ((WallShelfBlockEntity) level.getBlockEntity(shelf)).setItem(0, new ItemStack(Items.DIAMOND_SWORD));
        ((WallShelfBlockEntity) level.getBlockEntity(shelf)).setItem(1, new ItemStack(BambooBlocks.ANDON.get()));
        for (int x : new int[] {6, 9, 12}) {
            KakezikuEntity.create(level, s.offset(x, 2, 0), Direction.SOUTH).ifPresent(level::addFreshEntity);
        }
        set(level, s.offset(15, 0, 1), BambooBlocks.FIREFLY_BOTTLE.get());
        BlockPos fire = s.offset(17, 0, 2);
        set(level, fire, BambooBlocks.CAMPFIRE.get());
        BlockPos mill = s.offset(20, 0, 2);
        set(level, mill, BambooBlocks.MILLSTONE.get());
        ((MillStoneBlockEntity) level.getBlockEntity(mill)).setItem(0, new ItemStack(Items.BONE, 64));
        // 第二排：盆子、花壇、切塊、微縮
        Item[] plants = {Items.POPPY, Items.CACTUS, Items.CHERRY_SAPLING, Items.BLUE_ORCHID, Items.RED_MUSHROOM, Items.FERN, Items.BAMBOO};
        BambooPotColor[] colors = {BambooPotColor.BROWN, BambooPotColor.PINK, BambooPotColor.LIGHT_BLUE};
        for (int i = 0; i < 3; i++) {
            BlockPos pot = s.offset(i * 2, 0, 6);
            level.setBlock(pot, BambooBlocks.BAMBOO_POT.get().defaultBlockState().setValue(BambooPotBlock.COLOR, colors[i])
                    .setValue(BambooPotBlock.FACING, i == 2 ? Direction.EAST : Direction.SOUTH).setValue(BambooPotBlock.ATTACHED, true), 3);
            for (int n = 0; n < plants.length; n++) {
                ((PlantedBlockEntity) level.getBlockEntity(pot)).addPlant(new ItemStack(plants[n]), (n - 3) / 8.0F, 0.0F, plants[n] == Items.CACTUS ? 0.3F : 0.63F, true);
            }
        }
        BlockPos bed = s.offset(7, 0, 6);
        level.setBlock(bed, BambooBlocks.FLOWER_BED.get().defaultBlockState().setValue(BambooPotBlock.ATTACHED, true), 3);
        for (int n = 0; n < 16; n++) {
            ((PlantedBlockEntity) level.getBlockEntity(bed)).addPlant(new ItemStack(plants[n % plants.length]), n % 4 * 0.25F - 0.375F, n / 4 * 0.25F - 0.375F, plants[n % plants.length] == Items.CACTUS ? 0.3F : 0.63F, true);
        }
        BlockPos cut = s.offset(10, 0, 6);
        set(level, cut, BambooBlocks.CUT_BLOCK.get());
        ((CutBlockEntity) level.getBlockEntity(cut)).setParts(List.of(new CutPart(Blocks.GOLD_BLOCK.defaultBlockState(), 0, 0, 0, 16, 8, 16),
                new CutPart(Blocks.OAK_LOG.defaultBlockState(), 0, 8, 0, 8, 16, 8), new CutPart(Blocks.GLASS.defaultBlockState(), 8, 8, 8, 16, 16, 16)));
        BlockPos mini = s.offset(13, 0, 6);
        set(level, mini, BambooBlocks.MINIATURE.get());
        MiniatureBlockEntity world = (MiniatureBlockEntity) level.getBlockEntity(mini);
        for (int x = 0; x < 8; x++) {
            for (int z = 0; z < 8; z++) {
                world.putCell(new BlockPos(x, 0, z), x == 3 ? Blocks.WATER.defaultBlockState() : Blocks.GRASS_BLOCK.defaultBlockState());
            }
        }
        for (int y = 1; y < 4; y++) {
            world.putCell(new BlockPos(6, y, 2), Blocks.OAK_LOG.defaultBlockState());
        }
        for (BlockPos p : BlockPos.betweenClosed(5, 4, 1, 7, 5, 3)) {
            world.putCell(p.immutable(), Blocks.OAK_LEAVES.defaultBlockState());
        }
        world.putCell(new BlockPos(1, 1, 5), Blocks.TORCH.defaultBlockState());
        world.syncToClient();
        // 第三排：女僕（成人、幼年、各職業）與夥伴
        var request = new EntitySpawnRequest(EntitySpawnReason.SPAWNER, true);
        var jobs = List.of(VillagerProfession.NONE, VillagerProfession.LIBRARIAN, VillagerProfession.FARMER, VillagerProfession.BUTCHER);
        for (int i = 0; i < 6; i++) {
            Villager v = EntityTypes.VILLAGER.create(level, request);
            if (i < 4) {
                v.setVillagerData(v.getVillagerData().withProfession(level.registryAccess(), jobs.get(i)));
            } else if (i == 4) {
                v.setBaby(true);
            } else {
                v.setItemSlot(EquipmentSlot.MAINHAND, new ItemStack(Items.IRON_SWORD));
            }
            v.setItemSlot(EquipmentSlot.CHEST, new ItemStack(BambooItems.MAID_CLOTHES.get()));
            show(level, v, s, i * 1.6D, 11);
        }
        // 自製職業的村民沒有女僕裝時也要有貼圖
        for (var job : List.of(BambooVillagers.ASOBININ, BambooVillagers.FISH_COLLECTOR)) {
            Villager v = EntityTypes.VILLAGER.create(level, request);
            v.setVillagerData(v.getVillagerData().withProfession(level.registryAccess(), job.unwrapKey().orElseThrow()));
            v.setItemSlot(EquipmentSlot.CHEST, ItemStack.EMPTY);
            show(level, v, s, job == BambooVillagers.ASOBININ ? 10.0D : 11.6D, 11);
        }
        show(level, BambooEntities.DOLPHIN_COMPANION.get().create(level, request), s, 14, 11);
        show(level, BambooEntities.LLAMA_COMPANION.get().create(level, request), s, 17, 11);
        show(level, BambooEntities.FIREFLY.get().create(level, request), s, 20, 11);
        // 第四排：暗房，三盞不同顏色的燈
        for (int x = 0; x <= 14; x++) {
            for (int y = 0; y <= 4; y++) {
                for (int z = 17; z <= 24; z++) {
                    boolean wall = x == 0 || x == 14 || y == 4 || z == 17 || z == 24;
                    if (wall) {
                        set(level, s.offset(x, y, z), Blocks.CONCRETE.white());
                    }
                }
            }
        }
        int k = 0;
        for (int color : new int[] {14, 11, 5}) {
            level.setBlock(s.offset(3 + k++ * 4, 1, 18), BambooBlocks.INDLIGHTS.get(color).get().defaultBlockState().setValue(BlockStateProperties.FACING, Direction.NORTH), 3);
        }
    }

    private static void show(ServerLevel level, Mob mob, BlockPos s, double x, double z) {
        mob.setNoAi(true);
        mob.setPersistenceRequired();
        mob.snapTo(s.getX() + x + 0.5D, s.getY(), s.getZ() + z, 0.0F, 0.0F);
        level.addFreshEntity(mob);
    }

    private static net.minecraft.nbt.CompoundTag pose(java.util.Map<String, float[]> angles) {
        return ruby.bamboo.client.FigurePose.toTag(angles);
    }

    static BlockPos offsetOf(Block block) {
        int i = BuiltInRegistries.BLOCK.stream().filter(b -> mine(BuiltInRegistries.BLOCK.getKey(b).getNamespace())).toList().indexOf(block);
        return new BlockPos(i % COLS * SPACING + 1, 0, i / COLS * SPACING + 1);
    }

    private static boolean mine(String namespace) {
        return namespace.equals(BambooMod.MOD_ID);
    }

    private static void set(ServerLevel level, BlockPos pos, Block block) {
        BlockState state = block.defaultBlockState();
        // 正面朝向南側的觀看位置
        if (state.hasProperty(BlockStateProperties.HORIZONTAL_FACING)) {
            state = state.setValue(BlockStateProperties.HORIZONTAL_FACING, Direction.SOUTH);
        }
        level.setBlock(pos, state, 2 | 16);
    }
}
