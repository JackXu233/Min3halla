package cn.jacksigxu.min3halla.block.entity;

import cn.jacksigxu.min3halla.block.FermentBarrelBlock;
import cn.jacksigxu.min3halla.gui.menu.FermentBarrelMenu;
import cn.jacksigxu.min3halla.init.MHBlockEntityTypes;
import cn.jacksigxu.min3halla.network.MHNetwork;
import cn.jacksigxu.min3halla.network.message.FermentBarrelSyncPacket;
import cn.jacksigxu.min3halla.recipe.FermentingRecipe;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.NonNullList;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.Container;
import net.minecraft.world.ContainerHelper;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.WorldlyContainer;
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
import net.minecraftforge.network.PacketDistributor;
import org.jetbrains.annotations.Nullable;

import java.util.Optional;

public class FermentBarrelBlockEntity extends BlockEntity implements WorldlyContainer, MenuProvider {

    /** 配方要求的物品输入（箭头正上方） */
    public static final int SLOT_ITEM_INPUT = 0;
    /** A：放盛有液体的容器，把液体倒进输入罐 */
    public static final int SLOT_FILL_CONTAINER = 1;
    /** B：容纳 A 倒完后剩下的空容器，只能取出 */
    public static final int SLOT_EMPTY_CONTAINER = 2;
    /** C：放空容器，从输出罐装走液体 */
    public static final int SLOT_DRAIN_CONTAINER = 3;
    /** D：容纳 C 装满后的容器，只能取出 */
    public static final int SLOT_FULL_CONTAINER = 4;
    public static final int SLOT_COUNT = 5;

    public static final int PROGRESS_SCALE = 10_000;
    public static final int TANK_CAPACITY = 8000;

    /** 只同步进度；两个罐的内容走 {@link FermentBarrelSyncPacket}。 */
    public static final int MAX_DATA_COUNT = 1;

    private static final int[] SLOTS_FOR_UP = new int[]{SLOT_ITEM_INPUT, SLOT_FILL_CONTAINER, SLOT_DRAIN_CONTAINER};
    private static final int[] SLOTS_FOR_DOWN = new int[]{SLOT_EMPTY_CONTAINER, SLOT_FULL_CONTAINER};
    private static final int[] SLOTS_FOR_SIDES = new int[]{SLOT_ITEM_INPUT, SLOT_FILL_CONTAINER, SLOT_EMPTY_CONTAINER, SLOT_DRAIN_CONTAINER, SLOT_FULL_CONTAINER};

    protected NonNullList<ItemStack> items = NonNullList.withSize(SLOT_COUNT, ItemStack.EMPTY);

    public final FluidTank inputTank = new FluidTank(TANK_CAPACITY) {
        @Override
        protected void onContentsChanged() {
            FermentBarrelBlockEntity.this.setChanged();
        }
    };
    public final FluidTank outputTank = new FluidTank(TANK_CAPACITY) {
        @Override
        protected void onContentsChanged() {
            FermentBarrelBlockEntity.this.setChanged();
        }
    };

    /** 客户端渲染用的镜像（由 sync 包写入，服务端不使用） */
    public FluidStack clientInputFluid = FluidStack.EMPTY;
    public FluidStack clientOutputFluid = FluidStack.EMPTY;

    private FluidStack lastSyncedInput = FluidStack.EMPTY;
    private FluidStack lastSyncedOutput = FluidStack.EMPTY;

    private int progress;
    private int syncedProgress;
    @Nullable
    private ResourceLocation activeRecipeId;

    private LazyOptional<IFluidHandler> inputFluidHandler = LazyOptional.of(() -> this.inputTank);
    private LazyOptional<IFluidHandler> outputFluidHandler = LazyOptional.of(() -> this.outputTank);

    protected final ContainerData dataAccess = new ContainerData() {
        public int get(int pIndex) {
            return pIndex == 0 ? FermentBarrelBlockEntity.this.syncedProgress : 0;
        }

        public void set(int pIndex, int pValue) {
            if (pIndex == 0) {
                FermentBarrelBlockEntity.this.syncedProgress = pValue;
            }
        }

        public int getCount() {
            return MAX_DATA_COUNT;
        }
    };

    private LazyOptional<?>[] itemHandlers = SidedInvWrapper.create(this, Direction.UP, Direction.DOWN, Direction.NORTH);

