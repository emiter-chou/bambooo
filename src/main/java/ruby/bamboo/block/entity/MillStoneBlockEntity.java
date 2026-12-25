package ruby.bamboo.block.entity;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.NonNullList;
import net.minecraft.core.particles.ItemParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.Container;
import net.minecraft.world.ContainerHelper;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.WorldlyContainer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.SimpleContainerData;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import org.jspecify.annotations.Nullable;
import ruby.bamboo.block.MillStoneBlock;
import ruby.bamboo.core.init.BambooBlockEntities;
import ruby.bamboo.crafting.grind.GrindRecipe;
import ruby.bamboo.gui.MillStoneMenu;

public class MillStoneBlockEntity extends BlockEntity implements WorldlyContainer, MenuProvider {
    public static final int MAX_GRINDTIME = 400;
    public static final int MAX_PROGRESS = 3;
    public static final int EVENT_SYNC_ITEM = 1;

    private static final int[] SLOTS_TOP = new int[]{0};
    private static final int[] SLOTS_BOTTOM = new int[]{2, 1};
    private static final int[] SLOTS_SIDES = new int[]{0};

    private NonNullList<ItemStack> items = NonNullList.withSize(3, ItemStack.EMPTY);
    private int grindTime;
    private int grindMotion;
    private Item grindingItem = Items.AIR;
    private @Nullable GrindRecipe currentRecipe;
    public float roll;
    public float prevRoll;

    public MillStoneBlockEntity(BlockPos pos, BlockState state) {
        super(BambooBlockEntities.MILL_STONE_BE.get(), pos, state);
    }

    public static void tick(Level level, BlockPos pos, BlockState state, MillStoneBlockEntity mill) {
        if (level.isClientSide()) {
            mill.clientTick(level, state);
        } else if (level instanceof ServerLevel serverLevel) {
            mill.serverTick(serverLevel);
        }
    }

    public int getGrindTime() {
        return grindTime;
    }

    /** 正在磨的材料；開始時已從材料格扣除。 */
    public Item getGrindingItem() {
        return grindingItem;
    }

    private void serverTick(ServerLevel level) {
        boolean dirty = false;
        if (grindTime == 0) {
            GrindRecipe recipe = GrindRecipe.find(items.get(0), level);
            if (recipe != null && canStoreResult(recipe)) {
                currentRecipe = recipe;
                grindingItem = items.get(0).getItem();
                items.get(0).shrink(recipe.count());
                if (items.get(0).isEmpty()) {
                    items.set(0, ItemStack.EMPTY);
                }
                level.blockEvent(worldPosition, getBlockState().getBlock(), EVENT_SYNC_ITEM, Item.getId(grindingItem));
                grindTime = 1;
                syncBlockState(level, grindTime % 40 / 10);
                dirty = true;
            } else {
                currentRecipe = null;
                syncBlockState(level, 0);
            }
        } else {
            grindTime++;
            if (grindTime > MAX_GRINDTIME) {
                grindTime = 0;
                GrindRecipe r = currentRecipe != null ? currentRecipe : GrindRecipe.findByItem(grindingItem, level);
                if (r != null) {
                    mergeIntoSlot(1, r.output());
                    if (r.hasBonus() && level.getRandom().nextFloat() <= r.bonusChance()) {
                        mergeIntoSlot(2, r.bonus());
                    }
                }
                currentRecipe = null;
                grindingItem = Items.AIR;
            }
            syncBlockState(level, grindTime % 40 / 10);
            dirty = true;
        }
        if (dirty) {
            setChanged();
        }
    }

    private void clientTick(Level level, BlockState state) {
        if (state.hasProperty(MillStoneBlock.GRINDING) && state.getValue(MillStoneBlock.GRINDING)) {
            int motion = state.getValue(MillStoneBlock.GRIND_MOTION);
            prevRoll = roll;
            roll += Math.max(motion, 1);
            if (grindingItem != Items.AIR) {
                double x = worldPosition.getX() + 0.5D + (level.getRandom().nextDouble() - 0.5D) * 0.6D;
                double y = worldPosition.getY() + 1.0D;
                double z = worldPosition.getZ() + 0.5D + (level.getRandom().nextDouble() - 0.5D) * 0.6D;
                level.addParticle(new ItemParticleOption(ParticleTypes.ITEM, grindingItem), x, y, z,
                        (level.getRandom().nextDouble() - 0.5D) * 0.1D, level.getRandom().nextDouble() * 0.1D + 0.05D, (level.getRandom().nextDouble() - 0.5D) * 0.1D);
            }
        } else {
            roll = 0.0F;
            prevRoll = 0.0F;
        }
    }

