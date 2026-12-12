package cn.jacksigxu.min3halla.mobeffect;

import cn.jacksigxu.min3halla.MHMod;
import cn.jacksigxu.min3halla.init.MHEffects;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.animal.Bee;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.event.entity.living.LivingChangeTargetEvent;
import net.minecraftforge.event.entity.living.LivingEvent;
import net.minecraftforge.event.entity.living.LivingHurtEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

import java.util.Map;
import java.util.WeakHashMap;

@Mod.EventBusSubscriber(modid = MHMod.MOD_ID)
public class SugarRushEffect extends MobEffect {
    private static final float BASE_RAM_DAMAGE = 2.0F;
    // 甜蜜冲刺 I 在普通地面上的疾跑速度，单位为格/tick
    private static final double BASE_RUSH_SPEED = 0.35;
    private static final Map<Player, MovementSample> LAST_MOVEMENT = new WeakHashMap<>();
    private static final Map<LivingEntity, Long> NEXT_RAM = new WeakHashMap<>();

    private record MovementSample(ResourceKey<Level> dimension, long tick, Vec3 position) {}

    private static float ramDamage(Player player, ServerLevel level) {
        // 服务端玩家的水平速度向量不包含客户端行走位移，按连续两刻的位置计算
        var current = new MovementSample(level.dimension(), level.getGameTime(), player.position());
        var previous = LAST_MOVEMENT.put(player, current);
        if (previous == null || previous.dimension() != current.dimension() || previous.tick() + 1 != current.tick()) {
            return 0;
        }
        double speed = current.position().subtract(previous.position()).horizontalDistance();
        // 跳过长距离传送造成的位置突变
        if (speed > 10.0) return 0;
        return (float) (BASE_RAM_DAMAGE * speed / BASE_RUSH_SPEED);
    }

    public SugarRushEffect() {
        super(MobEffectCategory.BENEFICIAL, 0xFF89C8);
        addAttributeModifier(Attributes.MOVEMENT_SPEED, "d735696f-98a6-4532-aeb0-89b6d4571d29",
                0.25, AttributeModifier.Operation.MULTIPLY_TOTAL);
    }

    @Override
    public boolean isDurationEffectTick(int duration, int amplifier) {
        return true;
    }

    @Override
    public void applyEffectTick(LivingEntity runner, int amplifier) {
        if (!(runner.level() instanceof ServerLevel level) || runner instanceof Bee) return;
        if (runner.tickCount % 10 == 0) {
            for (Bee bee : level.getEntitiesOfClass(Bee.class, runner.getBoundingBox().inflate(12))) {
                if (bee.isAngry() || bee.getTarget() != null || bee.hasNectar() || bee.hasStung()
                        || bee.distanceToSqr(runner) < 4 || level.isNight() || level.isRaining()) continue;
                bee.getNavigation().moveTo(runner.getX(), runner.getY() + runner.getEyeHeight(), runner.getZ(), 1.1);
            }
        }
        float damage = runner instanceof Player player ? ramDamage(player, level) : 0;
        if (!runner.isSprinting() || runner.isPassenger() || (runner instanceof Player && damage <= 0)) return;

        var forward = runner.getForward();
        long now = level.getGameTime();
        for (var target : level.getEntitiesOfClass(LivingEntity.class, runner.getBoundingBox().inflate(0.25, 0, 0.25))) {
            if (target == runner || target instanceof Bee || !target.isPushable() || runner.isAlliedTo(target)
                    || runner.isPassengerOfSameVehicle(target) || NEXT_RAM.getOrDefault(target, 0L) > now) continue;
            if (runner instanceof Player player && target instanceof Player other && !player.canHarmPlayer(other)) continue;
            double dx = target.getX() - runner.getX();
            double dz = target.getZ() - runner.getZ();
            if (dx * forward.x + dz * forward.z <= 0) continue;
            NEXT_RAM.put(target, now + 10);
            if (runner instanceof Player player) {
                target.hurt(player.damageSources().playerAttack(player), damage);
            }
            target.knockback(1.0, -dx, -dz);
            target.hurtMarked = true;
        }
    }

    @SubscribeEvent
    public static void reduceDamage(LivingHurtEvent event) {
        var runner = event.getEntity();
        if (runner.isSprinting() && runner.hasEffect(MHEffects.SUGAR_RUSH.get())
                && !event.getSource().is(DamageTypeTags.BYPASSES_RESISTANCE)) {
            event.setAmount(event.getAmount() * 0.7F);
        }
    }

    @SubscribeEvent
    public static void preventBeeTarget(LivingChangeTargetEvent event) {
        var target = event.getNewTarget();
        if (event.getEntity() instanceof Bee && target != null && target.hasEffect(MHEffects.SUGAR_RUSH.get())) {
            event.setCanceled(true);
        }
    }

    @SubscribeEvent
    public static void calmBee(LivingEvent.LivingTickEvent event) {
        if (!(event.getEntity() instanceof Bee bee) || !(bee.level() instanceof ServerLevel level)) return;
        var target = bee.getTarget();
        var angryAt = bee.getPersistentAngerTarget();
        if (target == null && angryAt != null && level.getEntity(angryAt) instanceof LivingEntity remembered) {
            target = remembered;
        }
        if (target != null && target.hasEffect(MHEffects.SUGAR_RUSH.get())) {
            bee.stopBeingAngry();
            bee.getNavigation().stop();
        }
    }
}
