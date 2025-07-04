package cn.jacksigxu.min3halla.datagen;

import cn.jacksigxu.min3halla.MHMod;
import cn.jacksigxu.min3halla.init.MHItems;
import cn.jacksigxu.min3halla.recipe.builder.MixingRecipeBuilder;
import net.minecraft.data.PackOutput;
import net.minecraft.data.recipes.FinishedRecipe;
import net.minecraft.data.recipes.RecipeProvider;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraftforge.common.crafting.conditions.IConditionBuilder;

import java.util.function.Consumer;

public class ModRecipeProvider extends RecipeProvider implements IConditionBuilder {

    public ModRecipeProvider(PackOutput pOutput) {
        super(pOutput);
    }

    @Override
    protected void buildRecipes(Consumer<FinishedRecipe> pWriter) {
        MixingRecipeBuilder.builder(MHItems.A_FEDORA.get())
                .extra(Ingredient.of(MHItems.A_FEDORA.get()))
                .unlockedBy(getHasName(MHItems.A_FEDORA.get()), has(MHItems.A_FEDORA.get()))
                .save(pWriter, mixing("a_fedora"));

        MixingRecipeBuilder.builder(MHItems.SUGAR_RUSH.get())
                .ingredients(2, 0, 1, 0, -1)
                .unlockedBy(getHasName(MHItems.ADELHYDE.get()), has(MHItems.ADELHYDE.get()))
                .save(pWriter, mixing("sugar_rush"));
        MixingRecipeBuilder.builder(MHItems.SUGAR_RUSH.get())
                .ingredients(4, 0, 2, 0, -1)
                .big()
                .unlockedBy(getHasName(MHItems.ADELHYDE.get()), has(MHItems.ADELHYDE.get()))
                .save(pWriter, mixing("sugar_rush", true));
    }

    public static ResourceLocation mixing(String name) {
        return mixing(name, false);
    }

    public static ResourceLocation mixing(String name, boolean big) {
        return MHMod.loc("mixing/" + name + (big ? "_big" : ""));
    }
}
