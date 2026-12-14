package cn.jacksigxu.min3halla.block.entity;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraftforge.common.capabilities.Capability;
import net.minecraftforge.common.capabilities.ForgeCapabilities;
import net.minecraftforge.common.util.LazyOptional;
import net.minecraftforge.fluids.FluidStack;
import net.minecraftforge.fluids.capability.IFluidHandler;
import net.minecraftforge.fluids.capability.templates.FluidHandlerItemStack;
import net.minecraftforge.fluids.capability.templates.FluidTank;
import org.jetbrains.annotations.Nullable;

public abstract class SingleFluidBlockEntity extends BlockEntity {
    private final FluidTank tank;
    private LazyOptional<IFluidHandler> fluidCapability;

    public SingleFluidBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state, int capacity) {
        super(type, pos, state);
        tank = new FluidTank(capacity) {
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
        fluidCapability = LazyOptional.of(() -> tank);
    }

    private boolean canTransfer() {
        return level != null && !level.isClientSide && !isRemoved();
    }

    protected final IFluidHandler fluidHandler() {
        return tank;
    }

    public FluidStack getFluid() {
        return tank.getFluid().copy();
    }

    public ItemStack asItemStack() {
        ItemStack stack = new ItemStack(getBlockState().getBlock());
        if (!tank.isEmpty()) {
            saveFluid(stack.getOrCreateTag());
        }
        return stack;
    }

    public void restoreFluid(FluidStack fluid) {
        setStoredFluid(fluid);
        fluidChanged();
    }

    private void setStoredFluid(FluidStack fluid) {
        tank.setFluid(new FluidStack(fluid, Math.min(fluid.getAmount(), tank.getCapacity())));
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
    public void saveAdditional(CompoundTag tag) {
        super.saveAdditional(tag);
        saveFluid(tag);
    }

    @Override
    public void load(CompoundTag tag) {
        super.load(tag);
        setStoredFluid(FluidStack.loadFluidStackFromNBT(tag.getCompound(FluidHandlerItemStack.FLUID_NBT_KEY)));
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
