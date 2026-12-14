package cn.jacksigxu.min3halla.block.entity;

import cn.jacksigxu.min3halla.block.BTCFillingMachineBlock;
import cn.jacksigxu.min3halla.gui.menu.BTCFillingMachineMenu;
import cn.jacksigxu.min3halla.init.MHBlockEntityTypes;
import cn.jacksigxu.min3halla.init.MHItems;
import cn.jacksigxu.min3halla.recipe.FillingRecipe;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.NonNullList;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.*;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraftforge.common.capabilities.Capability;
import net.minecraftforge.common.capabilities.ForgeCapabilities;
import net.minecraftforge.common.util.LazyOptional;
import net.minecraftforge.fluids.FluidActionResult;
import net.minecraftforge.fluids.FluidStack;
import net.minecraftforge.fluids.FluidUtil;
import net.minecraftforge.fluids.capability.IFluidHandler;
import net.minecraftforge.fluids.capability.templates.FluidTank;
import net.minecraftforge.items.wrapper.SidedInvWrapper;
import org.jetbrains.annotations.Nullable;

import java.util.Optional;

public class BTCFillingMachineBlockEntity extends BlockEntity implements WorldlyContainer, MenuProvider {

    public static final int SLOT_FILL_CONTAINER = 0;
    public static final int SLOT_EMPTY_CONTAINER = 1;
    public static final int SLOT_CAN = 2;
    public static final int SLOT_OUTPUT = 3;
    public static final int SLOT_COUNT = 4;

    public static final int TANK_CAPACITY = 8000;

    public static final int MAX_DATA_COUNT = 3;

    private static final int[] SLOTS_FOR_UP = new int[]{SLOT_CAN, SLOT_FILL_CONTAINER};
    private static final int[] SLOTS_FOR_DOWN = new int[]{SLOT_EMPTY_CONTAINER, SLOT_OUTPUT};
    private static final int[] SLOTS_FOR_SIDES = new int[]{SLOT_FILL_CONTAINER, SLOT_EMPTY_CONTAINER, SLOT_CAN, SLOT_OUTPUT};

    protected NonNullList<ItemStack> items = NonNullList.withSize(SLOT_COUNT, ItemStack.EMPTY);

    public final FluidTank inputTank = new FluidTank(TANK_CAPACITY) {
        @Override
        protected void onContentsChanged() {
            BTCFillingMachineBlockEntity.this.setChanged();
            if (BTCFillingMachineBlockEntity.this.level != null
                    && !BTCFillingMachineBlockEntity.this.level.isClientSide) {
                BTCFillingMachineBlockEntity.this.level.sendBlockUpdated(
                        BTCFillingMachineBlockEntity.this.worldPosition,
                        BTCFillingMachineBlockEntity.this.getBlockState(),
                        BTCFillingMachineBlockEntity.this.getBlockState(), 3);
            }
        }
    };

    private int progress = 0;
    private int recipeTicks = FillingRecipe.DEFAULT_TICKS;

    private LazyOptional<IFluidHandler> inputFluidHandler = LazyOptional.of(() -> this.inputTank);

    protected final ContainerData dataAccess = new ContainerData() {
        public int get(int pIndex) {
            return switch (pIndex) {
                case 0 -> BTCFillingMachineBlockEntity.this.progress;
                case 1 -> BTCFillingMachineBlockEntity.this.inputTank.getFluidAmount();
                case 2 -> BTCFillingMachineBlockEntity.this.recipeTicks;
                default -> 0;
            };
        }

        public void set(int pIndex, int pValue) {
            if (pIndex == 0) {
                BTCFillingMachineBlockEntity.this.progress = pValue;
            }
        }

        public int getCount() {
            return MAX_DATA_COUNT;
        }
    };

    private LazyOptional<?>[] itemHandlers = SidedInvWrapper.create(this, Direction.UP, Direction.DOWN, Direction.NORTH);

    public BTCFillingMachineBlockEntity(BlockPos pPos, BlockState pState) {
        super(MHBlockEntityTypes.BTC_FILLING_MACHINE_BLOCK_ENTITY.get(), pPos, pState);
    }

    public ContainerData getDataAccess() {
        return this.dataAccess;
    }

