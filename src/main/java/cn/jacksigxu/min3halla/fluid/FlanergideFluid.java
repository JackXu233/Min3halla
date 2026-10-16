package cn.jacksigxu.min3halla.fluid;

import cn.jacksigxu.min3halla.init.MHBlocks;
import cn.jacksigxu.min3halla.init.MHFluid;
import cn.jacksigxu.min3halla.init.MHItems;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.level.material.FluidState;
import net.minecraftforge.fluids.ForgeFlowingFluid;

public abstract class FlanergideFluid extends ForgeFlowingFluid {

    public static final ForgeFlowingFluid.Properties PROPERTIES = new ForgeFlowingFluid.Properties(MHFluid.FLANERGIDE_FLUID_TYPE, MHFluid.FLANERGIDE_FLUID, MHFluid.FLOWING_FLANERGIDE_FLUID).explosionResistance(100.0f).block(MHBlocks.FLANERGIDE_FLUID_BLOCK).bucket(MHItems.FLANERGIDE_BUCKET);

    public FlanergideFluid() { super(PROPERTIES); }

    public static class Source extends FlanergideFluid {

        public int getAmount(FluidState state) { return 8; }

        public boolean isSource(FluidState state) { return true; }
    }

    public static class Flowing extends FlanergideFluid {

        protected void createFluidStateDefinition(StateDefinition.Builder<Fluid, FluidState> builder) {
            super.createFluidStateDefinition(builder);
            builder.add(LEVEL);
        }

        public int getAmount(FluidState state) { return state.getValue(LEVEL); }

        public boolean isSource(FluidState state) { return false; }
    }
}
