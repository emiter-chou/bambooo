package ruby.bamboo.block.entity;

import java.util.List;
import net.minecraft.world.item.Item;
import net.minecraft.util.RandomSource;
import net.minecraft.core.registries.BuiltInRegistries;
import ruby.bamboo.util.Regs;
import ruby.bamboo.core.fishing.FishingEntry;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.NonNullList;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.Container;
import net.minecraft.world.ContainerHelper;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.WorldlyContainer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.SimpleContainerData;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import org.jspecify.annotations.Nullable;
import ruby.bamboo.block.FishTrapBlock;
import ruby.bamboo.core.init.BambooBlockEntities;
import ruby.bamboo.core.init.BambooItems;
import ruby.bamboo.core.fishing.FishingManager;
import ruby.bamboo.gui.FishTrapMenu;

public class FishTrapBlockEntity extends BlockEntity implements WorldlyContainer, MenuProvider {
    public static final int MAX_PROGRESS = 2400;
    public static final float CATCH_CHANCE = 0.6F;

    private static final int SLOT_BAIT = 0;
    private static final int[] SLOTS_TOP = new int[]{0};
    private static final int[] SLOTS_BOTTOM = new int[]{1, 2, 3, 4};
    private static final int[] SLOTS_SIDES = new int[]{0, 1, 2, 3, 4};

    private NonNullList<ItemStack> items = NonNullList.withSize(5, ItemStack.EMPTY);
    private int progress;

    public FishTrapBlockEntity(BlockPos pos, BlockState state) {
        super(BambooBlockEntities.FISH_TRAP_BE.get(), pos, state);
    }

    public static void tick(Level level, BlockPos pos, BlockState state, FishTrapBlockEntity trap) {
        if (trap.canWork(state)) {
            trap.progress++;
            if (trap.progress >= MAX_PROGRESS) {
                trap.progress = 0;
                trap.completeCatch(level);
            }
            trap.setChanged();
        } else if (trap.progress != 0) {
            trap.progress = 0;
            trap.setChanged();
        }
    }

    private boolean canWork(BlockState state) {
        return state.hasProperty(FishTrapBlock.WATERLOGGED)
                && state.getValue(FishTrapBlock.WATERLOGGED)
                && items.get(SLOT_BAIT).is(BambooItems.FISHING_BAIT.get())
                && firstEmptyOutput() >= 0;
    }

    private int firstEmptyOutput() {
        for (int i = 1; i <= 4; i++) {
            if (items.get(i).isEmpty()) {
                return i;
            }
        }
        return -1;
    }

    private void completeCatch(Level level) {
        items.get(SLOT_BAIT).shrink(1);
        if (items.get(SLOT_BAIT).isEmpty()) {
            items.set(SLOT_BAIT, ItemStack.EMPTY);
        }
        if (level.getRandom().nextFloat() > CATCH_CHANCE) {
            return;
        }
        int slot = firstEmptyOutput();
        if (slot < 0) {
            return;
        }
        ItemStack caught = rollFish(level.getRandom());
        if (caught.isEmpty()) {
            return;
        }
        items.set(slot, caught);
        level.playSound(null, worldPosition, SoundEvents.FISHING_BOBBER_SPLASH, SoundSource.BLOCKS, 0.5F, 1.2F);
    }

    /** 只抽魚類，不含垃圾與寶物，也沒有品質。 */
    private static ItemStack rollFish(RandomSource random) {
        List<FishingEntry> fishes = FishingManager.getEntries().stream().filter(FishingEntry::isFish).toList();
        int total = fishes.stream().mapToInt(e -> Math.max(1, e.weight)).sum();
        if (total == 0) {
            return ItemStack.EMPTY;
        }
        int roll = random.nextInt(total);
        for (FishingEntry e : fishes) {
            roll -= Math.max(1, e.weight);
            if (roll < 0) {
                Item item = Regs.get(BuiltInRegistries.ITEM, e.itemId);
                return item == null ? ItemStack.EMPTY : new ItemStack(item);
            }
        }
        return ItemStack.EMPTY;
    }

    @Override
    public int[] getSlotsForFace(Direction side) {
        return side == Direction.DOWN ? SLOTS_BOTTOM : (side == Direction.UP ? SLOTS_TOP : SLOTS_SIDES);
    }

    @Override
    public boolean canPlaceItemThroughFace(int index, ItemStack stack, @Nullable Direction direction) {
        return index == SLOT_BAIT && stack.is(BambooItems.FISHING_BAIT.get());
    }

    @Override
    public boolean canTakeItemThroughFace(int index, ItemStack stack, Direction direction) {
        return index != SLOT_BAIT;
    }

    @Override
    public int getContainerSize() {
        return items.size();
    }

    @Override
    public boolean isEmpty() {
        for (ItemStack s : items) {
            if (!s.isEmpty()) {
                return false;
            }
        }
        return true;
    }

    @Override
    public ItemStack getItem(int index) {
        return items.get(index);
    }

    @Override
    public ItemStack removeItem(int index, int count) {
        ItemStack taken = ContainerHelper.removeItem(items, index, count);
        if (!taken.isEmpty()) {
            setChanged();
        }
        return taken;
    }

    @Override
    public ItemStack removeItemNoUpdate(int index) {
        return ContainerHelper.takeItem(items, index);
    }

    @Override
    public void setItem(int index, ItemStack stack) {
        items.set(index, stack);
        if (index != SLOT_BAIT && stack.getCount() > 1) {
            stack.setCount(1);
        }
        setChanged();
    }

    @Override
    public boolean stillValid(Player player) {
        return Container.stillValidBlockEntity(this, player);
    }

    @Override
    public void clearContent() {
        items.clear();
    }

    @Override
    public Component getDisplayName() {
        return Component.translatable("container.bamboomod.fish_trap");
    }

    @Override
    public AbstractContainerMenu createMenu(int containerId, Inventory playerInventory, Player player) {
        return new FishTrapMenu(containerId, playerInventory, this, new SimpleContainerData(1) {
            @Override
            public int get(int index) {
                return index == 0 ? FishTrapBlockEntity.this.progress : 0;
            }
        });
    }

    @Override
    protected void loadAdditional(ValueInput input) {
        super.loadAdditional(input);
        this.items = NonNullList.withSize(5, ItemStack.EMPTY);
        ContainerHelper.loadAllItems(input, this.items);
        this.progress = input.getIntOr("progress", 0);
    }

    @Override
    protected void saveAdditional(ValueOutput output) {
        super.saveAdditional(output);
        ContainerHelper.saveAllItems(output, this.items);
        output.putInt("progress", this.progress);
    }
}
