package ruby.bamboo.mixin;

import net.minecraft.ChatFormatting;
import net.minecraft.core.Holder;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.world.item.enchantment.Enchantment;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import ruby.bamboo.BambooMod;

/** 本模組的附魔到滿級時改用「EX」名稱，超過上限再加上星號。 */
@Mixin(Enchantment.class)
public abstract class EnchantmentNameMixin {
    @Inject(method = "getFullname", at = @At("HEAD"), cancellable = true)
    private static void bamboomod$exName(Holder<Enchantment> enchantment, int level, CallbackInfoReturnable<Component> cir) {
        enchantment.unwrapKey().filter(key -> key.identifier().getNamespace().equals(BambooMod.MOD_ID)).ifPresent(key -> {
            int max = enchantment.value().getMaxLevel();
            if (level >= max) {
                MutableComponent name = Component.translatable("enchantment.bamboomod." + key.identifier().getPath() + "_ex")
                        .withStyle(ChatFormatting.GRAY);
                cir.setReturnValue(level > max ? name.append("★") : name);
            }
        });
    }
}
