package cn.jacksigxu.min3halla.init;

import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.IntegerProperty;

public class MHBlockStateProperties {

    public static final IntegerProperty ALCOHOL = IntegerProperty.create("alcohol", 0, 20);
    public static final BooleanProperty DOUBLE_INGREDIENTS = BooleanProperty.create("double_ingredients");
}
