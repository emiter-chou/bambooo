package ruby.bamboo.core.init;

import net.minecraft.core.registries.Registries;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;
import ruby.bamboo.BambooMod;
import ruby.bamboo.block.entity.BambooPotBlockEntity;
import ruby.bamboo.block.entity.CampfireBlockEntity;
import ruby.bamboo.block.entity.CutBlockEntity;
import ruby.bamboo.block.entity.FireflyBottleBlockEntity;
import ruby.bamboo.block.entity.FishTrapBlockEntity;
import ruby.bamboo.block.entity.FlowerBedBlockEntity;
import ruby.bamboo.block.entity.GachaBlockEntity;
import ruby.bamboo.block.entity.JPChestBlockEntity;
import ruby.bamboo.block.entity.MillBlockEntity;
import ruby.bamboo.block.entity.MillStoneBlockEntity;
import ruby.bamboo.block.entity.MiniatureBlockEntity;
import ruby.bamboo.block.entity.SlideDoorBlockEntity;
import ruby.bamboo.block.entity.WallShelfBlockEntity;

public final class BambooBlockEntities {
    public static final DeferredRegister<BlockEntityType<?>> BLOCK_ENTITIES =
            DeferredRegister.create(Registries.BLOCK_ENTITY_TYPE, BambooMod.MOD_ID);

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<JPChestBlockEntity>> JP_CHEST_BE =
            BLOCK_ENTITIES.register("jp_chest", () -> new BlockEntityType<>(JPChestBlockEntity::new, BambooBlocks.JPCHEST.get()));

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<SlideDoorBlockEntity>> SLIDE_DOOR_BE =
            BLOCK_ENTITIES.register("slide_door", () -> new BlockEntityType<>(
                    SlideDoorBlockEntity::new,
                    BambooBlocks.HUSUMA.get(),
                    BambooBlocks.SHOJI.get(),
                    BambooBlocks.SHOJI_YOKOGUMI.get(),
                    BambooBlocks.SHOJI_TATEGUMI.get(),
                    BambooBlocks.GLASSDOOR.get(),
                    BambooBlocks.GLASSDOOR_GRID.get(),
                    BambooBlocks.SHOJI_YUKIMI.get(),
                    BambooBlocks.AMADO.get()));

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<CampfireBlockEntity>> CAMPFIRE_BE =
            BLOCK_ENTITIES.register("campfire", () -> new BlockEntityType<>(CampfireBlockEntity::new, BambooBlocks.CAMPFIRE.get()));

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<MillBlockEntity>> MILL_BE =
            BLOCK_ENTITIES.register("mill", () -> new BlockEntityType<>(
                    MillBlockEntity::new,
                    BambooBlocks.WATERWHEEL.get(),
                    BambooBlocks.WINDMILL.get(),
                    BambooBlocks.WINDMILL_CLOTH.get()));

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<MillStoneBlockEntity>> MILL_STONE_BE =
            BLOCK_ENTITIES.register("mill_stone", () -> new BlockEntityType<>(MillStoneBlockEntity::new, BambooBlocks.MILLSTONE.get()));

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<BambooPotBlockEntity>> BAMBOO_POT_BE =
            BLOCK_ENTITIES.register("bamboo_pot", () -> new BlockEntityType<>(BambooPotBlockEntity::new, BambooBlocks.BAMBOO_POT.get()));

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<FlowerBedBlockEntity>> FLOWER_BED_BE =
            BLOCK_ENTITIES.register("flower_bed", () -> new BlockEntityType<>(FlowerBedBlockEntity::new, BambooBlocks.FLOWER_BED.get()));

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<WallShelfBlockEntity>> WALL_SHELF_BE =
            BLOCK_ENTITIES.register("wall_shelf", () -> new BlockEntityType<>(WallShelfBlockEntity::new, BambooBlocks.WALL_SHELF.get()));

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<FireflyBottleBlockEntity>> FIREFLY_BOTTLE_BE =
            BLOCK_ENTITIES.register("firefly_bottle", () -> new BlockEntityType<>(FireflyBottleBlockEntity::new, BambooBlocks.FIREFLY_BOTTLE.get()));

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<FishTrapBlockEntity>> FISH_TRAP_BE =
            BLOCK_ENTITIES.register("fish_trap", () -> new BlockEntityType<>(FishTrapBlockEntity::new, BambooBlocks.FISH_TRAP.get()));

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<MiniatureBlockEntity>> MINIATURE_BE =
            BLOCK_ENTITIES.register("miniature", () -> new BlockEntityType<>(MiniatureBlockEntity::new, BambooBlocks.MINIATURE.get()));

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<CutBlockEntity>> CUT_BLOCK_BE =
            BLOCK_ENTITIES.register("cut_block", () -> new BlockEntityType<>(CutBlockEntity::new, BambooBlocks.CUT_BLOCK.get()));

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<GachaBlockEntity>> GACHA_BE =
            BLOCK_ENTITIES.register("gacha", () -> new BlockEntityType<>(GachaBlockEntity::new,
                    BambooBlocks.GACHA.get(), BambooBlocks.GACHA_BLUE.get()));

    private BambooBlockEntities() {
    }
}
