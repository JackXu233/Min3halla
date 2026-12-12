package cn.jacksigxu.min3halla.mobeffect;

import cn.jacksigxu.min3halla.MHMod;
import cn.jacksigxu.min3halla.init.MHEffects;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.entity.player.Player;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.living.LivingAttackEvent;
import net.minecraftforge.event.entity.player.AttackEntityEvent;
import net.minecraftforge.event.entity.player.PlayerInteractEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

import java.util.ArrayDeque;
import java.util.Collections;
import java.util.Map;
import java.util.WeakHashMap;

@Mod.EventBusSubscriber(modid = MHMod.MOD_ID)
public class SweetDreamEffect extends MobEffect {
    // 单人游戏中逻辑两端共用此表，各自持有不同的玩家实例
    private static final Map<Player, ArrayDeque<Integer>> PRESSES = Collections.synchronizedMap(new WeakHashMap<>());

    public SweetDreamEffect() {
        super(MobEffectCategory.BENEFICIAL, 0xB6A3FF);
    }

    @SubscribeEvent
    public static void sleep(TickEvent.PlayerTickEvent event) {
        if (event.phase != TickEvent.Phase.START) return;
        Player player = event.player;
        var dream = player.getEffect(MHEffects.SWEET_DREAM.get());
        if (dream == null || !player.isAlive()) {
            if (PRESSES.remove(player) != null) {
                if (player.getForcedPose() == Pose.SLEEPING) player.setForcedPose(null);
                if (player instanceof ServerPlayer serverPlayer) serverPlayer.displayClientMessage(Component.empty(), true);
            }
            return;
        }

        // 只使用躺姿，不设置床位，也不参与跳过夜晚的睡眠计数
        var presses = PRESSES.computeIfAbsent(player, key -> new ArrayDeque<>());
        if (player.isPassenger()) player.stopRiding();
        player.setForcedPose(Pose.SLEEPING);
        player.setSprinting(false);
        player.stopUsingItem();
        player.setDeltaMovement(0, Math.min(0, player.getDeltaMovement().y), 0);
        if (player instanceof ServerPlayer serverPlayer) {
            if (player.tickCount % 20 == 0) player.heal(2.0F * (dream.getAmplifier() + 1));
            boolean changed = expirePresses(serverPlayer, presses);
            if (changed || player.tickCount % 20 == 0) showProgress(serverPlayer, presses.size());
        }
    }

    private static boolean expirePresses(ServerPlayer player, ArrayDeque<Integer> presses) {
        return presses.removeIf(tick -> player.tickCount - tick > 60);
    }

    public static void press(ServerPlayer player) {
        var presses = PRESSES.get(player);
        if (presses == null || !player.hasEffect(MHEffects.SWEET_DREAM.get())) return;
        expirePresses(player, presses);
        presses.addLast(player.tickCount);
        if (presses.size() >= 10) {
            player.removeEffect(MHEffects.SWEET_DREAM.get());
            presses.clear();
        } else {
            showProgress(player, presses.size());
        }
    }

    private static void showProgress(ServerPlayer player, int count) {
        player.displayClientMessage(Component.translatable("message.min3halla.wake", count), true);
    }

    @SubscribeEvent
    public static void protect(LivingAttackEvent event) {
        if (event.getEntity() instanceof Player player && player.hasEffect(MHEffects.SWEET_DREAM.get())
                && !event.getSource().is(DamageTypeTags.BYPASSES_INVULNERABILITY)) {
            event.setCanceled(true);
        }
    }

    @SubscribeEvent
    public static void preventAttack(AttackEntityEvent event) {
        if (event.getEntity().hasEffect(MHEffects.SWEET_DREAM.get())) event.setCanceled(true);
    }

    @SubscribeEvent
    public static void preventInteraction(PlayerInteractEvent event) {
        if (event.isCancelable() && event.getEntity().hasEffect(MHEffects.SWEET_DREAM.get())) event.setCanceled(true);
    }
}
