package cn.jacksigxu.min3halla.block.drink;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.DirectionProperty;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

import javax.annotation.Nullable;
import java.util.function.Function;

@SuppressWarnings("deprecation")
public class BasicDrinkBlock extends Block {

    public static final DirectionProperty FACING = HorizontalDirectionalBlock.FACING;

    // Zero denotes a standard product; 1..24 encode hand-mixed scores -11..12.
    public static final net.minecraft.world.level.block.state.properties.IntegerProperty QUALITY_SCORE =
            net.minecraft.world.level.block.state.properties.IntegerProperty.create("quality_score", 0, 24);

    protected BlockState applyQuality(BlockState state, net.minecraft.world.item.ItemStack stack) {
        var tag = stack.getTag();
        int encoded = 0;
        if (tag != null && !tag.getBoolean(cn.jacksigxu.min3halla.item.DrinkItem.STANDARD_TAG)
                && tag.contains(cn.jacksigxu.min3halla.item.DrinkItem.SCORE_TAG, net.minecraft.nbt.Tag.TAG_SHORT)) {
            encoded = net.minecraft.util.Mth.clamp(tag.getShort(cn.jacksigxu.min3halla.item.DrinkItem.SCORE_TAG), -11, 12) + 12;
        }
        return state.setValue(QUALITY_SCORE, encoded);
    }

    @Override
    public net.minecraft.world.item.ItemStack getCloneItemStack(BlockGetter level, BlockPos pos, BlockState state) {
        var stack = super.getCloneItemStack(level, pos, state);
        restoreQuality(stack, state);
        return stack;
    }

    private static void restoreQuality(net.minecraft.world.item.ItemStack stack, BlockState state) {
        int encoded = state.getValue(QUALITY_SCORE);
        if (encoded > 0) {
            stack.getOrCreateTag().remove(cn.jacksigxu.min3halla.item.DrinkItem.STANDARD_TAG);
            stack.getOrCreateTag().putShort(cn.jacksigxu.min3halla.item.DrinkItem.SCORE_TAG, (short) (encoded - 12));
        } else {
            stack.getOrCreateTag().remove(cn.jacksigxu.min3halla.item.DrinkItem.SCORE_TAG);
            stack.getOrCreateTag().putBoolean(cn.jacksigxu.min3halla.item.DrinkItem.STANDARD_TAG, true);
        }
    }

    @Override
    public java.util.List<net.minecraft.world.item.ItemStack> getDrops(BlockState state,
            net.minecraft.world.level.storage.loot.LootParams.Builder builder) {
        var drops = super.getDrops(state, builder);
        for (var stack : drops) {
            if (stack.getItem() == asItem()) {
                restoreQuality(stack, state);
            }
        }
        return drops;
    }

    protected final Function<BlockState, VoxelShape> shapeFunction;

    public BasicDrinkBlock(VoxelShape shape) {
        super(Properties.of().strength(0.25f));
        this.shapeFunction = state -> shape;
    }

    public BasicDrinkBlock(VoxelShape shapeNS, VoxelShape shapeEW) {
        super(Properties.of().strength(0.25f));
        this.shapeFunction = state -> state.getValue(FACING).getAxis() == Direction.Axis.X ? shapeNS : shapeEW;
    }

    public BasicDrinkBlock(Function<BlockState, VoxelShape> shapeFunction) {
        super(Properties.of().strength(0.25f));
        this.shapeFunction = shapeFunction;
    }

    @Override
    public InteractionResult use(BlockState pState, Level pLevel, BlockPos pPos, Player pPlayer, InteractionHand pHand, BlockHitResult pHit) {
        if (pPlayer.isShiftKeyDown() && pPlayer.getItemInHand(pHand).isEmpty()) {
            pLevel.removeBlock(pPos, false);
            pLevel.gameEvent(GameEvent.BLOCK_DESTROY, pPos, GameEvent.Context.of(pPlayer, pState));
            pLevel.playSound(null, pPos, SoundEvents.ITEM_PICKUP, SoundSource.BLOCKS, 1.0F, 0.8F + pLevel.random.nextFloat() * 0.4F);

            var stack = this.getCloneItemStack(pState, pHit, pLevel, pPos, pPlayer);
            if (pPlayer.isCreative() && pPlayer.getInventory().contains(stack)) {
                return InteractionResult.sidedSuccess(pLevel.isClientSide);
            }
            if (!pPlayer.addItem(stack)) {
                ItemEntity itementity = new ItemEntity(pLevel, pPos.getX() + 0.5D, pPos.getY() + 0.5D, pPos.getZ() + 0.5D, stack);
                itementity.setPickUpDelay(40);
                pLevel.addFreshEntity(itementity);
            }
            return InteractionResult.sidedSuccess(pLevel.isClientSide);
        }
        return super.use(pState, pLevel, pPos, pPlayer, pHand, pHit);
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> pBuilder) {
        pBuilder.add(FACING).add(QUALITY_SCORE);
    }

    @Nullable
    @Override
    public BlockState getStateForPlacement(BlockPlaceContext pContext) {
        return applyQuality(this.defaultBlockState().setValue(FACING, pContext.getHorizontalDirection().getOpposite()), pContext.getItemInHand());
    }

    @Override
    public VoxelShape getShape(BlockState pState, BlockGetter pLevel, BlockPos pPos, CollisionContext pContext) {
        return this.shapeFunction.apply(pState);
    }
}
