package cn.jacksigxu.min3halla.block.entity;

import cn.jacksigxu.min3halla.init.MHBlockEntityTypes;
import cn.jacksigxu.min3halla.init.MHItems;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraftforge.common.capabilities.Capability;
import net.minecraftforge.common.capabilities.ForgeCapabilities;
import net.minecraftforge.common.util.LazyOptional;
import net.minecraftforge.fluids.FluidStack;
import net.minecraftforge.fluids.capability.IFluidHandler;
import net.minecraftforge.fluids.capability.templates.FluidHandlerItemStack;
import net.minecraftforge.fluids.capability.templates.FluidTank;
import org.jetbrains.annotations.Nullable;

public class MeasuringCupBlockEntity extends BlockEntity {
    public static final int CAPACITY = 625;

    private final FluidTank tank = new FluidTank(CAPACITY) {
        @Override
        public int fill(FluidStack resource, FluidAction action) {
            return canTransfer() ? super.fill(resource, action) : 0;
        }

        @Override
        public FluidStack drain(int maxDrain, FluidAction action) {
            return canTransfer() && maxDrain > 0 ? super.drain(maxDrain, action) : FluidStack.EMPTY;
        }

        @Override
        protected void onContentsChanged() {
            fluidChanged();
        }
    };
    private LazyOptional<IFluidHandler> fluidCapability = LazyOptional.of(() -> tank);

    public MeasuringCupBlockEntity(BlockPos pos, BlockState state) {
        super(MHBlockEntityTypes.MEASURING_CUP_BLOCK_ENTITY.get(), pos, state);
    }

    private boolean canTransfer() {
        return level != null && !level.isClientSide && !isRemoved();
    }

    public FluidStack getFluid() {
        return tank.getFluid().copy();
    }

    public ItemStack asItemStack() {
        ItemStack stack = new ItemStack(MHItems.MEASURING_CUP.get());
        if (!tank.isEmpty()) {
            saveFluid(stack.getOrCreateTag());
        }
        return stack;
    }

    public void restoreFluid(FluidStack fluid) {
        tank.setFluid(new FluidStack(fluid, Math.min(fluid.getAmount(), CAPACITY)));
        fluidChanged();
    }

    private void fluidChanged() {
        setChanged();
        if (canTransfer()) {
            BlockState state = getBlockState();
            if (level != null) {
                level.sendBlockUpdated(getBlockPos(), state, state, Block.UPDATE_CLIENTS);
            }
        }
    }

    private void saveFluid(CompoundTag tag) {
        if (!tank.isEmpty()) {
            tag.put(FluidHandlerItemStack.FLUID_NBT_KEY, tank.writeToNBT(new CompoundTag()));
        }
    }

    @Override
    protected void saveAdditional(CompoundTag tag) {
        super.saveAdditional(tag);
        saveFluid(tag);
    }

    @Override
    public void load(CompoundTag tag) {
        super.load(tag);
        FluidStack fluid = FluidStack.loadFluidStackFromNBT(tag.getCompound(FluidHandlerItemStack.FLUID_NBT_KEY));
        tank.setFluid(new FluidStack(fluid, Math.min(fluid.getAmount(), CAPACITY)));
    }

    @Override
    public CompoundTag getUpdateTag() {
        CompoundTag tag = new CompoundTag();
        // Send the key even when the tank is empty so a drain clears the client's liquid surface.
        tag.put(FluidHandlerItemStack.FLUID_NBT_KEY, tank.writeToNBT(new CompoundTag()));
        return tag;
    }

    @Override
    public ClientboundBlockEntityDataPacket getUpdatePacket() {
        return ClientboundBlockEntityDataPacket.create(this);
    }

    @Override
    public <T> LazyOptional<T> getCapability(Capability<T> capability, @Nullable Direction side) {
        if (!isRemoved() && capability == ForgeCapabilities.FLUID_HANDLER) {
            return fluidCapability.cast();
        }
        return super.getCapability(capability, side);
    }

    @Override
    public void invalidateCaps() {
        super.invalidateCaps();
        fluidCapability.invalidate();
    }

    @Override
    public void reviveCaps() {
        super.reviveCaps();
        fluidCapability = LazyOptional.of(() -> tank);
    }
}
