package cn.jacksigxu.min3halla.fluid;

import cn.jacksigxu.min3halla.init.MHBlocks;
import cn.jacksigxu.min3halla.init.MHFluid;
import cn.jacksigxu.min3halla.init.MHItems;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.level.material.FluidState;
import net.minecraftforge.fluids.ForgeFlowingFluid;

public abstract class GlitchLiquidFluid extends ForgeFlowingFluid {

    public static final ForgeFlowingFluid.Properties PROPERTIES = new ForgeFlowingFluid.Properties(MHFluid.GLITCH_LIQUID_FLUID_TYPE, MHFluid.GLITCH_LIQUID_FLUID, MHFluid.FLOWING_GLITCH_LIQUID_FLUID).explosionResistance(100.0f).block(MHBlocks.GLITCH_LIQUID_FLUID_BLOCK).bucket(MHItems.GLITCH_LIQUID_BUCKET);

    public GlitchLiquidFluid() { super(PROPERTIES); }

    public static class Source extends GlitchLiquidFluid {

        public int getAmount(FluidState state) { return 8; }

        public boolean isSource(FluidState state) { return true; }
    }

    public static class Flowing extends GlitchLiquidFluid {

        protected void createFluidStateDefinition(StateDefinition.Builder<Fluid, FluidState> builder) {
            super.createFluidStateDefinition(builder);
            builder.add(LEVEL);
        }

        public int getAmount(FluidState state) { return state.getValue(LEVEL); }

        public boolean isSource(FluidState state) { return false; }
    }
}
