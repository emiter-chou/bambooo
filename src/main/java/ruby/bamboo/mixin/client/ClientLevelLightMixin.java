package ruby.bamboo.mixin.client;

import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import ruby.bamboo.client.ColoredLights;

@Mixin(ClientLevel.class)
public abstract class ClientLevelLightMixin {
    @Inject(method = "setBlocksDirty", at = @At("TAIL"))
    private void bamboomod$coloredLight(BlockPos pos, BlockState oldState, BlockState newState, CallbackInfo ci) {
        ColoredLights.onBlockChanged((ClientLevel) (Object) this, pos, oldState, newState);
    }
}
