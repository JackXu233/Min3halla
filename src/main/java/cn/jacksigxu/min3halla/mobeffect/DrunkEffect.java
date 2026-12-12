package cn.jacksigxu.min3halla.mobeffect;

import net.minecraft.core.Direction8;
import net.minecraft.util.RandomSource;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;

public class DrunkEffect extends MobEffect {
    public static final int STUMBLE_MIN_LEVEL = 3;
    private static final Direction8[] DIRECTIONS = Direction8.values();
    private static final int BASE_STEP_TICKS = 40;
    private static final int MIN_STEP_TICKS = 4;

    public DrunkEffect() {
        super(MobEffectCategory.HARMFUL, 0xDA648E);
        addAttributeModifier(Attributes.MOVEMENT_SPEED, "25a618df-e3d9-43dc-a79e-7bb32cfaf745",
                -0.05, AttributeModifier.Operation.MULTIPLY_TOTAL);
    }

    public static int stepInterval(int amplifier) {
        return Math.max(MIN_STEP_TICKS, Math.round(BASE_STEP_TICKS / (amplifier + 1.0F)));
    }

    public static Direction8 randomDirection(RandomSource random) {
        return DIRECTIONS[random.nextInt(DIRECTIONS.length)];
    }

    @Override
    public boolean isDurationEffectTick(int duration, int amplifier) {
        return amplifier + 1 >= STUMBLE_MIN_LEVEL;
    }

    @Override
    public void applyEffectTick(LivingEntity entity, int amplifier) {
        if (entity.level().isClientSide || entity instanceof Player || entity.isPassenger()) return;
        if (entity.tickCount % stepInterval(amplifier) != 0) return;

        var direction = randomDirection(entity.getRandom());
        var step = new Vec3(direction.getStepX(), 0, direction.getStepZ()).normalize().scale(0.32);
        entity.push(step.x, 0, step.z);
    }
}
