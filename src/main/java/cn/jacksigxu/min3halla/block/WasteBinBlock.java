package cn.jacksigxu.min3halla.block;

import cn.jacksigxu.min3halla.block.entity.ShakerBlockEntity;
import cn.jacksigxu.min3halla.block.entity.WasteBinBlockEntity;
import cn.jacksigxu.min3halla.init.MHItems;
import cn.jacksigxu.min3halla.item.IceShovelItem;
import cn.jacksigxu.min3halla.item.IngredientTankItem;
import cn.jacksigxu.min3halla.item.ShakerItem;
import cn.jacksigxu.min3halla.tool.FluidPouring;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ItemUtils;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.material.Fluids;
import net.minecraft.world.level.storage.loot.LootParams;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.BooleanOp;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;
import net.minecraftforge.fluids.FluidStack;
import net.minecraftforge.fluids.FluidType;
import net.minecraftforge.fluids.FluidUtil;
import net.minecraftforge.fluids.capability.IFluidHandler.FluidAction;

import java.util.List;

@SuppressWarnings("deprecation")
public class WasteBinBlock extends Block implements EntityBlock {
    private static final int ICE_WASTE_AMOUNT = 250;
    public static final BooleanProperty OPEN = BlockStateProperties.OPEN;
    private static final VoxelShape OPEN_SHAPE = Shapes.join(Shapes.block(), box(2, 2, 2, 14, 16, 14), BooleanOp.ONLY_FIRST);
    private static final VoxelShape CLOSED_SHAPE = Shapes.or(OPEN_SHAPE, box(2, 14, 2, 14, 16, 14));

    public WasteBinBlock() {
        super(Properties.of().strength(1.5F).sound(SoundType.METAL).noOcclusion());
        registerDefaultState(stateDefinition.any().setValue(OPEN, true));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(OPEN);
    }

    @Override
    public List<ItemStack> getDrops(BlockState state, LootParams.Builder params) {
        var drops = super.getDrops(state, params);
        if (!state.getValue(OPEN) && params.getOptionalParameter(LootContextParams.BLOCK_ENTITY) instanceof WasteBinBlockEntity bin) {
            for (var stack : drops) {
                if (stack.is(asItem())) {
                    bin.saveToItem(stack);
                    stack.getOrCreateTagElement(BlockItem.BLOCK_STATE_TAG).putString(OPEN.getName(), "false");
                }
            }
        }
        return drops;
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
        return new WasteBinBlockEntity(pos, state);
    }

    @Override
    public void neighborChanged(BlockState state, Level level, BlockPos pos, Block block, BlockPos neighbor, boolean moving) {
        if (!level.isClientSide && level.getBlockEntity(pos) instanceof WasteBinBlockEntity bin) {
            bin.clearIfPowered();
        }
    }

    @Override
    public InteractionResult use(BlockState state, Level level, BlockPos pos, Player player, InteractionHand hand, BlockHitResult hit) {
        ItemStack held = player.getItemInHand(hand);
        if (held.isEmpty() && hand == InteractionHand.MAIN_HAND && player.isShiftKeyDown()) {
            if (!level.isClientSide) {
                level.setBlock(pos, state.cycle(OPEN), UPDATE_ALL);
                level.playSound(null, pos, state.getValue(OPEN) ? SoundEvents.BARREL_CLOSE : SoundEvents.BARREL_OPEN,
                        SoundSource.BLOCKS, 1.0F, 1.0F);
            }
            return InteractionResult.sidedSuccess(level.isClientSide);
        }
        if (!state.getValue(OPEN)) {
            if (held.getItem() instanceof IceShovelItem || held.is(MHItems.WINE_GLASS.get())
                    || held.getItem() instanceof ShakerItem || held.getItem() instanceof IngredientTankItem
                    || FluidUtil.getFluidContained(held).isPresent()) {
                return InteractionResult.CONSUME;
            }
            return InteractionResult.PASS;
        }
        if (held.getItem() instanceof IceShovelItem && IceShovelItem.isFilled(held)) {
            if (!level.isClientSide && tryAddWaste(level, pos, hit.getDirection(), ICE_WASTE_AMOUNT)) {
                IceShovelItem.setFilled(held, false);
                playPourSound(level, pos);
            }
            return InteractionResult.sidedSuccess(level.isClientSide);
        }
        if (held.is(MHItems.WINE_GLASS.get())) {
            if (!level.isClientSide && level.getBlockEntity(pos) instanceof WasteBinBlockEntity bin && bin.tryFillGlass()) {
                ItemStack drink = new ItemStack(MHItems.ERROR_DRINK.get());
                player.setItemInHand(hand, ItemUtils.createFilledResult(held, player, drink, false));
            }
            return InteractionResult.sidedSuccess(level.isClientSide);
        }
        if (held.getItem() instanceof ShakerItem) {
            if (ShakerItem.isPourOpen(held)) {
                if (!level.isClientSide && tryAddWaste(level, pos, hit.getDirection(), FluidType.BUCKET_VOLUME)) {
                    ShakerItem.resetAfterPour(held);
                    playPourSound(level, pos);
                }
                return InteractionResult.sidedSuccess(level.isClientSide);
            }
            if (!level.isClientSide && ShakerItem.isOpen(held)) {
                FluidUtil.getFluidHandler(level, pos, hit.getDirection()).ifPresent(intake -> {
                    var result = ShakerBlockEntity.emptyItemInto(held, intake);
                    ItemStack extra = result.extra();
                    if (!extra.isEmpty() && !player.addItem(extra)) {
                        player.drop(extra, false);
                    }
                    if (result.poured() > 0) {
                        playPourSound(level, pos);
                    }
                });
            }
            return InteractionResult.sidedSuccess(level.isClientSide);
        }
        if (held.getItem() instanceof IngredientTankItem) {
            if (!level.isClientSide) {
                FluidUtil.getFluidHandler(level, pos, hit.getDirection()).ifPresent(intake ->
                        FluidUtil.getFluidHandler(held).ifPresent(source -> {
                            if (FluidPouring.transfer(source, intake, Integer.MAX_VALUE) > 0) {
                                playPourSound(level, pos);
                            }
                        }));
            }
            return InteractionResult.sidedSuccess(level.isClientSide);
        }
        if (FluidUtil.getFluidContained(held).isPresent()) {
            if (!level.isClientSide) {
                FluidUtil.interactWithFluidHandler(player, hand, level, pos, hit.getDirection());
            }
            return InteractionResult.sidedSuccess(level.isClientSide);
        }
        return InteractionResult.PASS;
    }

    private static boolean tryAddWaste(Level level, BlockPos pos, Direction side, int amount) {
        return FluidUtil.getFluidHandler(level, pos, side).map(intake -> {
            var waste = new FluidStack(Fluids.WATER, amount);
            return intake.fill(waste, FluidAction.SIMULATE) == amount
                    && intake.fill(waste, FluidAction.EXECUTE) == amount;
        }).orElse(false);
    }

    private static void playPourSound(Level level, BlockPos pos) {
        level.playSound(null, pos, SoundEvents.BUCKET_EMPTY, SoundSource.BLOCKS, 1.0F, 1.0F);
    }
}
