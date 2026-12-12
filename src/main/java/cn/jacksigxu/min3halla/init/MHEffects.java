package cn.jacksigxu.min3halla.init;

import cn.jacksigxu.min3halla.MHMod;
import cn.jacksigxu.min3halla.mobeffect.DrunkEffect;
import cn.jacksigxu.min3halla.mobeffect.GutPunchEffect;
import cn.jacksigxu.min3halla.mobeffect.HangoverEffect;
import cn.jacksigxu.min3halla.mobeffect.SoberingEffect;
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
}
