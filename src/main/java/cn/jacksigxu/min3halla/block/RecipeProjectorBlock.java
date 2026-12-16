package cn.jacksigxu.min3halla.block;

import cn.jacksigxu.min3halla.block.entity.RecipeProjectorBlockEntity;
import cn.jacksigxu.min3halla.gui.screen.RecipeProjectorScreen;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.*;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.jetbrains.annotations.Nullable;

public class RecipeProjectorBlock extends HorizontalDirectionalBlock implements EntityBlock {
    public static final BooleanProperty POWERED = BlockStateProperties.POWERED;
    // SBM mirrors Bedrock X, so the north-facing body is offset one pixel west of the lens.
    private static final VoxelShape NORTH = Shapes.or(
            box(0, 1, 3, 14, 5, 13),
            box(5, 5, 5, 11, 7, 11),
            box(0, 0, 3, 2, 1, 13),
            box(12, 0, 3, 14, 1, 13));
    private static final VoxelShape EAST = rotateClockwise(NORTH);
    private static final VoxelShape SOUTH = rotateClockwise(EAST);
    private static final VoxelShape WEST = rotateClockwise(SOUTH);

    private static VoxelShape rotateClockwise(VoxelShape shape) {
        VoxelShape result = Shapes.empty();
        for (var box : shape.toAabbs()) {
            result = Shapes.or(result, Shapes.box(1 - box.maxZ, box.minY, box.minX,
                    1 - box.minZ, box.maxY, box.maxX));
        }
        return result;
    }

    public RecipeProjectorBlock() {
        super(Properties.of().strength(1.5F).sound(SoundType.METAL).noOcclusion().lightLevel(state -> state.getValue(POWERED) ? 0 : 5));
        registerDefaultState(stateDefinition.any().setValue(FACING, Direction.NORTH).setValue(POWERED, false));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(FACING, POWERED);
    }

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        return defaultBlockState().setValue(FACING, context.getHorizontalDirection().getOpposite())
                .setValue(POWERED, context.getLevel().hasNeighborSignal(context.getClickedPos()));
    }

    @Override
    public RecipeProjectorBlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new RecipeProjectorBlockEntity(pos, state);
    }

    @Override
    public void setPlacedBy(Level level, BlockPos pos, BlockState state, @Nullable LivingEntity placer, ItemStack stack) {
        super.setPlacedBy(level, pos, state, placer, stack);
        if (placer instanceof Player player && level.getBlockEntity(pos) instanceof RecipeProjectorBlockEntity projector) {
            projector.setOwner(player.getName().getString());
        }
    }

    @Override
    public RenderShape getRenderShape(BlockState state) {
        return RenderShape.ENTITYBLOCK_ANIMATED;
    }

    @Override
    public VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return switch (state.getValue(FACING)) {
            case EAST -> EAST;
            case SOUTH -> SOUTH;
            case WEST -> WEST;
            default -> NORTH;
        };
    }

    @Override
    public void neighborChanged(BlockState state, Level level, BlockPos pos, Block neighbor, BlockPos from, boolean moving) {
        if (!level.isClientSide) updatePower(level, pos, state);
    }

    public static void updatePower(Level level, BlockPos pos, BlockState state) {
        boolean powered = level.hasNeighborSignal(pos);
        if (powered != state.getValue(POWERED)) {
            level.setBlock(pos, state.setValue(POWERED, powered), UPDATE_ALL);
        }
        if (powered && level.getBlockEntity(pos) instanceof RecipeProjectorBlockEntity projector) {
            projector.clearPage();
        }
    }

    @Override
    public InteractionResult use(BlockState state, Level level, BlockPos pos, Player player,
                                 InteractionHand hand, BlockHitResult hit) {
        if (state.getValue(POWERED)) return InteractionResult.CONSUME;
        if (level.getBlockEntity(pos) instanceof RecipeProjectorBlockEntity projector) {
            if (level.isClientSide) RecipeProjectorScreen.open(player, projector);
            else if (projector.hasPage()) projector.select(projector.bottled(), projector.page());
        }
        return InteractionResult.sidedSuccess(level.isClientSide);
    }
}
