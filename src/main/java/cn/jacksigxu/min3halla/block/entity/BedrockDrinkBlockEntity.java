package cn.jacksigxu.min3halla.block.entity;

import cn.jacksigxu.min3halla.block.drink.SizedDrinkBlock;
import cn.jacksigxu.min3halla.init.MHBlockEntityTypes;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;

public class BedrockDrinkBlockEntity extends BlockEntity {
    public BedrockDrinkBlockEntity(BlockPos pos, BlockState state) {
        super(MHBlockEntityTypes.BEDROCK_DRINK_BLOCK_ENTITY.get(), pos, state);
    }

    public ResourceLocation getDrinkId() {
        return BuiltInRegistries.BLOCK.getKey(getBlockState().getBlock());
    }

    @Override
    public AABB getRenderBoundingBox() {
        AABB bounds = new AABB(getBlockPos());
        return getBlockState().getValue(SizedDrinkBlock.DOUBLE_INGREDIENTS) ? bounds.expandTowards(0, 0.5, 0) : bounds;
    }
}
