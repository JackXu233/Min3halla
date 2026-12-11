package cn.jacksigxu.min3halla.item;

import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.item.ItemStack;

public class BottleDrinkItem extends DrinkItem {

    public BottleDrinkItem(FoodProperties foodProperties) {
        super(foodProperties);
    }

    @Override
    public ItemStack getCraftingRemainingItem(ItemStack itemStack) {
        ItemStack res = itemStack.copy();
        res.setCount(1);
        return res;
    }

    @Override
    public boolean hasCraftingRemainingItem(ItemStack stack) {
        return super.hasCraftingRemainingItem(stack);
    }

    @Override
    public int getUseDuration(ItemStack pStack) {
        return 32;
    }

    @Override
    public boolean showsBigLabel() {
        return false;
    }
}
