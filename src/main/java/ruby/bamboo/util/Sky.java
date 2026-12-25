package ruby.bamboo.util;

import net.minecraft.world.attribute.EnvironmentAttributes;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

/** 月相與時刻。 */
public final class Sky {
    private Sky() {
    }

    /** 0 是滿月，4 是新月。 */
    public static int moonPhase(Level level) {
        return level.environmentAttributes().getValue(EnvironmentAttributes.MOON_PHASE, Vec3.ZERO).index();
    }

    public static long dayTime(Level level) {
        return level.getDefaultClockTime();
    }
}
