package cn.jacksigxu.min3halla.client;

import cn.jacksigxu.min3halla.MHMod;
import cn.jacksigxu.min3halla.item.JiggerItem;
import cn.jacksigxu.min3halla.network.MHNetwork;
import cn.jacksigxu.min3halla.network.message.ToggleJiggerMessage;
import net.minecraft.client.Minecraft;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.InputEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fluids.FluidUtil;
import net.minecraftforge.fml.common.Mod;
import org.lwjgl.glfw.GLFW;

@Mod.EventBusSubscriber(modid = MHMod.MOD_ID, value = Dist.CLIENT)
public final class ClientEventHandler {

    /**
     * 潜行时手持量酒器，左键不触发攻击/挖掘，避免切换大小端时误伤方块或实体。
     */
    @SubscribeEvent
    public static void onInteractionKeyMappingTriggered(InputEvent.InteractionKeyMappingTriggered event) {
        if (!event.isAttack()) {
            return;
        }

        var player = Minecraft.getInstance().player;
        if (player == null || !player.isShiftKeyDown()) {
            return;
        }
        if (!(player.getMainHandItem().getItem() instanceof JiggerItem)) {
            return;
        }

        event.setCanceled(true);
        event.setSwingHand(false);
    }

    /**
     * 潜行时左键点击（仅按下瞬间触发一次）切换量酒器大小端，量酒器内装有液体时不切换。
     */
    @SubscribeEvent
    public static void onMouseButton(InputEvent.MouseButton.Post event) {
        if (event.getButton() != GLFW.GLFW_MOUSE_BUTTON_LEFT || event.getAction() != GLFW.GLFW_PRESS) {
            return;
        }

        Minecraft client = Minecraft.getInstance();
        if (client.screen != null) {
            return;
        }

        var player = client.player;
        if (player == null || !player.isShiftKeyDown()) {
            return;
        }

        ItemStack stack = player.getMainHandItem();
        if (!(stack.getItem() instanceof JiggerItem) || FluidUtil.getFluidContained(stack).isPresent()) {
            return;
        }

        MHNetwork.CHANNEL.sendToServer(ToggleJiggerMessage.INSTANCE);
    }
}
