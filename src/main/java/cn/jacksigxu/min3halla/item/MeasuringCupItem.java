package cn.jacksigxu.min3halla.item;

import cn.jacksigxu.min3halla.block.ShakerBlock;
import cn.jacksigxu.min3halla.block.entity.IngredientTankBlockEntity;
import cn.jacksigxu.min3halla.block.entity.MeasuringCupBlockEntity;
import cn.jacksigxu.min3halla.client.renderer.MeasuringCupRenderer;
import cn.jacksigxu.min3halla.tool.FluidPouring;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.BlockEntityWithoutLevelRenderer;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.phys.HitResult;
import net.minecraftforge.client.extensions.common.IClientItemExtensions;
import net.minecraftforge.common.capabilities.ICapabilityProvider;
import net.minecraftforge.fluids.FluidUtil;
import net.minecraftforge.fluids.capability.templates.FluidHandlerItemStack;
import org.jetbrains.annotations.Nullable;

import java.util.List;
import java.util.function.Consumer;

public class MeasuringCupItem extends BlockItem {
    public MeasuringCupItem(Block block) {
        super(block, new Properties().stacksTo(1));
    }

    @Override
    public ICapabilityProvider initCapabilities(ItemStack stack, @Nullable CompoundTag tag) {
        return new FluidHandlerItemStack(stack, MeasuringCupBlockEntity.CAPACITY);
    }

    @Override
    public InteractionResult onItemUseFirst(ItemStack stack, UseOnContext context) {
        boolean shaker = context.getLevel().getBlockState(context.getClickedPos()).getBlock() instanceof ShakerBlock;
        if (shaker && FluidUtil.getFluidContained(stack).isEmpty()) {
            return InteractionResult.FAIL;
        }
        if (isPlacing(context)) {
            return InteractionResult.PASS;
        }
        Player player = context.getPlayer();
        if (player != null && context.getLevel().getBlockEntity(context.getClickedPos()) instanceof IngredientTankBlockEntity) {
            player.startUsingItem(context.getHand());
            return InteractionResult.CONSUME;
        }
        return FluidUtil.getFluidHandler(stack)
                .map(source -> FluidPouring.pourIntoBlock(context, source, MeasuringCupBlockEntity.CAPACITY,
                        shaker ? SoundEvents.BOTTLE_EMPTY : null))
                .orElse(InteractionResult.PASS);
    }

    @Override
    public InteractionResult useOn(UseOnContext context) {
        return isPlacing(context) ? super.useOn(context) : InteractionResult.PASS;
    }

    @Override
    public int getUseDuration(ItemStack stack) {
        return 72000;
    }

    @Override
    public boolean shouldCauseReequipAnimation(ItemStack oldStack, ItemStack newStack, boolean slotChanged) {
        // Fluid updates replace the held stack on the client without changing the held cup.
        return slotChanged || !oldStack.is(this) || !newStack.is(this);
    }

    @Override
    public void onUseTick(Level level, LivingEntity entity, ItemStack stack, int remainingUseTicks) {
        if (level.isClientSide || !(entity instanceof Player player)) {
            return;
        }
        var hit = getPlayerPOVHitResult(level, player, ClipContext.Fluid.NONE);
        if (hit.getType() != HitResult.Type.BLOCK || !(level.getBlockEntity(hit.getBlockPos()) instanceof IngredientTankBlockEntity tank)) {
            player.stopUsingItem();
            return;
        }
        FluidUtil.getFluidHandler(stack).ifPresent(cup -> {
            if (tank.drawInto(cup) > 0) {
                var fluid = cup.getFluidInTank(0);
                player.displayClientMessage(Component.translatable("subtitle.min3halla.measuring_cup.drawing",
                        fluid.getDisplayName(), fluid.getAmount(), cup.getTankCapacity(0)), true);
            }
        });
    }

    private static boolean isPlacing(UseOnContext context) {
        Player player = context.getPlayer();
        return player != null && player.isShiftKeyDown();
    }

    @Override
    public void appendHoverText(ItemStack stack, @Nullable Level level, List<Component> tooltip, TooltipFlag flag) {
        super.appendHoverText(stack, level, tooltip, flag);
        FluidUtil.getFluidContained(stack).ifPresent(fluid -> tooltip.add(Component.translatable(
                "tooltip.min3halla.measuring_cup.fluid", fluid.getDisplayName(), fluid.getAmount(), MeasuringCupBlockEntity.CAPACITY)));
    }

    @Override
    public void initializeClient(Consumer<IClientItemExtensions> consumer) {
        consumer.accept(new IClientItemExtensions() {
            private MeasuringCupRenderer renderer;

            @Override
            public BlockEntityWithoutLevelRenderer getCustomRenderer() {
                if (renderer == null) {
                    Minecraft client = Minecraft.getInstance();
                    renderer = new MeasuringCupRenderer(client.getBlockEntityRenderDispatcher(), client.getEntityModels());
                }
                return renderer;
            }
        });
    }
}
