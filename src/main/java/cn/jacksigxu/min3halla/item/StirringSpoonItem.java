package cn.jacksigxu.min3halla.item;

import cn.jacksigxu.min3halla.client.renderer.StirringSpoonItemRenderer;
import net.minecraft.client.renderer.BlockEntityWithoutLevelRenderer;
import net.minecraft.world.item.Item;
import net.minecraftforge.client.extensions.common.IClientItemExtensions;

import java.util.function.Consumer;

public class StirringSpoonItem extends Item {
    public StirringSpoonItem() {
        super(new Properties().stacksTo(1));
    }

    @Override
    public void initializeClient(Consumer<IClientItemExtensions> consumer) {
        consumer.accept(new IClientItemExtensions() {
            private StirringSpoonItemRenderer renderer;

            @Override
            public BlockEntityWithoutLevelRenderer getCustomRenderer() {
                if (renderer == null) {
                    renderer = new StirringSpoonItemRenderer();
                }
                return renderer;
            }
        });
    }
}
