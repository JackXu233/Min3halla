package cn.jacksigxu.min3halla.block.drink;

import cn.jacksigxu.min3halla.item.DrinkItem;
import net.minecraft.core.Direction;
import net.minecraft.util.Mth;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.phys.shapes.VoxelShape;

import javax.annotation.Nullable;

public class MutableAlcoholDrinkBlock extends SizedDrinkBlock {

    private final int maxAlcohol;

    public MutableAlcoholDrinkBlock(VoxelShape shape, int maxAlcohol) {
        super(shape);
        this.maxAlcohol = maxAlcohol;
        this.defaultBlockState().setValue(FACING, Direction.NORTH).setValue(DOUBLE_INGREDIENTS, false)
                .setValue(this.getAlcoholProperty(maxAlcohol), 0);
    }

    public int getMaxAlcohol() {
        return maxAlcohol;
    }

    public IntegerProperty getAlcoholProperty(int maxAlcohol) {
        return IntegerProperty.create("alcohol", 0, maxAlcohol);
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> pBuilder) {
        pBuilder.add(FACING).add(DOUBLE_INGREDIENTS).add(this.getAlcoholProperty(maxAlcohol));
    }

    @Nullable
    @Override
    public BlockState getStateForPlacement(BlockPlaceContext pContext) {
        var state = super.getStateForPlacement(pContext);
        var item = pContext.getItemInHand();
        if (item.getItem() instanceof DrinkItem && state != null) {
            if (item.getTag() != null && item.getTag().contains("Alcohol")) {
                state = state.setValue(this.getAlcoholProperty(maxAlcohol), Mth.clamp(item.getTag().getInt("Alcohol"), 0, 20));
            }
        }
        return state;
    }
}
