package ruby.bamboo.mixin;

import net.minecraft.world.entity.npc.villager.Villager;
import net.minecraft.world.entity.npc.villager.VillagerData;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import ruby.bamboo.handler.MaidClothesHandler;

/**
 * 遊民與魚收藏家就職時自動穿上女僕裝。
 * NeoForge 沒有職業變更事件；讀檔時也會經過這裡，所以既有的村民載入後一樣會穿上。
 */
@Mixin(Villager.class)
public abstract class VillagerMaidMixin {
    @Inject(method = "setVillagerData", at = @At("TAIL"))
    private void bamboomod$wearMaidClothes(VillagerData data, CallbackInfo ci) {
        MaidClothesHandler.wearOnJob((Villager) (Object) this, data);
    }
}
