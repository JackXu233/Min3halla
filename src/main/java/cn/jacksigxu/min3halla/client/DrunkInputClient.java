package cn.jacksigxu.min3halla.client;

import cn.jacksigxu.min3halla.MHMod;
import cn.jacksigxu.min3halla.init.MHEffects;
import cn.jacksigxu.min3halla.mixin.MouseHandlerInvoker;
import cn.jacksigxu.min3halla.mobeffect.DrunkEffect;
import cn.jacksigxu.min3halla.mobeffect.SweetDreamEffect;
import com.mojang.blaze3d.platform.InputConstants;
import com.mojang.blaze3d.platform.InputConstants.Key;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.Direction8;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.ClientPlayerNetworkEvent;
import net.minecraftforge.client.event.ScreenEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import org.lwjgl.glfw.GLFW;

import java.util.HashSet;
import java.util.Set;

@Mod.EventBusSubscriber(modid = MHMod.MOD_ID, value = Dist.CLIENT)
public final class DrunkInputClient {
    private static final Key LEFT_CLICK = InputConstants.Type.MOUSE.getOrCreate(GLFW.GLFW_MOUSE_BUTTON_LEFT);
    private static final int IDLE_HOLD_TICKS = 2;
    private static final double GUI_STUMBLE_SPEED = 0.15;
    private static final int SWAY_INTERVAL = 4;
    private static final int SWAY_HOLD_TICKS = 3;
    private static final int CLICK_MIN_LEVEL = 6;
    private static final int CLICK_HOLD_TICKS = 2;
    private static final Set<Key> held = new HashSet<>();
    private static LocalPlayer owner;
    private static MovementAxis lastAxis;
    private static int ticksSinceStep;
    private static int clickTicks;
    private static int clickHoldTicks;

    private enum MovementAxis { IDLE, FORWARD_BACK, STRAFE, BOTH }

    @SubscribeEvent(priority = EventPriority.HIGHEST)
    public static void onClientTick(TickEvent.ClientTickEvent event) {
        if (event.phase != TickEvent.Phase.START) return;
        var client = Minecraft.getInstance();

        var player = client.player;
        if (owner != null && owner != player) reset(client);
        var effect = player == null ? null : player.getEffect(MHEffects.DRUNK.get());
        if (effect == null || effect.getAmplifier() + 1 < DrunkEffect.STUMBLE_MIN_LEVEL
                || SweetDreamEffect.isDreaming(player) || !canStumble(client)) {
            reset(client);
            return;
        }

        owner = player;
        if (client.screen != null) {
            updateScreenMovement(player, effect.getAmplifier());
            return;
        }
        if (!client.mouseHandler.isMouseGrabbed()) {
            reset(client);
            return;
        }
        updateMovement(client, player, effect.getAmplifier());
        if (owner == null) return;

        boolean canClick = effect.getAmplifier() + 1 >= CLICK_MIN_LEVEL;
        if (clickHoldTicks > 0 && (--clickHoldTicks == 0 || !canClick)) {
            clickHoldTicks = 0;
            release(client, LEFT_CLICK);
        }
        if (!canClick) {
            clickTicks = 0;
            return;
        }
        if (clickTicks == 0) {
            clickTicks = 12 + player.getRandom().nextInt(29);
        }
        if (--clickTicks == 0 && !held.contains(LEFT_CLICK) && !physicallyDown(client, LEFT_CLICK)) {
            clickHoldTicks = CLICK_HOLD_TICKS;
            press(client, LEFT_CLICK);
        }
    }

    private static void updateScreenMovement(LocalPlayer player, int amplifier) {
        if (player.isPassenger() || player.isSleeping()) return;
        // 界面内只施加水平动量，聊天和搜索框中的按键不参与方向判断。
        if (lastAxis == null) {
            lastAxis = MovementAxis.IDLE;
            ticksSinceStep = 1;
        }
        if (ticksSinceStep++ < DrunkEffect.stepInterval(amplifier)) return;
        ticksSinceStep = 1;
        var direction = DrunkEffect.randomDirection(player.getRandom());
        int x = direction.getStepX();
        int z = direction.getStepZ();
        double speed = GUI_STUMBLE_SPEED / Math.hypot(x, z);
        player.push(x * speed, 0, z * speed);
    }

    private static MovementAxis movementAxis(Minecraft client) {
        var options = client.options;
        boolean forwardBack = physicallyDown(client, options.keyUp.getKey()) || physicallyDown(client, options.keyDown.getKey());
        boolean strafe = physicallyDown(client, options.keyLeft.getKey()) || physicallyDown(client, options.keyRight.getKey());
        if (forwardBack && strafe) return MovementAxis.BOTH;
        if (forwardBack) return MovementAxis.FORWARD_BACK;
        return strafe ? MovementAxis.STRAFE : MovementAxis.IDLE;
    }

