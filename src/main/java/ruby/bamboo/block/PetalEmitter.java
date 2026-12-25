package ruby.bamboo.block;

import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.SimpleParticleType;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.Level;
import ruby.bamboo.client.particle.PetalWind;

public final class PetalEmitter {
    private PetalEmitter() {
    }

    public static void emitPetals(Level level, BlockPos pos, RandomSource rand,
            SimpleParticleType type, int rgb, int chance) {
        if (!level.isClientSide() || !level.isEmptyBlock(pos.below())) {
            return;
        }
        int effective = PetalWind.isGusting() ? Math.max(8, chance / 5) : chance;
        if (rand.nextInt(Math.max(1, effective)) != 0) {
            return;
        }
        double r = ((rgb >> 16) & 0xFF) / 255.0D;
        double g = ((rgb >> 8) & 0xFF) / 255.0D;
        double b = (rgb & 0xFF) / 255.0D;
        double x = pos.getX() + rand.nextDouble();
        double y = pos.getY() - 0.05D;
        double z = pos.getZ() + rand.nextDouble();
        level.addParticle(type, x, y, z, r, g, b);
    }
}
