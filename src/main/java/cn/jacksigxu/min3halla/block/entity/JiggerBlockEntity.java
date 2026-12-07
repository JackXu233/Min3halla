package cn.jacksigxu.min3halla.block.entity;

import cn.jacksigxu.min3halla.block.JiggerBlock;
import cn.jacksigxu.min3halla.init.MHBlockEntityTypes;
import cn.jacksigxu.min3halla.item.JiggerItem;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.state.BlockState;

public class JiggerBlockEntity extends SingleFluidBlockEntity {
    public JiggerBlockEntity(BlockPos pos, BlockState state) {
        super(MHBlockEntityTypes.JIGGER_BLOCK_ENTITY.get(), pos, state, JiggerItem.capacity(state.getValue(JiggerBlock.SMALL_END)));
    }

    @Override
    public ItemStack asItemStack() {
        ItemStack stack = super.asItemStack();
        stack.getOrCreateTag().putBoolean(JiggerItem.SMALL_END_TAG, getBlockState().getValue(JiggerBlock.SMALL_END));
        return stack;
    }

    @Override
    public void saveAdditional(CompoundTag tag) {
        super.saveAdditional(tag);
        tag.putBoolean(JiggerItem.SMALL_END_TAG, getBlockState().getValue(JiggerBlock.SMALL_END));
    }
}
