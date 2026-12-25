package ruby.bamboo.core.init;

import net.minecraft.core.registries.Registries;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.level.material.FluidState;
import net.neoforged.neoforge.fluids.BaseFlowingFluid;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;
import ruby.bamboo.BambooMod;
import ruby.bamboo.block.SpringColor;
import ruby.bamboo.block.SpringWaterBlock;

public final class SpringFluids {
    public static final DeferredRegister<Fluid> FLUIDS = DeferredRegister.create(Registries.FLUID, BambooMod.MOD_ID);

    public static final DeferredHolder<Fluid, SpringFluid> SPRING_WATER_SOURCE = FLUIDS.register("spring_water", SpringFluid::new);

    public static final class SpringFluid extends BaseFlowingFluid {
        /** 染過色。光影模組只看流體狀態，看不到方塊的顏色屬性，要靠這個才能給不同材質。 */
        public static final BooleanProperty DYED = BooleanProperty.create("dyed");

        private SpringFluid() {
            super(Fluid.Properties.of().soundEvent(SoundEvents.BUCKET_FILL).explosionResistance(100.0F), BambooBlocks.SPRING_WATER);
            this.registerDefaultState(this.defaultFluidState().setValue(DYED, false));
        }

        @Override
        protected void createFluidStateDefinition(StateDefinition.Builder<Fluid, FluidState> builder) {
            super.createFluidStateDefinition(builder);
            builder.add(DYED);
        }

        @Override
        protected BlockState createLegacyBlock(FluidState state) {
            BlockState block = super.createLegacyBlock(state);
            return state.getValue(DYED) ? block.setValue(SpringWaterBlock.COLOR, SpringColor.WHITE) : block;
        }
    }

    private SpringFluids() {
    }
}
