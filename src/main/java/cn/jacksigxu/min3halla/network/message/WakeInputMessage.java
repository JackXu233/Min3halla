package cn.jacksigxu.min3halla.network.message;

import cn.jacksigxu.min3halla.mobeffect.SweetDreamEffect;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraftforge.network.NetworkEvent;

import java.util.function.Supplier;

public enum WakeInputMessage {
    INSTANCE;

    public static void encode(WakeInputMessage message, FriendlyByteBuf buffer) {
    }

    public static WakeInputMessage decode(FriendlyByteBuf buffer) {
        return INSTANCE;
    }

    public static void handler(WakeInputMessage message, Supplier<NetworkEvent.Context> ctx) {
        var context = ctx.get();
        var player = context.getSender();
        if (player != null) context.enqueueWork(() -> SweetDreamEffect.press(player));
        context.setPacketHandled(true);
    }
}
