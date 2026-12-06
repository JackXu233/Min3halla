package cn.jacksigxu.min3halla.item;

import cn.jacksigxu.min3halla.block.ShakerBlock;
import cn.jacksigxu.min3halla.client.renderer.ShakerItemRenderer;
import net.minecraft.client.renderer.BlockEntityWithoutLevelRenderer;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraftforge.client.extensions.common.IClientItemExtensions;

import java.util.function.Consumer;

public class ShakerItem extends BlockItem {
    public ShakerItem(Block block) {
        super(block, new Properties().stacksTo(1));
    }

    public static boolean isOpen(ItemStack stack) {
        CompoundTag state = stack.getTagElement(BLOCK_STATE_TAG);
        return state != null && Boolean.parseBoolean(state.getString(ShakerBlock.OPEN.getName()));
    }

    @Override
    public InteractionResult useOn(UseOnContext context) {
        Player player = context.getPlayer();
        return player != null && player.isShiftKeyDown() ? super.useOn(context) : InteractionResult.PASS;
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (!level.isClientSide) {
            boolean opening = !isOpen(stack);
            stack.getOrCreateTagElement(BLOCK_STATE_TAG).putString(ShakerBlock.OPEN.getName(), Boolean.toString(opening));
        }
        return InteractionResultHolder.sidedSuccess(stack, level.isClientSide);
    }

    @Override
    public void initializeClient(Consumer<IClientItemExtensions> consumer) {
        consumer.accept(new IClientItemExtensions() {
            private ShakerItemRenderer renderer;

            @Override
            public BlockEntityWithoutLevelRenderer getCustomRenderer() {
                if (renderer == null) {
                    renderer = new ShakerItemRenderer();
                }
                return renderer;
            }
        });
    }
}
