package cn.jacksigxu.min3halla.client;

import cn.jacksigxu.min3halla.MHMod;
import cn.jacksigxu.min3halla.block.FaucetBlock;
import cn.jacksigxu.min3halla.block.entity.FaucetBlockEntity;
import cn.jacksigxu.min3halla.network.MHNetwork;
import cn.jacksigxu.min3halla.network.message.FaucetMessage;
import net.minecraft.client.Minecraft;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.player.PlayerInteractEvent;
import net.minecraftforge.eventbus.api.Event;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid = MHMod.MOD_ID, value = Dist.CLIENT)
public final class FaucetClient {
    private static final int MOVEMENT_PER_GEAR = 48;
    private static final int HOLD_TICKS = 5;
    private static FaucetBlockEntity active;
    private static int heldTicks;
    private static int gear;
    private static double movement;

    @SubscribeEvent(priority = EventPriority.LOWEST)
    public static void start(PlayerInteractEvent.RightClickBlock event) {
        if (!event.getLevel().isClientSide || event.getUseBlock() == Event.Result.DENY
                || event.getEntity() != Minecraft.getInstance().player || event.getEntity().isSpectator()
                || event.getHand() != InteractionHand.MAIN_HAND
                || !event.getItemStack().isEmpty() || event.getEntity().isShiftKeyDown()) return;
        var faucet = FaucetBlock.find(event.getLevel(), event.getPos());
        if (faucet != null) {
            // Only the first click swings. Vanilla repeats use while the key is held.
            event.setCanceled(true);
            if (active == faucet) {
                event.setCancellationResult(InteractionResult.CONSUME);
                return;
            }
            event.setCancellationResult(InteractionResult.SUCCESS);
            active = faucet;
            heldTicks = 0;
            movement = 0;
        }
    }

    private static boolean holding() {
        if (active == null) return false;
        var mc = Minecraft.getInstance();
        if (mc.screen != null || mc.player == null || mc.level == null || !mc.options.keyUse.isDown() || mc.player.isShiftKeyDown()
                || !mc.player.getMainHandItem().isEmpty() || !(mc.hitResult instanceof BlockHitResult hit)
                || hit.getType() != HitResult.Type.BLOCK
                || FaucetBlock.find(mc.level, hit.getBlockPos()) != active) {
            active = null;
        }
        return active != null;
    }

    static boolean adjusting() {
        return holding() && heldTicks >= HOLD_TICKS;
    }

    @SubscribeEvent
    public static void tick(TickEvent.ClientTickEvent event) {
        if (event.phase != TickEvent.Phase.START || !holding() || heldTicks >= HOLD_TICKS) return;
        if (++heldTicks == HOLD_TICKS) {
            gear = active.gear();
        }
    }

    public static boolean drag(double delta) {
        if (!adjusting()) return false;
        movement += delta;
        int steps = (int) (movement / MOVEMENT_PER_GEAR);
        int next = Mth.clamp(gear + steps, 0, 5);
        if (next != gear) {
            gear = next;
            movement -= steps * MOVEMENT_PER_GEAR;
            MHNetwork.CHANNEL.sendToServer(new FaucetMessage(((BlockHitResult) Minecraft.getInstance().hitResult).getBlockPos(), gear));
        }
        if ((gear == 0 && movement < 0) || (gear == 5 && movement > 0)) movement = 0;
        return true;
    }

    static int gear() {
        return gear;
    }
}
