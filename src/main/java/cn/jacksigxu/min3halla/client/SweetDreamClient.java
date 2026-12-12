package cn.jacksigxu.min3halla.client;

import cn.jacksigxu.min3halla.MHMod;
import cn.jacksigxu.min3halla.init.MHEffects;
import cn.jacksigxu.min3halla.network.MHNetwork;
import cn.jacksigxu.min3halla.network.message.WakeInputMessage;
import net.minecraft.client.Minecraft;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.InputEvent;
import net.minecraftforge.client.event.MovementInputUpdateEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import org.lwjgl.glfw.GLFW;

@Mod.EventBusSubscriber(modid = MHMod.MOD_ID, value = Dist.CLIENT)
public final class SweetDreamClient {
    @SubscribeEvent
    public static void onKey(InputEvent.Key event) {
        if (event.getAction() == GLFW.GLFW_PRESS) wake(event.getKey(), event.getScanCode(), false);
    }

    @SubscribeEvent
    public static void onMouse(InputEvent.MouseButton.Post event) {
        if (event.getAction() == GLFW.GLFW_PRESS) wake(event.getButton(), 0, true);
    }

    private static void wake(int code, int scanCode, boolean mouse) {
        var client = Minecraft.getInstance();
        if (client.screen != null || client.player == null || !client.player.hasEffect(MHEffects.SWEET_DREAM.get())) return;
        var keys = client.options;
        for (var key : java.util.List.of(keys.keyUp, keys.keyDown, keys.keyLeft, keys.keyRight, keys.keyJump, keys.keyShift)) {
            if (mouse ? key.matchesMouse(code) : key.matches(code, scanCode)) {
                MHNetwork.CHANNEL.sendToServer(WakeInputMessage.INSTANCE);
                return;
            }
        }
    }

    @SubscribeEvent
    public static void stopMovement(MovementInputUpdateEvent event) {
        if (!event.getEntity().hasEffect(MHEffects.SWEET_DREAM.get())) return;
        var input = event.getInput();
        input.forwardImpulse = input.leftImpulse = 0;
        input.up = input.down = input.left = input.right = false;
        input.jumping = input.shiftKeyDown = false;
    }
}
