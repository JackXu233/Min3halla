package cn.jacksigxu.min3halla.init;

import net.minecraft.world.level.block.Block;
import net.minecraft.world.phys.shapes.VoxelShape;

public class MHBlockShapes {

    public static final VoxelShape BAD_TOUCH = Block.box(5, 0, 5, 11, 14, 11);
    public static final VoxelShape BAD_TOUCH_BIG = Block.box(3.5, 0, 3.5, 12.5, 21, 12.5);

}
