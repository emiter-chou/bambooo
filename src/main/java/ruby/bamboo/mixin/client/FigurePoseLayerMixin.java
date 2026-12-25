package ruby.bamboo.mixin.client;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.client.renderer.entity.state.EntityRenderState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import ruby.bamboo.client.FigurePose;

/** 手上的物品依手臂位置擺放，所以排附加圖層之前也要先套好姿勢。 */
@Mixin(LivingEntityRenderer.class)
public abstract class FigurePoseLayerMixin {
    @WrapOperation(method = "submit(Lnet/minecraft/client/renderer/entity/state/LivingEntityRenderState;Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/SubmitNodeCollector;Lnet/minecraft/client/renderer/state/level/CameraRenderState;)V",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/client/model/EntityModel;setupAnim(Ljava/lang/Object;)V"))
    private void bamboomod$applyFigurePose(EntityModel<?> model, Object state, Operation<Void> original) {
        original.call(model, state);
        FigurePose.applyFrom(model, state);
    }
}