    public FermentBarrelBlockEntity(BlockPos pPos, BlockState pState) {
        super(MHBlockEntityTypes.FERMENT_BARREL_BLOCK_ENTITY.get(), pPos, pState);
    }

    public ContainerData getDataAccess() {
        return this.dataAccess;
    }

    public static void serverTick(Level pLevel, BlockPos pPos, BlockState pState, FermentBarrelBlockEntity blockEntity) {
        blockEntity.transferFromContainer();
        blockEntity.transferToContainer();

        blockEntity.processRecipe();
        blockEntity.syncTanks();
    }

    private void processRecipe() {
        FermentingRecipe recipe = findRecipe().orElse(null);
        if (recipe == null || !canHoldOutput(recipe)) {
            if (progress != 0 || activeRecipeId != null) {
                progress = 0;
                syncedProgress = 0;
                activeRecipeId = null;
                setChanged();
            }
            return;
        }

        if (activeRecipeId != null && !activeRecipeId.equals(recipe.getId())) {
            progress = 0;
        }
        activeRecipeId = recipe.getId();
        // Compare before incrementing so even Integer.MAX_VALUE ticks cannot overflow.
        if (progress >= recipe.getTicks() - 1) {
            craft(recipe);
            progress = 0;
            activeRecipeId = null;
        } else {
            progress++;
        }
        syncedProgress = (int) ((long) progress * PROGRESS_SCALE / recipe.getTicks());
        setChanged();
    }

    /** 罐内容有变化时把数据推给客户端 */
    private void syncTanks() {
        FluidStack input = this.inputTank.getFluid();
        FluidStack output = this.outputTank.getFluid();
        if (this.lastSyncedInput.getAmount() == input.getAmount()
                && this.lastSyncedOutput.getAmount() == output.getAmount()
                && this.lastSyncedInput.getFluid() == input.getFluid()
                && this.lastSyncedOutput.getFluid() == output.getFluid()) {
            return;
        }

        this.lastSyncedInput = input.copy();
        this.lastSyncedOutput = output.copy();

        if (this.level instanceof ServerLevel serverLevel) {
            MHNetwork.CHANNEL.send(PacketDistributor.ALL.noArg(),
                    new FermentBarrelSyncPacket(this.worldPosition, input.copy(), output.copy()));
        }
    }

    /** A 槽：把容器里的液体倒进输入罐，剩下的空容器送进 B 槽 */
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

    /** C 槽：拿空容器去输出罐装液体，装满的容器送进 D 槽 */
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

    private Optional<FermentingRecipe> findRecipe() {
        if (this.level == null) {
            return Optional.empty();
        }
        ItemStack item = this.items.get(SLOT_ITEM_INPUT);
        FluidStack fluid = this.inputTank.getFluid();
        FermentingRecipe itemOnly = null;
        for (FermentingRecipe recipe : this.level.getRecipeManager().getAllRecipesFor(FermentingRecipe.Type.INSTANCE)) {
            if (!recipe.matches(item, fluid)) {
                continue;
            }
            if (!recipe.getInputFluid().isEmpty()) {
                return Optional.of(recipe);
            }
            if (itemOnly == null) {
                itemOnly = recipe;
            }
        }
        return Optional.ofNullable(itemOnly);
    }