    public static void serverTick(Level pLevel, BlockPos pPos, BlockState pState, BTCFillingMachineBlockEntity blockEntity) {
        blockEntity.transferFromContainer();

        Optional<FillingRecipe> recipe = blockEntity.findRecipe();
        if (recipe.isPresent() && blockEntity.canHoldOutput(recipe.get())) {
            blockEntity.recipeTicks = recipe.get().getTicks();
            blockEntity.progress++;
            if (blockEntity.progress >= blockEntity.recipeTicks) {
                blockEntity.progress = 0;
                blockEntity.craft(recipe.get());
            }
        } else {
            blockEntity.progress = 0;
        }
    }

    private void transferFromContainer() {
        ItemStack container = this.items.get(SLOT_FILL_CONTAINER);
        if (container.isEmpty()) {
            return;
        }

        FluidActionResult probe = FluidUtil.tryEmptyContainer(container.copy(), this.inputTank, Integer.MAX_VALUE, null, false);
        if (!probe.isSuccess() || !this.canInsert(SLOT_EMPTY_CONTAINER, probe.getResult())) {
            return;
        }

        FluidActionResult done = FluidUtil.tryEmptyContainer(container, this.inputTank, Integer.MAX_VALUE, null, true);
        if (!done.isSuccess()) {
            return;
        }

        this.items.set(SLOT_FILL_CONTAINER, ItemStack.EMPTY);
        this.insert(SLOT_EMPTY_CONTAINER, done.getResult());
        this.setChanged();
    }

    private boolean canInsert(int slot, ItemStack stack) {
        if (stack.isEmpty()) {
            return false;
        }
        ItemStack current = this.items.get(slot);
        if (current.isEmpty()) {
            return true;
        }
        return ItemStack.isSameItemSameTags(current, stack) && current.getCount() + stack.getCount() <= current.getMaxStackSize();
    }

    private void insert(int slot, ItemStack stack) {
        if (stack.isEmpty()) {
            return;
        }
        ItemStack current = this.items.get(slot);
        if (current.isEmpty()) {
            this.items.set(slot, stack);
        } else {
            current.grow(stack.getCount());
        }
    }

    private Optional<FillingRecipe> findRecipe() {
        if (this.level == null) {
            return Optional.empty();
        }
        ItemStack can = this.items.get(SLOT_CAN);
        FluidStack fluid = this.inputTank.getFluid();
        for (FillingRecipe recipe : this.level.getRecipeManager().getAllRecipesFor(FillingRecipe.Type.INSTANCE)) {
            if (recipe.matches(can, fluid)) {
                return Optional.of(recipe);
            }
        }
        return Optional.empty();
    }

    private boolean canHoldOutput(FillingRecipe recipe) {
        ItemStack result = recipe.getResultItem(null);
        if (result.isEmpty()) {
            return false;
        }
        ItemStack current = this.items.get(SLOT_OUTPUT);
        if (current.isEmpty()) {
            return true;
        }
        return ItemStack.isSameItemSameTags(current, result)
                && current.getCount() + result.getCount() <= current.getMaxStackSize();
    }

    private void craft(FillingRecipe recipe) {
        this.inputTank.drain(recipe.getInputFluid().getAmount(), IFluidHandler.FluidAction.EXECUTE);
        this.items.get(SLOT_CAN).shrink(1);

        ItemStack result = recipe.getResultItem(null);
        ItemStack current = this.items.get(SLOT_OUTPUT);
        if (current.isEmpty()) {
            this.items.set(SLOT_OUTPUT, result);
        } else {
            current.grow(result.getCount());
        }
        this.setChanged();
    }

    @Override
    public void load(CompoundTag pTag) {
        super.load(pTag);
        this.items = NonNullList.withSize(SLOT_COUNT, ItemStack.EMPTY);
        ContainerHelper.loadAllItems(pTag, this.items);
        this.progress = pTag.getInt("Progress");
        this.inputTank.readFromNBT(pTag.getCompound("InputTank"));
    }

    @Override
    protected void saveAdditional(CompoundTag pTag) {
        super.saveAdditional(pTag);
        ContainerHelper.saveAllItems(pTag, this.items);
        pTag.putInt("Progress", this.progress);
        pTag.put("InputTank", this.inputTank.writeToNBT(new CompoundTag()));
    }

    private Direction facing() {
        return this.getBlockState().getValue(BTCFillingMachineBlock.FACING);
    }

