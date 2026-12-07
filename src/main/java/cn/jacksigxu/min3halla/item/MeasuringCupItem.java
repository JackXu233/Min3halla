package cn.jacksigxu.min3halla.item;

import cn.jacksigxu.min3halla.block.entity.MeasuringCupBlockEntity;
import cn.jacksigxu.min3halla.client.renderer.MeasuringCupRenderer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.BlockEntityWithoutLevelRenderer;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraftforge.client.extensions.common.IClientItemExtensions;
import net.minecraftforge.common.capabilities.ICapabilityProvider;
import net.minecraftforge.fluids.capability.templates.FluidHandlerItemStack;
import org.jetbrains.annotations.Nullable;

import java.util.function.Consumer;

public class MeasuringCupItem extends FluidMeasureItem {
    public MeasuringCupItem(Block block) {
        super(block);
    }

    @Override
    public ICapabilityProvider initCapabilities(ItemStack stack, @Nullable CompoundTag tag) {
        return new FluidHandlerItemStack(stack, MeasuringCupBlockEntity.CAPACITY);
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
