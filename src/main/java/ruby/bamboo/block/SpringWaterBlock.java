package ruby.bamboo.block;

import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.util.RandomSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.InsideBlockEffectApplier;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.LiquidBlock;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.FlowingFluid;

public class SpringWaterBlock extends LiquidBlock {
    public SpringWaterBlock(FlowingFluid fluid, BlockBehaviour.Properties props) {
        super(fluid, props);
    }

    @Override
    protected void entityInside(BlockState state, Level level, BlockPos pos, Entity entity, InsideBlockEffectApplier applier, boolean intersects) {
        super.entityInside(state, level, pos, entity, applier, intersects);
        if (!level.isClientSide() && entity instanceof LivingEntity living && (level.getGameTime() % 60L) == 0L) {
            living.addEffect(new MobEffectInstance(MobEffects.REGENERATION, 100, 0, true, false));
        }
    }

    @Override
    public void animateTick(BlockState state, Level level, BlockPos pos, RandomSource rand) {
        if (rand.nextInt(8) == 0) {
            double x = pos.getX() + rand.nextDouble();
            double y = pos.getY() + 0.9D;
            double z = pos.getZ() + rand.nextDouble();
            level.addParticle(ParticleTypes.CAMPFIRE_COSY_SMOKE, x, y, z, 0.0D, 0.02D, 0.0D);
        }
    }
}
