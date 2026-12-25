package ruby.bamboo.block.entity;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.tags.FluidTags;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import ruby.bamboo.block.MillBlock;
import ruby.bamboo.core.init.BambooBlockEntities;

public class MillBlockEntity extends BlockEntity {
    public float roll;
    public float prevRoll;

    private static float windSpeed = 1.0F;
    private static float windTarget = 1.0F;
    private static int windTimer = 0;
    private static long lastWindUpdate = -1L;

    public MillBlockEntity(BlockPos pos, BlockState state) {
        super(BambooBlockEntities.MILL_BE.get(), pos, state);
    }

    public static <T extends BlockEntity> void tick(Level level, BlockPos pos, BlockState state, T be) {
        if (be instanceof MillBlockEntity mill) {
            mill.clientTick(level, state);
        }
    }

    private void clientTick(Level level, BlockState state) {
        prevRoll = roll;
        if (!(state.getBlock() instanceof MillBlock mill)) {
            return;
        }
        float dir = state.getValue(MillBlock.REVERSED) ? -1.0F : 1.0F;
        if (mill.getType().waterwheel) {
            if (isInWater(level, worldPosition)) {
                roll += 1.0F * dir;
            }
        } else {
            updateWind(level);
            roll += windSpeed * dir;
        }
        if (roll >= 360.0F) {
            roll -= 360.0F;
        } else if (roll < 0.0F) {
            roll += 360.0F;
        }
    }

    private static void updateWind(Level level) {
        long time = level.getGameTime();
        if (time == lastWindUpdate) {
            return;
        }
        lastWindUpdate = time;
        if (--windTimer <= 0) {
            windTarget = 0.5F + level.getRandom().nextFloat() * 2.5F;
            windTimer = 100 + level.getRandom().nextInt(100);
        }
        windSpeed += (windTarget - windSpeed) * 0.02F;
    }

    public static boolean isInWater(Level level, BlockPos pos) {
        if (level.getFluidState(pos).is(FluidTags.WATER) || level.getFluidState(pos.below()).is(FluidTags.WATER)) {
            return true;
        }
        for (Direction dir : Direction.Plane.HORIZONTAL) {
            BlockPos side = pos.relative(dir);
            if (level.getFluidState(side).is(FluidTags.WATER) || level.getFluidState(side.below()).is(FluidTags.WATER)) {
                return true;
            }
        }
        return false;
    }
}
