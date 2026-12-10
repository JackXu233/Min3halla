package cn.jacksigxu.min3halla.block.entity;

import cn.jacksigxu.min3halla.init.MHBlockEntityTypes;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;

public class WineGlassBlockEntity extends BlockEntity {
    public WineGlassBlockEntity(BlockPos pos, BlockState state) {
        super(MHBlockEntityTypes.WINE_GLASS_BLOCK_ENTITY.get(), pos, state);
    }
}
