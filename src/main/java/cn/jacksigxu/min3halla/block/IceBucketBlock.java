package cn.jacksigxu.min3halla.block;

import cn.jacksigxu.min3halla.block.entity.IceBucketBlockEntity;
import cn.jacksigxu.min3halla.item.IceBucketItem;
import cn.jacksigxu.min3halla.item.IceShovelItem;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.*;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.DirectionProperty;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

@SuppressWarnings("deprecation")
public class IceBucketBlock extends Block implements EntityBlock {
    public static final int CAPACITY = 4;
    public static final IntegerProperty ICE = IntegerProperty.create("ice", 0, CAPACITY);
    public static final DirectionProperty FACING = BlockStateProperties.HORIZONTAL_FACING;
    private static final VoxelShape SHAPE = box(2, 0, 2, 14, 8, 14);

    public IceBucketBlock() {
        super(Properties.of().strength(1.5F).sound(SoundType.METAL).noOcclusion());
        registerDefaultState(stateDefinition.any().setValue(ICE, 0).setValue(FACING, Direction.NORTH));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(ICE, FACING);
    }

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        return defaultBlockState().setValue(FACING, context.getHorizontalDirection().getOpposite());
    }

    @Override
    public BlockState rotate(BlockState state, Rotation rotation) {
        return state.setValue(FACING, rotation.rotate(state.getValue(FACING)));
    }

    @Override
    public BlockState mirror(BlockState state, Mirror mirror) {
        return state.rotate(mirror.getRotation(state.getValue(FACING)));
    }

    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new IceBucketBlockEntity(pos, state);
    }

    @Override
    public RenderShape getRenderShape(BlockState state) {
        return RenderShape.ENTITYBLOCK_ANIMATED;
    }

    @Override
    public VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return SHAPE;
    }

    @Override
    public InteractionResult use(BlockState state, Level level, BlockPos pos, Player player, InteractionHand hand, BlockHitResult hit) {
        ItemStack held = player.getItemInHand(hand);
        int ice = state.getValue(ICE);
        if (held.isEmpty() && player.isShiftKeyDown()) {
            if (!level.isClientSide) {
                if (!level.removeBlock(pos, false)) {
                    return InteractionResult.FAIL;
                }
                player.setItemInHand(hand, IceBucketItem.createStack(ice));
            }
            return InteractionResult.sidedSuccess(level.isClientSide);
        }
        if (held.getItem() instanceof IceShovelItem) {
            boolean filled = IceShovelItem.isFilled(held);
            int nextIce = ice + (filled ? 1 : -1);
            if (!level.isClientSide && nextIce >= 0 && nextIce <= CAPACITY
                    && level.setBlockAndUpdate(pos, state.setValue(ICE, nextIce))) {
                IceShovelItem.setFilled(held, !filled);
                level.playSound(null, pos, filled ? SoundEvents.AMETHYST_BLOCK_HIT : SoundEvents.SNOW_BREAK,
                        SoundSource.BLOCKS, 0.55F, 1.25F);
            }
            return InteractionResult.sidedSuccess(level.isClientSide);
        }
        if (ice == 0 && held.getItem() instanceof BlockItem item && item.getBlock().defaultBlockState().is(BlockTags.ICE)) {
            if (!level.isClientSide && level.setBlockAndUpdate(pos, state.setValue(ICE, CAPACITY))) {
                if (!player.getAbilities().instabuild) {
                    held.shrink(1);
                }
                level.playSound(null, pos, SoundEvents.GLASS_PLACE, SoundSource.BLOCKS, 0.8F, 0.85F);
            }
            return InteractionResult.sidedSuccess(level.isClientSide);
        }
        return InteractionResult.PASS;
    }
}
