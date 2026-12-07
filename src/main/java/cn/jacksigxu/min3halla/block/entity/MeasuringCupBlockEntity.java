package cn.jacksigxu.min3halla.block.entity;

import cn.jacksigxu.min3halla.init.MHBlockEntityTypes;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.state.BlockState;

public class MeasuringCupBlockEntity extends SingleFluidBlockEntity {
    public static final int CAPACITY = 625;

    public MeasuringCupBlockEntity(BlockPos pos, BlockState state) {
        super(MHBlockEntityTypes.MEASURING_CUP_BLOCK_ENTITY.get(), pos, state, CAPACITY);
    }
}
