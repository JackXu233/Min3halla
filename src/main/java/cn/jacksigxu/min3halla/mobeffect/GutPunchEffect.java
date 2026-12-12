package cn.jacksigxu.min3halla.mobeffect;

import cn.jacksigxu.min3halla.MHMod;
import cn.jacksigxu.min3halla.init.MHEffects;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraftforge.event.entity.living.LivingDamageEvent;
import net.minecraftforge.event.entity.living.MobEffectEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid = MHMod.MOD_ID)
public class GutPunchEffect extends MobEffect {
    public GutPunchEffect() {
        super(MobEffectCategory.BENEFICIAL, 0xFF914C);
    }

    @SubscribeEvent
    public static void onEffectAdded(MobEffectEvent.Added event) {
        var entity = event.getEntity();
        if (entity.level().isClientSide || event.getOldEffectInstance() != null
                || event.getEffectInstance().getEffect() != MHEffects.GUT_PUNCH.get()) return;

        var facing = entity.getViewVector(1.0F);
        entity.knockback(0.65, facing.x, facing.z);
        entity.hurtMarked = true;
    }

    @SubscribeEvent
    public static void onMeleeDamage(LivingDamageEvent event) {
        var target = event.getEntity();
        var source = event.getSource();
        if (target.level().isClientSide || event.getAmount() <= 0) return;
        if (!source.is(DamageTypes.PLAYER_ATTACK) && !source.is(DamageTypes.MOB_ATTACK)
                && !source.is(DamageTypes.MOB_ATTACK_NO_AGGRO)) return;
        if (!(source.getDirectEntity() instanceof LivingEntity attacker) || !attacker.hasEffect(MHEffects.GUT_PUNCH.get())) return;

        target.knockback(1.2, attacker.getX() - target.getX(), attacker.getZ() - target.getZ());
        target.hurtMarked = true;
        target.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 60, 1), attacker);
        target.addEffect(new MobEffectInstance(MobEffects.WEAKNESS, 60), attacker);
    }
}
