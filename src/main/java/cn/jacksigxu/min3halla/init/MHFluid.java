package cn.jacksigxu.min3halla.init;

import cn.jacksigxu.min3halla.MHMod;
import cn.jacksigxu.min3halla.fluid.AdelhydeFluid;
import cn.jacksigxu.min3halla.fluid.AdelhydeFluidType;
import net.minecraft.world.level.material.FlowingFluid;
import net.minecraft.world.level.material.Fluid;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fluids.FluidType;
import net.minecraftforge.fluids.ForgeFlowingFluid;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

public class MHFluid {
    public static final DeferredRegister<Fluid> FLUIDS = DeferredRegister.create(ForgeRegistries.FLUIDS, MHMod.MOD_ID);

    public static final RegistryObject<FlowingFluid> ADELHYDE_FLUID = FLUIDS.register("adelhyde_fluid", AdelhydeFluid.Source::new);
    public static final RegistryObject<FlowingFluid> FLOWING_ADELHYDE_FLUID = FLUIDS.register("flowing_adelhyde_fluid", AdelhydeFluid.Flowing::new);

    public static final DeferredRegister<FluidType> FLUID_TYPES = DeferredRegister.create(ForgeRegistries.Keys.FLUID_TYPES, MHMod.MOD_ID);

    public static final RegistryObject<FluidType> ADELHYDE_FLUID_TYPE = FLUID_TYPES.register("adelhyde_fluid", AdelhydeFluidType::new  );

    public static void register(IEventBus modEventBus) {
        FLUIDS.register(modEventBus);
        FLUID_TYPES.register(modEventBus);
    }
}
