package cn.jacksigxu.min3halla.item;

import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.item.ItemStack;

public class BigDrinkItem extends DrinkItem {

    public BigDrinkItem(FoodProperties foodProperties, int alcohol) {
        super(foodProperties, alcohol);
    }

    @Override
    public int getUseDuration(ItemStack pStack) {
        return 64;
    }
}
