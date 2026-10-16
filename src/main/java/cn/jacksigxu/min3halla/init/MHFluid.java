package cn.jacksigxu.min3halla.init;

import cn.jacksigxu.min3halla.MHMod;
import cn.jacksigxu.min3halla.fluid.AdelhydeFluid;
import cn.jacksigxu.min3halla.fluid.AdelhydeFluidType;
import cn.jacksigxu.min3halla.fluid.BronsonExtractFluid;
import cn.jacksigxu.min3halla.fluid.BronsonExtractFluidType;
import cn.jacksigxu.min3halla.fluid.FlanergideFluid;
import cn.jacksigxu.min3halla.fluid.FlanergideFluidType;
import cn.jacksigxu.min3halla.fluid.GlitchLiquidFluid;
import cn.jacksigxu.min3halla.fluid.GlitchLiquidFluidType;
import cn.jacksigxu.min3halla.fluid.HyperAcidXFluid;
import cn.jacksigxu.min3halla.fluid.HyperAcidXFluidType;
import cn.jacksigxu.min3halla.fluid.KarmotrineFluid;
import cn.jacksigxu.min3halla.fluid.KarmotrineFluidType;
import cn.jacksigxu.min3halla.fluid.PowderedDeltaFluid;
import cn.jacksigxu.min3halla.fluid.PowderedDeltaFluidType;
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
    public static final RegistryObject<FlowingFluid> BRONSON_EXTRACT_FLUID = FLUIDS.register("bronson_extract_fluid", BronsonExtractFluid.Source::new);
    public static final RegistryObject<FlowingFluid> FLOWING_BRONSON_EXTRACT_FLUID = FLUIDS.register("flowing_bronson_extract_fluid", BronsonExtractFluid.Flowing::new);
    public static final RegistryObject<FlowingFluid> POWDERED_DELTA_FLUID = FLUIDS.register("powdered_delta_fluid", PowderedDeltaFluid.Source::new);
    public static final RegistryObject<FlowingFluid> FLOWING_POWDERED_DELTA_FLUID = FLUIDS.register("flowing_powdered_delta_fluid", PowderedDeltaFluid.Flowing::new);
    public static final RegistryObject<FlowingFluid> FLANERGIDE_FLUID = FLUIDS.register("flanergide_fluid", FlanergideFluid.Source::new);
    public static final RegistryObject<FlowingFluid> FLOWING_FLANERGIDE_FLUID = FLUIDS.register("flowing_flanergide_fluid", FlanergideFluid.Flowing::new);
    public static final RegistryObject<FlowingFluid> KARMOTRINE_FLUID = FLUIDS.register("karmotrine_fluid", KarmotrineFluid.Source::new);
    public static final RegistryObject<FlowingFluid> FLOWING_KARMOTRINE_FLUID = FLUIDS.register("flowing_karmotrine_fluid", KarmotrineFluid.Flowing::new);
    public static final RegistryObject<FlowingFluid> HYPER_ACID_X_FLUID = FLUIDS.register("hyper_acid_x_fluid", HyperAcidXFluid.Source::new);
    public static final RegistryObject<FlowingFluid> FLOWING_HYPER_ACID_X_FLUID = FLUIDS.register("flowing_hyper_acid_x_fluid", HyperAcidXFluid.Flowing::new);
    public static final RegistryObject<FlowingFluid> GLITCH_LIQUID_FLUID = FLUIDS.register("glitch_liquid_fluid", GlitchLiquidFluid.Source::new);
    public static final RegistryObject<FlowingFluid> FLOWING_GLITCH_LIQUID_FLUID = FLUIDS.register("flowing_glitch_liquid_fluid", GlitchLiquidFluid.Flowing::new);

    public static final DeferredRegister<FluidType> FLUID_TYPES = DeferredRegister.create(ForgeRegistries.Keys.FLUID_TYPES, MHMod.MOD_ID);

    public static final RegistryObject<FluidType> ADELHYDE_FLUID_TYPE = FLUID_TYPES.register("adelhyde_fluid", AdelhydeFluidType::new  );
    public static final RegistryObject<FluidType> BRONSON_EXTRACT_FLUID_TYPE = FLUID_TYPES.register("bronson_extract_fluid", BronsonExtractFluidType::new);
    public static final RegistryObject<FluidType> POWDERED_DELTA_FLUID_TYPE = FLUID_TYPES.register("powdered_delta_fluid", PowderedDeltaFluidType::new);
    public static final RegistryObject<FluidType> FLANERGIDE_FLUID_TYPE = FLUID_TYPES.register("flanergide_fluid", FlanergideFluidType::new);
    public static final RegistryObject<FluidType> KARMOTRINE_FLUID_TYPE = FLUID_TYPES.register("karmotrine_fluid", KarmotrineFluidType::new);
    public static final RegistryObject<FluidType> HYPER_ACID_X_FLUID_TYPE = FLUID_TYPES.register("hyper_acid_x_fluid", HyperAcidXFluidType::new);
    public static final RegistryObject<FluidType> GLITCH_LIQUID_FLUID_TYPE = FLUID_TYPES.register("glitch_liquid_fluid", GlitchLiquidFluidType::new);

    public static void register(IEventBus modEventBus) {
        FLUIDS.register(modEventBus);
        FLUID_TYPES.register(modEventBus);
    }
}
