package cn.jacksigxu.min3halla.item;

import cn.jacksigxu.min3halla.block.entity.MeasuringCupBlockEntity;
import cn.jacksigxu.min3halla.client.renderer.MeasuringCupRenderer;
import cn.jacksigxu.min3halla.tool.FluidPouring;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.BlockEntityWithoutLevelRenderer;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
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
        if (isPlacing(context)) {
            return InteractionResult.PASS;
        }
        return FluidUtil.getFluidHandler(stack)
                .map(source -> FluidPouring.pourIntoBlock(context, source, MeasuringCupBlockEntity.CAPACITY))
                .orElse(InteractionResult.PASS);
    }

    @Override
    public InteractionResult useOn(UseOnContext context) {
        return isPlacing(context) ? super.useOn(context) : InteractionResult.PASS;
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
