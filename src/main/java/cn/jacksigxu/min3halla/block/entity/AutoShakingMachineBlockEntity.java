package cn.jacksigxu.min3halla.block.entity;

import cn.jacksigxu.min3halla.block.AutoShakingMachineBlock;
import cn.jacksigxu.min3halla.gui.menu.AutoShakingMachineMenu;
import cn.jacksigxu.min3halla.init.MHBlockEntityTypes;
import cn.jacksigxu.min3halla.init.MHItems;
import cn.jacksigxu.min3halla.item.ShakerItem;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.NonNullList;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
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
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraftforge.common.capabilities.Capability;
import net.minecraftforge.common.capabilities.ForgeCapabilities;
import net.minecraftforge.common.util.LazyOptional;
import net.minecraftforge.items.IItemHandler;
import net.minecraftforge.items.wrapper.SidedInvWrapper;
import org.jetbrains.annotations.Nullable;

public class AutoShakingMachineBlockEntity extends BlockEntity implements WorldlyContainer, MenuProvider {

    public static final int SLOT_SHAKER = 0;
    public static final int SLOT_GLASS = 1;
    public static final int SLOT_OUTPUT = 2;
    public static final int SLOT_COUNT = 3;

    public static final int MIX_TICKS = 100;
    public static final int BLEND_TICKS = 200;

    public static final int DATA_PROGRESS = 0;
    public static final int DATA_MAX_PROGRESS = 1;
    public static final int DATA_BLEND = 2;
    public static final int DATA_EJECT = 3;
    public static final int MAX_DATA_COUNT = 4;

    protected NonNullList<ItemStack> items = NonNullList.withSize(SLOT_COUNT, ItemStack.EMPTY);

    private int progress = 0;
    private boolean blend = false;
    private boolean ejectShaker = true;

    protected final ContainerData dataAccess = new ContainerData() {
        @Override
        public int get(int pIndex) {
            return switch (pIndex) {
                case DATA_PROGRESS -> AutoShakingMachineBlockEntity.this.progress;
                case DATA_MAX_PROGRESS -> AutoShakingMachineBlockEntity.this.getRequiredTicks();
                case DATA_BLEND -> AutoShakingMachineBlockEntity.this.blend ? 1 : 0;
                case DATA_EJECT -> AutoShakingMachineBlockEntity.this.ejectShaker ? 1 : 0;
                default -> 0;
            };
        }

        @Override
        public void set(int pIndex, int pValue) {
            if (pIndex == DATA_PROGRESS) {
                AutoShakingMachineBlockEntity.this.progress = pValue;
            } else if (pIndex == DATA_BLEND) {
                AutoShakingMachineBlockEntity.this.blend = pValue != 0;
            } else if (pIndex == DATA_EJECT) {
                AutoShakingMachineBlockEntity.this.ejectShaker = pValue != 0;
            }
        }

        @Override
        public int getCount() {
            return MAX_DATA_COUNT;
        }
    };

    public AutoShakingMachineBlockEntity(BlockPos pPos, BlockState pState) {
        super(MHBlockEntityTypes.AUTO_SHAKING_MACHINE_BLOCK_ENTITY.get(), pPos, pState);
    }

    public ContainerData getDataAccess() {
        return this.dataAccess;
    }

    public static boolean isValidShaker(ItemStack stack) {
        return stack.is(MHItems.SHAKER_POT.get()) && !ShakerItem.isFinished(stack) && ShakerItem.hasIngredients(stack);
    }

    public static boolean isEmptyShaker(ItemStack stack) {
        return stack.is(MHItems.SHAKER_POT.get()) && !ShakerItem.isFinished(stack) && !ShakerItem.hasIngredients(stack);
    }

    public static boolean isGlass(ItemStack stack) {
        return stack.is(MHItems.WINE_GLASS.get());
    }

    public int getRequiredTicks() {
        return this.blend ? BLEND_TICKS : MIX_TICKS;
    }

