package ruby.bamboo.block.entity;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import ruby.bamboo.core.init.BambooBlockEntities;

public class GachaBlockEntity extends BlockEntity {
    public float handleAngle;
    public float prevHandleAngle;
    private int spinTicks;

    public GachaBlockEntity(BlockPos pos, BlockState state) {
        super(BambooBlockEntities.GACHA_BE.get(), pos, state);
    }

    public void triggerSpin() {
        this.spinTicks = 20;
    }

    public static void tick(Level level, BlockPos pos, BlockState state, GachaBlockEntity be) {
        if (level.isClientSide() && be.spinTicks > 0) {
            be.prevHandleAngle = be.handleAngle;
            be.handleAngle += 18.0F;
            be.spinTicks--;
        } else {
            be.prevHandleAngle = be.handleAngle;
        }
    }
}
