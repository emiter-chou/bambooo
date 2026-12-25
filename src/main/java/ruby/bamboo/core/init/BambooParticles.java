package ruby.bamboo.core.init;

import net.minecraft.core.particles.ParticleType;
import net.minecraft.core.particles.SimpleParticleType;
import net.minecraft.core.registries.Registries;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;
import ruby.bamboo.BambooMod;

public final class BambooParticles {
    public static final DeferredRegister<ParticleType<?>> PARTICLES =
            DeferredRegister.create(Registries.PARTICLE_TYPE, BambooMod.MOD_ID);

    public static final DeferredHolder<ParticleType<?>, SimpleParticleType> PETAL_1 =
            PARTICLES.register("petal_1", () -> new SimpleParticleType(false));

    public static final DeferredHolder<ParticleType<?>, SimpleParticleType> PETAL_2 =
            PARTICLES.register("petal_2", () -> new SimpleParticleType(false));

    public static final DeferredHolder<ParticleType<?>, SimpleParticleType> PETAL_3 =
            PARTICLES.register("petal_3", () -> new SimpleParticleType(false));

    private BambooParticles() {
    }
}
