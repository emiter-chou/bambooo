package ruby.bamboo.crafting;

import com.mojang.serialization.MapCodec;
import net.minecraft.core.NonNullList;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.CraftingInput;
import net.minecraft.world.item.crafting.CustomRecipe;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import ruby.bamboo.block.entity.CutPart;
import ruby.bamboo.core.init.BambooItems;
import ruby.bamboo.item.CutBlockItem;

/** 武士刀＋相鄰的方塊：整塊切成 2 個半塊，半塊切成 4 個八分之一，八分之一再切成 4 個小塊。刀不消耗。 */
public class CutBlockRecipe extends CustomRecipe {
    public static final CutBlockRecipe INSTANCE = new CutBlockRecipe();
    public static final MapCodec<CutBlockRecipe> MAP_CODEC = MapCodec.unit(INSTANCE);
    public static final StreamCodec<RegistryFriendlyByteBuf, CutBlockRecipe> STREAM_CODEC = StreamCodec.unit(INSTANCE);
    public static final RecipeSerializer<CutBlockRecipe> SERIALIZER = new RecipeSerializer<>(MAP_CODEC, STREAM_CODEC);

    @Override
    public boolean matches(CraftingInput input, Level level) {
        return !this.assemble(input).isEmpty();
    }

    @Override
    public ItemStack assemble(CraftingInput input) {
        int katana = -1;
        int material = -1;
        if (input.ingredientCount() != 2) {
            return ItemStack.EMPTY;
        }
        for (int i = 0; i < input.size(); i++) {
            ItemStack stack = input.getItem(i);
            if (stack.is(BambooItems.COMMON_KATANA.get())) {
                katana = i;
            } else if (!stack.isEmpty()) {
                material = i;
            }
        }
        if (katana < 0 || material < 0
                || Math.abs(katana % input.width() - material % input.width()) > 1
                || Math.abs(katana / input.width() - material / input.width()) > 1) {
            return ItemStack.EMPTY;
        }
        return cut(input.getItem(material));
    }

    public static ItemStack cut(ItemStack stack) {
        if (stack.getItem() instanceof CutBlockItem) {
            CutPart part = CutBlockItem.single(stack);
            if (part == null || part.size() == null || part.size() == CutPart.Size.QUARTER) {
                return ItemStack.EMPTY;
            }
            return result(part.state(), part.size() == CutPart.Size.HALF ? CutPart.Size.EIGHTH : CutPart.Size.QUARTER, 4);
        }
        if (stack.getItem() instanceof BlockItem item && CutPart.canCut(item.getBlock().defaultBlockState())) {
            return result(item.getBlock().defaultBlockState(), CutPart.Size.HALF, 2);
        }
        return ItemStack.EMPTY;
    }

    private static ItemStack result(BlockState state, CutPart.Size size, int count) {
        return CutBlockItem.of(size.of(state)).copyWithCount(count);
    }

    @Override
    public NonNullList<ItemStack> getRemainingItems(CraftingInput input) {
        NonNullList<ItemStack> left = NonNullList.withSize(input.size(), ItemStack.EMPTY);
        for (int i = 0; i < input.size(); i++) {
            if (input.getItem(i).is(BambooItems.COMMON_KATANA.get())) {
                left.set(i, input.getItem(i).copy());
            }
        }
        return left;
    }

    @Override
    public RecipeSerializer<CutBlockRecipe> getSerializer() {
        return SERIALIZER;
    }
}
