package cn.jacksigxu.min3halla.block.drink;

import cn.jacksigxu.min3halla.MHMod;
import cn.jacksigxu.min3halla.block.entity.BedrockDrinkBlockEntity;
import cn.jacksigxu.min3halla.init.MHBlockShapes;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.DirectionProperty;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.level.storage.loot.LootParams;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

import java.util.List;

@SuppressWarnings("deprecation")
public class PlacedDrinkBlock extends Block implements EntityBlock {
    public static final ResourceLocation CONTENTS_DROP = MHMod.loc("placed_drink");
    public static final DirectionProperty FACING = HorizontalDirectionalBlock.FACING;
    private static final VoxelShape CUP_SHAPE = box(4, 0, 4, 12, 15, 12);

    private static final VoxelShape ICED_TEA_SHAPE = box(4.4, 0, 4.4, 11.6, 15.4, 11.6);
    private static final VoxelShape AFTERGLOW_SHAPE = box(3.75, 0, 3.75, 12.25, 10.2, 12.25);

    private static final VoxelShape BEER_SHAPE = box(2.5, 0, 2.5, 13.5, 16, 13.5);
    private static final VoxelShape BLEEDING_JANE_SHAPE = box(5, 0, 5, 11, 16, 11);
    private static final VoxelShape BLOOM_LIGHT_SHAPE = box(4, 0, 4, 12, 16, 12);
    private static final VoxelShape COBALT_VELVET_SHAPE = box(3, 0, 3, 13, 9.5, 13);
    private static final VoxelShape FLAMING_MOAI_SHAPE = box(4, 0, 4, 10, 16, 10);
    private static final VoxelShape GUT_PUNCH_SHAPE = box(3, 0, 3, 13, 13, 13);
    private static final VoxelShape PIANO_MAN_SHAPE = box(4, 0, 4, 12, 20, 12);
    private static final VoxelShape PIANO_WOMAN_SHAPE = box(4, 0, 4, 12, 18, 12);
    private static final VoxelShape SUNSHINE_CLOUD_SHAPE = box(3, 0, 3, 13, 9, 13);
    private static final VoxelShape MULAN_TEA_SHAPE = box(4.5, 0, 4.5, 11.5, 14, 11.5);
    private static final VoxelShape A_FEDORA_SHAPE = box(4, 0, 4, 12, 5, 12);
    private static final VoxelShape ALARM_LAMP_SHAPE = box(3, 0, 3, 13, 11, 13);

    public PlacedDrinkBlock() {
        super(Properties.of().strength(0.25f).dynamicShape().noOcclusion());
    }

    @Override
    public InteractionResult use(BlockState pState, Level pLevel, BlockPos pPos, Player pPlayer, InteractionHand pHand, BlockHitResult pHit) {
        if (pPlayer.isShiftKeyDown() && pPlayer.getItemInHand(pHand).isEmpty()) {
            if (pLevel.isClientSide) {
                return InteractionResult.SUCCESS;
            }
            var stack = this.getCloneItemStack(pState, pHit, pLevel, pPos, pPlayer);
            if (!pLevel.removeBlock(pPos, false)) {
                return InteractionResult.FAIL;
            }
            pLevel.gameEvent(GameEvent.BLOCK_DESTROY, pPos, GameEvent.Context.of(pPlayer, pState));
            pLevel.playSound(null, pPos, SoundEvents.ITEM_PICKUP, SoundSource.BLOCKS, 1.0F, 0.8F + pLevel.random.nextFloat() * 0.4F);

            if (stack.isEmpty() || (pPlayer.isCreative() && pPlayer.getInventory().contains(stack))) {
                return InteractionResult.CONSUME;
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
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(FACING);
    }

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        return defaultBlockState().setValue(FACING, context.getHorizontalDirection().getOpposite());
    }

    @Override
    public RenderShape getRenderShape(BlockState state) {
        return RenderShape.ENTITYBLOCK_ANIMATED;
    }

    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new BedrockDrinkBlockEntity(pos, state);
    }

    @Override
    public void setPlacedBy(Level level, BlockPos pos, BlockState state, LivingEntity placer, ItemStack stack) {
        if (level.getBlockEntity(pos) instanceof BedrockDrinkBlockEntity drink) {
            drink.setDrink(stack);
        }
    }

    @Override
    public ItemStack getCloneItemStack(BlockGetter level, BlockPos pos, BlockState state) {
        return level.getBlockEntity(pos) instanceof BedrockDrinkBlockEntity drink ? drink.copyDrink() : ItemStack.EMPTY;
    }

    @Override
    public List<ItemStack> getDrops(BlockState state, LootParams.Builder params) {
        return super.getDrops(state, params.withDynamicDrop(CONTENTS_DROP, drops -> {
            if (params.getOptionalParameter(LootContextParams.BLOCK_ENTITY) instanceof BedrockDrinkBlockEntity drink) {
                ItemStack stack = drink.copyDrink();
                if (!stack.isEmpty()) {
                    drops.accept(stack);
                }
            }
        }));
    }

    @Override
    public VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        if (level.getBlockEntity(pos) instanceof BedrockDrinkBlockEntity drink) {
            return getDrinkShape(drink.getDrinkItem(), state);
        }
        return CUP_SHAPE;
    }

    public static VoxelShape getDrinkShape(Item item, BlockState state) {
        return switch (BuiltInRegistries.ITEM.getKey(item).getPath()) {
            case "iced_tea" -> ICED_TEA_SHAPE;
            case "afterglow" -> AFTERGLOW_SHAPE;
            case "bad_touch", "blue_fairy", "marsblast", "mercuryblast", "moonblast", "sugar_rush", "septwolves" -> MHBlockShapes.BAD_TOUCH;
            case "beer", "frothy_water" -> BEER_SHAPE;
            case "bleeding_jane" -> BLEEDING_JANE_SHAPE;
            case "bloom_light", "brandtini", "fluffy_dream", "fringe_weaver", "grizzly_temple", "sparkle_star" -> BLOOM_LIGHT_SHAPE;
            case "cobalt_velvet" -> COBALT_VELVET_SHAPE;
            case "crevice_spike", "pile_driver", "suplex" -> MHBlockShapes.CREVICE_SPIKE;
            case "flaming_moai" -> FLAMING_MOAI_SHAPE;
            case "gut_punch" -> GUT_PUNCH_SHAPE;
            case "piano_man" -> PIANO_MAN_SHAPE;
            case "piano_woman" -> PIANO_WOMAN_SHAPE;
            case "sunshine_cloud", "zen_star" -> SUNSHINE_CLOUD_SHAPE;
            case "mulan_tea" -> MULAN_TEA_SHAPE;
            case "a_fedora" -> A_FEDORA_SHAPE;
            case "rum" -> MHBlockShapes.RUM_SHAPE.apply(state);
            case "absinthe" -> MHBlockShapes.ABSINTHE_SHAPE.apply(state);
            case "alarm_lamp", "superb_basketball" -> ALARM_LAMP_SHAPE;
            case "fox_wine" -> state.getValue(FACING).getAxis() == Direction.Axis.X
                    ? box(3.5, 0, 3, 12.5, 11, 13) : box(3, 0, 3.5, 13, 11, 12.5);
            default -> CUP_SHAPE;
        };
    }

}
