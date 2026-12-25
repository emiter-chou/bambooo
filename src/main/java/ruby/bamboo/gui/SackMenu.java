package ruby.bamboo.gui;

import net.minecraft.world.Container;
import net.minecraft.world.Containers;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import ruby.bamboo.core.init.BambooMenus;
import ruby.bamboo.item.Sack;

public class SackMenu extends AbstractContainerMenu {
    private final Container container;

    public SackMenu(int containerId, Inventory playerInventory) {
        this(containerId, playerInventory, new SimpleContainer(1));
    }

    public SackMenu(int containerId, Inventory playerInventory, Container container) {
        super(BambooMenus.SACK.get(), containerId);
        checkContainerSize(container, 1);
        this.container = container;

        this.addSlot(new Slot(container, 0, 80, 33, Slot.Section.INPUT) {
            @Override
            public boolean mayPlace(ItemStack stack) {
                return Sack.isStorage(stack);
            }
        });

        for (int i = 0; i < 3; ++i) {
            for (int j = 0; j < 9; ++j) {
                this.addSlot(new Slot(playerInventory, j + i * 9 + 9, 8 + j * 18, 84 + i * 18, Slot.Section.INVENTORY));
            }
        }
        for (int i = 0; i < 9; ++i) {
            this.addSlot(new Slot(playerInventory, i, 8 + i * 18, 142, Slot.Section.HOTBAR));
        }
    }

    private static ItemStack findSack(Player player) {
        if (player.getMainHandItem().getItem() instanceof Sack) {
            return player.getMainHandItem();
        }
        if (player.getOffhandItem().getItem() instanceof Sack) {
            return player.getOffhandItem();
        }
        return ItemStack.EMPTY;
    }

    @Override
    public boolean stillValid(Player player) {
        return !findSack(player).isEmpty();
    }

    @Override
    public ItemStack quickMoveStack(Player player, int index) {
        Slot slot = this.slots.get(index);
        if (!slot.hasItem()) {
            return ItemStack.EMPTY;
        }
        ItemStack original = slot.getItem();
        ItemStack copy = original.copy();
        if (index == 0) {
            if (!this.moveItemStackTo(original, 1, 37, true)) {
                return ItemStack.EMPTY;
            }
        } else {
            if (!Sack.isStorage(original) || !this.moveItemStackTo(original, 0, 1, false)) {
                return ItemStack.EMPTY;
            }
        }
        if (original.isEmpty()) {
            slot.setByPlayer(ItemStack.EMPTY);
        } else {
            slot.setChanged();
        }
        return copy;
    }

    @Override
    public void removed(Player player) {
        super.removed(player);
        if (player.level().isClientSide()) {
            return;
        }
        ItemStack content = this.container.getItem(0);
        if (content.isEmpty()) {
            return;
        }
        ItemStack sack = findSack(player);
        if (!sack.isEmpty() && Sack.isStorage(content)) {
            Sack.setContent(sack, content.getItem());
            Sack.setCount(sack, content.getCount());
        } else {
            Containers.dropItemStack(player.level(), player.getX(), player.getY(), player.getZ(), content.copy());
        }
        this.container.removeItem(0, Integer.MAX_VALUE);
    }
}
