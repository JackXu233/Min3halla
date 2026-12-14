package cn.jacksigxu.min3halla.client;

import cn.jacksigxu.min3halla.MHMod;
import cn.jacksigxu.min3halla.item.ShakerItem;
import cn.jacksigxu.min3halla.network.MHNetwork;
import cn.jacksigxu.min3halla.network.message.ShakerStrokeMessage;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.Util;
import net.minecraft.client.Minecraft;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.ViewportEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid = MHMod.MOD_ID, value = Dist.CLIENT)
public final class ShakerMixingClient {
    private static final double HAND_MOTION_PER_MOUSE_DELTA = 0.004;
    private static final double CAMERA_DEGREES_PER_HAND_MOTION = 0.15 * 0.05 / HAND_MOTION_PER_MOUSE_DELTA;

    private static int direction;
    private static int sentDirection;
    private static double distance;
    private static long lastSentTick = Long.MIN_VALUE;
    private static double motionX;
    private static double motionY;
    private static long lastMotionTime;

    public static boolean isShaking(Minecraft client) {
        var player = client.player;
        if (player != null && client.screen == null && client.options.keyUse.isDown() && player.isUsingItem()
                && player.getUseItem().getItem() instanceof ShakerItem
                && !ShakerItem.isOpen(player.getUseItem()) && !ShakerItem.isFinished(player.getUseItem())) {
            return true;
        }
        direction = 0;
        sentDirection = 0;
        distance = 0;
        lastSentTick = Long.MIN_VALUE;
        motionX = 0;
        motionY = 0;
        return false;
    }

    public static boolean handleMouseTurn(double x, double y) {
        Minecraft client = Minecraft.getInstance();
        if (!isShaking(client)) {
            return false;
        }
        var player = client.player;
        if (player == null) return false;

        if (x == 0 && y == 0) {
            return true;
        }
        dampMotion();
        motionX = Mth.clamp(motionX + x * HAND_MOTION_PER_MOUSE_DELTA, -0.22, 0.22);
        motionY = Mth.clamp(motionY + y * HAND_MOTION_PER_MOUSE_DELTA, -0.22, 0.22);

        boolean horizontal = Math.abs(x) >= Math.abs(y);
        double movement = horizontal ? x : y;
        int nextDirection = (horizontal ? 1 : 2) * (movement > 0 ? 1 : -1);
        if (nextDirection != direction) {
            distance = 0;
            direction = nextDirection;
        }
        distance = Math.min(ShakerItem.STRONG_STROKE_DISTANCE, distance + Math.abs(movement));
        long tick = player.level().getGameTime();
        if (distance >= ShakerItem.MIN_STROKE_DISTANCE && direction != sentDirection && tick >= lastSentTick + 2) {
            MHNetwork.CHANNEL.sendToServer(new ShakerStrokeMessage(direction, (int) Math.round(distance)));
            lastSentTick = tick;
            sentDirection = direction;
        }
        return true;
    }

    private static void dampMotion() {
        long now = Util.getMillis();
        double decay = Math.exp(-(now - lastMotionTime) / 100.0);
        motionX *= decay;
        motionY *= decay;
        lastMotionTime = now;
    }

    public static HumanoidArm shakerArm(Player player) {
        HumanoidArm main = player.getMainArm();
        return player.getUsedItemHand() == InteractionHand.OFF_HAND ? main.getOpposite() : main;
    }

    public static void transformHeldShaker(ItemDisplayContext context, PoseStack poseStack) {
        if (context != ItemDisplayContext.FIRST_PERSON_LEFT_HAND && context != ItemDisplayContext.FIRST_PERSON_RIGHT_HAND) {
            return;
        }
        Minecraft client = Minecraft.getInstance();
        if (!isShaking(client)) {
            return;
        }
        var player = client.player;
        if (player == null) return;

        if ((shakerArm(player) == HumanoidArm.LEFT) != (context == ItemDisplayContext.FIRST_PERSON_LEFT_HAND)) {
            return;
        }
        dampMotion();
        poseStack.translate(motionX, -motionY, 0);
        poseStack.mulPose(Axis.ZP.rotationDegrees((float) motionX * -52));
        poseStack.mulPose(Axis.XP.rotationDegrees((float) motionY * 52));
    }

    @SubscribeEvent
    public static void shakeCamera(ViewportEvent.ComputeCameraAngles event) {
        Minecraft client = Minecraft.getInstance();
        if (!isShaking(client)) {
            return;
        }

        dampMotion();
        float yaw = (float) (motionX * CAMERA_DEGREES_PER_HAND_MOTION);
        float pitch = (float) (motionY * CAMERA_DEGREES_PER_HAND_MOTION);
        event.setYaw(event.getYaw() + yaw);
        event.setPitch(event.getPitch() + (client.options.getCameraType().isMirrored() ? -pitch : pitch));
    }
}
