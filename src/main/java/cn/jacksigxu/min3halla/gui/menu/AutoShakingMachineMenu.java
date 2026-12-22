package cn.jacksigxu.min3halla.gui.menu;

import cn.jacksigxu.min3halla.block.entity.AutoShakingMachineBlockEntity;
import cn.jacksigxu.min3halla.init.MHItems;
import cn.jacksigxu.min3halla.init.MHMenuTypes;
import net.minecraft.world.Container;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

public class AutoShakingMachineMenu extends AbstractContainerMenu {

    public final AutoShakingMachineBlockEntity blockEntity;
    private final Container container;
    private final ContainerData containerData;
    protected final Level level;

    public static final int X_OFFSET = 0;
    public static final int Y_OFFSET = -1;

    public AutoShakingMachineMenu(int id, Inventory inventory, AutoShakingMachineBlockEntity blockEntity, ContainerData containerData) {
        super(MHMenuTypes.AUTO_SHAKING_MACHINE_MENU.get(), id);

        checkContainerSize(blockEntity, AutoShakingMachineBlockEntity.SLOT_COUNT);
        checkContainerDataCount(containerData, AutoShakingMachineBlockEntity.MAX_DATA_COUNT);

        this.blockEntity = blockEntity;
        this.container = blockEntity;
        this.containerData = containerData;
        this.level = inventory.player.level();

        this.addSlot(new ShakerSlot(container, AutoShakingMachineBlockEntity.SLOT_SHAKER, 40, 33));
        this.addSlot(new GlassSlot(container, AutoShakingMachineBlockEntity.SLOT_GLASS, 116, 15));
        this.addSlot(new OutputSlot(container, AutoShakingMachineBlockEntity.SLOT_OUTPUT, 116, 48));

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

    private static final int MACHINE_SLOTS = AutoShakingMachineBlockEntity.SLOT_COUNT;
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
            } else if (AutoShakingMachineBlockEntity.isValidShaker(itemstack1)) {
                if (!this.moveItemStackTo(itemstack1, AutoShakingMachineBlockEntity.SLOT_SHAKER,
                        AutoShakingMachineBlockEntity.SLOT_SHAKER + 1, false)) {
                    return ItemStack.EMPTY;
                }
            } else if (itemstack1.is(MHItems.WINE_GLASS.get())) {
                if (!this.moveItemStackTo(itemstack1, AutoShakingMachineBlockEntity.SLOT_GLASS,
                        AutoShakingMachineBlockEntity.SLOT_GLASS + 1, false)) {
                    return ItemStack.EMPTY;
                }
            } else {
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

    public static final int BUTTON_MODE = 0;
    public static final int BUTTON_EJECT = 1;

    @Override
    public boolean clickMenuButton(Player pPlayer, int pId) {
        if (!this.stillValid(pPlayer)) {
            return false;
        }
        if (pId == BUTTON_MODE) {
            this.blockEntity.toggleBlend();
            return true;
        }
        if (pId == BUTTON_EJECT) {
            this.blockEntity.toggleEject();
            return true;
        }
        return false;
    }

    public int getProgress() {
        return this.containerData.get(AutoShakingMachineBlockEntity.DATA_PROGRESS);
    }

    public int getMaxProgress() {
        int ticks = this.containerData.get(AutoShakingMachineBlockEntity.DATA_MAX_PROGRESS);
        return ticks > 0 ? ticks : AutoShakingMachineBlockEntity.MIX_TICKS;
    }

    public boolean isBlendMode() {
        return this.containerData.get(AutoShakingMachineBlockEntity.DATA_BLEND) != 0;
    }

    public boolean isEjectEnabled() {
        return this.containerData.get(AutoShakingMachineBlockEntity.DATA_EJECT) != 0;
    }

    @Override
    public boolean stillValid(Player pPlayer) {
        return this.container.stillValid(pPlayer);
    }

    static class ShakerSlot extends Slot {
        public ShakerSlot(Container pContainer, int pSlot, int pX, int pY) {
            super(pContainer, pSlot, pX, pY);
        }

        @Override
        public boolean mayPlace(ItemStack pStack) {
            return AutoShakingMachineBlockEntity.isValidShaker(pStack);
        }

        public int getMaxStackSize() {
            return 1;
        }
    }

    static class GlassSlot extends Slot {
        public GlassSlot(Container pContainer, int pSlot, int pX, int pY) {
            super(pContainer, pSlot, pX, pY);
        }

        @Override
        public boolean mayPlace(ItemStack pStack) {
            return pStack.is(MHItems.WINE_GLASS.get());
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
}
