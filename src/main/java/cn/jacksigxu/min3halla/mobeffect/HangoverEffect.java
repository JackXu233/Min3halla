package cn.jacksigxu.min3halla.mobeffect;

import cn.jacksigxu.min3halla.MHMod;
import cn.jacksigxu.min3halla.init.MHEffects;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraftforge.event.entity.living.MobEffectEvent;
import net.minecraftforge.eventbus.api.Event;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid = MHMod.MOD_ID)
public class HangoverEffect extends MobEffect {
    public HangoverEffect() {
        super(MobEffectCategory.NEUTRAL, 0xB283EF);
    }

    @SubscribeEvent
    public static void preventSobering(MobEffectEvent.Applicable event) {
        if (event.getEffectInstance().getEffect() == MHEffects.SOBERING.get()
                && event.getEntity().hasEffect(MHEffects.HANGOVER.get())) {
            event.setResult(Event.Result.DENY);
        }
    }
}
