package ruby.bamboo.gui;

import net.minecraft.world.Container;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.inventory.SimpleContainerData;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import ruby.bamboo.core.init.BambooMenus;

public class CampfireMenu extends AbstractContainerMenu {
    private final Container container;
    private final ContainerData data;

    public CampfireMenu(int containerId, Inventory playerInventory) {
        this(containerId, playerInventory, new SimpleContainer(11), new SimpleContainerData(2));
    }

    public CampfireMenu(int containerId, Inventory playerInventory, Container container, ContainerData data) {
        super(BambooMenus.CAMPFIRE.get(), containerId);
        checkContainerSize(container, 11);
        this.container = container;
        this.data = data;

        for (int i = 0; i < 9; i++) {
            this.addSlot(new Slot(container, i, 30 + (i % 3) * 18, 17 + (i / 3) * 18, Slot.Section.INPUT));
        }
        this.addSlot(new Slot(container, 9, 8, 53, Slot.Section.FUEL));
        this.addSlot(new OutputSlot(container, 10, 124, 35));

        for (int i = 0; i < 3; ++i) {
            for (int j = 0; j < 9; ++j) {
                this.addSlot(new Slot(playerInventory, j + i * 9 + 9, 8 + j * 18, 84 + i * 18, Slot.Section.INVENTORY));
            }
        }
        for (int i = 0; i < 9; ++i) {
            this.addSlot(new Slot(playerInventory, i, 8 + i * 18, 142, Slot.Section.HOTBAR));
        }

        this.addDataSlots(data);
    }

    private static class OutputSlot extends Slot {
        OutputSlot(Container container, int index, int x, int y) {
            super(container, index, x, y, Slot.Section.RESULT);
        }

        @Override
        public boolean mayPlace(ItemStack stack) {
            return false;
        }
    }

    public int getFuelRatio() {
        return data.get(0);
    }

    public int getCookRatio() {
        return data.get(1);
    }

    @Override
    public ItemStack quickMoveStack(Player player, int index) {
        Slot slot = this.slots.get(index);
        if (!slot.hasItem()) {
            return ItemStack.EMPTY;
        }
        ItemStack original = slot.getItem();
        ItemStack copy = original.copy();
        int playerInvStart = 11;
        int playerInvEnd = 47;

        if (index == 10) {
            if (!this.moveItemStackTo(original, playerInvStart, playerInvEnd, true)) {
                return ItemStack.EMPTY;
            }
            slot.onQuickCraft(original, copy);
        } else if (index >= playerInvStart && index < playerInvEnd) {
            if (!this.moveItemStackTo(original, 0, 10, false)) {
                return ItemStack.EMPTY;
            }
        } else {
            if (!this.moveItemStackTo(original, playerInvStart, playerInvEnd, false)) {
                return ItemStack.EMPTY;
            }
        }

        if (original.isEmpty()) {
            slot.set(ItemStack.EMPTY);
        } else {
            slot.setChanged();
        }
        if (original.getCount() == copy.getCount()) {
            return ItemStack.EMPTY;
        }
        slot.onTake(player, original);
        return copy;
    }

    @Override
    public boolean stillValid(Player player) {
        return this.container.stillValid(player);
    }
}
