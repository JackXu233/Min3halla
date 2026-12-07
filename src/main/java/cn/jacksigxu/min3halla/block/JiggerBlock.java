package cn.jacksigxu.min3halla.block;

import cn.jacksigxu.min3halla.block.entity.JiggerBlockEntity;
import cn.jacksigxu.min3halla.item.JiggerItem;
import net.minecraft.core.BlockPos;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

public class JiggerBlock extends MeasuringCupBlock {
    public static final BooleanProperty SMALL_END = BooleanProperty.create("small_end");
    private static final VoxelShape SHAPE = box(5.5, 0, 5.5, 10.5, 8.45, 10.5);

    public JiggerBlock() {
        super(Properties.of().strength(0.3F).sound(SoundType.METAL).noOcclusion());
        registerDefaultState(defaultBlockState().setValue(SMALL_END, false));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        super.createBlockStateDefinition(builder);
        builder.add(SMALL_END);
    }

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        return super.getStateForPlacement(context).setValue(SMALL_END, JiggerItem.isSmallEnd(context.getItemInHand()));
    }

    @Override
    public VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return SHAPE;
    }

    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new JiggerBlockEntity(pos, state);
    }
}
