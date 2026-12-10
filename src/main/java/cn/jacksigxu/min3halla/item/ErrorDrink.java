package cn.jacksigxu.min3halla.item;

import cn.jacksigxu.min3halla.init.MHBlocks;
import cn.jacksigxu.min3halla.init.MHFoodProperties;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;

public class ErrorDrink extends DrinkItem {

    public ErrorDrink() {
        super(MHBlocks.ERROR_DRINK_BLOCK.get(), MHFoodProperties.ERROR_DRINK, 0);
    }

    @Override
    public Component getDescriptionTooltip(ItemStack stack) {
        return Component.translatable("des.min3halla.error_drink")
                .withStyle(ChatFormatting.GRAY).withStyle(ChatFormatting.OBFUSCATED);
    }

    @Override
    public boolean showsBigLabel() {
        return false;
    }

    @Override
    public boolean showsTags() {
        return false;
    }

    @Override
    public boolean showsAlcohol() {
        return false;
    }
}
