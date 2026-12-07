package cn.jacksigxu.min3halla.item;

import cn.jacksigxu.min3halla.block.entity.IngredientTankBlockEntity;
import cn.jacksigxu.min3halla.client.renderer.IngredientTankRenderer;
import cn.jacksigxu.min3halla.tool.FluidPouring;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.BlockEntityWithoutLevelRenderer;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionResult;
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

public class IngredientTankItem extends BlockItem {
    public IngredientTankItem(Block block) {
        super(block, new Properties().stacksTo(1));
    }

    @Override
    public ICapabilityProvider initCapabilities(ItemStack stack, @Nullable CompoundTag tag) {
        return new FluidHandlerItemStack(stack, IngredientTankBlockEntity.CAPACITY);
    }

    @Override
    public InteractionResult onItemUseFirst(ItemStack stack, UseOnContext context) {
        if (context.getPlayer() != null && context.getPlayer().isShiftKeyDown()) {
            return InteractionResult.PASS;
        }
        if (!(context.getLevel().getBlockEntity(context.getClickedPos()) instanceof IngredientTankBlockEntity)) {
            return InteractionResult.PASS;
        }
        return FluidUtil.getFluidHandler(stack)
                .map(source -> FluidPouring.pourIntoBlock(context, source, IngredientTankBlockEntity.CAPACITY))
                .orElse(InteractionResult.PASS);
    }

    @Override
    public void appendHoverText(ItemStack stack, @Nullable Level level, List<Component> tooltip, TooltipFlag flag) {
        super.appendHoverText(stack, level, tooltip, flag);
        FluidUtil.getFluidContained(stack).ifPresent(fluid -> tooltip.add(Component.translatable(
                "tooltip.min3halla.ingredient_tank.fluid", fluid.getDisplayName(), fluid.getAmount(), IngredientTankBlockEntity.CAPACITY)));
    }

    @Override
    public void initializeClient(Consumer<IClientItemExtensions> consumer) {
        consumer.accept(new IClientItemExtensions() {
            private IngredientTankRenderer renderer;

            @Override
            public BlockEntityWithoutLevelRenderer getCustomRenderer() {
                if (renderer == null) {
                    Minecraft client = Minecraft.getInstance();
                    renderer = new IngredientTankRenderer(client.getBlockEntityRenderDispatcher(), client.getEntityModels());
                }
                return renderer;
            }
        });
    }
}
