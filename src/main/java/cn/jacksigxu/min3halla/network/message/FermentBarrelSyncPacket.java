package cn.jacksigxu.min3halla.network.message;

import cn.jacksigxu.min3halla.block.entity.FermentBarrelBlockEntity;
import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.fluids.FluidStack;
import net.minecraftforge.fml.DistExecutor;
import net.minecraftforge.network.NetworkEvent;

import java.util.function.Supplier;

/**
 * 把发酵桶两个流体罐的内容同步给客户端（GUI 渲染用）。
 */
public record FermentBarrelSyncPacket(BlockPos pos, FluidStack inputStack, FluidStack outputStack) {

    public static void encode(FermentBarrelSyncPacket packet, FriendlyByteBuf buf) {
        buf.writeBlockPos(packet.pos);
        buf.writeFluidStack(packet.inputStack);
        buf.writeFluidStack(packet.outputStack);
    }

    public static FermentBarrelSyncPacket decode(FriendlyByteBuf buf) {
        return new FermentBarrelSyncPacket(buf.readBlockPos(), buf.readFluidStack(), buf.readFluidStack());
    }

    public static void handler(FermentBarrelSyncPacket message, Supplier<NetworkEvent.Context> ctx) {
        ctx.get().enqueueWork(() -> DistExecutor.unsafeRunWhenOn(Dist.CLIENT,
                () -> () -> handleClient(message)));
        ctx.get().setPacketHandled(true);
    }

    private static void handleClient(FermentBarrelSyncPacket message) {
        var player = Minecraft.getInstance().player;
        if (player == null) {
            return;
        }
        BlockEntity blockEntity = player.level().getBlockEntity(message.pos());
        if (blockEntity instanceof FermentBarrelBlockEntity fermentBarrel) {
            fermentBarrel.clientInputFluid = message.inputStack();
            fermentBarrel.clientOutputFluid = message.outputStack();
        }
    }
}
