package cn.jacksigxu.min3halla.item;

import cn.jacksigxu.min3halla.block.IceBucketBlock;
import cn.jacksigxu.min3halla.client.renderer.IceBucketRenderer;
import cn.jacksigxu.min3halla.init.MHItems;
import net.minecraft.client.renderer.BlockEntityWithoutLevelRenderer;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraftforge.client.extensions.common.IClientItemExtensions;

import java.util.function.Consumer;

public class IceBucketItem extends BlockItem {
    public IceBucketItem(Block block) {
        super(block, new Properties().stacksTo(1));
    }

    public static ItemStack createFullStack() {
        return createStack(IceBucketBlock.CAPACITY);
    }

    public static ItemStack createStack(int ice) {
        ItemStack stack = new ItemStack(MHItems.ICE_BUCKET.get());
        if (ice > 0) {
            stack.getOrCreateTagElement(BLOCK_STATE_TAG)
                    .putString(IceBucketBlock.ICE.getName(), IceBucketBlock.ICE.getName(ice));
        }
        return stack;
    }

    public int getIce(ItemStack stack) {
        var state = stack.getTagElement(BLOCK_STATE_TAG);
        return state == null ? 0 : IceBucketBlock.ICE.getValue(state.getString(IceBucketBlock.ICE.getName())).orElse(0);
    }

    @Override
    public void initializeClient(Consumer<IClientItemExtensions> consumer) {
        consumer.accept(new IClientItemExtensions() {
            private IceBucketRenderer renderer;

            @Override
            public BlockEntityWithoutLevelRenderer getCustomRenderer() {
                if (renderer == null) {
                    renderer = new IceBucketRenderer();
                }
                return renderer;
            }
        });
    }
}
