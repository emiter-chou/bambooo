package ruby.bamboo.item;

import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.neoforged.neoforge.event.EventHooks;
import ruby.bamboo.util.NbtUtil;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Predicate;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.stats.Stats;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.arrow.AbstractArrow;
import net.minecraft.world.item.BowItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.world.level.Level;
import ruby.bamboo.core.init.BambooItems;
import ruby.bamboo.entity.arrow.BambooArrowEntity;
import ruby.bamboo.entity.arrow.TorchArrowEntity;
import ruby.bamboo.item.arrow.ArrowBase;
import ruby.bamboo.item.arrow.BambooArrowItem;

/**
 * 竹弓 (旧 BambooBow の 1.20.1 移植)。
 * <p>
 * バニラ矢ではなくインベントリ内の {@link ArrowBase} 系アイテムを弾として使用。
 * 選択中の矢種は弓の NBT ({@code Ammo}/{@code Slot}) に保持され、
 * Vキー (汎用キー) で循環切替できる。
 */
public class BambooBowItem extends BowItem {

    public static final String TAG_AMMO = "Ammo";
    public static final String AMMO_SLOT = "Slot";

    public BambooBowItem(Properties properties) {
        super(properties);
    }

    // ===== 矢種検索 =====

    /**
     * インベントリ内の一意な ArrowBase 種リスト (旧 getArrowTypes 相当)。
     */
    public List<ItemStack> getArrowTypes(Player player) {
        List<ItemStack> result = new ArrayList<>();
        List<ItemStack> all = new ArrayList<>();
        all.addAll(player.getInventory().getNonEquipmentItems());
        all.add(player.getOffhandItem());
        for (ItemStack stack : all) {
            if (!stack.isEmpty() && stack.getItem() instanceof ArrowBase
                    && result.stream().noneMatch(s -> ItemStack.isSameItem(s, stack))) {
                result.add(stack);
            }
        }
        return result;
    }

    /** 選択中スロット取得 (旧 getArrowSlot 相当) */
    public byte getArrowSlot(ItemStack bow) {
        return NbtUtil.tag(bow).getCompoundOrEmpty(TAG_AMMO).getByteOr(AMMO_SLOT, (byte) 0);
    }

    /** 選択中スロット設定 */
    public void setArrowSlot(ItemStack bow, byte slot) {
        NbtUtil.edit(bow, tag -> {
            CompoundTag ammo = new CompoundTag();
            ammo.putByte(AMMO_SLOT, slot);
            tag.put(TAG_AMMO, ammo);
        });
    }

    /** 選択中の矢スタックを取得 (無ければ null)。スロットが範囲外なら丸め */
    public ItemStack findSelectedArrow(Player player, ItemStack bow) {
        List<ItemStack> types = getArrowTypes(player);
        if (types.isEmpty()) {
            return null;
        }
        int slot = getArrowSlot(bow);
        if (slot >= types.size()) {
            slot = 0;
            setArrowSlot(bow, (byte) 0);
        }
        return types.get(slot);
    }

    @Override
    public Predicate<ItemStack> getAllSupportedProjectiles() {
        // バニラ矢ではなく ArrowBase 系のみ対応
        return stack -> stack.getItem() instanceof ArrowBase;
    }

    @Override
    public InteractionResult use(Level level, Player player, InteractionHand hand) {
        ItemStack bow = player.getItemInHand(hand);
        boolean hasArrow = findSelectedArrow(player, bow) != null;
        if (!player.getAbilities().instabuild && !hasArrow) {
            return InteractionResult.FAIL;
        }
        player.startUsingItem(hand);
        return InteractionResult.CONSUME;
    }

    @Override
    public boolean releaseUsing(ItemStack bow, Level level, LivingEntity shooter, int timeLeft) {
        if (!(shooter instanceof Player player)) {
            return false;
        }
        ItemStack arrowStack = findSelectedArrow(player, bow);
        if (arrowStack == null && !player.getAbilities().instabuild) {
            return false;
        }
        if (arrowStack == null) {
            // creative で矢を持っていない場合はデフォルトで竹矢
            arrowStack = new ItemStack(BambooItems.BAMBOO_ARROW.get());
        }
        if (!(arrowStack.getItem() instanceof ArrowBase arrowItem)) {
            return false;
        }

        int charge = this.getUseDuration(bow, shooter) - timeLeft;
        charge = EventHooks.onArrowLoose(bow, level, player, charge);
        if (charge < 0) {
            return false;
        }

        float power = calcOldPower(charge); // 旧式 (p²+2p)/3、cap1.0
        if (!(power < 0.1F)) {
            if (!level.isClientSide()) {
                fireArrow(level, player, bow, arrowStack, arrowItem, power, charge);
                bow.hurtAndBreak(1, shooter, shooter.getUsedItemHand());
            }
            level.playSound(null, player.getX(), player.getY(), player.getZ(),
                    SoundEvents.ARROW_SHOOT, SoundSource.PLAYERS, 1.0F,
                    1.0F / (level.getRandom().nextFloat() * 0.4F + 1.2F) + power * 0.5F);
            player.awardStat(Stats.ITEM_USED.get(this));
            return true;
        }
        return false;
    }

