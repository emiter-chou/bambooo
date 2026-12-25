package ruby.bamboo.core.init;

import net.minecraft.core.registries.Registries;
import net.minecraft.world.level.levelgen.structure.StructureType;
import net.minecraft.world.level.levelgen.structure.pieces.StructurePieceType;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;
import ruby.bamboo.BambooMod;
import ruby.bamboo.worldgen.VillagePiece;
import ruby.bamboo.worldgen.VillageStructure;

public final class BambooStructures {
    public static final DeferredRegister<StructureType<?>> STRUCTURE_TYPES =
            DeferredRegister.create(Registries.STRUCTURE_TYPE, BambooMod.MOD_ID);
    public static final DeferredRegister<StructurePieceType> STRUCTURE_PIECES =
            DeferredRegister.create(Registries.STRUCTURE_PIECE, BambooMod.MOD_ID);

    public static final DeferredHolder<StructureType<?>, StructureType<VillageStructure>> VILLAGE_TYPE =
            STRUCTURE_TYPES.register("village", () -> () -> VillageStructure.CODEC);
    public static final DeferredHolder<StructurePieceType, StructurePieceType> VILLAGE_PIECE =
            STRUCTURE_PIECES.register("village", () -> (StructurePieceType.StructureTemplateType) VillagePiece::load);

    private BambooStructures() {
    }
}
