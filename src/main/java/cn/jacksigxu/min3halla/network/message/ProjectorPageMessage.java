package cn.jacksigxu.min3halla.network.message;

import cn.jacksigxu.min3halla.block.entity.RecipeProjectorBlockEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraftforge.network.NetworkEvent;

import java.util.function.Supplier;

public record ProjectorPageMessage(BlockPos pos, boolean bottled, int page) {
    public static void encode(ProjectorPageMessage message, FriendlyByteBuf buffer) {
        buffer.writeBlockPos(message.pos);
        buffer.writeBoolean(message.bottled);
        buffer.writeVarInt(message.page);
    }

    public static ProjectorPageMessage decode(FriendlyByteBuf buffer) {
        return new ProjectorPageMessage(buffer.readBlockPos(), buffer.readBoolean(), buffer.readVarInt());
    }

    public static void handler(ProjectorPageMessage message, Supplier<NetworkEvent.Context> ctx) {
        var context = ctx.get();
        var player = context.getSender();
        if (player != null) context.enqueueWork(() -> {
            var level = player.serverLevel();
            var pos = message.pos;
            if (!pos.closerToCenterThan(player.position(), 8) || !level.hasChunkAt(pos)
                    || !level.mayInteract(player, pos) || player.isSpectator()) return;
            if (level.getBlockEntity(pos) instanceof RecipeProjectorBlockEntity projector) {
                projector.select(message.bottled, message.page);
            }
        });
        context.setPacketHandled(true);
    }
}
