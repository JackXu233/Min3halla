package cn.jacksigxu.min3halla.block.entity;

import cn.jacksigxu.min3halla.block.WasteBinBlock;
import cn.jacksigxu.min3halla.init.MHBlockEntityTypes;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.util.Mth;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraftforge.common.capabilities.Capability;
import net.minecraftforge.common.capabilities.ForgeCapabilities;
import net.minecraftforge.common.util.LazyOptional;
import net.minecraftforge.fluids.FluidStack;
import net.minecraftforge.fluids.capability.IFluidHandler;
import org.jetbrains.annotations.Nullable;

public class WasteBinBlockEntity extends BlockEntity {
    public static final int CAPACITY = 8_000;
    private static final int DRINK_COST = 1_000;
    private static final String WASTE_AMOUNT_TAG = "WasteAmount";

    private int wasteAmount;
    private final IFluidHandler intake = new WasteIntake();
    private LazyOptional<IFluidHandler> fluidCapability = LazyOptional.of(() -> intake);

    public WasteBinBlockEntity(BlockPos pos, BlockState state) {
        super(MHBlockEntityTypes.WASTE_BIN_BLOCK_ENTITY.get(), pos, state);
    }

    public int getWasteAmount() {
        return wasteAmount;
    }

    public boolean isOpen() {
        return getBlockState().getValue(WasteBinBlock.OPEN);
    }

    public boolean tryFillGlass() {
        if (level == null || level.isClientSide || isRemoved() || !isOpen()
                || level.hasNeighborSignal(worldPosition) || wasteAmount < DRINK_COST) {
            return false;
        }
        wasteAmount -= DRINK_COST;
        wasteChanged();
        return true;
    }

    public void clearIfPowered() {
        if (wasteAmount > 0 && level != null && !level.isClientSide && level.hasNeighborSignal(worldPosition)) {
            wasteAmount = 0;
            wasteChanged();
        }
    }

    @Override
    public void onLoad() {
        super.onLoad();
        clearIfPowered();
    }

    @Override
    protected void saveAdditional(CompoundTag tag) {
        super.saveAdditional(tag);
        tag.putInt(WASTE_AMOUNT_TAG, wasteAmount);
    }

    @Override
    public void load(CompoundTag tag) {
        super.load(tag);
        wasteAmount = Mth.clamp(tag.getInt(WASTE_AMOUNT_TAG), 0, CAPACITY);
    }

    @Override
    public CompoundTag getUpdateTag() {
        CompoundTag tag = new CompoundTag();
        tag.putInt(WASTE_AMOUNT_TAG, wasteAmount);
        return tag;
    }

    @Override
    public ClientboundBlockEntityDataPacket getUpdatePacket() {
        return ClientboundBlockEntityDataPacket.create(this);
    }

    private void wasteChanged() {
        setChanged();
        if (level != null) {
            BlockState state = getBlockState();
            level.sendBlockUpdated(worldPosition, state, state, Block.UPDATE_CLIENTS);
        }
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
        fluidCapability = LazyOptional.of(() -> intake);
    }

    // Fluid types are discarded at intake. The internal waste can only be used to fill glasses.
    private class WasteIntake implements IFluidHandler {
        @Override
        public int getTanks() {
            return 1;
        }

        @Override
        public FluidStack getFluidInTank(int tank) {
            return FluidStack.EMPTY;
        }

        @Override
        public int getTankCapacity(int tank) {
            return tank == 0 ? CAPACITY : 0;
        }

        @Override
        public boolean isFluidValid(int tank, FluidStack stack) {
            return tank == 0 && !stack.isEmpty() && !isRemoved() && isOpen();
        }

        @Override
        public int fill(FluidStack resource, FluidAction action) {
            if (level == null || level.isClientSide || !isFluidValid(0, resource)) {
                return 0;
            }
            if (level.hasNeighborSignal(worldPosition)) {
                if (action.execute()) {
                    clearIfPowered();
                }
                return resource.getAmount();
            }
            int accepted = Math.min(resource.getAmount(), CAPACITY - wasteAmount);
            if (action.execute() && accepted > 0) {
                wasteAmount += accepted;
                wasteChanged();
            }
            return accepted;
        }

        @Override
        public FluidStack drain(FluidStack resource, FluidAction action) {
            return FluidStack.EMPTY;
        }

        @Override
        public FluidStack drain(int maxDrain, FluidAction action) {
            return FluidStack.EMPTY;
        }
    }
}