    public void toggleBlend() {
        this.blend = !this.blend;
        this.progress = 0;
        this.setChanged();
        this.syncBlockState();
    }

    public void toggleEject() {
        this.ejectShaker = !this.ejectShaker;
        this.setChanged();
        this.syncBlockState();
    }

    private void syncBlockState() {
        if (this.level == null || this.level.isClientSide) {
            return;
        }
        BlockState state = this.getBlockState();
        BlockState updated = state
                .setValue(AutoShakingMachineBlock.BLEND, this.blend)
                .setValue(AutoShakingMachineBlock.EJECT, this.ejectShaker);
        if (updated != state) {
            this.level.setBlock(this.worldPosition, updated, Block.UPDATE_ALL);
        }
    }

    @Override
    public void onLoad() {
        super.onLoad();
        this.syncBlockState();
    }

    public static void serverTick(Level pLevel, BlockPos pPos, BlockState pState, AutoShakingMachineBlockEntity blockEntity) {
        blockEntity.tick(pLevel);
    }

    private void tick(Level level) {
        if (level.hasNeighborSignal(this.worldPosition)) {
            if (this.progress != 0) {
                this.progress = 0;
                this.setChanged();
            }
            return;
        }

        if (this.progress >= this.getRequiredTicks() && !ShakerItem.isFinished(this.items.get(SLOT_SHAKER))) {
            this.progress = 0;
            this.setChanged();
        }

        this.transferWithAbove(level);
        ItemStack shaker = this.items.get(SLOT_SHAKER);
        ItemStack glass = this.items.get(SLOT_GLASS);

        if (ShakerItem.isFinished(shaker)) {
            int required = this.getRequiredTicks();
            boolean changed = false;
            if (this.progress < required) {
                this.progress = required;
                changed = true;
            }
            if (this.tryOutput(shaker, glass)) {
                this.progress = 0;
                changed = true;
            }
            if (changed) {
                this.setChanged();
            }
            return;
        }

        if (!isValidShaker(shaker) || !isGlass(glass)) {
            if (this.progress != 0) {
                this.progress = 0;
                this.setChanged();
            }
            return;
        }

        this.progress++;
        if (this.progress >= this.getRequiredTicks()) {
            this.progress = this.getRequiredTicks();
            ShakerItem.finishShake(shaker, level, null, this.blend ? ShakerItem.BLEND_PROGRESS : ShakerItem.MIX_PROGRESS);
            if (ShakerItem.isFinished(shaker)) {
                if (this.tryOutput(shaker, glass)) {
                    this.progress = 0;
                }
            } else {
                this.progress = 0;
            }
        }
        this.setChanged();
    }

    private boolean tryOutput(ItemStack shaker, ItemStack glass) {
        if (!isGlass(glass)) {
            return false;
        }
        ItemStack drink = ShakerItem.getResult(shaker);
        if (drink.isEmpty() || !this.canInsertOutput(drink)) {
            return false;
        }
        glass.shrink(1);
        if (glass.isEmpty()) {
            this.items.set(SLOT_GLASS, ItemStack.EMPTY);
        }
        this.insertOutput(drink);
        ShakerItem.resetAfterPour(shaker);
        this.setChanged();
        return true;
    }

    private void transferWithAbove(Level level) {
        BlockEntity aboveEntity = level.getBlockEntity(this.worldPosition.above());
        if (aboveEntity == null) {
            return;
        }
        IItemHandler above = aboveEntity.getCapability(ForgeCapabilities.ITEM_HANDLER, Direction.DOWN).orElse(null);
        if (above == null) {
            return;
        }

        ItemStack shaker = this.items.get(SLOT_SHAKER);
        if (this.ejectShaker && isEmptyShaker(shaker)) {
            for (int i = 0; i < above.getSlots(); i++) {
                ItemStack remainder = above.insertItem(i, shaker, false);
                if (remainder.getCount() != shaker.getCount()) {
                    this.items.set(SLOT_SHAKER, remainder.isEmpty() ? ItemStack.EMPTY : remainder);
                    this.setChanged();
                    break;
                }
            }
        }

        if (this.items.get(SLOT_SHAKER).isEmpty()) {
            for (int i = 0; i < above.getSlots(); i++) {
                ItemStack candidate = above.extractItem(i, 1, true);
                if (isValidShaker(candidate)) {
                    ItemStack extracted = above.extractItem(i, 1, false);
                    if (!extracted.isEmpty()) {
                        this.items.set(SLOT_SHAKER, extracted);
                        this.setChanged();
                    }
                    break;
                }
            }
        }
    }

