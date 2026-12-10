package cn.jacksigxu.min3halla.gui.menu;

import cn.jacksigxu.min3halla.block.entity.FermentBarrelBlockEntity;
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

public class FermentBarrelMenu extends AbstractContainerMenu {

    public final FermentBarrelBlockEntity blockEntity;
    private final ContainerData containerData;
    protected final Level level;

    public static final int X_OFFSET = 0;
    public static final int Y_OFFSET = -1;

    public FermentBarrelMenu(int id, Inventory inventory, FermentBarrelBlockEntity blockEntity, ContainerData containerData) {
        super(MHMenuTypes.FERMENT_BARREL_MENU.get(), id);

        checkContainerSize(blockEntity, FermentBarrelBlockEntity.SLOT_COUNT);
        checkContainerDataCount(containerData, FermentBarrelBlockEntity.MAX_DATA_COUNT);

        this.blockEntity = blockEntity;
        this.containerData = containerData;
        this.level = inventory.player.level();

        this.addSlot(new ItemInputSlot(blockEntity, FermentBarrelBlockEntity.SLOT_ITEM_INPUT, 80, 12));
        this.addSlot(new FillContainerSlot(blockEntity, FermentBarrelBlockEntity.SLOT_FILL_CONTAINER, 14, 18));
        this.addSlot(new OutputSlot(blockEntity, FermentBarrelBlockEntity.SLOT_EMPTY_CONTAINER, 14, 49));
        this.addSlot(new DrainContainerSlot(blockEntity, FermentBarrelBlockEntity.SLOT_DRAIN_CONTAINER, 146, 18));
        this.addSlot(new OutputSlot(blockEntity, FermentBarrelBlockEntity.SLOT_FULL_CONTAINER, 146, 49));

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

    private static final int MACHINE_SLOTS = FermentBarrelBlockEntity.SLOT_COUNT;
    private static final int PLAYER_START = MACHINE_SLOTS;
    private static final int PLAYER_END = MACHINE_SLOTS + 36;

    @Override
    public ItemStack quickMoveStack(Player pPlayer, int pIndex) {
        ItemStack itemstack = ItemStack.EMPTY;
        Slot slot = this.slots.get(pIndex);
        if (slot.hasItem()) {
            ItemStack itemstack1 = slot.getItem();
            itemstack = itemstack1.copy();

            if (pIndex < MACHINE_SLOTS) {
                if (!this.moveItemStackTo(itemstack1, PLAYER_START, PLAYER_END, true)) {
                    return ItemStack.EMPTY;
                }
            } else {
                // 容器（桶等）优先送进 C 槽，其余尝试物品输入 / A 槽
                if (itemstack1.getCapability(net.minecraftforge.common.capabilities.ForgeCapabilities.FLUID_HANDLER_ITEM).isPresent()) {
                    if (!this.moveItemStackTo(itemstack1, FermentBarrelBlockEntity.SLOT_DRAIN_CONTAINER, FermentBarrelBlockEntity.SLOT_DRAIN_CONTAINER + 1, false)) {
                        return ItemStack.EMPTY;
                    }
                }
                if (!this.moveItemStackTo(itemstack1, 0, MACHINE_SLOTS, false)) {
                    return ItemStack.EMPTY;
                }
            }

            if (itemstack1.isEmpty()) {
                slot.setByPlayer(ItemStack.EMPTY);
            } else {
                slot.setChanged();
            }

            if (itemstack1.getCount() == itemstack.getCount()) {
                return ItemStack.EMPTY;
            }

            slot.onTake(pPlayer, itemstack1);
        }

        return itemstack;
    }

    public int getProgress() {
        return this.containerData.get(0);
    }

    @Override
    public boolean stillValid(Player pPlayer) {
        return this.blockEntity.stillValid(pPlayer);
    }

    /** 配方物品输入：接受任意物品，由配方决定是否匹配 */
    static class ItemInputSlot extends Slot {
        public ItemInputSlot(Container pContainer, int pSlot, int pX, int pY) {
            super(pContainer, pSlot, pX, pY);
        }

        public int getMaxStackSize() {
            return 64;
        }
    }

    /** A 槽：只接受"内部有液体"的容器 */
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

    /** C 槽：只接受"空的、能被灌装"的容器 */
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

    /** B / D 槽：只能取出 */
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