    /** 输出罐能否再装下这个配方的产出 */
    private boolean canHoldOutput(FermentingRecipe recipe) {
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

    private void craft(FermentingRecipe recipe) {
        if (!recipe.getInputFluid().isEmpty()) {
            this.inputTank.drain(recipe.getInputFluid().getAmount(), IFluidHandler.FluidAction.EXECUTE);
        }
        if (recipe.hasItemInput()) {
            this.items.get(SLOT_ITEM_INPUT).shrink(1);
        }
        this.outputTank.fill(recipe.getOutputFluid().copy(), IFluidHandler.FluidAction.EXECUTE);
        this.setChanged();
    }

    @Override
    public void load(CompoundTag pTag) {
        super.load(pTag);
        this.items = NonNullList.withSize(SLOT_COUNT, ItemStack.EMPTY);
        ContainerHelper.loadAllItems(pTag, this.items);
        this.progress = Math.max(0, pTag.getInt("Progress"));
        this.activeRecipeId = pTag.contains("ActiveRecipe") ? ResourceLocation.tryParse(pTag.getString("ActiveRecipe")) : null;
        this.inputTank.readFromNBT(pTag.getCompound("InputTank"));
        this.outputTank.readFromNBT(pTag.getCompound("OutputTank"));
    }

    @Override
    protected void saveAdditional(CompoundTag pTag) {
        super.saveAdditional(pTag);
        ContainerHelper.saveAllItems(pTag, this.items);
        pTag.putInt("Progress", this.progress);
        if (activeRecipeId != null) {
            pTag.putString("ActiveRecipe", activeRecipeId.toString());
        }
        pTag.put("InputTank", this.inputTank.writeToNBT(new CompoundTag()));
        pTag.put("OutputTank", this.outputTank.writeToNBT(new CompoundTag()));
    }

    private Direction facing() {
        return this.getBlockState().getValue(FermentBarrelBlock.FACING);
    }

    private final IFluidHandler combinedFluidHandler = new IFluidHandler() {
        @Override
        public int getTanks() {
            return 2;
        }

        @Override
        public FluidStack getFluidInTank(int tank) {
            return tank == 0 ? FermentBarrelBlockEntity.this.inputTank.getFluid()
                    : FermentBarrelBlockEntity.this.outputTank.getFluid();
        }

        @Override
        public int getTankCapacity(int tank) {
            return tank == 0 ? FermentBarrelBlockEntity.this.inputTank.getCapacity()
                    : FermentBarrelBlockEntity.this.outputTank.getCapacity();
        }

        @Override
        public boolean isFluidValid(int tank, FluidStack stack) {
            return tank == 0 && FermentBarrelBlockEntity.this.inputTank.isFluidValid(tank, stack);
        }

        @Override
        public int fill(FluidStack resource, FluidAction action) {
            return FermentBarrelBlockEntity.this.inputTank.fill(resource, action);
        }

        @Override
        public FluidStack drain(FluidStack resource, FluidAction action) {
            return FermentBarrelBlockEntity.this.outputTank.drain(resource, action);
        }

        @Override
        public FluidStack drain(int maxDrain, FluidAction action) {
            return FermentBarrelBlockEntity.this.outputTank.drain(maxDrain, action);
        }
    };

    @Override
    public int[] getSlotsForFace(Direction pSide) {
        if (pSide == this.facing()) {
            return new int[0];
        }
        return new int[]{SLOT_ITEM_INPUT};
    }

    @Override
    public boolean canPlaceItemThroughFace(int pIndex, ItemStack pItemStack, @Nullable Direction pDirection) {
        return pDirection != null && pDirection != this.facing() && pIndex == SLOT_ITEM_INPUT;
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
        return Component.translatable("menu.min3halla.ferment_barrel");
    }

    @Nullable
    @Override
    public AbstractContainerMenu createMenu(int pContainerId, Inventory pPlayerInventory, Player pPlayer) {
        // 打开界面前先推一次罐内容：区块加载之前发出的同步包会被客户端直接丢弃，
        // 只靠「内容变化才发」会导致第一次打开界面看不到液柱。
        if (pPlayer instanceof ServerPlayer serverPlayer) {
            MHNetwork.CHANNEL.send(PacketDistributor.PLAYER.with(() -> serverPlayer),
                    new FermentBarrelSyncPacket(this.worldPosition,
                            this.inputTank.getFluid().copy(), this.outputTank.getFluid().copy()));
        }
        return new FermentBarrelMenu(pContainerId, pPlayerInventory, this, this.dataAccess);
    }

    @Override
    public <T> LazyOptional<T> getCapability(Capability<T> cap, @Nullable Direction side) {
        if (!this.remove && side != null) {
            if (side == this.facing()) {
                return LazyOptional.empty();
            }
            if (cap == ForgeCapabilities.FLUID_HANDLER) {
                return LazyOptional.of(() -> this.combinedFluidHandler).cast();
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
        this.outputFluidHandler.invalidate();
        for (LazyOptional<?> itemHandler : itemHandlers) {
            itemHandler.invalidate();
        }
    }

    @Override
    public void reviveCaps() {
        super.reviveCaps();
        this.inputFluidHandler = LazyOptional.of(() -> this.inputTank);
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
