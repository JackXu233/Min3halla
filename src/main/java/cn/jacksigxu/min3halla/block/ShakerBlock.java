package cn.jacksigxu.min3halla.block;

import cn.jacksigxu.min3halla.block.entity.ShakerBlockEntity;
import cn.jacksigxu.min3halla.client.renderer.ShakerBlockRenderer;
import cn.jacksigxu.min3halla.init.MHItems;
import cn.jacksigxu.min3halla.item.IceShovelItem;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.*;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.DirectionProperty;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;
import net.minecraftforge.common.capabilities.ForgeCapabilities;
import net.minecraftforge.fluids.FluidActionResult;
import net.minecraftforge.fluids.FluidUtil;

@SuppressWarnings("deprecation")
public class ShakerBlock extends Block implements EntityBlock {
    public static final DirectionProperty FACING = BlockStateProperties.HORIZONTAL_FACING;
    public static final BooleanProperty OPEN = BlockStateProperties.OPEN;

    private static final VoxelShape OPEN_SHAPE = box(5, 0, 5, 11, 12, 11);
    private static final VoxelShape CLOSED_SHAPE = box(4, 0, 4, 12, 15, 12);

    public ShakerBlock() {
        super(Properties.of().strength(0.6F).sound(SoundType.METAL).noOcclusion());
        registerDefaultState(stateDefinition.any().setValue(FACING, Direction.NORTH).setValue(OPEN, false));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(FACING, OPEN);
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
    public RenderShape getRenderShape(BlockState state) {
        return RenderShape.ENTITYBLOCK_ANIMATED;
    }

    @Override
    public VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return state.getValue(OPEN) ? OPEN_SHAPE : CLOSED_SHAPE;
    }

    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new ShakerBlockEntity(pos, state);
    }

    @Override
    public void animateTick(BlockState state, Level level, BlockPos pos, RandomSource random) {
        if (state.getValue(OPEN) && level.getBlockEntity(pos) instanceof ShakerBlockEntity shaker && shaker.isAged()) {
            int amount = shaker.getFluidAmount();
            if (amount > 0) {
                ShakerBlockRenderer.addAgingBubble(pos, random, amount);
            }
        }
    }

    @Override
    public InteractionResult use(BlockState state, Level level, BlockPos pos, Player player, InteractionHand hand, BlockHitResult hit) {
        ItemStack held = player.getItemInHand(hand);
        boolean open = state.getValue(OPEN);
        if (held.isEmpty()) {
            if (player.isShiftKeyDown()) {
                if (!(level.getBlockEntity(pos) instanceof ShakerBlockEntity shaker)) {
                    return InteractionResult.PASS;
                }
                if (!level.isClientSide) {
                    ItemStack pickedUp = shaker.asItemStack();
                    if (!level.removeBlock(pos, false)) {
                        return InteractionResult.FAIL;
                    }
                    player.setItemInHand(hand, pickedUp);
                }
                return InteractionResult.sidedSuccess(level.isClientSide);
            }
            if (hand != InteractionHand.MAIN_HAND || !player.getOffhandItem().isEmpty()) {
                return InteractionResult.PASS;
            }
            if (!level.isClientSide) {
                if (open && hit.getDirection() == Direction.UP
                        && level.getBlockEntity(pos) instanceof ShakerBlockEntity shaker) {
                    ItemStack ingredient = shaker.takeIngredient();
                    if (!ingredient.isEmpty()) {
                        player.setItemInHand(hand, ingredient);
                        return InteractionResult.CONSUME;
                    }
                }
                boolean opening = !open;
                level.setBlockAndUpdate(pos, state.setValue(OPEN, opening));
                level.playSound(null, pos, opening ? SoundEvents.IRON_TRAPDOOR_OPEN : SoundEvents.IRON_TRAPDOOR_CLOSE,
                        SoundSource.BLOCKS, 0.35F, 1.3F);
            }
            return InteractionResult.CONSUME;
        }

        if (held.getItem() instanceof IceShovelItem) {
            if (!IceShovelItem.isFilled(held) || !open) {
                return InteractionResult.PASS;
            }
            if (!level.isClientSide && level.getBlockEntity(pos) instanceof ShakerBlockEntity shaker && shaker.tryAddIce()) {
                IceShovelItem.setFilled(held, false);
                level.playSound(null, pos, SoundEvents.AMETHYST_BLOCK_PLACE, SoundSource.BLOCKS, 0.8F, 1.15F);
            }
            return InteractionResult.sidedSuccess(level.isClientSide);
        }

        if (held.is(Items.REDSTONE) && open) {
            if (!level.isClientSide && level.getBlockEntity(pos) instanceof ShakerBlockEntity shaker
                    && shaker.tryAddAging() && !player.getAbilities().instabuild) {
                held.shrink(1);
            }
            return InteractionResult.sidedSuccess(level.isClientSide);
        }

        if (held.is(MHItems.STIRRING_SPOON.get())) {
            if (!open || !(level.getBlockEntity(pos) instanceof ShakerBlockEntity shaker)) {
                return InteractionResult.PASS;
            }
            if (shaker.swapIngredients()) {
                level.playSound(null, pos, SoundEvents.LANTERN_HIT, SoundSource.BLOCKS, 0.65F, 1.3F);
            }
            return InteractionResult.sidedSuccess(level.isClientSide);
        }

        if (FluidUtil.getFluidHandler(held).isPresent()) {
            if (!level.isClientSide && open) {
                FluidUtil.getFluidHandler(level, pos, hit.getDirection()).ifPresent(tank ->
                        player.getCapability(ForgeCapabilities.ITEM_HANDLER).ifPresent(inventory -> {
                            FluidActionResult transfer = FluidUtil.getFluidContained(held).isPresent()
                                    ? FluidUtil.tryEmptyContainerAndStow(held, tank, inventory, Integer.MAX_VALUE, player, true)
                                    : FluidUtil.tryFillContainerAndStow(held, tank, inventory, Integer.MAX_VALUE, player, true);
                            if (transfer.isSuccess()) {
                                player.setItemInHand(hand, transfer.getResult());
                            }
                        }));
            }
            return InteractionResult.sidedSuccess(level.isClientSide);
        }

        if (!open || held.is(MHItems.SHAKER.get()) || held.is(MHItems.SHAKER_POT.get())
                || held.is(MHItems.WINE_GLASS.get()) || held.is(MHItems.ICE_BUCKET.get())
                || !(level.getBlockEntity(pos) instanceof ShakerBlockEntity shaker)) {
            return InteractionResult.PASS;
        }
        if (!level.isClientSide && shaker.tryAddIngredient(held)) {
            if (!player.getAbilities().instabuild) {
                held.shrink(1);
            }
            level.playSound(null, pos, SoundEvents.COMPOSTER_FILL, SoundSource.BLOCKS, 0.7F, 1.25F);
        }
        return InteractionResult.sidedSuccess(level.isClientSide);
    }
}
