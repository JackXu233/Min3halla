package cn.jacksigxu.min3halla.block.drink;

import cn.jacksigxu.min3halla.block.entity.BedrockDrinkBlockEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.shapes.VoxelShape;

@SuppressWarnings("deprecation")
public class BedrockDrinkBlock extends MutableAlcoholDrinkBlock implements EntityBlock {
    public BedrockDrinkBlock(VoxelShape shape, VoxelShape bigShape) {
        super(shape, bigShape);
    }

    @Override
    public RenderShape getRenderShape(BlockState state) {
        return RenderShape.ENTITYBLOCK_ANIMATED;
    }

    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new BedrockDrinkBlockEntity(pos, state);
    }
}
