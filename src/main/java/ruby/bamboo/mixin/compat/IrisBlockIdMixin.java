package ruby.bamboo.mixin.compat;

import it.unimi.dsi.fastutil.objects.Object2IntMap;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import ruby.bamboo.compat.iris.SpringShaderMaterial;

/** Iris 的內部類別，沒有公開 API；找不到時略過，溫泉水只是沒有水的材質。 */
@Pseudo
@Mixin(targets = "net.irisshaders.iris.shaderpack.materialmap.BlockMaterialMapping", remap = false)
public abstract class IrisBlockIdMixin {
    @Inject(method = "createBlockStateIdMap", at = @At("RETURN"), require = 0, remap = false)
    private static void bamboomod$addSpringWater(CallbackInfoReturnable<Object2IntMap<BlockState>> cir) {
        SpringShaderMaterial.onTableCreated(cir.getReturnValue());
    }
}
