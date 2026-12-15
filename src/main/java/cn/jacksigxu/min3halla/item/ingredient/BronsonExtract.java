package cn.jacksigxu.min3halla.item.ingredient;

import cn.jacksigxu.min3halla.init.MHBlocks;
import cn.jacksigxu.min3halla.init.MHFluid;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.Style;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.Nullable;

import java.util.List;

public class BronsonExtract extends AbstractIngredientCan {

    public BronsonExtract() {
        super(MHBlocks.BRONSON_EXTRACT_BLOCK.get(), MHFluid.BRONSON_EXTRACT_FLUID);
    }

    @Override
    public void appendHoverText(ItemStack pStack, @Nullable Level pLevel, List<Component> pTooltipComponents, TooltipFlag pIsAdvanced) {
        pTooltipComponents.add(Component.translatable("des.min3halla.bronson_extract").withStyle(Style.EMPTY.withColor(0xffdf21)));
        pTooltipComponents.add(Component.translatable("des.min3halla.shift_place").withStyle(ChatFormatting.DARK_GRAY));
    }
}
