package cn.jacksigxu.min3halla.item;

import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;

public class BigDrinkItem extends DrinkItem {

    public BigDrinkItem(FoodProperties foodProperties) {
        super(foodProperties);
    }

    public BigDrinkItem(FoodProperties foodProperties, int alcohol) {
        super(foodProperties);
        this.alcohol = alcohol;
    }

    public BigDrinkItem(Block block, FoodProperties foodProperties, int alcohol) {
        super(block, foodProperties, alcohol);
    }

    @Override
    public int getUseDuration(ItemStack pStack) {
        return 64;
    }
}