    private void syncBlockState(Level level, int motion) {
        this.grindMotion = motion;
        BlockState state = level.getBlockState(worldPosition);
        if (state.getBlock() instanceof MillStoneBlock) {
            boolean grinding = grindTime > 0;
            if (state.getValue(MillStoneBlock.GRIND_MOTION) != motion || state.getValue(MillStoneBlock.GRINDING) != grinding) {
                level.setBlock(worldPosition, state.setValue(MillStoneBlock.GRIND_MOTION, motion).setValue(MillStoneBlock.GRINDING, grinding), 3);
            }
        }
    }

    private boolean canStoreResult(GrindRecipe recipe) {
        ItemStack out = recipe.output();
        ItemStack s1 = items.get(1);
        ItemStack s2 = items.get(2);
        if (s1.isEmpty() && s2.isEmpty()) {
            return true;
        }
        if (!s2.isEmpty() && !recipe.hasBonus() || !s1.isEmpty() && !ItemStack.isSameItemSameComponents(s1, out)) {
            return false;
        }
        if (recipe.hasBonus() && !s2.isEmpty()
                && !ItemStack.isSameItemSameComponents(s2, recipe.bonus())) {
            return false;
        }
        int r1 = s1.isEmpty() ? out.getCount() : s1.getCount() + out.getCount();
        if (r1 > Math.min(getMaxStackSize(), out.getMaxStackSize())) {
            return false;
        }
        if (recipe.hasBonus()) {
            int r2 = s2.isEmpty() ? recipe.bonus().getCount() : s2.getCount() + recipe.bonus().getCount();
            return r2 <= Math.min(getMaxStackSize(), recipe.bonus().getMaxStackSize());
        }
        return true;
    }

    private void mergeIntoSlot(int index, ItemStack stack) {
        ItemStack cur = items.get(index);
        if (cur.isEmpty()) {
            items.set(index, stack.copy());
        } else if (ItemStack.isSameItemSameComponents(cur, stack)) {
            cur.grow(stack.getCount());
        }
    }

    @Override
    public boolean triggerEvent(int id, int param) {
        if (id == EVENT_SYNC_ITEM) {
            this.grindingItem = param > 0 ? Item.byId(param) : Items.AIR;
            return true;
        }
        return super.triggerEvent(id, param);
    }

    @Override
    public int[] getSlotsForFace(Direction side) {
        return side == Direction.DOWN ? SLOTS_BOTTOM : (side == Direction.UP ? SLOTS_TOP : SLOTS_SIDES);
    }

    @Override
    public boolean canPlaceItemThroughFace(int index, ItemStack stack, @Nullable Direction direction) {
        return index == 0;
    }

    @Override
    public boolean canTakeItemThroughFace(int index, ItemStack stack, Direction direction) {
        return !(direction == Direction.DOWN && index == 0);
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
        if (stack.getCount() > getMaxStackSize()) {
            stack.setCount(getMaxStackSize());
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
        return Component.translatable("container.bamboomod.mill_stone");
    }

    @Override
    public AbstractContainerMenu createMenu(int containerId, Inventory playerInventory, Player player) {
        return new MillStoneMenu(containerId, playerInventory, this, new SimpleContainerData(3) {
            @Override
            public int get(int index) {
                return switch (index) {
                    case 0 -> MillStoneBlockEntity.this.grindMotion;
                    case 1 -> Math.round((float) MillStoneBlockEntity.this.grindTime / MAX_GRINDTIME * MAX_PROGRESS);
                    case 2 -> MillStoneBlockEntity.this.grindTime > 0 ? 1 : 0;
                    default -> 0;
                };
            }
        });
    }

    @Override
    protected void loadAdditional(ValueInput input) {
        super.loadAdditional(input);
        this.items = NonNullList.withSize(3, ItemStack.EMPTY);
        ContainerHelper.loadAllItems(input, this.items);
        this.grindTime = input.getIntOr("grindTime", 0);
        String name = input.getStringOr("grindItemName", "minecraft:air");
        Identifier id = Identifier.tryParse(name);
        this.grindingItem = id != null ? BuiltInRegistries.ITEM.getValue(id) : Items.AIR;
    }

    @Override
    protected void saveAdditional(ValueOutput output) {
        super.saveAdditional(output);
        ContainerHelper.saveAllItems(output, this.items);
        output.putInt("grindTime", this.grindTime);
        output.putString("grindItemName", BuiltInRegistries.ITEM.getKey(grindingItem == null ? Items.AIR : grindingItem).toString());
    }
}
