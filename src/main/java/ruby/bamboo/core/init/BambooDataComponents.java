package ruby.bamboo.core.init;

import com.mojang.serialization.Codec;
import java.util.List;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.NbtAccounter;
import net.minecraft.network.codec.ByteBufCodecs;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;
import ruby.bamboo.BambooMod;
import ruby.bamboo.block.entity.MiniatureCell;

public final class BambooDataComponents {
    public static final DeferredRegister.DataComponents DATA_COMPONENTS =
            DeferredRegister.createDataComponents(Registries.DATA_COMPONENT_TYPE, BambooMod.MOD_ID);

    public static final DeferredHolder<DataComponentType<?>, DataComponentType<String>> SACK_CONTENT_ID =
            DATA_COMPONENTS.registerComponentType("sack_content_id",
                    builder -> builder.persistent(Codec.STRING).networkSynchronized(ByteBufCodecs.STRING_UTF8));

    public static final DeferredHolder<DataComponentType<?>, DataComponentType<Integer>> SACK_COUNT =
            DATA_COMPONENTS.registerComponentType("sack_count",
                    builder -> builder.persistent(Codec.INT).networkSynchronized(ByteBufCodecs.VAR_INT));

    public static final DeferredHolder<DataComponentType<?>, DataComponentType<Integer>> MINIATURE_SIZE =
            DATA_COMPONENTS.registerComponentType("miniature_size",
                    builder -> builder.persistent(Codec.INT).networkSynchronized(ByteBufCodecs.VAR_INT));

    public static final DeferredHolder<DataComponentType<?>, DataComponentType<List<MiniatureCell>>> MINIATURE_CELLS =
            DATA_COMPONENTS.registerComponentType("miniature_cells",
                    builder -> builder.persistent(MiniatureCell.CODEC.listOf())
                            .networkSynchronized(ByteBufCodecs.fromCodec(MiniatureCell.CODEC.listOf(), NbtAccounter::unlimitedHeap)));

    public static final DeferredHolder<DataComponentType<?>, DataComponentType<String>> GACHA_CAPSULE_TYPE =
            DATA_COMPONENTS.registerComponentType("gacha_capsule_type",
                    builder -> builder.persistent(Codec.STRING).networkSynchronized(ByteBufCodecs.STRING_UTF8));

    public static final DeferredHolder<DataComponentType<?>, DataComponentType<String>> FIGURE_ENTITY_ID =
            DATA_COMPONENTS.registerComponentType("figure_entity_id",
                    builder -> builder.persistent(Codec.STRING).networkSynchronized(ByteBufCodecs.STRING_UTF8));

    private BambooDataComponents() {
    }
}
