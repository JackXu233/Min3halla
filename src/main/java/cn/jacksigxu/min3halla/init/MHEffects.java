package cn.jacksigxu.min3halla.init;

import cn.jacksigxu.min3halla.MHMod;
import cn.jacksigxu.min3halla.mobeffect.*;
import net.minecraft.world.effect.MobEffect;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

public class MHEffects {
    public static final DeferredRegister<MobEffect> EFFECTS = DeferredRegister.create(ForgeRegistries.MOB_EFFECTS, MHMod.MOD_ID);

    public static final RegistryObject<SoberingEffect> SOBERING = EFFECTS.register("sobering", SoberingEffect::new);
    public static final RegistryObject<HangoverEffect> HANGOVER = EFFECTS.register("hangover", HangoverEffect::new);
    public static final RegistryObject<GutPunchEffect> GUT_PUNCH = EFFECTS.register("gut_punch", GutPunchEffect::new);
    public static final RegistryObject<DrunkEffect> DRUNK = EFFECTS.register("drunk", DrunkEffect::new);
    public static final RegistryObject<SugarRushEffect> SUGAR_RUSH = EFFECTS.register("sugar_rush", SugarRushEffect::new);
    public static final RegistryObject<SweetDreamEffect> SWEET_DREAM = EFFECTS.register("sweet_dream", SweetDreamEffect::new);
    public static final RegistryObject<DynamicProgrammingEffect> DYNAMIC_PROGRAMMING = EFFECTS.register("dynamic_programming", DynamicProgrammingEffect::new);
}
