package cn.jacksigxu.min3halla.block.entity;

import cn.jacksigxu.min3halla.block.ExtractorBlock;
import cn.jacksigxu.min3halla.gui.menu.ExtractorMenu;
import cn.jacksigxu.min3halla.init.MHBlockEntityTypes;
import cn.jacksigxu.min3halla.recipe.ExtractingRecipe;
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

public class ExtractorBlockEntity extends BlockEntity implements WorldlyContainer, MenuProvider {

    public static final int SLOT_INPUT_1 = 0;
    public static final int SLOT_INPUT_2 = 1;
    public static final int SLOT_DRAIN_CONTAINER = 2;
    public static final int SLOT_FULL_CONTAINER = 3;
    public static final int SLOT_COUNT = 4;

    public static final int TANK_CAPACITY = 8000;

    public static final int MAX_DATA_COUNT = 3;

    private static final int[] SLOTS_FOR_UP = new int[]{SLOT_INPUT_1, SLOT_INPUT_2};
    private static final int[] SLOTS_FOR_DOWN = new int[]{SLOT_FULL_CONTAINER};
    private static final int[] SLOTS_FOR_SIDES = new int[]{SLOT_INPUT_1, SLOT_INPUT_2, SLOT_DRAIN_CONTAINER, SLOT_FULL_CONTAINER};

    protected NonNullList<ItemStack> items = NonNullList.withSize(SLOT_COUNT, ItemStack.EMPTY);

    public final FluidTank outputTank = new FluidTank(TANK_CAPACITY) {
        @Override
        protected void onContentsChanged() {
            ExtractorBlockEntity.this.setChanged();
            if (ExtractorBlockEntity.this.level != null
                    && !ExtractorBlockEntity.this.level.isClientSide) {
                ExtractorBlockEntity.this.level.sendBlockUpdated(
                        ExtractorBlockEntity.this.worldPosition,
                        ExtractorBlockEntity.this.getBlockState(),
                        ExtractorBlockEntity.this.getBlockState(), 3);
            }
        }
    };

    private int progress = 0;
    private int recipeTicks = ExtractingRecipe.DEFAULT_TICKS;

    private LazyOptional<IFluidHandler> outputFluidHandler = LazyOptional.of(() -> this.outputTank);

    protected final ContainerData dataAccess = new ContainerData() {
        public int get(int pIndex) {
            return switch (pIndex) {
                case 0 -> ExtractorBlockEntity.this.progress;
                case 1 -> ExtractorBlockEntity.this.outputTank.getFluidAmount();
                case 2 -> ExtractorBlockEntity.this.recipeTicks;
                default -> 0;
            };
        }

        public void set(int pIndex, int pValue) {
            if (pIndex == 0) {
                ExtractorBlockEntity.this.progress = pValue;
            }
        }

        public int getCount() {
            return MAX_DATA_COUNT;
        }
    };

    private LazyOptional<?>[] itemHandlers = SidedInvWrapper.create(this, Direction.UP, Direction.DOWN, Direction.NORTH);

    public ExtractorBlockEntity(BlockPos pPos, BlockState pState) {
        super(MHBlockEntityTypes.EXTRACTOR_BLOCK_ENTITY.get(), pPos, pState);
    }

    public ContainerData getDataAccess() {
        return this.dataAccess;
    }

