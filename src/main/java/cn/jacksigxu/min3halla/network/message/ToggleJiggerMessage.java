package cn.jacksigxu.min3halla.network.message;

import cn.jacksigxu.min3halla.item.JiggerItem;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.fluids.FluidUtil;
import net.minecraftforge.network.NetworkEvent;

import java.util.function.Supplier;

public enum ToggleJiggerMessage {
    INSTANCE;

    public static void encode(ToggleJiggerMessage message, FriendlyByteBuf buffer) {
    }

    public static ToggleJiggerMessage decode(FriendlyByteBuf buffer) {
        return INSTANCE;
    }

    public static void handler(ToggleJiggerMessage message, Supplier<NetworkEvent.Context> ctx) {
        ctx.get().enqueueWork(() -> {
            ServerPlayer player = ctx.get().getSender();
            if (player == null || !player.isShiftKeyDown()) {
                return;
            }

            ItemStack stack = player.getMainHandItem();
            if (!(stack.getItem() instanceof JiggerItem) || FluidUtil.getFluidContained(stack).isPresent()) {
                return;
            }

            stack.getOrCreateTag().putBoolean(JiggerItem.SMALL_END_TAG, !JiggerItem.isSmallEnd(stack));
            player.inventoryMenu.broadcastChanges();
        });
        ctx.get().setPacketHandled(true);
    }
}
