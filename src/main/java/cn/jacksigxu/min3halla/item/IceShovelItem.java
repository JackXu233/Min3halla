package cn.jacksigxu.min3halla.item;

import cn.jacksigxu.min3halla.client.renderer.IceShovelItemRenderer;
import cn.jacksigxu.min3halla.init.MHItems;
import net.minecraft.client.renderer.BlockEntityWithoutLevelRenderer;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.client.extensions.common.IClientItemExtensions;

import java.util.function.Consumer;

public class IceShovelItem extends Item {
    private static final String FILLED_TAG = "Filled";

    public IceShovelItem() {
        super(new Properties().stacksTo(1));
    }

    public static boolean isFilled(ItemStack stack) {
        CompoundTag tag = stack.getTag();
        return tag != null && tag.getBoolean(FILLED_TAG);
    }

    public static ItemStack createFullStack() {
        ItemStack stack = new ItemStack(MHItems.ICE_SHOVEL.get());
        setFilled(stack, true);
        return stack;
    }

    public static void setFilled(ItemStack stack, boolean filled) {
        if (filled) {
            stack.getOrCreateTag().putBoolean(FILLED_TAG, true);
            return;
        }
        CompoundTag tag = stack.getTag();
        if (tag != null) {
            tag.remove(FILLED_TAG);
            if (tag.isEmpty()) {
                stack.setTag(null);
            }
        }
    }

    @Override
    public void initializeClient(Consumer<IClientItemExtensions> consumer) {
        consumer.accept(new IClientItemExtensions() {
            private IceShovelItemRenderer renderer;

            @Override
            public BlockEntityWithoutLevelRenderer getCustomRenderer() {
                if (renderer == null) {
                    renderer = new IceShovelItemRenderer();
                }
                return renderer;
            }
        });
    }
}
