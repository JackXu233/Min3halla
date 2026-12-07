package cn.jacksigxu.min3halla.tool;

import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraftforge.fluids.FluidStack;
import net.minecraftforge.fluids.FluidUtil;
import net.minecraftforge.fluids.capability.IFluidHandler;
import net.minecraftforge.fluids.capability.IFluidHandler.FluidAction;
import org.jetbrains.annotations.Nullable;

public final class FluidPouring {
    /** Pours from a container that supports partial draining, such as a measuring cup or one end of a jigger. */
    public static InteractionResult pourIntoBlock(UseOnContext context, IFluidHandler source, int maxAmount) {
        return pourIntoBlock(context, source, maxAmount, null);
    }

    public static InteractionResult pourIntoBlock(UseOnContext context, IFluidHandler source, int maxAmount, @Nullable SoundEvent sound) {
        var level = context.getLevel();
        var pos = context.getClickedPos();
        return FluidUtil.getFluidHandler(level, pos, context.getClickedFace())
                .map(destination -> {
                    if (level.isClientSide) {
                        return InteractionResult.SUCCESS;
                    }
                    int transferred = transfer(source, destination, maxAmount);
                    if (transferred > 0 && sound != null) {
                        level.playSound(null, pos, sound, SoundSource.BLOCKS, 1.0F, 1.0F);
                    }
                    return InteractionResult.CONSUME;
                }).orElse(InteractionResult.PASS);
    }

    /** Moves fluid from a source that supports partial draining. */
    public static int transfer(IFluidHandler source, IFluidHandler destination, int maxAmount) {
        if (maxAmount <= 0) {
            return 0;
        }
        FluidStack offered = source.drain(maxAmount, FluidAction.SIMULATE);
        if (offered.isEmpty()) {
            return 0;
        }
        int accepted = Math.min(destination.fill(offered.copy(), FluidAction.EXECUTE), offered.getAmount());
        return accepted > 0 ? source.drain(new FluidStack(offered, accepted), FluidAction.EXECUTE).getAmount() : 0;
    }
}