    private static void updateMovement(Minecraft client, LocalPlayer player, int amplifier) {
        var axis = movementAxis(client);
        boolean idle = axis == MovementAxis.IDLE;
        int holdTicks = idle ? IDLE_HOLD_TICKS : SWAY_HOLD_TICKS;
        if (axis != lastAxis || ticksSinceStep == holdTicks) {
            for (var key : Set.copyOf(held)) {
                if (key.equals(LEFT_CLICK) && clickHoldTicks > 0) continue;
                release(client, key);
            }
        }
        if (axis != lastAxis) {
            // 松开方向键后先站稳，避免立即触发一次原地踉跄。
            ticksSinceStep = idle && lastAxis != null ? 1 : 0;
            lastAxis = axis;
        }
        if (axis == MovementAxis.BOTH) return;

        int interval = idle ? DrunkEffect.stepInterval(amplifier) : SWAY_INTERVAL;
        if (ticksSinceStep >= interval) ticksSinceStep = 0;
        if (ticksSinceStep++ != 0) return;

        var random = player.getRandom();
        if (idle) {
            Set<Key> next = new HashSet<>();
            addDirection(client, DrunkEffect.randomDirection(random), next);
            for (var key : next) {
                if (owner == null) return;
                press(client, key);
            }
            return;
        }

        float swayChance = Math.min(0.35F, 0.10F + 0.05F * amplifier);
        if (random.nextFloat() >= swayChance) return;
        var options = client.options;
        boolean lateral = axis == MovementAxis.FORWARD_BACK;
        var first = lateral ? options.keyLeft : options.keyUp;
        var second = lateral ? options.keyRight : options.keyDown;
        press(client, (random.nextBoolean() ? first : second).getKey());
    }

    private static void addDirection(Minecraft client, Direction8 direction, Set<Key> next) {
        var options = client.options;
        if (direction.getStepX() != 0) {
            next.add((direction.getStepX() < 0 ? options.keyLeft : options.keyRight).getKey());
        }
        if (direction.getStepZ() != 0) {
            next.add((direction.getStepZ() < 0 ? options.keyUp : options.keyDown).getKey());
        }
    }

    private static boolean canStumble(Minecraft client) {
        return client.player != null && client.player.isAlive() && !client.player.isSpectator()
                && client.getOverlay() == null && client.isWindowActive() && !client.isPaused();
    }

    private static void press(Minecraft client, Key key) {
        if (key.equals(InputConstants.UNKNOWN) || client.screen != null || !canStumble(client)
                || !client.mouseHandler.isMouseGrabbed() || physicallyDown(client, key)) return;
        if (held.add(key)) send(client, key, GLFW.GLFW_PRESS);
    }

    private static void release(Minecraft client, Key key) {
        // 期间玩家自己按下了同一按键时，交由真实的松键事件收尾。
        if (!held.remove(key) || physicallyDown(client, key)) return;
        if (client.screen != null || client.getOverlay() != null || client.player == null) {
            KeyMapping.set(key, false);
            return;
        }
        send(client, key, GLFW.GLFW_RELEASE);
    }

    private static boolean physicallyDown(Minecraft client, Key key) {
        if (key.equals(InputConstants.UNKNOWN)) return false;
        long window = client.getWindow().getWindow();
        return switch (key.getType()) {
            case KEYSYM -> GLFW.glfwGetKey(window, key.getValue()) == GLFW.GLFW_PRESS;
            case MOUSE -> GLFW.glfwGetMouseButton(window, key.getValue()) == GLFW.GLFW_PRESS;
            case SCANCODE -> false;
        };
    }

    private static void send(Minecraft client, Key key, int action) {
        long window = client.getWindow().getWindow();
        int code = key.getValue();
        switch (key.getType()) {
            case MOUSE -> ((MouseHandlerInvoker) client.mouseHandler).min3halla$onPress(window, code, action, 0);
            case KEYSYM -> client.keyboardHandler.keyPress(window, code, GLFW.glfwGetKeyScancode(code), action, 0);
            case SCANCODE -> client.keyboardHandler.keyPress(window, GLFW.GLFW_KEY_UNKNOWN, code, action, 0);
        }
    }

    @SubscribeEvent
    public static void onScreenOpening(ScreenEvent.Opening event) {
        reset(Minecraft.getInstance());
    }

    @SubscribeEvent
    public static void onLogout(ClientPlayerNetworkEvent.LoggingOut event) {
        reset(Minecraft.getInstance());
    }

    private static void reset(Minecraft client) {
        if (owner == null) return;
        owner = null;
        lastAxis = null;
        ticksSinceStep = 0;
        clickTicks = 0;
        clickHoldTicks = 0;
        for (var key : Set.copyOf(held)) release(client, key);
    }
}
