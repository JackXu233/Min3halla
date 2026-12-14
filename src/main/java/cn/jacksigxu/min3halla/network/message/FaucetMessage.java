package cn.jacksigxu.min3halla.network.message;

import cn.jacksigxu.min3halla.block.FaucetBlock;
import net.minecraft.core.BlockPos;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraftforge.network.NetworkEvent;

import java.util.function.Supplier;

public record FaucetMessage(BlockPos pos, int gear) {
    public static void encode(FaucetMessage message, FriendlyByteBuf buffer) {
        buffer.writeBlockPos(message.pos);
        buffer.writeByte(message.gear);
    }

    public static FaucetMessage decode(FriendlyByteBuf buffer) {
        return new FaucetMessage(buffer.readBlockPos(), buffer.readUnsignedByte());
    }

    public static void handler(FaucetMessage message, Supplier<NetworkEvent.Context> ctx) {
        var context = ctx.get();
        var player = context.getSender();
        if (player != null) context.enqueueWork(() -> {
            var level = player.serverLevel();
            var pos = message.pos;
            if (!player.canReach(pos, 0) || !player.getMainHandItem().isEmpty() || !level.hasChunkAt(pos)
                    || !level.mayInteract(player, pos) || player.isSpectator()) return;
            var faucet = FaucetBlock.find(level, pos);
            if (faucet != null && level.mayInteract(player, faucet.getBlockPos())) {
                faucet.setGear(message.gear);
            }
        });
        context.setPacketHandled(true);
    }
}
