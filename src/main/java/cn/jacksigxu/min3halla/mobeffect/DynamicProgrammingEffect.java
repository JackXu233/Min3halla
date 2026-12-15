package cn.jacksigxu.min3halla.mobeffect;

import cn.jacksigxu.min3halla.MHMod;
import cn.jacksigxu.min3halla.init.MHEffects;
import cn.jacksigxu.min3halla.mixin.MobEffectInstanceAccessor;
import net.minecraft.network.protocol.game.ClientboundUpdateMobEffectPacket;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraftforge.event.entity.living.LivingEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid = MHMod.MOD_ID)
public class DynamicProgrammingEffect extends MobEffect {
    public DynamicProgrammingEffect() {
        super(MobEffectCategory.BENEFICIAL, 0x53C8DC);
    }

    // 在原版逐个扣减时长之前统一计算，避免效果的遍历顺序影响均分。
    @SubscribeEvent
    public static void onLivingTick(LivingEvent.LivingTickEvent event) {
        var entity = event.getEntity();
        if (!(entity.level() instanceof ServerLevel level)) return;
        var planning = entity.getEffect(MHEffects.DYNAMIC_PROGRAMMING.get());
        if (planning == null) return;
        int ticks = planning.isInfiniteDuration() ? entity.tickCount : planning.getDuration();
        if (ticks % 20 != 0) return;

        var effects = entity.getActiveEffects().stream()
                .filter(effect -> effect != planning && !effect.isInfiniteDuration() && effect.getDuration() > 0)
                .toList();
        if (effects.size() < 2) return;

        long total = effects.stream().mapToLong(MobEffectInstance::getDuration).sum();
        int average = (int) (total / effects.size());
        int remainder = (int) (total % effects.size());
        for (int i = 0; i < effects.size(); i++) {
            var effect = effects.get(i);
            int duration = average + (i < remainder ? 1 : 0);
            if (effect.getDuration() == duration) continue;

            // 原地修改并同步，保留被覆盖的低等级效果，也不重复触发添加事件。
            ((MobEffectInstanceAccessor) effect).min3halla$setDuration(duration);
            level.getChunkSource().broadcastAndSend(entity, new ClientboundUpdateMobEffectPacket(entity.getId(), effect));
        }
    }
}
