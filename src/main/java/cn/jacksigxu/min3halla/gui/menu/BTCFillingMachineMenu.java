package cn.jacksigxu.min3halla.gui.menu;

import cn.jacksigxu.min3halla.block.entity.BTCFillingMachineBlockEntity;
import cn.jacksigxu.min3halla.init.MHItems;
import cn.jacksigxu.min3halla.init.MHMenuTypes;
import cn.jacksigxu.min3halla.recipe.FillingRecipe;
import net.minecraft.world.Container;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.inventory.SimpleContainerData;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraftforge.fluids.FluidUtil;

public class BTCFillingMachineMenu extends AbstractContainerMenu {

    public final BTCFillingMachineBlockEntity blockEntity;
    private final Container container;
    private final ContainerData containerData;
    protected final Level level;

    public static final int X_OFFSET = 0;
    public static final int Y_OFFSET = -1;

    public BTCFillingMachineMenu(int id, Inventory inventory, BTCFillingMachineBlockEntity blockEntity, ContainerData containerData) {
        super(MHMenuTypes.BTC_FILLING_MACHINE_MENU.get(), id);

        checkContainerSize(blockEntity, BTCFillingMachineBlockEntity.SLOT_COUNT);
        checkContainerDataCount(containerData, BTCFillingMachineBlockEntity.MAX_DATA_COUNT);

        this.blockEntity = blockEntity;
        this.container = blockEntity;
        this.containerData = containerData;
        this.level = inventory.player.level();

        this.addSlot(new FillContainerSlot(container, BTCFillingMachineBlockEntity.SLOT_FILL_CONTAINER, 20, 18));
        this.addSlot(new OutputSlot(container, BTCFillingMachineBlockEntity.SLOT_EMPTY_CONTAINER, 20, 49));
        this.addSlot(new CanSlot(container, BTCFillingMachineBlockEntity.SLOT_CAN, 124, 15));
        this.addSlot(new ResultSlot(container, BTCFillingMachineBlockEntity.SLOT_OUTPUT, 124, 48));

        this.addDataSlots(containerData);

        for (int i = 0; i < 3; ++i) {
            for (int j = 0; j < 9; ++j) {
                this.addSlot(new Slot(inventory, j + i * 9 + 9, 8 + j * 18 + X_OFFSET, 84 + i * 18 + Y_OFFSET));
            }
        }

        for (int k = 0; k < 9; ++k) {
            this.addSlot(new Slot(inventory, k, 8 + k * 18 + X_OFFSET, 142 + Y_OFFSET));
        }
    }

    private static final int MACHINE_SLOTS = BTCFillingMachineBlockEntity.SLOT_COUNT;
    private static final int PLAYER_START = MACHINE_SLOTS;
    private static final int PLAYER_END = MACHINE_SLOTS + 36;

    @Override
    public ItemStack quickMoveStack(Player pPlayer, int pIndex) {
        ItemStack itemStack = ItemStack.EMPTY;
        Slot slot = this.slots.get(pIndex);
        if (slot.hasItem()) {
            ItemStack itemstack1 = slot.getItem();
            itemStack = itemstack1.copy();

            if (pIndex < MACHINE_SLOTS) {
                if (!this.moveItemStackTo(itemstack1, PLAYER_START, PLAYER_END, true)) {
                    return ItemStack.EMPTY;
                }
            } else if (itemstack1.is(MHItems.BTC_CAN.get())) {
                if (!this.moveItemStackTo(itemstack1, BTCFillingMachineBlockEntity.SLOT_CAN,
                        BTCFillingMachineBlockEntity.SLOT_CAN + 1, false)) {
                    return ItemStack.EMPTY;
                }
            } else if (FluidUtil.getFluidHandler(itemstack1).isPresent()) {
                if (!this.moveItemStackTo(itemstack1, 0, MACHINE_SLOTS, false)) {
                    return ItemStack.EMPTY;
                }
            } else if (!this.moveItemStackTo(itemstack1, 0, MACHINE_SLOTS, false)) {
                return ItemStack.EMPTY;
            }

            if (itemstack1.isEmpty()) {
                slot.setByPlayer(ItemStack.EMPTY);
            } else {
                slot.setChanged();
            }

            if (itemstack1.getCount() == itemStack.getCount()) {
                return ItemStack.EMPTY;
            }

            slot.onTake(pPlayer, itemstack1);
        }

        return itemStack;
    }

    public int getProgress() {
        return this.containerData.get(0);
    }

    public int getMaxProgress() {
        int ticks = this.containerData.get(2);
        return ticks > 0 ? ticks : FillingRecipe.DEFAULT_TICKS;
    }

    public int getFluidAmount() {
        return this.containerData.get(1);
    }

    @Override
    public boolean stillValid(Player pPlayer) {
        return this.container.stillValid(pPlayer);
    }

    static class FillContainerSlot extends Slot {
        public FillContainerSlot(Container pContainer, int pSlot, int pX, int pY) {
            super(pContainer, pSlot, pX, pY);
        }

        @Override
        public boolean mayPlace(ItemStack pStack) {
            return FluidUtil.getFluidHandler(pStack)
                    .map(handler -> !handler.getFluidInTank(0).isEmpty())
                    .orElse(false);
        }

        public int getMaxStackSize() {
            return 1;
        }
    }

    static class OutputSlot extends Slot {
        public OutputSlot(Container pContainer, int pSlot, int pX, int pY) {
            super(pContainer, pSlot, pX, pY);
        }

        @Override
        public boolean mayPlace(ItemStack pStack) {
            return false;
        }
    }

    static class CanSlot extends Slot {
        public CanSlot(Container pContainer, int pSlot, int pX, int pY) {
            super(pContainer, pSlot, pX, pY);
        }

        @Override
        public boolean mayPlace(ItemStack pStack) {
            return pStack.is(MHItems.BTC_CAN.get());
        }
    }

    static class ResultSlot extends Slot {
        public ResultSlot(Container pContainer, int pSlot, int pX, int pY) {
            super(pContainer, pSlot, pX, pY);
        }

        @Override
        public boolean mayPlace(ItemStack pStack) {
            return false;
        }
    }
}
