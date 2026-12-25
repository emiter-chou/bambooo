package ruby.bamboo.block.entity;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.DoorHingeSide;
import net.minecraft.world.level.block.state.properties.DoubleBlockHalf;
import ruby.bamboo.block.SlideDoorBlock;
import ruby.bamboo.core.init.BambooBlockEntities;

public class SlideDoorBlockEntity extends BlockEntity {
    public float posX;
    public float posZ;
    public float prevPosX;
    public float prevPosZ;

    public SlideDoorBlockEntity(BlockPos pos, BlockState state) {
        super(BambooBlockEntities.SLIDE_DOOR_BE.get(), pos, state);
    }

    public static <T extends BlockEntity> void tick(Level level, BlockPos pos, BlockState state, T be) {
        if (be instanceof SlideDoorBlockEntity slide) {
            slide.tick(level, pos, state);
        }
    }

    private void tick(Level level, BlockPos pos, BlockState state) {
        if (!state.hasProperty(SlideDoorBlock.HALF) || !state.hasProperty(SlideDoorBlock.FACING)) {
            return;
        }
        if (state.getValue(SlideDoorBlock.HALF) == DoubleBlockHalf.UPPER) {
            BlockEntity below = level.getBlockEntity(pos.below());
            if (below instanceof SlideDoorBlockEntity belowSlide) {
                this.prevPosX = belowSlide.prevPosX;
                this.prevPosZ = belowSlide.prevPosZ;
                this.posX = belowSlide.posX;
                this.posZ = belowSlide.posZ;
                return;
            }
        }
        this.prevPosX = this.posX;
        this.prevPosZ = this.posZ;

        Direction dir = state.getValue(SlideDoorBlock.FACING).getCounterClockWise();
        if (state.getValue(SlideDoorBlock.HINGE) == DoorHingeSide.RIGHT) {
            dir = dir.getOpposite();
        }
        boolean isOpen = state.getValue(SlideDoorBlock.OPEN);
        if (isOpen) {
            this.posX = dir.getStepX();
            this.posZ = dir.getStepZ();
            if ((this.prevPosX != this.posX || this.prevPosZ != this.posZ) && !level.isClientSide() && !state.getValue(SlideDoorBlock.MOVED)) {
                level.setBlock(pos, state.setValue(SlideDoorBlock.MOVED, true), 2);
                BlockPos upperPos = pos.above();
                BlockState upperState = level.getBlockState(upperPos);
                if (upperState.is(state.getBlock()) && !upperState.getValue(SlideDoorBlock.MOVED)) {
                    level.setBlock(upperPos, upperState.setValue(SlideDoorBlock.MOVED, true), 2);
                }
            }
        } else {
            this.posX = 0.0F;
            this.posZ = 0.0F;
            if (this.prevPosX == 0.0F && this.prevPosZ == 0.0F && !level.isClientSide() && state.getValue(SlideDoorBlock.MOVED)) {
                level.setBlock(pos, state.setValue(SlideDoorBlock.MOVED, false), 2);
                BlockPos upperPos = pos.above();
                BlockState upperState = level.getBlockState(upperPos);
                if (upperState.is(state.getBlock()) && upperState.getValue(SlideDoorBlock.MOVED)) {
                    level.setBlock(upperPos, upperState.setValue(SlideDoorBlock.MOVED, false), 2);
                }
            }
        }
    }
}
