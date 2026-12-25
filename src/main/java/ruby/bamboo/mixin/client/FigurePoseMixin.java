package ruby.bamboo.mixin.client;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.minecraft.client.model.Model;
import net.minecraft.client.renderer.feature.ModelFeatureRenderer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import ruby.bamboo.client.FigurePose;

/** 公仔的關節角度在模型動畫算完之後才疊上去；裝備等附加模型也走同一條路。 */
@Mixin(ModelFeatureRenderer.class)
public abstract class FigurePoseMixin {
    @WrapOperation(method = "prepareModel", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/model/Model;setupAnim(Ljava/lang/Object;)V"))
    private void bamboomod$applyFigurePose(Model<?> model, Object state, Operation<Void> original) {
        original.call(model, state);
        FigurePose.applyFrom(model, state);
    }
}
