package ruby.bamboo.item;

import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.level.Level;
import ruby.bamboo.BambooMod;
import ruby.bamboo.core.init.BambooItems;
import ruby.bamboo.entity.ShurikenEntity;

public class NinjaBraceletItem extends Item {
    public NinjaBraceletItem(Item.Properties properties) {
        super(properties.durability(384));
    }

    private static int enchLevel(Level level, ItemStack stack, String id) {
        var reg = level.registryAccess().lookup(Registries.ENCHANTMENT);
        if (reg.isEmpty()) {
            return 0;
        }
        ResourceKey<Enchantment> key = ResourceKey.create(Registries.ENCHANTMENT, Identifier.fromNamespaceAndPath(BambooMod.MOD_ID, id));
        return reg.get().get(key).map(h -> EnchantmentHelper.getItemEnchantmentLevel(h, stack)).orElse(0);
    }

    @Override
    public InteractionResult use(Level level, Player player, InteractionHand hand) {
        ItemStack bracelet = player.getItemInHand(hand);
        ItemStack ammo = ItemStack.EMPTY;
        float dmg = 2.0F;
        for (int i = 0; i < player.getInventory().getContainerSize(); i++) {
            ItemStack s = player.getInventory().getItem(i);
            if (s.getItem() instanceof ShurikenItem shuriken) {
                ammo = s;
                dmg = shuriken.getDamage();
                break;
            }
        }
        int infinity = enchLevel(level, bracelet, "infinity_throw");
        if (ammo.isEmpty() && infinity == 0 && !player.getAbilities().instabuild) {
            return InteractionResult.FAIL;
        }
        int power = enchLevel(level, bracelet, "power_throw");
        int quick = enchLevel(level, bracelet, "quick_throw");
        int flame = enchLevel(level, bracelet, "flame_throw");
        int poison = enchLevel(level, bracelet, "poison_throw");
        int crit = enchLevel(level, bracelet, "critical_throw");
        int pickpocket = enchLevel(level, bracelet, "pickpocket");
        int count = enchLevel(level, bracelet, "triple_throw") > 0 ? 3
                : (enchLevel(level, bracelet, "double_throw") > 0 ? 2 : 1);
        float finalDmg = dmg + power * 1.0F;

        level.playSound(null, player.getX(), player.getY(), player.getZ(),
                SoundEvents.SNOWBALL_THROW, SoundSource.PLAYERS, 0.6F, 1.6F);
        if (!level.isClientSide()) {
            ItemStack visual = ammo.isEmpty() ? new ItemStack(BambooItems.SHURIKEN_IRON.get()) : ammo;
            for (int i = 0; i < count; i++) {
                float yawOff = count == 1 ? 0.0F : (i - (count - 1) * 0.5F) * 8.0F;
                ShurikenEntity entity = new ShurikenEntity(level, player, visual, finalDmg);
                entity.setEnchantLevels(poison, crit, pickpocket);
                entity.shootFromRotation(player, player.getXRot(), player.getYRot() + yawOff, 0.0F, 2.2F, 0.8F);
                if (flame > 0) {
                    entity.igniteForSeconds(5);
                }
                level.addFreshEntity(entity);
            }
            if (!player.getAbilities().instabuild) {
                if (infinity == 0 && !ammo.isEmpty()) {
                    ammo.shrink(1);
                }
                bracelet.hurtAndBreak(1, player, hand.asEquipmentSlot());
            }
        }
        int cooldown = Math.max(4, 20 - quick * 3);
        player.getCooldowns().addCooldown(bracelet, cooldown);
        return InteractionResult.SUCCESS;
    }
}
