package cn.jacksigxu.min3halla.tool;

import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraftforge.fluids.FluidStack;
import net.minecraftforge.fluids.FluidUtil;
import net.minecraftforge.fluids.capability.IFluidHandler;
import net.minecraftforge.fluids.capability.IFluidHandler.FluidAction;

public final class FluidPouring {
    /** Pours from a container that supports partial draining, such as a measuring cup or one end of a jigger. */
    public static InteractionResult pourIntoBlock(UseOnContext context, IFluidHandler source, int maxAmount) {
        return FluidUtil.getFluidHandler(context.getLevel(), context.getClickedPos(), context.getClickedFace())
                .map(destination -> {
                    if (context.getLevel().isClientSide) {
                        return InteractionResult.SUCCESS;
                    }
                    FluidStack offered = source.drain(maxAmount, FluidAction.SIMULATE);
                    if (!offered.isEmpty()) {
                        // A container may accept only part of the pour, so deduct its actual fill amount.
                        int filled = destination.fill(offered.copy(), FluidAction.EXECUTE);
                        if (filled > 0) {
                            source.drain(new FluidStack(offered, Math.min(filled, offered.getAmount())), FluidAction.EXECUTE);
                        }
                    }
                    return InteractionResult.CONSUME;
                }).orElse(InteractionResult.PASS);
    }
}
