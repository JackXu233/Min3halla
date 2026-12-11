package cn.jacksigxu.min3halla.gui.menu;

import cn.jacksigxu.min3halla.block.entity.ExtractorBlockEntity;
import cn.jacksigxu.min3halla.init.MHMenuTypes;
import net.minecraft.world.Container;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraftforge.fluids.FluidUtil;

public class ExtractorMenu extends AbstractContainerMenu {

    public final ExtractorBlockEntity blockEntity;
    private final Container container;
    private final ContainerData containerData;
    protected final Level level;

    public static final int X_OFFSET = 0;
    public static final int Y_OFFSET = -1;

    public ExtractorMenu(int id, Inventory inventory, ExtractorBlockEntity blockEntity, ContainerData containerData) {
        super(MHMenuTypes.EXTRACTOR_MENU.get(), id);

        checkContainerSize(blockEntity, ExtractorBlockEntity.SLOT_COUNT);
        checkContainerDataCount(containerData, ExtractorBlockEntity.MAX_DATA_COUNT);

        this.blockEntity = blockEntity;
        this.container = blockEntity;
        this.containerData = containerData;
        this.level = inventory.player.level();

        this.addSlot(new InputSlot(container, ExtractorBlockEntity.SLOT_INPUT_1, 18, 33));
        this.addSlot(new InputSlot(container, ExtractorBlockEntity.SLOT_INPUT_2, 46, 33));
        this.addSlot(new DrainContainerSlot(container, ExtractorBlockEntity.SLOT_DRAIN_CONTAINER, 145, 18));
        this.addSlot(new OutputSlot(container, ExtractorBlockEntity.SLOT_FULL_CONTAINER, 145, 49));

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

    private static final int MACHINE_SLOTS = ExtractorBlockEntity.SLOT_COUNT;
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
            } else {
                boolean movedToContainerSlot = FluidUtil.getFluidHandler(itemstack1).isPresent()
                        && this.moveItemStackTo(itemstack1, ExtractorBlockEntity.SLOT_DRAIN_CONTAINER,
                        ExtractorBlockEntity.SLOT_DRAIN_CONTAINER + 1, false);
                if (!movedToContainerSlot && !this.moveItemStackTo(itemstack1, ExtractorBlockEntity.SLOT_INPUT_1,
                        ExtractorBlockEntity.SLOT_INPUT_2 + 1, false)) {
                    return ItemStack.EMPTY;
                }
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
        return ticks > 0 ? ticks : ExtractorMenu.DEFAULT_TICKS;
    }

    private static final int DEFAULT_TICKS = cn.jacksigxu.min3halla.recipe.ExtractingRecipe.DEFAULT_TICKS;

    public int getFluidAmount() {
        return this.containerData.get(1);
    }

    @Override
    public boolean stillValid(Player pPlayer) {
        return this.container.stillValid(pPlayer);
    }

    static class InputSlot extends Slot {
        public InputSlot(Container pContainer, int pSlot, int pX, int pY) {
            super(pContainer, pSlot, pX, pY);
        }

        public int getMaxStackSize() {
            return 64;
        }
    }

    static class DrainContainerSlot extends Slot {
        public DrainContainerSlot(Container pContainer, int pSlot, int pX, int pY) {
            super(pContainer, pSlot, pX, pY);
        }

        @Override
        public boolean mayPlace(ItemStack pStack) {
            return FluidUtil.getFluidHandler(pStack)
                    .map(handler -> handler.getFluidInTank(0).isEmpty() && handler.getTankCapacity(0) > 0)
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

        public int getMaxStackSize() {
            return 1;
        }
    }
}
