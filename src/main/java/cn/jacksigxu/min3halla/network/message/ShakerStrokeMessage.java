package cn.jacksigxu.min3halla.network.message;

import cn.jacksigxu.min3halla.item.ShakerItem;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraftforge.network.NetworkEvent;

import java.util.function.Supplier;

public record ShakerStrokeMessage(int direction, int strength) {
    public static void encode(ShakerStrokeMessage message, FriendlyByteBuf buffer) {
        buffer.writeByte(message.direction());
        buffer.writeVarInt(message.strength());
    }

    public static ShakerStrokeMessage decode(FriendlyByteBuf buffer) {
        return new ShakerStrokeMessage(buffer.readByte(), buffer.readVarInt());
    }

    public static void handler(ShakerStrokeMessage message, Supplier<NetworkEvent.Context> contextSupplier) {
        NetworkEvent.Context context = contextSupplier.get();
        context.enqueueWork(() -> {
            var player = context.getSender();
            if (player != null) {
                ShakerItem.recordShake(player, message.direction(), message.strength());
            }
        });
        context.setPacketHandled(true);
    }
}
