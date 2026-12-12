package cn.jacksigxu.min3halla.client;

import cn.jacksigxu.min3halla.MHMod;
import cn.jacksigxu.min3halla.init.MHEffects;
import cn.jacksigxu.min3halla.mixin.MouseHandlerInvoker;
import cn.jacksigxu.min3halla.mobeffect.DrunkEffect;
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
    private static final Set<Key> held = new HashSet<>();
    private static LocalPlayer owner;
    private static int ticksSinceStep;
    private static int clickTicks;
    private static boolean clicking;

    @SubscribeEvent(priority = EventPriority.HIGHEST)
    public static void onClientTick(TickEvent.ClientTickEvent event) {
        var client = Minecraft.getInstance();
        if (event.phase == TickEvent.Phase.END) {
            if (clicking) release(client, LEFT_CLICK);
            return;
        }

        var player = client.player;
        if (owner != null && owner != player) reset(client);
        var effect = player == null ? null : player.getEffect(MHEffects.DRUNK.get());
        if (effect == null || !canInput(client)) {
            reset(client);
            return;
        }

        owner = player;
        if (ticksSinceStep == 0 || ticksSinceStep >= DrunkEffect.stepInterval(effect.getAmplifier())) {
            ticksSinceStep = 0;
            changeDirection(client, DrunkEffect.randomDirection(player.getRandom()));
            if (owner == null) return;
        }
        ticksSinceStep++;

        if (effect.getAmplifier() < 1) {
            clickTicks = 0;
            return;
        }
        if (clickTicks == 0) {
            clickTicks = 12 + player.getRandom().nextInt(29);
        }
        if (--clickTicks == 0 && !held.contains(LEFT_CLICK)) {
            clicking = true;
            press(client, LEFT_CLICK);
        }
    }

    private static void changeDirection(Minecraft client, Direction8 direction) {
        var options = client.options;
        Set<Key> next = new HashSet<>();
        if (direction.getStepX() != 0) {
            next.add((direction.getStepX() < 0 ? options.keyLeft : options.keyRight).getKey());
        }
        if (direction.getStepZ() != 0) {
            next.add((direction.getStepZ() < 0 ? options.keyUp : options.keyDown).getKey());
        }
        for (var key : Set.copyOf(held)) {
            if (!next.contains(key)) release(client, key);
        }
        for (var key : next) {
            if (owner == null) return;
            press(client, key);
        }
    }

    private static boolean canInput(Minecraft client) {
        return client.player != null && client.player.isAlive() && !client.player.isSpectator()
                && client.screen == null && client.getOverlay() == null && client.isWindowActive()
                && client.mouseHandler.isMouseGrabbed() && !client.isPaused();
    }

    private static void press(Minecraft client, Key key) {
        if (key.equals(InputConstants.UNKNOWN) || !canInput(client) || physicallyDown(client, key)) return;
        if (held.add(key)) send(client, key, GLFW.GLFW_PRESS);
    }

    private static void release(Minecraft client, Key key) {
        if (key.equals(LEFT_CLICK)) clicking = false;
        // 期间玩家自己按下了同一按键时，交由真实的松键事件收尾。
        if (!held.remove(key) || physicallyDown(client, key)) return;
        if (client.screen != null || client.getOverlay() != null || client.player == null) {
            KeyMapping.set(key, false);
            return;
        }
        send(client, key, GLFW.GLFW_RELEASE);
    }

    private static boolean physicallyDown(Minecraft client, Key key) {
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
        ticksSinceStep = 0;
        clickTicks = 0;
        clicking = false;
        for (var key : Set.copyOf(held)) release(client, key);
    }
}
