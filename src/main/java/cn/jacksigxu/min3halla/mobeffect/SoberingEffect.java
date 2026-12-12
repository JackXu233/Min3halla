package cn.jacksigxu.min3halla.mobeffect;

import cn.jacksigxu.min3halla.MHMod;
import cn.jacksigxu.min3halla.init.MHEffects;
import net.minecraft.server.TickTask;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraftforge.event.entity.living.MobEffectEvent;
import net.minecraftforge.eventbus.api.Event;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

import java.util.List;

@Mod.EventBusSubscriber(modid = MHMod.MOD_ID)
public class SoberingEffect extends MobEffect {
    public SoberingEffect() {
        super(MobEffectCategory.BENEFICIAL, 0x49E5BE);
    }

    private static boolean canCleanse(MobEffectInstance sobering, MobEffectInstance effect) {
        return effect.getEffect().getCategory() == MobEffectCategory.HARMFUL
                && effect.getAmplifier() <= sobering.getAmplifier();
    }

    @SubscribeEvent
    public static void checkEffect(MobEffectEvent.Applicable event) {
        var sobering = event.getEntity().getEffect(MHEffects.SOBERING.get());
        if (sobering == null) return;

        var incoming = event.getEffectInstance();
        boolean refresh = incoming.getEffect() == sobering.getEffect()
                && incoming.getAmplifier() <= sobering.getAmplifier();
        if (refresh || canCleanse(sobering, incoming)) {
            event.setResult(Event.Result.DENY);
        }
    }

    @SubscribeEvent
    public static void onEffectAdded(MobEffectEvent.Added event) {
        var entity = event.getEntity();
        var sobering = event.getEffectInstance();
        if (entity.level().isClientSide || sobering.getEffect() != MHEffects.SOBERING.get()) return;

        for (var active : List.copyOf(entity.getActiveEffects())) {
            if (canCleanse(sobering, active)) {
                entity.removeEffect(active.getEffect());
            }
        }
    }

    @SubscribeEvent
    public static void onEffectExpired(MobEffectEvent.Expired event) {
        var entity = event.getEntity();
        if (!(entity.level() instanceof ServerLevel level) || event.getEffectInstance().getEffect() != MHEffects.SOBERING.get()) return;

        int seconds = event.getEffectInstance().getAmplifier() == 0 ? 30 : 60;
        // 到期事件触发时还在遍历效果表，等本次遍历结束后再添加后劲。
        var server = level.getServer();
        server.tell(new TickTask(server.getTickCount(), () -> {
            if (entity.isAlive() && !entity.hasEffect(MHEffects.SOBERING.get())) {
                entity.addEffect(new MobEffectInstance(MHEffects.HANGOVER.get(), 20 * seconds));
            }
        }));
    }
}
