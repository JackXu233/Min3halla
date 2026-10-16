package cn.jacksigxu.min3halla.block;

import cn.jacksigxu.min3halla.init.MHFluid;
import net.minecraft.world.level.block.LiquidBlock;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.MapColor;
import net.minecraft.world.level.material.PushReaction;

public class BronsonExtractFluidBlock extends LiquidBlock {

    public BronsonExtractFluidBlock() {
        super(MHFluid.BRONSON_EXTRACT_FLUID, BlockBehaviour.Properties.of().mapColor(MapColor.WATER).strength(100.0f)
                .noCollission().noLootTable().liquid().pushReaction(PushReaction.DESTROY).replaceable().sound(SoundType.EMPTY));
    }
}
