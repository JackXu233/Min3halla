package cn.jacksigxu.min3halla.block;

import cn.jacksigxu.min3halla.MHMod;
import cn.jacksigxu.min3halla.block.entity.FaucetBlockEntity;
import cn.jacksigxu.min3halla.init.MHBlockEntityTypes;
import cn.jacksigxu.min3halla.init.MHBlocks;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.Containers;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.material.PushReaction;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;
import net.minecraftforge.event.entity.player.PlayerInteractEvent;
import net.minecraftforge.eventbus.api.Event;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fluids.FluidUtil;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid = MHMod.MOD_ID)
@SuppressWarnings("deprecation")
public class FaucetBlock extends BaseEntityBlock {
    public static final net.minecraft.world.level.block.state.properties.DirectionProperty FACING = HorizontalDirectionalBlock.FACING;
    private static final VoxelShape BODY = Shapes.or(box(4, 0, 4, 12, 2, 12), box(5, 2, 5, 11, 16, 11));

    public FaucetBlock() {
        super(Properties.of().strength(1.5F).sound(SoundType.METAL).noOcclusion().pushReaction(PushReaction.BLOCK));
        registerDefaultState(defaultBlockState().setValue(FACING, Direction.NORTH));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(FACING);
    }

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        var above = context.getClickedPos().above();
        if (context.getLevel().isOutsideBuildHeight(above) || !context.getLevel().getBlockState(above).canBeReplaced(context)) return null;
        return defaultBlockState().setValue(FACING, context.getHorizontalDirection().getOpposite());
    }

    @Override
    public void setPlacedBy(Level level, BlockPos pos, BlockState state, LivingEntity placer, ItemStack stack) {
        level.setBlock(pos.above(), MHBlocks.FAUCET_HANDLE.get().defaultBlockState(), UPDATE_ALL);
    }

    public static FaucetBlockEntity find(BlockGetter level, BlockPos pos) {
        if (level.getBlockState(pos).is(MHBlocks.FAUCET_HANDLE.get())) pos = pos.below();
        return level.getBlockEntity(pos) instanceof FaucetBlockEntity faucet ? faucet : null;
    }

    @Override
    public VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return Shapes.or(BODY, switch (state.getValue(FACING)) {
            case EAST -> box(8, 10, 6, 16, 16, 10);
            case WEST -> box(0, 10, 6, 8, 16, 10);
            case SOUTH -> box(6, 10, 8, 10, 16, 16);
            default -> box(6, 10, 0, 10, 16, 8);
        });
    }

    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new FaucetBlockEntity(pos, state);
    }

    @Override
    public <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level level, BlockState state, BlockEntityType<T> type) {
        return level.isClientSide ? null : createTickerHelper(type, MHBlockEntityTypes.FAUCET_BLOCK_ENTITY.get(),
                (world, pos, block, faucet) -> faucet.tick());
    }

    private static boolean isContainer(ItemStack stack) {
        return !stack.isEmpty() && FluidUtil.getFluidHandler(stack.copyWithCount(1)).isPresent();
    }

    @SubscribeEvent
    public static void onRightClick(PlayerInteractEvent.RightClickBlock event) {
        if (event.getUseBlock() == Event.Result.DENY || event.getItemStack().isEmpty()
                || find(event.getLevel(), event.getPos()) == null
                || !isContainer(event.getItemStack())) return;

        // Skip onItemUseFirst so containers cannot pour directly into the pipe buffer.
        event.setUseItem(Event.Result.DENY);
        event.setUseBlock(Event.Result.ALLOW);
    }

    @Override
    public InteractionResult use(BlockState state, Level level, BlockPos pos, Player player, InteractionHand hand, BlockHitResult hit) {
        return interact(level, pos, player, hand);
    }

    static InteractionResult interact(Level level, BlockPos pos, Player player, InteractionHand hand) {
        var faucet = find(level, pos);
        if (faucet == null) return InteractionResult.PASS;
        var held = player.getItemInHand(hand);
        if (held.isEmpty()) {
            if (player.isShiftKeyDown() && !level.isClientSide) player.getInventory().placeItemBackInInventory(faucet.take());
        } else if (isContainer(held)) {
            if (!level.isClientSide && faucet.container().isEmpty()) faucet.place(held.split(1));
        } else {
            return InteractionResult.PASS;
        }
        return InteractionResult.CONSUME;
    }

    @Override
    public void onRemove(BlockState state, Level level, BlockPos pos, BlockState next, boolean moving) {
        if (!state.is(next.getBlock()) && !level.isClientSide && level.getBlockEntity(pos) instanceof FaucetBlockEntity faucet) {
            // Remove the other half without running its loot table.
            if (level.getBlockState(pos.above()).is(MHBlocks.FAUCET_HANDLE.get())) level.removeBlock(pos.above(), false);
            Containers.dropItemStack(level, pos.getX(), pos.getY(), pos.getZ(), faucet.container());
        }
        super.onRemove(state, level, pos, next, moving);
    }
}
