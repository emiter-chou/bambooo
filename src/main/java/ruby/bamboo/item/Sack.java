package ruby.bamboo.item;

import ruby.bamboo.util.BlockSounds;
import java.util.function.Consumer;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.SimpleMenuProvider;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.TooltipDisplay;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.CropBlock;
import net.minecraft.world.phys.BlockHitResult;
import org.jspecify.annotations.Nullable;
import ruby.bamboo.core.init.BambooDataComponents;
import ruby.bamboo.gui.SackMenu;

public class Sack extends Item {
    public static final int CAPACITY = 1024;

    public Sack(Item.Properties properties) {
        super(properties.stacksTo(1));
    }

    public static boolean hasContent(ItemStack stack) {
        return getCount(stack) > 0 && getContentId(stack) != null;
    }

    public static @Nullable String getContentId(ItemStack stack) {
        return stack.get(BambooDataComponents.SACK_CONTENT_ID.get());
    }

    public static int getCount(ItemStack stack) {
        Integer c = stack.get(BambooDataComponents.SACK_COUNT.get());
        return c == null ? 0 : Math.max(0, c);
    }

    public static void setContent(ItemStack stack, Item item) {
        stack.set(BambooDataComponents.SACK_CONTENT_ID.get(), BuiltInRegistries.ITEM.getKey(item).toString());
        stack.set(BambooDataComponents.SACK_COUNT.get(), 0);
    }

    public static void setCount(ItemStack stack, int count) {
        if (count <= 0) {
            stack.remove(BambooDataComponents.SACK_CONTENT_ID.get());
            stack.remove(BambooDataComponents.SACK_COUNT.get());
        } else {
            stack.set(BambooDataComponents.SACK_COUNT.get(), Math.min(count, CAPACITY));
        }
    }

    public static @Nullable Item findItem(@Nullable String id) {
        if (id == null) {
            return null;
        }
        Identifier key = Identifier.tryParse(id);
        if (key == null) {
            return null;
        }
        Item item = BuiltInRegistries.ITEM.getValue(key);
        return item == Items.AIR ? null : item;
    }

    public static boolean isStorage(ItemStack stack) {
        return !stack.isEmpty() && stack.getItem() instanceof BlockItem;
    }

    @Override
    public boolean isFoil(ItemStack stack) {
        return hasContent(stack);
    }

    @Override
    public Component getName(ItemStack stack) {
        Component base = super.getName(stack);
        if (!hasContent(stack)) {
            return base;
        }
        Item item = findItem(getContentId(stack));
        Component itemName = item == null ? Component.literal("?") : item.getName(new ItemStack(item));
        return base.copy().append(":").append(itemName).append(":" + getCount(stack));
    }

    @Override
    public void appendHoverText(ItemStack stack, Item.TooltipContext context, TooltipDisplay display,
            Consumer<Component> builder, TooltipFlag flag) {
        if (hasContent(stack)) {
            builder.accept(Component.translatable("tooltip.bamboomod.sack.count", getCount(stack), CAPACITY)
                    .withStyle(ChatFormatting.GRAY));
        }
    }

    @Override
    public boolean isBarVisible(ItemStack stack) {
        return hasContent(stack);
    }

    @Override
    public int getBarWidth(ItemStack stack) {
        return hasContent(stack) ? Math.round(13.0F * getCount(stack) / CAPACITY) : 0;
    }

    @Override
    public int getBarColor(ItemStack stack) {
        return 0xFFFFFF;
    }

    @Override
    public InteractionResult use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (!hasContent(stack)) {
            if (!level.isClientSide()) {
                player.openMenu(new SimpleMenuProvider(
                        (id, inv, p) -> new SackMenu(id, inv),
                        this.getName(stack)));
            }
            return InteractionResult.SUCCESS;
        }
        if (!level.isClientSide()) {
            collect(player, stack);
        } else {
            level.playSound(player, player.blockPosition(), SoundEvents.ITEM_PICKUP, SoundSource.PLAYERS, 0.4F, 1.2F);
        }
        return InteractionResult.SUCCESS;
    }

    private static void collect(Player player, ItemStack sackStack) {
        Item target = findItem(getContentId(sackStack));
        if (target == null) {
            return;
        }
        int stored = getCount(sackStack);
        var inv = player.getInventory();
        for (int i = 0; i < inv.getContainerSize(); i++) {
            ItemStack slot = inv.getItem(i);
            if (slot.isEmpty() || slot.getItem() != target) {
                continue;
            }
            int take = Math.min(slot.getCount(), CAPACITY - stored);
            if (take <= 0) {
                break;
            }
            stored += take;
            slot.shrink(take);
        }
        setCount(sackStack, stored);
    }

    @Override
    public InteractionResult useOn(UseOnContext context) {
        Player player = context.getPlayer();
        Level level = context.getLevel();
        ItemStack sackStack = context.getItemInHand();
        if (player == null || !hasContent(sackStack)) {
            return InteractionResult.PASS;
        }
        Item content = findItem(getContentId(sackStack));
        if (!(content instanceof BlockItem blockItem)) {
            return InteractionResult.PASS;
        }
        BlockPos pos = context.getClickedPos();
        if (blockItem.getBlock() instanceof CropBlock) {
            int stored = getCount(sackStack);
            int planted = 0;
            for (int dx = -2; dx <= 2; dx++) {
                for (int dz = -2; dz <= 2; dz++) {
                    if (stored - planted <= 0) {
                        break;
                    }
                    ItemStack one = new ItemStack(content, 1);
                    UseOnContext sub = new UseOnContext(level, player, context.getHand(), one,
                            new BlockHitResult(context.getClickLocation(), context.getClickedFace(), pos.offset(dx, 0, dz), context.isInside()));
                    if (blockItem.useOn(sub).consumesAction()) {
                        planted++;
                    }
                }
            }
            if (planted > 0) {
                setCount(sackStack, stored - planted);
                level.playSound(null, pos, SoundEvents.CROP_PLANTED, SoundSource.BLOCKS, 0.8F, 1.0F);
                return InteractionResult.SUCCESS;
            }
            return InteractionResult.PASS;
        }
        ItemStack one = new ItemStack(content, 1);
        UseOnContext sub = new UseOnContext(level, player, context.getHand(), one,
                new BlockHitResult(context.getClickLocation(), context.getClickedFace(), pos, context.isInside()));
        InteractionResult res = blockItem.useOn(sub);
        if (res.consumesAction()) {
            int next = getCount(sackStack) - 1;
            setCount(sackStack, next);
            level.playSound(null, pos, next > 0 ? BlockSounds.placeOf(SoundEvents.STONE) : SoundEvents.ITEM_BREAK.value(), SoundSource.BLOCKS, 0.8F, 1.0F);
            return InteractionResult.SUCCESS;
        }
        return res;
    }
}