    public static void serverTick(Level pLevel, BlockPos pPos, BlockState pState, ExtractorBlockEntity blockEntity) {
        blockEntity.transferToContainer();

        Optional<ExtractingRecipe> recipe = blockEntity.findRecipe();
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

    private void transferToContainer() {
        ItemStack container = this.items.get(SLOT_DRAIN_CONTAINER);
        if (container.isEmpty() || this.outputTank.isEmpty()) {
            return;
        }

        FluidActionResult probe = FluidUtil.tryFillContainer(container.copy(), this.outputTank, Integer.MAX_VALUE, null, false);
        if (!probe.isSuccess() || !this.canInsert(SLOT_FULL_CONTAINER, probe.getResult())) {
            return;
        }

        FluidActionResult done = FluidUtil.tryFillContainer(container, this.outputTank, Integer.MAX_VALUE, null, true);
        if (!done.isSuccess()) {
            return;
        }

        this.items.set(SLOT_DRAIN_CONTAINER, ItemStack.EMPTY);
        this.insert(SLOT_FULL_CONTAINER, done.getResult());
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

    private Optional<ExtractingRecipe> findRecipe() {
        if (this.level == null) {
            return Optional.empty();
        }
        ItemStack first = this.items.get(SLOT_INPUT_1);
        ItemStack second = this.items.get(SLOT_INPUT_2);
        for (ExtractingRecipe recipe : this.level.getRecipeManager().getAllRecipesFor(ExtractingRecipe.Type.INSTANCE)) {
            if (recipe.matches(first, second)) {
                return Optional.of(recipe);
            }
        }
        return Optional.empty();
    }

    private boolean canHoldOutput(ExtractingRecipe recipe) {
        FluidStack output = recipe.getOutputFluid();
        if (output.isEmpty()) {
            return false;
        }
        FluidStack current = this.outputTank.getFluid();
        if (!current.isEmpty() && current.getFluid() != output.getFluid()) {
            return false;
        }
        return this.outputTank.getFluidAmount() + output.getAmount() <= this.outputTank.getCapacity();
    }

    private void craft(ExtractingRecipe recipe) {
        this.items.get(SLOT_INPUT_1).shrink(1);
        this.items.get(SLOT_INPUT_2).shrink(1);
        this.outputTank.fill(recipe.getOutputFluid().copy(), IFluidHandler.FluidAction.EXECUTE);
        this.setChanged();
    }

    @Override
    public void load(CompoundTag pTag) {
        super.load(pTag);
        this.items = NonNullList.withSize(SLOT_COUNT, ItemStack.EMPTY);
        ContainerHelper.loadAllItems(pTag, this.items);
        this.progress = pTag.getInt("Progress");
        this.outputTank.readFromNBT(pTag.getCompound("OutputTank"));
    }

    @Override
    protected void saveAdditional(CompoundTag pTag) {
        super.saveAdditional(pTag);
        ContainerHelper.saveAllItems(pTag, this.items);
        pTag.putInt("Progress", this.progress);
        pTag.put("OutputTank", this.outputTank.writeToNBT(new CompoundTag()));
    }

    private Direction facing() {
        return this.getBlockState().getValue(ExtractorBlock.FACING);
    }

    private final IFluidHandler drainOnlyHandler = new IFluidHandler() {
        @Override
        public int getTanks() {
            return 1;
        }

        @Override
        public FluidStack getFluidInTank(int tank) {
            return ExtractorBlockEntity.this.outputTank.getFluid();
        }

        @Override
        public int getTankCapacity(int tank) {
            return ExtractorBlockEntity.this.outputTank.getCapacity();
        }

        @Override
        public boolean isFluidValid(int tank, FluidStack stack) {
            return false;
        }

        @Override
        public int fill(FluidStack resource, FluidAction action) {
            return 0;
        }

        @Override
        public FluidStack drain(FluidStack resource, FluidAction action) {
            return ExtractorBlockEntity.this.outputTank.drain(resource, action);
        }

        @Override
        public FluidStack drain(int maxDrain, FluidAction action) {
            return ExtractorBlockEntity.this.outputTank.drain(maxDrain, action);
        }
    };

    @Override
    public int[] getSlotsForFace(Direction pSide) {
        Direction facing = this.facing();
        if (pSide == facing.getClockWise()) {
            return new int[]{SLOT_INPUT_1};
        }
        if (pSide == facing.getCounterClockWise()) {
            return new int[]{SLOT_INPUT_2};
        }
        return new int[0];
    }

    @Override
    public boolean canPlaceItemThroughFace(int pIndex, ItemStack pItemStack, @Nullable Direction pDirection) {
        Direction facing = this.facing();
        if (pDirection == facing.getClockWise()) {
            return pIndex == SLOT_INPUT_1;
        }
        if (pDirection == facing.getCounterClockWise()) {
            return pIndex == SLOT_INPUT_2;
        }
        return false;
    }

    @Override
    public boolean canTakeItemThroughFace(int pIndex, ItemStack pStack, Direction pDirection) {
        return false;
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
        return Component.translatable("menu.min3halla.extractor");
    }

    @Nullable
    @Override
    public AbstractContainerMenu createMenu(int pContainerId, Inventory pPlayerInventory, Player pPlayer) {
        if (pPlayer instanceof ServerPlayer serverPlayer) {
            serverPlayer.connection.send(ClientboundBlockEntityDataPacket.create(this));
        }
        return new ExtractorMenu(pContainerId, pPlayerInventory, this, this.dataAccess);
    }

    @Override
    public <T> LazyOptional<T> getCapability(Capability<T> cap, @Nullable Direction side) {
        if (!this.remove && side != null) {
            Direction facing = this.facing();
            if (side == Direction.UP || side == Direction.DOWN || side == facing.getOpposite()) {
                if (cap == ForgeCapabilities.FLUID_HANDLER) {
                    return LazyOptional.of(() -> this.drainOnlyHandler).cast();
                }
                return LazyOptional.empty();
            }
            if (side == facing.getCounterClockWise() || side == facing.getClockWise()) {
                if (cap == ForgeCapabilities.ITEM_HANDLER) {
                    return LazyOptional.of(() -> new SidedInvWrapper(this, side)).cast();
                }
                return LazyOptional.empty();
            }
        }
        return super.getCapability(cap, side);
    }

    @Override
    public void invalidateCaps() {
        super.invalidateCaps();
        this.outputFluidHandler.invalidate();
        for (LazyOptional<?> itemHandler : itemHandlers) {
            itemHandler.invalidate();
        }
    }

    @Override
    public void reviveCaps() {
        super.reviveCaps();
        this.outputFluidHandler = LazyOptional.of(() -> this.outputTank);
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
