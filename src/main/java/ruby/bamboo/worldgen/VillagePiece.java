package ruby.bamboo.worldgen;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.Identifier;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.npc.villager.Villager;
import net.minecraft.world.entity.npc.villager.VillagerProfession;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.StructureManager;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.Mirror;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.StairBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.Half;
import net.minecraft.world.level.block.state.properties.StairsShape;
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.level.levelgen.structure.TemplateStructurePiece;
import net.minecraft.world.level.levelgen.structure.TerrainAdjustment;
import net.neoforged.neoforge.common.world.PieceBeardifierModifier;
import ruby.bamboo.core.init.BambooStructures;
import net.minecraft.world.level.levelgen.structure.pieces.StructurePieceSerializationContext;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructurePlaceSettings;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplateManager;
import net.minecraft.world.level.material.Fluids;

import java.util.ArrayList;
import java.util.List;

/** 村莊部件。放置範本後補地基、生成村民；ghost 部件只負責道路接縫的階梯。 */
public class VillagePiece extends TemplateStructurePiece implements PieceBeardifierModifier {
    private boolean building;
    private int villagers;
    private boolean ghost;
    private final List<Patch> patches = new ArrayList<>();

    /** 道路高低差的補丁：石磚階梯，或階梯下方的石磚。 */
    private record Patch(BlockPos pos, boolean stairs, Direction facing) {
        static final Codec<Patch> CODEC = RecordCodecBuilder.create(i -> i.group(
                BlockPos.CODEC.fieldOf("pos").forGetter(Patch::pos),
                Codec.BOOL.fieldOf("stairs").forGetter(Patch::stairs),
                Direction.CODEC.fieldOf("facing").forGetter(Patch::facing)).apply(i, Patch::new));
    }

    public VillagePiece(StructureTemplateManager manager, Identifier templateId, BlockPos pos, Rotation rot,
            boolean building, int villagers, boolean ghost) {
        super(BambooStructures.VILLAGE_PIECE.get(), 0, manager, templateId, templateId.toString(),
                makeSettings(rot), pos);
        this.building = building;
        this.villagers = villagers;
        this.ghost = ghost;
    }

    public VillagePiece(StructureTemplateManager manager, CompoundTag tag) {
        super(BambooStructures.VILLAGE_PIECE.get(), tag, manager,
                id -> makeSettings(tag.read("Rot", Rotation.LEGACY_CODEC).orElse(Rotation.NONE)));
        this.building = tag.getBooleanOr("BambooBuilding", false);
        this.villagers = tag.getIntOr("BambooVillagers", 0);
        this.ghost = tag.getBooleanOr("BambooGhost", false);
        this.patches.addAll(tag.read("BambooPatches", Patch.CODEC.listOf()).orElse(List.of()));
        if (this.ghost) {
            // 父類別會依範本重算範圍，補丁部件要用存檔中涵蓋整個村莊的範圍
            tag.read("BB", BoundingBox.CODEC).ifPresent(box -> this.boundingBox = box);
        }
    }

    /** kind：0 石磚、1 石磚階梯（dir 為朝向）。 */
    public void addPatch(BlockPos pos, byte kind, Direction dir) {
        this.patches.add(new Patch(pos, kind == 1, dir));
    }

    /** 補丁部件涵蓋整個村莊。 */
    public void setVillageBox(BoundingBox box) {
        this.boundingBox = box;
    }

    private static StructurePlaceSettings makeSettings(Rotation rot) {
        // NBT 已是最終形狀，不需鄰格更新；否則跨區塊的床會因另一半還沒放而消失
        return new StructurePlaceSettings().setRotation(rot).setMirror(Mirror.NONE).setKnownShape(true);
    }

    @Override
    protected void addAdditionalSaveData(StructurePieceSerializationContext ctx, CompoundTag tag) {
        super.addAdditionalSaveData(ctx, tag);
        tag.store("Rot", Rotation.LEGACY_CODEC, this.placeSettings.getRotation());
        tag.putBoolean("BambooBuilding", this.building);
        tag.putInt("BambooVillagers", this.villagers);
        tag.putBoolean("BambooGhost", this.ghost);
        tag.store("BambooPatches", Patch.CODEC.listOf(), this.patches);
    }

    // 補丁部件的範圍涵蓋整個村莊，不能拿來整地

    @Override
    public BoundingBox getBeardifierBox() {
        return this.boundingBox;
    }

