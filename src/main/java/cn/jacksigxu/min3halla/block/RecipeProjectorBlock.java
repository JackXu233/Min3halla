package cn.jacksigxu.min3halla.block;

import cn.jacksigxu.min3halla.gui.screen.RecipeProjectorScreen;
import net.minecraft.core.BlockPos;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;

public class RecipeProjectorBlock extends Block {
    public RecipeProjectorBlock() {
        super(Properties.of().strength(1.5F).sound(SoundType.METAL).lightLevel(state -> 5));
    }

    @Override
    public InteractionResult use(BlockState state, Level level, BlockPos pos, Player player,
                                 InteractionHand hand, BlockHitResult hit) {
        if (level.isClientSide) RecipeProjectorScreen.open(player);
        return InteractionResult.sidedSuccess(level.isClientSide);
    }
}
