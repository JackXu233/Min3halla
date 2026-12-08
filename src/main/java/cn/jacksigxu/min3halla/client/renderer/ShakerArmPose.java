package cn.jacksigxu.min3halla.client.renderer;

import net.minecraft.Util;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.entity.LivingEntity;

public final class ShakerArmPose {
    public static final HumanoidModel.ArmPose SHAKING = HumanoidModel.ArmPose.create("min3halla_shaker", false, ShakerArmPose::shake);

    private static final float ARM_RAISE = -1.0F;
    private static final float SWING_SPEED = 18.0F;
    private static final float SWAY_SPEED = 9.0F;
    private static final float SWING_AMOUNT = 0.22F;
    private static final float SWAY_AMOUNT = 0.28F;
    private static final float TWIST_AMOUNT = 0.12F;

    public static void init() {
    }

    private static void shake(HumanoidModel<?> model, LivingEntity entity, HumanoidArm arm) {
        float time = (Util.getMillis() % 100_000L) / 1000.0F;
        float swing = Mth.sin(time * SWING_SPEED);
        float sway = Mth.cos(time * SWAY_SPEED);
        if (arm == HumanoidArm.RIGHT) {
            model.rightArm.xRot = ARM_RAISE + swing * SWING_AMOUNT;
            model.rightArm.yRot = -0.1F + sway * SWAY_AMOUNT;
            model.rightArm.zRot = swing * TWIST_AMOUNT;
        } else {
            model.leftArm.xRot = ARM_RAISE - swing * SWING_AMOUNT;
            model.leftArm.yRot = 0.1F - sway * SWAY_AMOUNT;
            model.leftArm.zRot = -swing * TWIST_AMOUNT;
        }
    }
}
