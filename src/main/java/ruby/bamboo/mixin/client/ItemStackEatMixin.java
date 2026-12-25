package ruby.bamboo.mixin.client;

import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ItemUseAnimation;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import ruby.bamboo.client.TransformEatClientHandler;

/** 變身後吃花、草、金屬等非食物時，顯示進食動作。 */
@Mixin(ItemStack.class)
public abstract class ItemStackEatMixin {
    @Inject(method = "getUseAnimation", at = @At("HEAD"), cancellable = true)
    private void bamboomod$transformEatAnimation(CallbackInfoReturnable<ItemUseAnimation> cir) {
        if (TransformEatClientHandler.shouldForceEatAnimation((ItemStack) (Object) this)) {
            cir.setReturnValue(ItemUseAnimation.EAT);
        }
    }
}
