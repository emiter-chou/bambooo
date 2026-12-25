package ruby.bamboo.block.entity;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderGetter;
import net.minecraft.core.NonNullList;
import net.minecraft.core.component.DataComponents;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.Container;
import net.minecraft.world.ContainerHelper;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.WorldlyContainer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.SimpleContainerData;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ItemStackTemplate;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.component.CookingFuel;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.level.storage.loot.LootParams;
import net.minecraft.world.level.storage.loot.parameters.LootContextParamSets;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.common.loot.NeoForgeLootContextParams;
import org.jspecify.annotations.Nullable;
import ruby.bamboo.block.CampfireBlock;
import ruby.bamboo.core.init.BambooBlockEntities;
import ruby.bamboo.crafting.cooking.CookingRecipe;
import ruby.bamboo.gui.CampfireMenu;

public class CampfireBlockEntity extends BlockEntity implements WorldlyContainer, MenuProvider {
    public enum BakeType {
        NONE, ATHER, MEAT, FISH
    }

    public static final int MAX_FUEL = 102400;
    private static final int SLOT_FUEL = 9;
    private static final int SLOT_RESULT = 10;
    private static final int[] SLOTS_TOP = new int[]{0};
    private static final int[] SLOTS_BOTTOM = new int[]{0, 1, 2, 3, 4, 5, 6, 7, 8, SLOT_FUEL, SLOT_RESULT};
    private static final int[] SLOTS_SIDES = new int[]{SLOT_FUEL};

    private NonNullList<ItemStack> items = NonNullList.withSize(11, ItemStack.EMPTY);
    private final ItemStack[] copyMatrix = new ItemStack[9];
    private int fuel;
    private int cookTime = 200;
    private int maxCookTime = 200;
    private boolean isBurn;
    private @Nullable CookingRecipe entry;
    private ItemStack nowCookingResult = ItemStack.EMPTY;
    private BakeType nowBakeType = BakeType.NONE;
    private int meatroll;

    public CampfireBlockEntity(BlockPos pos, BlockState state) {
        super(BambooBlockEntities.CAMPFIRE_BE.get(), pos, state);
        for (int i = 0; i < 9; i++) {
            copyMatrix[i] = ItemStack.EMPTY;
        }
    }

    public static void tick(Level level, BlockPos pos, BlockState state, CampfireBlockEntity be) {
        if (level.isClientSide()) {
            be.meatroll = be.meatroll < 360 ? be.meatroll + 1 : 0;
        } else if (level instanceof ServerLevel serverLevel) {
            be.serverTick(serverLevel);
        }
    }

    private void serverTick(ServerLevel level) {
        updateFuel(level);
        updateCooking(level);
        updateRender(level);
    }

    private static boolean isFuel(ItemStack stack) {
        return stack.has(DataComponents.COOKING_FUEL) || fallbackBurnTime(stack) > 0;
    }

    /** 沒有燃料元件、但屬於木材或竹子的物品（主要是本模組的方塊）。 */
    private static int fallbackBurnTime(ItemStack stack) {
        if (stack.is(ItemTags.PLANKS) || stack.is(ItemTags.LOGS)) {
            return 300;
        }
        if (stack.is(ItemTags.WOODEN_SLABS)) {
            return 150;
        }
        return stack.is(Items.BAMBOO) ? 50 : 0;
    }

    private int getBurnTime(ServerLevel level, ItemStack stack) {
        CookingFuel component = stack.get(DataComponents.COOKING_FUEL);
        if (component == null) {
            return fallbackBurnTime(stack);
        }
        LootContext context = new LootContext.Builder(new LootParams.Builder(level)
                .withParameter(LootContextParams.BLOCK_STATE, getBlockState())
                .withParameter(LootContextParams.BLOCK_ENTITY, this)
                .withParameter(LootContextParams.ORIGIN, Vec3.atCenterOf(worldPosition))
                .withParameter(LootContextParams.CONTAINER, this)
                .withOptionalParameter(NeoForgeLootContextParams.QUERIED_STACK, stack)
                .create(LootContextParamSets.CONTAINER_PROCESS)).create(java.util.Optional.empty());
        return component.burnTime().get(context, 0);
    }

