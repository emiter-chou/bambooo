package ruby.bamboo.core.init;

import net.minecraft.core.registries.Registries;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.level.material.Fluid;
import net.neoforged.neoforge.fluids.BaseFlowingFluid;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;
import ruby.bamboo.BambooMod;

public final class SpringFluids {
    public static final DeferredRegister<Fluid> FLUIDS = DeferredRegister.create(Registries.FLUID, BambooMod.MOD_ID);

    public static final DeferredHolder<Fluid, BaseFlowingFluid> SPRING_WATER_SOURCE = FLUIDS.register(
            "spring_water",
            () -> new BaseFlowingFluid(
                    Fluid.Properties.of()
                            .soundEvent(SoundEvents.BUCKET_FILL)
                            .explosionResistance(100.0F),
                    BambooBlocks.SPRING_WATER));

    private SpringFluids() {
    }
}
