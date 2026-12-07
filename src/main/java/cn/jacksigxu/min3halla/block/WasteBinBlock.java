package cn.jacksigxu.min3halla.block;

import cn.jacksigxu.min3halla.block.entity.ShakerBlockEntity;
import cn.jacksigxu.min3halla.block.entity.WasteBinBlockEntity;
import cn.jacksigxu.min3halla.init.MHItems;
import cn.jacksigxu.min3halla.item.IngredientTankItem;
import cn.jacksigxu.min3halla.item.ShakerItem;
import cn.jacksigxu.min3halla.tool.FluidPouring;
import net.minecraft.core.BlockPos;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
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
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;
import net.minecraftforge.fluids.FluidUtil;

@SuppressWarnings("deprecation")
public class WasteBinBlock extends Block implements EntityBlock {
    private static final VoxelShape SHAPE = box(2, 0, 2, 14, 16, 14);

    public WasteBinBlock() {
        super(Properties.of().strength(1.5F).sound(SoundType.METAL).noOcclusion());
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
        if (held.is(MHItems.WINE_GLASS.get())) {
            if (!level.isClientSide && level.getBlockEntity(pos) instanceof WasteBinBlockEntity bin && bin.tryFillGlass()) {
                ItemStack drink = new ItemStack(MHItems.ERROR_DRINK.get());
                player.setItemInHand(hand, ItemUtils.createFilledResult(held, player, drink, false));
            }
            return InteractionResult.sidedSuccess(level.isClientSide);
        }
        if (held.getItem() instanceof ShakerItem) {
            if (!level.isClientSide && ShakerItem.isOpen(held)) {
                FluidUtil.getFluidHandler(level, pos, hit.getDirection()).ifPresent(intake -> {
                    ItemStack extra = ShakerBlockEntity.emptyItemInto(held, intake);
                    if (!extra.isEmpty() && !player.addItem(extra)) {
                        player.drop(extra, false);
                    }
                });
            }
            return InteractionResult.sidedSuccess(level.isClientSide);
        }
        if (held.getItem() instanceof IngredientTankItem) {
            if (!level.isClientSide) {
                FluidUtil.getFluidHandler(level, pos, hit.getDirection()).ifPresent(intake ->
                        FluidUtil.getFluidHandler(held)
                                .ifPresent(source -> FluidPouring.transfer(source, intake, Integer.MAX_VALUE)));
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
}