    private boolean canInsertOutput(ItemStack drink) {
        ItemStack output = this.items.get(SLOT_OUTPUT);
        if (output.isEmpty()) {
            return true;
        }
        return ItemStack.isSameItemSameTags(output, drink)
                && output.getCount() + drink.getCount() <= output.getMaxStackSize();
    }

    private void insertOutput(ItemStack drink) {
        ItemStack output = this.items.get(SLOT_OUTPUT);
        if (output.isEmpty()) {
            this.items.set(SLOT_OUTPUT, drink.copy());
        } else {
            output.grow(drink.getCount());
        }
    }

    private Direction facing() {
        return this.getBlockState().getValue(AutoShakingMachineBlock.FACING);
    }

    @Override
    public int[] getSlotsForFace(Direction pSide) {
        if (pSide == this.facing()) {
            return new int[0];
        }
        if (pSide == Direction.UP) {
            return new int[]{SLOT_SHAKER};
        }
        return new int[]{SLOT_GLASS, SLOT_OUTPUT};
    }

    @Override
    public boolean canPlaceItemThroughFace(int pIndex, ItemStack pItemStack, @Nullable Direction pDirection) {
        if (pDirection == null || pDirection == this.facing()) {
            return false;
        }
        if (pDirection == Direction.UP) {
            return pIndex == SLOT_SHAKER && isValidShaker(pItemStack);
        }
        return pIndex == SLOT_GLASS && isGlass(pItemStack);
    }

    @Override
    public boolean canTakeItemThroughFace(int pIndex, ItemStack pStack, Direction pDirection) {
        if (pDirection == null || pDirection == this.facing()) {
            return false;
        }
        if (pDirection == Direction.UP) {
            return pIndex == SLOT_SHAKER && isEmptyShaker(pStack);
        }
        return pIndex == SLOT_OUTPUT;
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
        return Component.translatable("menu.min3halla.auto_shaking_machine");
    }

    @Nullable
    @Override
    public AbstractContainerMenu createMenu(int pContainerId, Inventory pPlayerInventory, Player pPlayer) {
        return new AutoShakingMachineMenu(pContainerId, pPlayerInventory, this, this.dataAccess);
    }

    @Override
    public <T> LazyOptional<T> getCapability(Capability<T> cap, @Nullable Direction side) {
        if (!this.remove && side != null && cap == ForgeCapabilities.ITEM_HANDLER) {
            if (side == this.facing()) {
                return LazyOptional.empty();
            }
            return LazyOptional.of(() -> new SidedInvWrapper(this, side)).cast();
        }
        return super.getCapability(cap, side);
    }

    @Override
    protected void saveAdditional(CompoundTag pTag) {
        super.saveAdditional(pTag);
        ContainerHelper.saveAllItems(pTag, this.items);
        pTag.putInt("Progress", this.progress);
        pTag.putBoolean("Blend", this.blend);
        pTag.putBoolean("Eject", this.ejectShaker);
    }

    @Override
    public void load(CompoundTag pTag) {
        super.load(pTag);
        this.items = NonNullList.withSize(SLOT_COUNT, ItemStack.EMPTY);
        ContainerHelper.loadAllItems(pTag, this.items);
        this.progress = pTag.getInt("Progress");
        this.blend = pTag.getBoolean("Blend");
        this.ejectShaker = !pTag.contains("Eject") || pTag.getBoolean("Eject");
    }
}
