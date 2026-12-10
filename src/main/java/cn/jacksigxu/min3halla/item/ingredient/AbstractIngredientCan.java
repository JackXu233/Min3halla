package cn.jacksigxu.min3halla.item.ingredient;

import cn.jacksigxu.min3halla.init.MHItems;
import cn.jacksigxu.min3halla.item.PlaceableCanItem;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.material.Fluid;
import net.minecraftforge.common.capabilities.Capability;
import net.minecraftforge.common.capabilities.ForgeCapabilities;
import net.minecraftforge.common.capabilities.ICapabilityProvider;
import net.minecraftforge.common.util.LazyOptional;
import net.minecraftforge.fluids.FluidStack;
import net.minecraftforge.fluids.FluidUtil;
import net.minecraftforge.fluids.capability.IFluidHandler;
import net.minecraftforge.fluids.capability.IFluidHandlerItem;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.function.Supplier;

public abstract class AbstractIngredientCan extends PlaceableCanItem {
    public static final int FLUID_AMOUNT = 125;

    private final Supplier<? extends Fluid> fluid;

    protected AbstractIngredientCan(Block block, Supplier<? extends Fluid> fluid) {
        super(block);
        this.fluid = fluid;
    }

    protected Fluid fluid() {
        return this.fluid.get();
    }

    @Override
    public @Nullable ICapabilityProvider initCapabilities(ItemStack stack, @Nullable CompoundTag tag) {
        return new CanFluidHandler(fluid());
    }

    @Override
    public InteractionResult onItemUseFirst(ItemStack stack, UseOnContext context) {
        Player player = context.getPlayer();
        if (player == null || player.isShiftKeyDown()) {
            return InteractionResult.PASS;
        }
        if (context.getLevel().isClientSide) {
            return InteractionResult.PASS;
        }

        return FluidUtil.getFluidHandler(context.getLevel(), context.getClickedPos(), context.getClickedFace())
                .map(handler -> {
                    FluidStack contents = new FluidStack(fluid(), FLUID_AMOUNT);
                    if (handler.fill(contents, IFluidHandler.FluidAction.SIMULATE) < FLUID_AMOUNT) {
                        return InteractionResult.PASS;
                    }
                    handler.fill(contents, IFluidHandler.FluidAction.EXECUTE);
                    replaceWithEmptyCan(player, stack, context.getHand());
                    context.getLevel().playSound(null, context.getClickedPos(), SoundEvents.BUCKET_EMPTY,
                            SoundSource.BLOCKS, 1.0F, 1.0F);
                    return InteractionResult.SUCCESS;
                })
                .orElse(InteractionResult.PASS);
    }

    private static void replaceWithEmptyCan(Player player, ItemStack stack, InteractionHand hand) {
        ItemStack emptyCan = new ItemStack(MHItems.BTC_CAN.get());
        if (stack.getCount() > 1) {
            stack.shrink(1);
            if (!player.getInventory().add(emptyCan)) {
                player.drop(emptyCan, false);
            }
        } else {
            player.setItemInHand(hand, emptyCan);
        }
        if (player instanceof ServerPlayer serverPlayer) {
            serverPlayer.inventoryMenu.broadcastChanges();
        }
    }

    private static class CanFluidHandler implements ICapabilityProvider, IFluidHandlerItem {
        private final Fluid fluid;
        private final LazyOptional<IFluidHandlerItem> holder = LazyOptional.of(() -> this);

        private CanFluidHandler(Fluid fluid) {
            this.fluid = fluid;
        }

        @Override
        public @NotNull ItemStack getContainer() {
            return new ItemStack(MHItems.BTC_CAN.get());
        }

        @Override
        public int getTanks() {
            return 1;
        }

        @Override
        public @NotNull FluidStack getFluidInTank(int tank) {
            return new FluidStack(this.fluid, FLUID_AMOUNT);
        }

        @Override
        public int getTankCapacity(int tank) {
            return FLUID_AMOUNT;
        }

        @Override
        public boolean isFluidValid(int tank, @NotNull FluidStack stack) {
            return false;
        }

        @Override
        public int fill(FluidStack resource, FluidAction action) {
            return 0;
        }

        @Override
        public @NotNull FluidStack drain(FluidStack resource, FluidAction action) {
            if (resource.isEmpty() || resource.getFluid() != this.fluid) {
                return FluidStack.EMPTY;
            }
            return drain(resource.getAmount(), action);
        }

        @Override
        public @NotNull FluidStack drain(int maxDrain, FluidAction action) {
            // 罐子只有“装满 125 mB”这一种状态，不能倒出一部分
            if (maxDrain < FLUID_AMOUNT) {
                return FluidStack.EMPTY;
            }
            return new FluidStack(this.fluid, FLUID_AMOUNT);
        }

        @Override
        public <T> @NotNull LazyOptional<T> getCapability(@NotNull Capability<T> cap, @Nullable Direction side) {
            return cap == ForgeCapabilities.FLUID_HANDLER_ITEM ? this.holder.cast() : LazyOptional.empty();
        }
    }
}