    /** 消耗一個；用完後留下容器（水桶、牛奶桶、岩漿桶 → 桶）。 */
    private void consumeOne(int index) {
        ItemStack slot = items.get(index);
        ItemStackTemplate remainder = slot.getCraftingRemainder();
        slot.shrink(1);
        if (slot.isEmpty()) {
            items.set(index, remainder == null ? ItemStack.EMPTY : remainder.create());
        }
    }

    private void updateFuel(ServerLevel level) {
        ItemStack fuelStack = items.get(SLOT_FUEL);
        if (!fuelStack.isEmpty()) {
            int burn = getBurnTime(level, fuelStack);
            if (burn > 0 && fuel + burn <= MAX_FUEL) {
                fuel += burn;
                consumeOne(SLOT_FUEL);
                setChanged();
            }
        }
    }

    private void updateCooking(ServerLevel level) {
        if (!isBurn) {
            if (!isMatrixEmpty()) {
                ItemStack result = items.get(SLOT_RESULT);
                if (!result.isEmpty() && result.getCount() >= result.getMaxStackSize()) {
                    return;
                }
                CookingRecipe found = CookingRecipe.find(items.subList(0, 9), level);
                if (found != null && found.fuelCost() <= fuel) {
                    ItemStack out = found.output();
                    if (result.isEmpty() || (ItemStack.isSameItemSameComponents(out, result)
                            && result.getCount() + out.getCount() <= result.getMaxStackSize())) {
                        this.entry = found;
                        this.nowCookingResult = out.copy();
                        this.isBurn = true;
                        this.maxCookTime = this.cookTime = found.cookTime();
                        for (int i = 0; i < 9; i++) {
                            copyMatrix[i] = items.get(i).copy();
                        }
                    }
                }
            }
        } else {
            if (--cookTime <= 0) {
                CookingRecipe now = CookingRecipe.find(items.subList(0, 9), level);
                if (now != null && ItemStack.isSameItemSameComponents(now.output(), nowCookingResult)) {
                    ItemStack result = items.get(SLOT_RESULT);
                    if (result.isEmpty()) {
                        consumeMatrix(now);
                        items.set(SLOT_RESULT, nowCookingResult.copy());
                    } else if (ItemStack.isSameItemSameComponents(nowCookingResult, result)
                            && result.getCount() + nowCookingResult.getCount() <= result.getMaxStackSize()) {
                        consumeMatrix(now);
                        result.grow(nowCookingResult.getCount());
                    }
                    setChanged();
                }
                nowCookingResult = ItemStack.EMPTY;
                isBurn = false;
                entry = null;
                maxCookTime = cookTime = 200;
            } else if ((cookTime & 1) == 0 && !matchesCopyMatrix()) {
                nowCookingResult = ItemStack.EMPTY;
                isBurn = false;
                entry = null;
                maxCookTime = cookTime = 200;
            }
            if (cookTime % 100 == 0) {
                setChanged();
                level.sendBlockUpdated(worldPosition, getBlockState(), getBlockState(), 3);
            }
        }
    }

    private void consumeMatrix(CookingRecipe recipe) {
        for (int i = 0; i < 9; i++) {
            if (!items.get(i).isEmpty()) {
                consumeOne(i);
            }
        }
        fuel = Math.max(0, fuel - recipe.fuelCost());
    }

    private void updateRender(Level level) {
        BakeType type = BakeType.NONE;
        ItemStack result = items.get(SLOT_RESULT);
        if (!result.isEmpty()) {
            if (result.is(Items.COOKED_COD) || result.is(Items.COOKED_SALMON)) {
                type = BakeType.FISH;
            } else if (result.is(Items.COOKED_PORKCHOP) || result.is(Items.COOKED_BEEF)) {
                type = BakeType.MEAT;
            } else {
                type = BakeType.ATHER;
            }
        }
        if (nowBakeType != type) {
            nowBakeType = type;
            level.sendBlockUpdated(worldPosition, getBlockState(), getBlockState(), 3);
        }
    }

    private boolean isMatrixEmpty() {
        for (int i = 0; i < 9; i++) {
            if (!items.get(i).isEmpty()) {
                return false;
            }
        }
        return true;
    }

