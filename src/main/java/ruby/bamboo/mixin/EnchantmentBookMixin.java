package ruby.bamboo.mixin;

import java.util.List;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.item.enchantment.EnchantmentInstance;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import ruby.bamboo.BambooMod;

/** 手環附魔不會出現在書上。 */
@Mixin(EnchantmentHelper.class)
public abstract class EnchantmentBookMixin {
    @Inject(method = "getAvailableEnchantmentResults", at = @At("RETURN"))
    private static void bamboomod$notOnBooks(CallbackInfoReturnable<List<EnchantmentInstance>> cir, @com.llamalad7.mixinextras.sugar.Local(argsOnly = true) ItemStack stack) {
        if (stack.is(Items.BOOK)) {
            cir.getReturnValue().removeIf(e -> e.enchantment().unwrapKey()
                    .filter(key -> key.identifier().getNamespace().equals(BambooMod.MOD_ID)).isPresent());
        }
    }
}
