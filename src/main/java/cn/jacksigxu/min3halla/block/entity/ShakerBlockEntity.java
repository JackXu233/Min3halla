package cn.jacksigxu.min3halla.block.entity;

import cn.jacksigxu.min3halla.block.ShakerBlock;
import cn.jacksigxu.min3halla.init.MHBlockEntityTypes;
import cn.jacksigxu.min3halla.init.MHFluid;
import cn.jacksigxu.min3halla.init.MHItems;
import cn.jacksigxu.min3halla.item.DrinkItem;
import cn.jacksigxu.min3halla.recipe.MixingRecipe;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.Tag;
import net.minecraft.network.Connection;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.util.Mth;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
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
    public static final int FLUID_CAPACITY = 3000;
    public static final int MB_PER_PORTION = 125;
    public static final String CONTENTS_TAG = "Contents";
    private static final String FLUIDS_TAG = "Fluids";

    private static final String ICE_TAG = "HasIce";
    private static final String AGED_TAG = "Aged";
    private static final String ITEMS_TAG = "Items";
    private static final String INGREDIENT_SWAPS_TAG = "IngredientSwaps";
    private static final int DYE_SLOT = 0;
    private static final int EXTRA_SLOT = 1;
    private static final int ITEM_SLOTS = 2;
    private static final int INGREDIENT_SWAP_TICKS = 9;
    private static final List<Supplier<? extends Fluid>> INGREDIENT_FLUIDS = List.of(
            MHFluid.ADELHYDE_FLUID, MHFluid.BRONSON_EXTRACT_FLUID, MHFluid.POWDERED_DELTA_FLUID,
            MHFluid.FLANERGIDE_FLUID, MHFluid.KARMOTRINE_FLUID);

    private final int[] fluidAmounts = new int[INGREDIENT_FLUIDS.size()];
    private boolean hasIce;
    private boolean aged;
    private int ingredientSwaps;
    private long ingredientSwapStartTick;
    private float ingredientSwapStartAngle;
    private final IFluidHandler fluids = new ShakerFluidHandler();
    private final ShakerItemHandler items = new ShakerItemHandler();

    private class ShakerItemHandler extends ItemStackHandler {
        private ShakerItemHandler() {
            super(ITEM_SLOTS);
        }

        private void setIngredient(int slot, ItemStack stack) {
            super.setStackInSlot(slot, stack);
        }

        private void swapSlots() {
            ItemStack dye = stacks.get(DYE_SLOT);
            stacks.set(DYE_SLOT, stacks.get(EXTRA_SLOT));
            stacks.set(EXTRA_SLOT, dye);
            onContentsChanged(DYE_SLOT);
        }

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
            contentsChanged();
        }
    }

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

    public VisualContents getVisualContents() {
        return new VisualContents(fluidAmounts.clone(), hasIce);
    }

    public static VisualContents getItemVisualContents(ItemStack stack) {
        CompoundTag data = BlockItem.getBlockEntityData(stack);
        CompoundTag contents = data == null ? new CompoundTag() : data.getCompound(CONTENTS_TAG);
        boolean ice = contents.getBoolean(ICE_TAG);
        if (!contents.contains(ICE_TAG, Tag.TAG_BYTE)) {
            ice = contents.getCompound(ITEMS_TAG).getList(ITEMS_TAG, Tag.TAG_COMPOUND).stream()
                    .map(CompoundTag.class::cast)
                    .anyMatch(item -> item.getInt("Slot") == 0 && ItemStack.of(item).is(Items.ICE));
        }
        return new VisualContents(contents.getIntArray(FLUIDS_TAG).clone(), ice);
    }

    public record VisualContents(int[] fluidAmounts, boolean hasIce) {
        public Fluid getFluid(int tank) {
            return INGREDIENT_FLUIDS.get(tank).get();
        }

        public int tankCount() {
            return Math.min(fluidAmounts.length, INGREDIENT_FLUIDS.size());
        }
    }

    public int getFluidAmount() {
        return Arrays.stream(fluidAmounts).sum();
    }

    public boolean hasIce() {
        return hasIce;
    }

    public boolean isAged() {
        return aged;
    }

    public ItemStack getDye() {
        return items.getStackInSlot(DYE_SLOT).copy();
    }

    public ItemStack getExtraIngredient() {
        return items.getStackInSlot(EXTRA_SLOT).copy();
    }

    public float getIngredientSwapAngle(float partialTick) {
        if (level == null || ingredientSwapStartAngle == 0) {
            return 0;
        }
        float elapsed = level.getGameTime() - ingredientSwapStartTick + partialTick;
        float progress = Mth.clamp(elapsed / INGREDIENT_SWAP_TICKS, 0, 1);
        return ingredientSwapStartAngle * (1 - (float) Mth.smoothstep(progress));
    }

    public static ItemStack mixItem(ItemStack stack, Level level, boolean blended, int progress) {
        ItemContents contents = getItemContents(stack);
        if (contents.isEmpty()) {
            return ItemStack.EMPTY;
        }
        int[] amounts = new int[contents.tankCount()];
        for (int tank = 0; tank < amounts.length; tank++) {
            amounts[tank] = contents.portions(tank);
        }
        boolean needsBlend = false;
        for (MixingRecipe recipe : level.getRecipeManager().getAllRecipesFor(MixingRecipe.Type.INSTANCE)) {
            if (!recipe.matchesIngredients(amounts, contents.hasIce(), contents.aged(), contents.dye(), contents.extra())) {
                continue;
            }
            if (recipe.blend == blended) {
                ItemStack drink = recipe.getResultItem(level.registryAccess()).copy();
                if (recipe.kar == -1) {
                    drink.getOrCreateTag().putInt("Alcohol", amounts[4]);
                }
                if (recipe.big) {
                    drink.getOrCreateTag().putBoolean("Big", true);
                }
                int[] targets = {recipe.ade, recipe.bex, recipe.pwd, recipe.fla, recipe.kar};
                if (countScoringTargets(targets) == 0) {
                    // 没有原料需求的配方（如直接摇瓶装酒）只产出标准品
                    drink.getOrCreateTag().remove(DrinkItem.SCORE_TAG);
                    drink.getOrCreateTag().putBoolean(DrinkItem.STANDARD_TAG, true);
                } else {
                    int[] ingredientAmounts = new int[targets.length];
                    for (int i = 0; i < targets.length; i++) {
                        ingredientAmounts[i] = contents.amount(i);
                    }
                    int score = calculateScore(targets, ingredientAmounts, blended, progress);
                    drink.getOrCreateTag().remove(DrinkItem.STANDARD_TAG);
                    drink.getOrCreateTag().putShort(DrinkItem.SCORE_TAG, (short) score);
                }
                return drink;
            }
            needsBlend |= recipe.blend;
        }
        return needsBlend ? ItemStack.EMPTY : new ItemStack(MHItems.ERROR_DRINK.get());
    }

    /** 需求为正数的原料种类数，即参与评分的项目数。 */
    public static int countScoringTargets(int[] targets) {
        int count = 0;
        for (int target : targets) {
            if (target > 0) {
                count++;
            }
        }
        return count;
    }

    /**
     * 计算一杯酒的评分。需求为 0 或 -1（不限）的原料不计分，剩余计分项的得分按比例放大，
     * 让原料部分的满分仍是 5 种原料的总分（targets.length × 2），技巧分单独计算。
     */
    public static int calculateScore(int[] targets, int[] amounts, boolean blended, int progress) {
        int scoringCount = countScoringTargets(targets);

        float ingredientTotal = 0.0F;
        if (scoringCount > 0) {
            float ratio = (float) targets.length / scoringCount;
            for (int i = 0; i < targets.length; i++) {
                if (targets[i] <= 0) {
                    continue;
                }
                int amount = i < amounts.length ? amounts[i] : 0;
                int difference = Math.abs(amount - targets[i] * MB_PER_PORTION);
                ingredientTotal += ingredientScore(difference) * ratio;
            }
        }

        int technique = techniqueScore(Math.abs(progress - (blended ? 200 : 100)));
        return Math.round(ingredientTotal) + technique;
    }

    public static int ingredientScore(int difference) {
        int deviation = Math.abs(difference);
        return deviation == 0 ? 2 : deviation <= 10 ? 1 : deviation <= 20 ? 0 : deviation <= 30 ? -1 : -2;
    }

    public static int techniqueScore(int difference) {
        int deviation = Math.abs(difference);
        return deviation == 0 ? 2 : deviation <= 5 ? 1 : deviation <= 15 ? 0 : -1;
    }

    /** 壶里是否还有原料，用来区分“摇坏了”和“空壶乱摇”。 */
    public static boolean hasContents(ItemStack stack) {
        return !getItemContents(stack).isEmpty();
    }

    public static ItemContents getItemContents(ItemStack stack) {
        CompoundTag data = BlockItem.getBlockEntityData(stack);
        if (data == null || !data.contains(CONTENTS_TAG, Tag.TAG_COMPOUND)) {
            return new ItemContents(new int[0], false, false, ItemStack.EMPTY, ItemStack.EMPTY);
        }
        return loadItemContents(data.getCompound(CONTENTS_TAG));
    }

    public static ItemContents loadItemContents(CompoundTag data) {
        CompoundTag contents = data.copy();
        migrateItemSlots(contents);
        ItemStackHandler storedItems = new ItemStackHandler(ITEM_SLOTS);
        storedItems.deserializeNBT(readItemData(contents, ITEM_SLOTS));
        return new ItemContents(contents.getIntArray(FLUIDS_TAG), contents.getBoolean(ICE_TAG),
                contents.getBoolean(AGED_TAG), storedItems.getStackInSlot(DYE_SLOT), storedItems.getStackInSlot(EXTRA_SLOT));
    }

    public record ItemContents(int[] fluids, boolean hasIce, boolean aged, ItemStack dye, ItemStack extra) {
        public CompoundTag save() {
            CompoundTag contents = new CompoundTag();
            contents.putIntArray(FLUIDS_TAG, fluids.clone());
            contents.putBoolean(ICE_TAG, hasIce);
            contents.putBoolean(AGED_TAG, aged);
            ItemStackHandler ingredients = new ItemStackHandler(ITEM_SLOTS);
            ingredients.setStackInSlot(DYE_SLOT, dye);
            ingredients.setStackInSlot(EXTRA_SLOT, extra);
            contents.put(ITEMS_TAG, ingredients.serializeNBT());
            return contents;
        }

        public boolean isEmpty() {
            return !hasIce && !aged && dye.isEmpty() && extra.isEmpty()
                    && Arrays.stream(fluids).noneMatch(amount -> amount > 0);
        }

        public int tankCount() {
            return INGREDIENT_FLUIDS.size();
        }

        public Fluid getFluid(int tank) {
            return INGREDIENT_FLUIDS.get(tank).get();
        }

        public int amount(int tank) {
            return tank < fluids.length ? Mth.clamp(fluids[tank], 0, FLUID_CAPACITY) : 0;
        }

        public int portions(int tank) {
            return (amount(tank) + MB_PER_PORTION / 2) / MB_PER_PORTION;
        }
    }

    public static EmptyingResult emptyItemInto(ItemStack stack, IFluidHandler destination) {
        CompoundTag data = BlockItem.getBlockEntityData(stack);
        if (data == null || !data.contains(CONTENTS_TAG, Tag.TAG_COMPOUND)) {
            return new EmptyingResult(ItemStack.EMPTY, 0);
        }
        CompoundTag contents = data.getCompound(CONTENTS_TAG);
        int[] amounts = contents.getIntArray(FLUIDS_TAG);
        boolean hasRemainingFluid = false;
        int poured = 0;
        for (int tank = 0; tank < Math.min(amounts.length, INGREDIENT_FLUIDS.size()); tank++) {
            if (amounts[tank] > 0) {
                var fluid = new FluidStack(INGREDIENT_FLUIDS.get(tank).get(), amounts[tank]);
                int accepted = destination.fill(fluid, IFluidHandler.FluidAction.EXECUTE);
                amounts[tank] -= accepted;
                poured += accepted;
                hasRemainingFluid |= amounts[tank] > 0;
            }
        }
        if (hasRemainingFluid) {
            return new EmptyingResult(ItemStack.EMPTY, poured);
        }

        migrateItemSlots(contents);
        ItemStackHandler storedItems = new ItemStackHandler(ITEM_SLOTS);
        storedItems.deserializeNBT(readItemData(contents, ITEM_SLOTS));
        ItemStack extra = storedItems.getStackInSlot(EXTRA_SLOT);
        data.remove(CONTENTS_TAG);
        return new EmptyingResult(extra, poured);
    }

    public record EmptyingResult(ItemStack extra, int poured) {}

    @Override
    public AABB getRenderBoundingBox() {
        // The open lid extends beyond the footprint, and the closed cap is 17 pixels high.
        return new AABB(getBlockPos()).inflate(0.5, 0.125, 0.5);
    }

    private boolean canAccessContents() {
        return level != null && !level.isClientSide && !isRemoved() && getBlockState().getValue(ShakerBlock.OPEN);
    }

    public boolean tryAddIngredient(ItemStack stack) {
        int slot = items.getStackInSlot(DYE_SLOT).isEmpty() ? DYE_SLOT : EXTRA_SLOT;
        if (!canAccessContents() || stack.isEmpty() || !items.getStackInSlot(slot).isEmpty()) {
            return false;
        }
        items.setIngredient(slot, stack.copyWithCount(1));
        return true;
    }

    public boolean swapIngredients() {
        if (!canAccessContents()) {
            return false;
        }
        ItemStack dye = items.getStackInSlot(DYE_SLOT);
        ItemStack extra = items.getStackInSlot(EXTRA_SLOT);
        if (dye.isEmpty() && extra.isEmpty()) {
            return false;
        }
        ingredientSwaps++;
        items.swapSlots();
        return true;
    }

    public ItemStack takeIngredient() {
        int slot = items.getStackInSlot(EXTRA_SLOT).isEmpty() ? DYE_SLOT : EXTRA_SLOT;
        return items.extractItem(slot, 1, false);
    }

    public boolean tryAddIce() {
        if (!canAccessContents() || hasIce) {
            return false;
        }
        hasIce = true;
        contentsChanged();
        return true;
    }

    public boolean tryAddAging() {
        if (!canAccessContents() || aged) {
            return false;
        }
        aged = true;
        contentsChanged();
        return true;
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
        contents.putBoolean(ICE_TAG, hasIce);
        contents.putBoolean(AGED_TAG, aged);
        contents.put(ITEMS_TAG, items.serializeNBT());
        tag.put(CONTENTS_TAG, contents);
    }

    @Override
    public void load(CompoundTag tag) {
        super.load(tag);
        CompoundTag contents = tag.getCompound(CONTENTS_TAG).copy();
        migrateItemSlots(contents);
        loadFluidAmounts(contents.getIntArray(FLUIDS_TAG));
        hasIce = contents.getBoolean(ICE_TAG);
        aged = contents.getBoolean(AGED_TAG);
        items.deserializeNBT(readItemData(contents, ITEM_SLOTS));
    }

    private static CompoundTag readItemData(CompoundTag contents, int slots) {
        CompoundTag itemData = contents.getCompound(ITEMS_TAG).copy();
        itemData.putInt("Size", slots);
        return itemData;
    }

    private static void migrateItemSlots(CompoundTag contents) {
        if (!contents.contains(ITEMS_TAG, Tag.TAG_COMPOUND)
                || contents.contains(ICE_TAG, Tag.TAG_BYTE) || contents.contains(AGED_TAG, Tag.TAG_BYTE)) {
            return;
        }
        // Old shakers store ice, redstone, dye, and extra in slots 0 through 3.
        ItemStackHandler oldItems = new ItemStackHandler(4);
        oldItems.deserializeNBT(readItemData(contents, 4));
        contents.putBoolean(ICE_TAG, oldItems.getStackInSlot(0).is(Items.ICE));
        contents.putBoolean(AGED_TAG, oldItems.getStackInSlot(1).is(Items.REDSTONE));
        ItemStackHandler ingredients = new ItemStackHandler(ITEM_SLOTS);
        ingredients.setStackInSlot(DYE_SLOT, oldItems.getStackInSlot(2));
        ingredients.setStackInSlot(EXTRA_SLOT, oldItems.getStackInSlot(3));
        contents.put(ITEMS_TAG, ingredients.serializeNBT());
    }

    @Override
    public CompoundTag getUpdateTag() {
        CompoundTag tag = new CompoundTag();
        tag.putIntArray(FLUIDS_TAG, fluidAmounts.clone());
        tag.putBoolean(ICE_TAG, hasIce);
        tag.putBoolean(AGED_TAG, aged);
        tag.put(ITEMS_TAG, items.serializeNBT());
        tag.putInt(INGREDIENT_SWAPS_TAG, ingredientSwaps);
        return tag;
    }

    @Override
    public void handleUpdateTag(CompoundTag tag) {
        loadFluidAmounts(tag.getIntArray(FLUIDS_TAG));
        hasIce = tag.getBoolean(ICE_TAG);
        aged = tag.getBoolean(AGED_TAG);
        items.deserializeNBT(readItemData(tag, ITEM_SLOTS));
        ingredientSwaps = tag.getInt(INGREDIENT_SWAPS_TAG);
    }

    @Override
    public ClientboundBlockEntityDataPacket getUpdatePacket() {
        return ClientboundBlockEntityDataPacket.create(this);
    }

    @Override
    public void onDataPacket(Connection connection, ClientboundBlockEntityDataPacket packet) {
        CompoundTag tag = packet.getTag();
        if (tag != null) {
            int previousSwaps = ingredientSwaps;
            handleUpdateTag(tag);
            int swaps = ingredientSwaps - previousSwaps;
            if (level != null && swaps > 0) {
                // The slots already contain the swapped stacks. Start them at their previous visible positions.
                ingredientSwapStartAngle = getIngredientSwapAngle(0) + swaps * Mth.PI;
                ingredientSwapStartTick = level.getGameTime();
            }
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

    private void contentsChanged() {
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
            int transferred = Math.min(resource.getAmount(), FLUID_CAPACITY - getFluidAmount());
            if (action.execute() && transferred > 0) {
                fluidAmounts[tank] += transferred;
                contentsChanged();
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
                contentsChanged();
            }
            return new FluidStack(INGREDIENT_FLUIDS.get(tank).get(), transferred);
        }
    }
}
