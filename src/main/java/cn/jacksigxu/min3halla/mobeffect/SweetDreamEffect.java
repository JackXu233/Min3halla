package cn.jacksigxu.min3halla.mobeffect;

import cn.jacksigxu.min3halla.MHMod;
import cn.jacksigxu.min3halla.init.MHEffects;
import com.google.common.collect.MapMaker;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.entity.player.Player;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.living.LivingAttackEvent;
import net.minecraftforge.event.entity.player.AttackEntityEvent;
import net.minecraftforge.event.entity.player.PlayerInteractEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayDeque;
import java.util.Map;

@Mod.EventBusSubscriber(modid = MHMod.MOD_ID)
public class SweetDreamEffect extends MobEffect {
    // Entity.equals 按实体 ID 比较。weakKeys 按对象身份区分单人游戏两端的同 ID 玩家
    private static final Map<Player, ArrayDeque<Integer>> PRESSES = new MapMaker().weakKeys().makeMap();

    public SweetDreamEffect() {
        super(MobEffectCategory.BENEFICIAL, 0xB6A3FF);
    }

    @Nullable
    private static MobEffectInstance activeDream(Player player) {
        var dream = player.getEffect(MHEffects.SWEET_DREAM.get());
        // 客户端在收到服务端移除包前，可能仍保留时长已归零的效果
        return player.isAlive() && dream != null && (dream.isInfiniteDuration() || dream.getDuration() > 0)
                ? dream : null;
    }

    public static boolean isDreaming(Player player) {
        return activeDream(player) != null;
    }

    @SubscribeEvent
    public static void sleep(TickEvent.PlayerTickEvent event) {
        if (event.phase != TickEvent.Phase.START) return;
        Player player = event.player;
        var dream = activeDream(player);
        if (dream == null) {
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
        if (presses == null || !isDreaming(player)) return;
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
        if (event.getEntity() instanceof Player player && isDreaming(player)
                && !event.getSource().is(DamageTypeTags.BYPASSES_INVULNERABILITY)) {
            event.setCanceled(true);
        }
    }

    @SubscribeEvent
    public static void preventAttack(AttackEntityEvent event) {
        if (isDreaming(event.getEntity())) event.setCanceled(true);
    }

    @SubscribeEvent
    public static void preventInteraction(PlayerInteractEvent event) {
        if (event.isCancelable() && isDreaming(event.getEntity())) event.setCanceled(true);
    }
}
