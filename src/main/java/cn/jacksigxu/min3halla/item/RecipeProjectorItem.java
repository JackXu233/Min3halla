package cn.jacksigxu.min3halla.item;

import cn.jacksigxu.min3halla.client.renderer.RecipeProjectorRenderer;
import net.minecraft.client.renderer.BlockEntityWithoutLevelRenderer;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.level.block.Block;
import net.minecraftforge.client.extensions.common.IClientItemExtensions;

import java.util.function.Consumer;

public class RecipeProjectorItem extends BlockItem {
    public RecipeProjectorItem(Block block) {
        super(block, new Properties());
    }

    @Override
    public void initializeClient(Consumer<IClientItemExtensions> consumer) {
        consumer.accept(new IClientItemExtensions() {
            private RecipeProjectorRenderer renderer;

            @Override
            public BlockEntityWithoutLevelRenderer getCustomRenderer() {
                if (renderer == null) {
                    renderer = new RecipeProjectorRenderer();
                }
                return renderer;
            }
        });
    }
}