    private boolean matchesCopyMatrix() {
        for (int i = 0; i < 9; i++) {
            if (!ItemStack.isSameItemSameComponents(copyMatrix[i], items.get(i))) {
                return false;
            }
        }
        return true;
    }

    public BakeType getBakeType() {
        return this.nowBakeType;
    }

    public int getMeatroll() {
        return this.meatroll;
    }

    public int getFuelAmount() {
        return Math.round((float) fuel / MAX_FUEL * 100.0F);
    }

    public int getCookAmount() {
        return maxCookTime <= 0 ? 100 : Math.round((float) cookTime / maxCookTime * 100.0F);
    }

    public boolean isBurning() {
        return isBurn;
    }

    /** 烹煮進度 0 到 100；沒在煮時為 0。 */
    public int getCookProgress() {
        return isBurn ? 100 - getCookAmount() : 0;
    }

    public ItemStack getCookingResult() {
        return nowCookingResult;
    }

    public float getRotate() {
        BlockState state = this.getBlockState();
        if (!state.hasProperty(CampfireBlock.FACING)) {
            return 0.0F;
        }
        return switch (state.getValue(CampfireBlock.FACING)) {
            case EAST -> 270.0F;
            case SOUTH -> 180.0F;
            case WEST -> 90.0F;
            default -> 0.0F;
        };
    }

    @Override
    public int[] getSlotsForFace(Direction side) {
        return side == Direction.DOWN ? SLOTS_BOTTOM : (side == Direction.UP ? SLOTS_TOP : SLOTS_SIDES);
    }

    @Override
    public boolean canPlaceItemThroughFace(int index, ItemStack stack, @Nullable Direction direction) {
        if (index == SLOT_RESULT) {
            return false;
        }
        return index != SLOT_FUEL || isFuel(stack);
    }

    @Override
    public boolean canTakeItemThroughFace(int index, ItemStack stack, Direction direction) {
        return stack.is(Items.BUCKET) || index == SLOT_RESULT;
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
        return Component.translatable("container.bamboomod.campfire");
    }

    @Override
    public AbstractContainerMenu createMenu(int containerId, Inventory playerInventory, Player player) {
        return new CampfireMenu(containerId, playerInventory, this, new SimpleContainerData(2) {
            @Override
            public int get(int index) {
                return switch (index) {
                    case 0 -> CampfireBlockEntity.this.getFuelAmount();
                    case 1 -> CampfireBlockEntity.this.getCookAmount();
                    default -> 0;
                };
            }
        });
    }

    @Override
    protected void loadAdditional(ValueInput input) {
        super.loadAdditional(input);
        this.items = NonNullList.withSize(11, ItemStack.EMPTY);
        ContainerHelper.loadAllItems(input, this.items);
        this.fuel = input.getIntOr("fuel", 0);
        this.cookTime = input.getIntOr("cookTime", 200);
        this.maxCookTime = input.getIntOr("maxCookTime", 200);
        String bt = input.getStringOr("bakeType", "NONE");
        try {
            this.nowBakeType = BakeType.valueOf(bt);
        } catch (IllegalArgumentException ignored) {
            this.nowBakeType = BakeType.NONE;
        }
    }

    @Override
    protected void saveAdditional(ValueOutput output) {
        super.saveAdditional(output);
        ContainerHelper.saveAllItems(output, this.items);
        output.putInt("fuel", this.fuel);
        output.putInt("cookTime", this.cookTime);
        output.putInt("maxCookTime", this.maxCookTime);
        output.putString("bakeType", this.nowBakeType.name());
    }

    @Override
    public CompoundTag getUpdateTag(HolderGetter.Provider registries) {
        CompoundTag tag = super.getUpdateTag(registries);
        tag.putString("bakeType", this.nowBakeType.name());
        tag.putInt("time", this.cookTime);
        tag.putInt("maxtime", this.maxCookTime);
        return tag;
    }

    @Override
    public @Nullable Packet<ClientGamePacketListener> getUpdatePacket() {
        return ClientboundBlockEntityDataPacket.create(this);
    }
}
