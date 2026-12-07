package cn.jacksigxu.min3halla.block.entity;

import cn.jacksigxu.min3halla.block.ShakerBlock;
import cn.jacksigxu.min3halla.init.MHBlockEntityTypes;
import cn.jacksigxu.min3halla.init.MHFluid;
import cn.jacksigxu.min3halla.recipe.MixingRecipe;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.Connection;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.phys.AABB;
import net.minecraftforge.common.capabilities.Capability;
import net.minecraftforge.common.capabilities.ForgeCapabilities;
import net.minecraftforge.common.util.LazyOptional;
import net.minecraftforge.fluids.FluidStack;
import net.minecraftforge.fluids.capability.IFluidHandler;
import net.minecraftforge.items.IItemHandler;
import net.minecraftforge.items.ItemStackHandler;
import org.jetbrains.annotations.Nullable;

import java.util.Arrays;
import java.util.List;
import java.util.function.Supplier;

public class ShakerBlockEntity extends BlockEntity {
    public static final int FLUID_CAPACITY = 2800;
    public static final String CONTENTS_TAG = "Contents";
    private static final String FLUIDS_TAG = "Fluids";

    private static final int ICE_SLOT = 0;
    private static final int AGING_SLOT = 1;
    private static final int DYE_SLOT = 2;
    private static final int EXTRA_SLOT = 3;
    private static final int ITEM_SLOTS = 4;
    private static final List<Supplier<? extends Fluid>> INGREDIENT_FLUIDS = List.of(
            MHFluid.ADELHYDE_FLUID, MHFluid.BRONSON_EXTRACT_FLUID, MHFluid.POWDERED_DELTA_FLUID,
            MHFluid.FLANERGIDE_FLUID, MHFluid.KARMOTRINE_FLUID);

    private final int[] fluidAmounts = new int[INGREDIENT_FLUIDS.size()];
    private final IFluidHandler fluids = new ShakerFluidHandler();
    private final ItemStackHandler items = new ItemStackHandler(ITEM_SLOTS) {
        @Override
        public int getSlotLimit(int slot) {
            return 1;
        }

        @Override
        public boolean isItemValid(int slot, ItemStack stack) {
            if (stack.isEmpty()) {
                return false;
            }
            return switch (slot) {
                case ICE_SLOT -> stack.is(Items.ICE);
                case AGING_SLOT -> stack.is(Items.REDSTONE);
                case DYE_SLOT, EXTRA_SLOT -> level != null && level.getRecipeManager()
                        .getAllRecipesFor(MixingRecipe.Type.INSTANCE).stream()
                        .anyMatch(recipe -> (slot == DYE_SLOT ? recipe.dye : recipe.extra).test(stack));
                default -> false;
            };
        }

        @Override
        public ItemStack insertItem(int slot, ItemStack stack, boolean simulate) {
            return canAccessContents() ? super.insertItem(slot, stack, simulate) : stack;
        }

        @Override
        public ItemStack extractItem(int slot, int amount, boolean simulate) {
            return canAccessContents() ? super.extractItem(slot, amount, simulate) : ItemStack.EMPTY;
        }

        @Override
        public void setStackInSlot(int slot, ItemStack stack) {
            if (canAccessContents() && (stack.isEmpty() || (stack.getCount() == 1 && isItemValid(slot, stack)))) {
                super.setStackInSlot(slot, stack.copy());
            }
        }

        @Override
        protected void onContentsChanged(int slot) {
            setChanged();
        }
    };

    private LazyOptional<IFluidHandler> fluidCapability = LazyOptional.of(() -> fluids);
    private LazyOptional<IItemHandler> itemCapability = LazyOptional.of(() -> items);

    public ShakerBlockEntity(BlockPos pos, BlockState state) {
        super(MHBlockEntityTypes.SHAKER_BLOCK_ENTITY.get(), pos, state);
    }

    public ItemStack asItemStack() {
        BlockState state = getBlockState();
        ItemStack stack = new ItemStack(state.getBlock());
        saveToItem(stack);
        if (state.getValue(ShakerBlock.OPEN)) {
            stack.getOrCreateTagElement(BlockItem.BLOCK_STATE_TAG).putString(ShakerBlock.OPEN.getName(), "true");
        }
        return stack;
    }

    public static void pourItemFluids(ItemStack stack, IFluidHandler destination) {
        CompoundTag data = BlockItem.getBlockEntityData(stack);
        if (data == null) {
            return;
        }
        CompoundTag contents = data.getCompound(CONTENTS_TAG);
        int[] amounts = contents.getIntArray(FLUIDS_TAG);
        for (int tank = 0; tank < Math.min(amounts.length, INGREDIENT_FLUIDS.size()); tank++) {
            if (amounts[tank] > 0) {
                var fluid = new FluidStack(INGREDIENT_FLUIDS.get(tank).get(), amounts[tank]);
                amounts[tank] -= destination.fill(fluid, IFluidHandler.FluidAction.EXECUTE);
            }
        }
    }

    @Override
    public AABB getRenderBoundingBox() {
        // The open lid extends beyond the footprint, and the closed cap is 17 pixels high.
        return new AABB(getBlockPos()).inflate(0.5, 0.125, 0.5);
    }

    private boolean canAccessContents() {
        return level != null && !level.isClientSide && !isRemoved() && getBlockState().getValue(ShakerBlock.OPEN);
    }

    /** Drops one ice cube into the ice slot. Returns whether the ice was accepted. */
    public boolean tryAddIce() {
        return items.insertItem(ICE_SLOT, new ItemStack(Items.ICE), false).isEmpty();
    }

