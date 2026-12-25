package ruby.bamboo.compat.jade;

import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.ItemStack;
import org.jspecify.annotations.Nullable;
import ruby.bamboo.BambooMod;
import ruby.bamboo.block.CampfireBlock;
import ruby.bamboo.block.MillStoneBlock;
import ruby.bamboo.block.entity.CampfireBlockEntity;
import ruby.bamboo.block.entity.MillStoneBlockEntity;
import snownee.jade.api.BlockAccessor;
import snownee.jade.api.IBlockComponentProvider;
import snownee.jade.api.ITooltip;
import snownee.jade.api.IWailaClientRegistration;
import snownee.jade.api.IWailaCommonRegistration;
import snownee.jade.api.IWailaPlugin;
import snownee.jade.api.StreamServerDataProvider;
import snownee.jade.api.WailaPlugin;
import snownee.jade.api.config.IPluginConfig;

/** 準星對著地爐、石臼時顯示的進度；格子裡的物品（含壁架）Jade 會自己列出。由 Jade 掃描註解載入，沒裝 Jade 就不會碰到這個類別。 */
@WailaPlugin
public class BambooJadePlugin implements IWailaPlugin {
    private static final Campfire CAMPFIRE = new Campfire();
    private static final Millstone MILLSTONE = new Millstone();

    @Override
    public void register(IWailaCommonRegistration registration) {
        registration.registerBlockDataProvider(CAMPFIRE, CampfireBlockEntity.class);
        registration.registerBlockDataProvider(MILLSTONE, MillStoneBlockEntity.class);
    }

    @Override
    public void registerClient(IWailaClientRegistration registration) {
        registration.registerBlockComponent(new CampfireTooltip(), CampfireBlock.class);
        registration.registerBlockComponent(new MillstoneTooltip(), MillStoneBlock.class);
    }

    private static Identifier id(String path) {
        return Identifier.fromNamespaceAndPath(BambooMod.MOD_ID, path);
    }

    record CampfireData(int fuel, boolean burning, int cook, ItemStack result) {
        static final StreamCodec<RegistryFriendlyByteBuf, CampfireData> CODEC = StreamCodec.composite(
                ByteBufCodecs.VAR_INT, CampfireData::fuel,
                ByteBufCodecs.BOOL, CampfireData::burning,
                ByteBufCodecs.VAR_INT, CampfireData::cook,
                ItemStack.OPTIONAL_STREAM_CODEC, CampfireData::result,
                CampfireData::new);
    }

    static class Campfire implements StreamServerDataProvider<BlockAccessor, CampfireData> {
        @Override
        public Identifier getUid() {
            return id("campfire");
        }

        @Override
        public @Nullable CampfireData streamData(BlockAccessor accessor) {
            return accessor.getBlockEntity() instanceof CampfireBlockEntity be
                    ? new CampfireData(be.getFuelAmount(), be.isBurning(), be.getCookProgress(), be.getCookingResult().copy()) : null;
        }

        @Override
        public StreamCodec<RegistryFriendlyByteBuf, CampfireData> streamCodec() {
            return CampfireData.CODEC;
        }
    }

    static class CampfireTooltip implements IBlockComponentProvider {
        @Override
        public Identifier getUid() {
            return id("campfire");
        }

        @Override
        public void appendTooltip(ITooltip tooltip, BlockAccessor accessor, IPluginConfig config) {
            CAMPFIRE.decodeFromData(accessor).ifPresent(data -> {
                tooltip.add(Component.translatable("tooltip.bamboomod.jade.fuel", data.fuel));
                if (data.burning) {
                    tooltip.add(data.result.isEmpty() ? Component.translatable("tooltip.bamboomod.jade.cooking_progress", data.cook)
                            : Component.translatable("tooltip.bamboomod.jade.cooking", data.result.getHoverName(), data.cook));
                }
            });
        }
    }

    record MillstoneData(int percent, ItemStack input) {
        static final StreamCodec<RegistryFriendlyByteBuf, MillstoneData> CODEC = StreamCodec.composite(
                ByteBufCodecs.VAR_INT, MillstoneData::percent,
                ItemStack.OPTIONAL_STREAM_CODEC, MillstoneData::input,
                MillstoneData::new);
    }

    static class Millstone implements StreamServerDataProvider<BlockAccessor, MillstoneData> {
        @Override
        public Identifier getUid() {
            return id("millstone");
        }

        @Override
        public @Nullable MillstoneData streamData(BlockAccessor accessor) {
            return accessor.getBlockEntity() instanceof MillStoneBlockEntity be && be.getGrindTime() > 0
                    ? new MillstoneData(Math.round(be.getGrindTime() * 100.0F / MillStoneBlockEntity.MAX_GRINDTIME),
                            new ItemStack(be.getGrindingItem())) : null;
        }

        @Override
        public StreamCodec<RegistryFriendlyByteBuf, MillstoneData> streamCodec() {
            return MillstoneData.CODEC;
        }
    }

    static class MillstoneTooltip implements IBlockComponentProvider {
        @Override
        public Identifier getUid() {
            return id("millstone");
        }

        @Override
        public void appendTooltip(ITooltip tooltip, BlockAccessor accessor, IPluginConfig config) {
            MILLSTONE.decodeFromData(accessor).ifPresent(data -> tooltip.add(data.input.isEmpty()
                    ? Component.translatable("tooltip.bamboomod.jade.grinding_progress", data.percent)
                    : Component.translatable("tooltip.bamboomod.jade.grinding", data.input.getHoverName(), data.percent)));
        }
    }
}
