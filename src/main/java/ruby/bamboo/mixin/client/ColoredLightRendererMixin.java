package ruby.bamboo.mixin.client;

import com.mojang.blaze3d.vertex.QuadInstance;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.minecraft.client.renderer.block.BlockAndTintGetter;
import net.minecraft.client.renderer.block.BlockQuadOutput;
import net.minecraft.client.renderer.block.ModelBlockRenderer;
import net.minecraft.client.renderer.block.dispatch.BlockStateModel;
import net.minecraft.core.BlockPos;
import net.minecraft.util.ARGB;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import ruby.bamboo.client.ColoredLights;

/** 建立地形網格時，把方塊顏色乘上附近彩色燈的顏色。 */
@Mixin(ModelBlockRenderer.class)
public abstract class ColoredLightRendererMixin {
    @Unique
    private int bamboomod$tint = -1;

    @Inject(method = "tesselateBlock", at = @At("HEAD"))
    private void bamboomod$findTint(BlockQuadOutput output, float x, float y, float z, BlockAndTintGetter level, BlockPos pos,
            BlockState state, BlockStateModel model, long seed, CallbackInfo ci) {
        this.bamboomod$tint = ColoredLights.tint(pos);
    }

    @WrapOperation(method = "putQuadWithTint", at = @At(value = "INVOKE",
            target = "Lcom/mojang/blaze3d/vertex/QuadInstance;setColor(I)V"))
    private void bamboomod$applyTint(QuadInstance quad, int color, Operation<Void> original) {
        original.call(quad, this.bamboomod$tint == -1 ? color : ARGB.multiply(color, this.bamboomod$tint));
    }
}