    @Override
    public <T> LazyOptional<T> getCapability(Capability<T> capability, @Nullable Direction side) {
        if (!isRemoved() && side != Direction.DOWN) {
            if (capability == ForgeCapabilities.FLUID_HANDLER) {
                return fluidCapability.cast();
            }
            if (capability == ForgeCapabilities.ITEM_HANDLER) {
                return itemCapability.cast();
            }
        }
        return super.getCapability(capability, side);
    }

    @Override
    public void invalidateCaps() {
        super.invalidateCaps();
        fluidCapability.invalidate();
        itemCapability.invalidate();
    }

    @Override
    public void reviveCaps() {
        super.reviveCaps();
        fluidCapability = LazyOptional.of(() -> fluids);
        itemCapability = LazyOptional.of(() -> items);
    }

    @Override
    protected void saveAdditional(CompoundTag tag) {
        super.saveAdditional(tag);
        CompoundTag contents = new CompoundTag();
        contents.putIntArray(FLUIDS_TAG, fluidAmounts.clone());
        contents.put("Items", items.serializeNBT());
        tag.put(CONTENTS_TAG, contents);
    }

    @Override
    public void load(CompoundTag tag) {
        super.load(tag);
        CompoundTag contents = tag.getCompound(CONTENTS_TAG);
        loadFluidAmounts(contents.getIntArray(FLUIDS_TAG));
        CompoundTag itemData = contents.getCompound("Items").copy();
        itemData.putInt("Size", ITEM_SLOTS);
        items.deserializeNBT(itemData);
    }

    @Override
    public CompoundTag getUpdateTag() {
        CompoundTag tag = new CompoundTag();
        tag.putIntArray(FLUIDS_TAG, fluidAmounts.clone());
        return tag;
    }

    @Override
    public void handleUpdateTag(CompoundTag tag) {
        loadFluidAmounts(tag.getIntArray(FLUIDS_TAG));
    }

    @Override
    public ClientboundBlockEntityDataPacket getUpdatePacket() {
        return ClientboundBlockEntityDataPacket.create(this);
    }

    @Override
    public void onDataPacket(Connection connection, ClientboundBlockEntityDataPacket packet) {
        CompoundTag tag = packet.getTag();
        if (tag != null) {
            handleUpdateTag(tag);
        }
    }

    private void loadFluidAmounts(int[] storedAmounts) {
        int remaining = FLUID_CAPACITY;
        for (int tank = 0; tank < fluidAmounts.length; tank++) {
            int stored = tank < storedAmounts.length ? storedAmounts[tank] : 0;
            fluidAmounts[tank] = Math.min(Math.max(0, stored), remaining);
            remaining -= fluidAmounts[tank];
        }
    }

    private void fluidChanged() {
        setChanged();
        if (level != null) {
            BlockState state = getBlockState();
            level.sendBlockUpdated(getBlockPos(), state, state, Block.UPDATE_CLIENTS);
        }
    }

    private class ShakerFluidHandler implements IFluidHandler {
        @Override
        public int getTanks() {
            return fluidAmounts.length;
        }

        @Override
        public FluidStack getFluidInTank(int tank) {
            return getTankCapacity(tank) == 0 || fluidAmounts[tank] == 0
                    ? FluidStack.EMPTY : new FluidStack(INGREDIENT_FLUIDS.get(tank).get(), fluidAmounts[tank]);
        }

        @Override
        public int getTankCapacity(int tank) {
            return tank >= 0 && tank < getTanks() ? FLUID_CAPACITY : 0;
        }

        @Override
        public boolean isFluidValid(int tank, FluidStack stack) {
            return getTankCapacity(tank) > 0 && !stack.isEmpty() && !stack.hasTag()
                    && stack.getFluid() == INGREDIENT_FLUIDS.get(tank).get();
        }

        @Override
        public int fill(FluidStack resource, FluidAction action) {
            if (!canAccessContents()) {
                return 0;
            }
            int tank = findTank(resource);
            if (tank < 0) {
                return 0;
            }
            int transferred = Math.min(resource.getAmount(), FLUID_CAPACITY - Arrays.stream(fluidAmounts).sum());
            if (action.execute() && transferred > 0) {
                fluidAmounts[tank] += transferred;
                fluidChanged();
            }
            return transferred;
        }

        @Override
        public FluidStack drain(FluidStack resource, FluidAction action) {
            if (!canAccessContents()) {
                return FluidStack.EMPTY;
            }
            int tank = findTank(resource);
            return tank < 0 ? FluidStack.EMPTY : drainTank(tank, resource.getAmount(), action);
        }

        @Override
        public FluidStack drain(int maxDrain, FluidAction action) {
            if (canAccessContents() && maxDrain > 0) {
                for (int tank = 0; tank < getTanks(); tank++) {
                    if (fluidAmounts[tank] > 0) {
                        return drainTank(tank, maxDrain, action);
                    }
                }
            }
            return FluidStack.EMPTY;
        }

        private int findTank(FluidStack resource) {
            for (int tank = 0; tank < getTanks(); tank++) {
                if (isFluidValid(tank, resource)) {
                    return tank;
                }
            }
            return -1;
        }

        private FluidStack drainTank(int tank, int limit, FluidAction action) {
            int transferred = Math.min(limit, fluidAmounts[tank]);
            if (transferred <= 0) {
                return FluidStack.EMPTY;
            }
            if (action.execute()) {
                fluidAmounts[tank] -= transferred;
                fluidChanged();
            }
            return new FluidStack(INGREDIENT_FLUIDS.get(tank).get(), transferred);
        }
    }
}
