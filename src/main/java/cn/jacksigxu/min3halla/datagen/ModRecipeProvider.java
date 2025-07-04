package cn.jacksigxu.min3halla.datagen;

import cn.jacksigxu.min3halla.MHMod;
import cn.jacksigxu.min3halla.init.MHItems;
import cn.jacksigxu.min3halla.recipe.builder.MixingRecipeBuilder;
import net.minecraft.data.PackOutput;
import net.minecraft.data.recipes.FinishedRecipe;
import net.minecraft.data.recipes.RecipeProvider;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.common.crafting.conditions.IConditionBuilder;

import java.util.function.Consumer;

public class ModRecipeProvider extends RecipeProvider implements IConditionBuilder {

    public ModRecipeProvider(PackOutput pOutput) {
        super(pOutput);
    }

    @Override
    protected void buildRecipes(Consumer<FinishedRecipe> pWriter) {
        MixingRecipeBuilder.builder(new ItemStack(MHItems.SUGAR_RUSH.get()))
                .ade(2)
                .pwd(1)
                .kar(-1)
                .unlockedBy(getHasName(MHItems.ADELHYDE.get()), has(MHItems.ADELHYDE.get()))
                .save(pWriter, mixing("sugar_rush"));
    }

    public static ResourceLocation mixing(String name) {
        return MHMod.loc("mixing/" + name);
    }
}