    private void fireArrow(Level level, Player player, ItemStack bow, ItemStack arrowStack,
            ArrowBase arrowItem, float power, int chargeFrame) {
        boolean noResource = player.getAbilities().instabuild
                || level(level, Enchantments.INFINITY, bow) > 0;
        float velocity = power * 2.0F;

        AbstractArrow arrow = createTypedArrow(level, player, bow, arrowStack, velocity);

        if (arrow instanceof BambooArrowEntity bambooArrow) {
            applyEnchantments(bambooArrow, bow);
        } else if (level instanceof ServerLevel serverLevel) {
            EnchantmentHelper.onProjectileSpawned(serverLevel, bow, arrow, broken -> {
            });
        }

        // 竹矢: barrage 設定
        if (arrow instanceof BambooArrowEntity bambooArrow) {
            int owned = countStack(player, arrowStack.getItem());
            int attackCount = BambooArrowItem.calcBarrage(
                    chargeFrame,
                    player.getAbilities().instabuild && player.getAbilities().flying,
                    owned);
            bambooArrow.setBarrage(Math.max(0, attackCount - 1), power); // 初弾含め attackCount 本
            if (power >= 1.0F) {
                arrow.setCritArrow(true);
            }
        } else if (arrow instanceof TorchArrowEntity) {
            // 松明矢: 10% 自然着火 (旧 world.rand.nextFloat() < 0.1)
            if (level.getRandom().nextFloat() < 0.1F) {
                arrow.igniteForSeconds(100);
            }
        }

        arrow.shootFromRotation(player, player.getXRot(), player.getYRot(), 0.0F,
                velocity, 1.0F);
        level.addFreshEntity(arrow);

        // 消費処理 (旧 isNoResources 分岐相当)
        if (!noResource) {
            consumeFromInventory(player, arrowStack.getItem(), 1);
        } else {
            arrow.pickup = AbstractArrow.Pickup.CREATIVE_ONLY;
        }
    }

    /**
     * 弓発射時の矢エンティティ生成。
     */
    private AbstractArrow createTypedArrow(Level level, Player player, ItemStack bow, ItemStack arrowStack, float velocity) {
        return ((ArrowBase) arrowStack.getItem()).createArrowForBow(level, player, velocity,
                arrowStack.getItem() instanceof BambooArrowItem ? null : bow);
    }

    /** 竹箭會連射，力量附魔每級只加 0.15；其他箭交給原版的附魔處理。 */
    private void applyEnchantments(BambooArrowEntity arrow, ItemStack bow) {
        Level level = arrow.level();
        arrow.setBaseDamage(arrow.getArrowDamage() + level(level, Enchantments.POWER, bow) * 0.15D);
        arrow.setPunch(level(level, Enchantments.PUNCH, bow));
        if (level(level, Enchantments.FLAME, bow) > 0) {
            arrow.igniteForSeconds(100.0F);
        }
    }

    private static int level(Level level, ResourceKey<Enchantment> key, ItemStack stack) {
        return level.registryAccess().lookupOrThrow(Registries.ENCHANTMENT).get(key)
                .map(e -> EnchantmentHelper.getItemEnchantmentLevel(e, stack)).orElse(0);
    }

    /** インベントリ全体から指定アイテム数を消費 */
    private void consumeFromInventory(Player player, Item item, int amount) {
        var inv = player.getInventory();
        for (int i = 0; i < inv.getContainerSize() && amount > 0; i++) {
            ItemStack s = inv.getItem(i);
            if (!s.isEmpty() && s.is(item)) {
                int take = Math.min(amount, s.getCount());
                s.shrink(take);
                amount -= take;
            }
        }
    }

    private static int countStack(Player player, Item item) {
        int total = 0;
        var inv = player.getInventory();
        for (int i = 0; i < inv.getContainerSize(); i++) {
            ItemStack s = inv.getItem(i);
            if (!s.isEmpty() && s.is(item)) {
                total += s.getCount();
            }
        }
        return total;
    }

    /** 旧 power 式 ((p²+2p)/3、cap1.0) — p=charge/10 */
    public static float calcOldPower(int chargeFrame) {
        float p = chargeFrame / 10.0F;
        float f = (p * p + p * 2.0F) / 3.0F;
        if (f > 1.0F) {
            f = 1.0F;
        }
        return f;
    }
}
