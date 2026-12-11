package cn.jacksigxu.min3halla.block.entity;

import cn.jacksigxu.min3halla.init.MHBlockEntityTypes;
import cn.jacksigxu.min3halla.item.DrinkItem;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.Nameable;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import org.jetbrains.annotations.Nullable;

public class BedrockDrinkBlockEntity extends BlockEntity implements Nameable {
    private static final String DRINK_TAG = "Drink";
    private ItemStack drink = ItemStack.EMPTY;

    public BedrockDrinkBlockEntity(BlockPos pos, BlockState state) {
        super(MHBlockEntityTypes.BEDROCK_DRINK_BLOCK_ENTITY.get(), pos, state);
    }

    public void setDrink(ItemStack stack) {
        drink = singleDrink(stack);
        setChanged();
        if (level != null && !level.isClientSide) {
            BlockState state = getBlockState();
            level.sendBlockUpdated(getBlockPos(), state, state, Block.UPDATE_CLIENTS);
        }
    }

    private static ItemStack singleDrink(ItemStack stack) {
        return !stack.isEmpty() && stack.getItem() instanceof DrinkItem ? stack.copyWithCount(1) : ItemStack.EMPTY;
    }

    public ItemStack copyDrink() {
        return drink.copy();
    }

    public Item getDrinkItem() {
        return drink.getItem();
    }

    @Override
    public Component getName() {
        return drink.isEmpty() ? getBlockState().getBlock().getName() : drink.getHoverName();
    }

    @Override
    @Nullable
    public Component getCustomName() {
        return drink.hasCustomHoverName() ? drink.getHoverName() : null;
    }

    @Nullable
    public ResourceLocation getDrinkId() {
        return drink.isEmpty() ? null : BuiltInRegistries.ITEM.getKey(drink.getItem());
    }

    @Override
    protected void saveAdditional(CompoundTag tag) {
        super.saveAdditional(tag);
        if (!drink.isEmpty()) {
            tag.put(DRINK_TAG, drink.save(new CompoundTag()));
        }
    }

    @Override
    public void load(CompoundTag tag) {
        super.load(tag);
        drink = singleDrink(ItemStack.of(tag.getCompound(DRINK_TAG)));
    }

    @Override
    public CompoundTag getUpdateTag() {
        return saveWithoutMetadata();
    }

    @Override
    public ClientboundBlockEntityDataPacket getUpdatePacket() {
        return ClientboundBlockEntityDataPacket.create(this);
    }

    @Override
    public AABB getRenderBoundingBox() {
        return new AABB(getBlockPos()).expandTowards(0, 0.5, 0);
    }
}
