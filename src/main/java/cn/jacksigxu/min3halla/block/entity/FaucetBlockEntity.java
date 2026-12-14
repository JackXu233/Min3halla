package cn.jacksigxu.min3halla.block.entity;

import cn.jacksigxu.min3halla.config.ServerConfig;
import cn.jacksigxu.min3halla.init.MHBlockEntityTypes;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.util.Mth;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraftforge.common.capabilities.ForgeCapabilities;
import net.minecraftforge.fluids.FluidStack;
import net.minecraftforge.fluids.FluidUtil;
import net.minecraftforge.fluids.capability.IFluidHandler;
import net.minecraftforge.fluids.capability.IFluidHandlerItem;

import static net.minecraftforge.fluids.capability.IFluidHandler.FluidAction.EXECUTE;
import static net.minecraftforge.fluids.capability.IFluidHandler.FluidAction.SIMULATE;

public class FaucetBlockEntity extends SingleFluidBlockEntity {
    public static final int CAPACITY = 125;
    private static final int[] RATES = {0, 5, 25, 50, 75, 100};
    private ItemStack container = ItemStack.EMPTY;
    private int gear;
    private FluidStack stream = FluidStack.EMPTY;
    // Already metered fluid for an item that only accepts complete batches.
    private FluidStack pending = FluidStack.EMPTY;

    public FaucetBlockEntity(BlockPos pos, BlockState state) {
        super(MHBlockEntityTypes.FAUCET_BLOCK_ENTITY.get(), pos, state, CAPACITY);
    }

    public ItemStack container() { return container; }
    public int gear() { return gear; }
    public FluidStack stream() { return stream; }

    public void setGear(int value) {
        if (value < 0 || value >= RATES.length || gear == value) return;
        gear = value;
        if (gear == 0) stop();
        sync();
    }

    public void place(ItemStack item) {
        container = item;
        stop();
        sync();
    }

    public ItemStack take() {
        var item = container;
        place(ItemStack.EMPTY);
        return item;
    }

    @Override
    public AABB getRenderBoundingBox() {
        return new AABB(worldPosition).expandTowards(0, 1.1, 0).inflate(0.5, 0, 0.5);
    }

    public void tick() {
        if (gear == 0) return;
        var target = container.isEmpty() ? null : FluidUtil.getFluidHandler(container).orElse(null);
        if (!dispense(target) && !stream.isEmpty()) {
            stop();
            sync();
        }
    }

    private IFluidHandler source() {
        if (!getFluid().isEmpty()) return fluidHandler();
        var below = level.getBlockEntity(worldPosition.below());
        return below == null ? null : below.getCapability(ForgeCapabilities.FLUID_HANDLER, Direction.UP).orElse(null);
    }

    private boolean dispense(IFluidHandlerItem target) {
        int rate = RATES[gear];
        var source = source();
        var available = source == null ? FluidStack.EMPTY : source.drain(rate, SIMULATE);
        var fluid = pending.isEmpty() ? available : pending;
        if (fluid.isEmpty()) return false;

        int accepted = target == null ? 0 : target.fill(new FluidStack(fluid, rate), SIMULATE);
        if (accepted == 0 && target != null) {
            int capacity = 0;
            for (int i = 0; i < target.getTanks(); i++) {
                capacity = Math.max(capacity, target.getTankCapacity(i));
            }
            if (capacity > rate) {
                int batch = target.fill(new FluidStack(fluid, capacity), SIMULATE);
                if (batch > 0) return fillBatch(source, available, target, batch);
            }
        }
        if (accepted == 0 && ServerConfig.FAUCET_AUTO_STOP.get()) return false;

        // A removed bucket can leave metered fluid behind. Use it before drawing more.
        int amount = Math.min(accepted == 0 ? rate : accepted, fluid.getAmount());
        var output = pending.isEmpty() ? source.drain(new FluidStack(fluid, amount), EXECUTE)
                : new FluidStack(pending, amount);
        if (output.isEmpty()) return false;
        if (!pending.isEmpty()) pending.shrink(amount);
        if (accepted > 0) {
            int filled = target.fill(output, EXECUTE);
            if (filled < output.getAmount()) retain(output, output.getAmount() - filled);
            if (filled == 0) {
                setChanged();
                return false;
            }
            container = target.getContainer();
        }
        showFlow(output, accepted > 0);
        return true;
    }

    private boolean fillBatch(IFluidHandler source, FluidStack available, IFluidHandlerItem target, int batch) {
        int needed = batch - pending.getAmount();
        if (needed > 0) {
            if (available.isEmpty() || (!pending.isEmpty() && !pending.isFluidEqual(available))) return false;
            var request = new FluidStack(available, Math.min(needed, available.getAmount()));
            var drawn = source.drain(request, EXECUTE);
            if (drawn.isEmpty()) return false;
            retain(drawn, drawn.getAmount());
        }
        var output = new FluidStack(pending, 1);
        boolean complete = pending.getAmount() >= batch;
        if (complete) {
            int filled = target.fill(new FluidStack(pending, batch), EXECUTE);
            pending.shrink(filled);
            container = target.getContainer();
        }
        showFlow(output, complete);
        return true;
    }

    private void retain(FluidStack fluid, int amount) {
        if (pending.isEmpty()) pending = new FluidStack(fluid, amount);
        else pending.grow(amount);
    }

    private void showFlow(FluidStack fluid, boolean itemChanged) {
        boolean changed = !fluid.isFluidEqual(stream);
        stream = new FluidStack(fluid, 1);
        if (changed || itemChanged) sync();
        else setChanged();
    }

    private void stop() {
        stream = FluidStack.EMPTY;
    }

    private void sync() {
        setChanged();
        level.sendBlockUpdated(worldPosition, getBlockState(), getBlockState(), 2);
    }

    @Override
    public void saveAdditional(CompoundTag tag) {
        super.saveAdditional(tag);
        tag.putInt("Gear", gear);
        tag.put("Pending", pending.writeToNBT(new CompoundTag()));
        tag.put("Container", container.save(new CompoundTag()));
        tag.put("Stream", stream.writeToNBT(new CompoundTag()));
    }

    @Override
    public void load(CompoundTag tag) {
        super.load(tag);
        gear = Mth.clamp(tag.getInt("Gear"), 0, 5);
        pending = FluidStack.loadFluidStackFromNBT(tag.getCompound("Pending"));
        container = ItemStack.of(tag.getCompound("Container"));
        stream = FluidStack.loadFluidStackFromNBT(tag.getCompound("Stream"));
    }

    @Override
    public CompoundTag getUpdateTag() { return saveWithoutMetadata(); }
}