    private final IFluidHandler fillOnlyHandler = new IFluidHandler() {
        @Override
        public int getTanks() {
            return 1;
        }

        @Override
        public FluidStack getFluidInTank(int tank) {
            return BTCFillingMachineBlockEntity.this.inputTank.getFluid();
        }

        @Override
        public int getTankCapacity(int tank) {
            return BTCFillingMachineBlockEntity.this.inputTank.getCapacity();
        }

        @Override
        public boolean isFluidValid(int tank, FluidStack stack) {
            return true;
        }

        @Override
        public int fill(FluidStack resource, FluidAction action) {
            return BTCFillingMachineBlockEntity.this.inputTank.fill(resource, action);
        }

        @Override
        public FluidStack drain(FluidStack resource, FluidAction action) {
            return FluidStack.EMPTY;
        }

        @Override
        public FluidStack drain(int maxDrain, FluidAction action) {
            return FluidStack.EMPTY;
        }
    };

    @Override
    public int[] getSlotsForFace(Direction pSide) {
        if (pSide == this.facing()) {
            return new int[0];
        }
        return new int[]{SLOT_CAN, SLOT_OUTPUT};
    }

    @Override
    public boolean canPlaceItemThroughFace(int pIndex, ItemStack pItemStack, @Nullable Direction pDirection) {
        return pDirection != null && pDirection != this.facing()
                && pIndex == SLOT_CAN && pItemStack.is(MHItems.BTC_CAN.get());
    }

    @Override
    public boolean canTakeItemThroughFace(int pIndex, ItemStack pStack, Direction pDirection) {
        return pDirection != this.facing() && pIndex == SLOT_OUTPUT;
    }

    @Override
    public int getContainerSize() {
        return SLOT_COUNT;
    }

    @Override
    public boolean isEmpty() {
        for (ItemStack itemstack : this.items) {
            if (!itemstack.isEmpty()) {
                return false;
            }
        }
        return true;
    }

    @Override
    public ItemStack getItem(int pSlot) {
        return this.items.get(pSlot);
    }

    @Override
    public ItemStack removeItem(int pSlot, int pAmount) {
        return ContainerHelper.removeItem(this.items, pSlot, pAmount);
    }

    @Override
    public ItemStack removeItemNoUpdate(int pSlot) {
        return ContainerHelper.takeItem(this.items, pSlot);
    }

    @Override
    public void setItem(int pSlot, ItemStack pStack) {
        this.items.set(pSlot, pStack);
        if (pStack.getCount() > this.getMaxStackSize()) {
            pStack.setCount(this.getMaxStackSize());
        }
        this.setChanged();
    }

    @Override
    public boolean stillValid(Player pPlayer) {
        return Container.stillValidBlockEntity(this, pPlayer);
    }

    @Override
    public void clearContent() {
        this.items.clear();
    }

    @Override
    public Component getDisplayName() {
        return Component.translatable("menu.min3halla.btc_filling_machine");
    }

    @Nullable
    @Override
    public AbstractContainerMenu createMenu(int pContainerId, Inventory pPlayerInventory, Player pPlayer) {
        if (pPlayer instanceof ServerPlayer serverPlayer) {
            serverPlayer.connection.send(ClientboundBlockEntityDataPacket.create(this));
        }
        return new BTCFillingMachineMenu(pContainerId, pPlayerInventory, this, this.dataAccess);
    }

    @Override
    public <T> LazyOptional<T> getCapability(Capability<T> cap, @Nullable Direction side) {
        if (!this.remove && side != null) {
            if (side == this.facing()) {
                return LazyOptional.empty();
            }
            if (cap == ForgeCapabilities.FLUID_HANDLER) {
                return LazyOptional.of(() -> this.fillOnlyHandler).cast();
            }
            if (cap == ForgeCapabilities.ITEM_HANDLER) {
                return LazyOptional.of(() -> new SidedInvWrapper(this, side)).cast();
            }
        }
        return super.getCapability(cap, side);
    }

    @Override
    public void invalidateCaps() {
        super.invalidateCaps();
        this.inputFluidHandler.invalidate();
        for (LazyOptional<?> itemHandler : itemHandlers) {
            itemHandler.invalidate();
        }
    }

    @Override
    public void reviveCaps() {
        super.reviveCaps();
        this.inputFluidHandler = LazyOptional.of(() -> this.inputTank);
        this.itemHandlers = SidedInvWrapper.create(this, Direction.UP, Direction.DOWN, Direction.NORTH);
    }

    @Override
    public ClientboundBlockEntityDataPacket getUpdatePacket() {
        return ClientboundBlockEntityDataPacket.create(this);
    }

    @Override
    public CompoundTag getUpdateTag() {
        return this.saveWithoutMetadata();
    }
}