    @Override
    public TerrainAdjustment getTerrainAdjustment() {
        return this.ghost ? TerrainAdjustment.NONE : TerrainAdjustment.BEARD_THIN;
    }

    @Override
    public int getBeardifierGroundLevelDelta() {
        return 0;
    }

    @Override
    public void postProcess(WorldGenLevel level, StructureManager structureManager, ChunkGenerator generator,
            RandomSource random, BoundingBox chunkBox, ChunkPos chunkPos, BlockPos pivot) {
        if (this.ghost) {
            applyPatches(level, chunkBox);
            return;
        }
        super.postProcess(level, structureManager, generator, random, chunkBox, chunkPos, pivot);
        if (this.building) {
            buildFoundation(level, chunkBox);
            spawnVillager(level, chunkBox);
        }
    }

    private void applyPatches(WorldGenLevel level, BoundingBox chunkBox) {
        for (Patch patch : this.patches) {
            BlockPos p = patch.pos();
            if (!chunkBox.isInside(p)) continue;
            if (!level.getFluidState(p).isEmpty()) continue;
            BlockState current = level.getBlockState(p);
            if (patch.stairs()) {
                if (!isPatchable(current)) continue;
                BlockState stair = Blocks.STONE_BRICK_STAIRS.defaultBlockState()
                        .setValue(StairBlock.FACING, patch.facing())
                        .setValue(StairBlock.HALF, Half.BOTTOM)
                        .setValue(StairBlock.SHAPE, StairsShape.STRAIGHT)
                        .setValue(StairBlock.WATERLOGGED, false);
                level.setBlock(p, stair, 2);
            } else {
                if (isSoft(current)) level.setBlock(p, Blocks.STONE_BRICKS.defaultBlockState(), 2);
            }
        }
    }

    private static boolean isPatchable(BlockState state) {
        return state.is(Blocks.STONE_BRICKS) || state.is(Blocks.GRASS_BLOCK) || state.is(Blocks.DIRT)
                || isSoft(state);
    }

    private void buildFoundation(WorldGenLevel level, BoundingBox chunkBox) {
        BoundingBox box = this.getBoundingBox();
        BlockState fill = Blocks.DIRT.defaultBlockState();
        for (int x = box.minX(); x <= box.maxX(); x++) {
            for (int z = box.minZ(); z <= box.maxZ(); z++) {
                for (int y = box.minY() - 1; y >= Math.max(box.minY() - 10, level.getMinY()); y--) {
                    BlockPos p = new BlockPos(x, y, z);
                    if (!chunkBox.isInside(p)) break;
                    BlockState current = level.getBlockState(p);
                    if (current.isAir() || current.canBeReplaced()
                            || !current.getFluidState().isEmpty() && current.getFluidState().is(Fluids.WATER)) {
                        level.setBlock(p, fill, 2);
                    } else {
                        break;
                    }
                }
            }
        }
    }

    /** 只在村民所在的區塊生成一次。 */
    private void spawnVillager(WorldGenLevel level, BoundingBox chunkBox) {
        BoundingBox box = this.getBoundingBox();
        BlockPos pos = new BlockPos((box.minX() + box.maxX()) / 2, box.minY() + 1, (box.minZ() + box.maxZ()) / 2);
        if (this.villagers <= 0 || !chunkBox.isInside(pos)) {
            return;
        }
        this.villagers = 0;
        Villager villager = new Villager(EntityTypes.VILLAGER, level.getLevel());
        villager.snapTo(pos.getX() + 0.5D, pos.getY(), pos.getZ() + 0.5D, level.getRandom().nextFloat() * 360.0F, 0.0F);
        villager.finalizeSpawn(level, level.getCurrentDifficultyAt(pos), EntitySpawnReason.STRUCTURE, null);
        // 明確設為待業，之後才會去找扭蛋機或捕魚籠就職
        villager.setVillagerData(villager.getVillagerData().withProfession(level.registryAccess(), VillagerProfession.NONE));
        level.addFreshEntityWithPassengers(villager);
    }

    private static boolean isSoft(BlockState state) {
        return state.isAir() || state.canBeReplaced() || !state.getFluidState().isEmpty();
    }

    @Override
    protected void handleDataMarker(String name, BlockPos pos, net.minecraft.world.level.ServerLevelAccessor level,
            RandomSource random, BoundingBox box) {
    }

    public static VillagePiece load(StructureTemplateManager manager, CompoundTag tag) {
        return new VillagePiece(manager, tag);
    }
}
