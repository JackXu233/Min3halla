package cn.jacksigxu.min3halla.compat.jei;

import cn.jacksigxu.min3halla.MHMod;
import cn.jacksigxu.min3halla.gui.screen.AutoShakingMachineScreen;
import cn.jacksigxu.min3halla.gui.screen.BTCFillingMachineScreen;
import cn.jacksigxu.min3halla.gui.screen.DrinkMixerScreen;
import cn.jacksigxu.min3halla.gui.screen.ExtractorScreen;
import cn.jacksigxu.min3halla.gui.screen.FermentBarrelScreen;
import cn.jacksigxu.min3halla.init.MHItems;
import cn.jacksigxu.min3halla.recipe.ExtractingRecipe;
import cn.jacksigxu.min3halla.recipe.FermentingRecipe;
import cn.jacksigxu.min3halla.recipe.FillingRecipe;
import cn.jacksigxu.min3halla.recipe.MixingRecipe;
import mezz.jei.api.IModPlugin;
import mezz.jei.api.JeiPlugin;
import mezz.jei.api.registration.IGuiHandlerRegistration;
import mezz.jei.api.registration.IRecipeCatalystRegistration;
import mezz.jei.api.registration.IRecipeCategoryRegistration;
import mezz.jei.api.registration.IRecipeRegistration;
import net.minecraft.client.Minecraft;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.RecipeManager;
import org.jetbrains.annotations.NotNull;

import java.util.List;

@JeiPlugin
public class MHJeiPlugin implements IModPlugin {

    @Override
    public void registerCategories(IRecipeCategoryRegistration registration) {
        registration.addRecipeCategories(new MixingCategory(registration.getJeiHelpers().getGuiHelper()));
        registration.addRecipeCategories(new FermentingCategory(registration.getJeiHelpers().getGuiHelper()));
        registration.addRecipeCategories(new ExtractingCategory(registration.getJeiHelpers().getGuiHelper()));
        registration.addRecipeCategories(new FillingCategory(registration.getJeiHelpers().getGuiHelper()));
    }

    @Override
    public void registerRecipeCatalysts(IRecipeCatalystRegistration registration) {
        registration.addRecipeCatalyst(new ItemStack(MHItems.DRINK_MIXER.get()), MixingCategory.TYPE);
        registration.addRecipeCatalyst(new ItemStack(MHItems.AUTO_SHAKING_MACHINE.get()), MixingCategory.TYPE);
        registration.addRecipeCatalyst(new ItemStack(MHItems.FERMENT_BARREL.get()), FermentingCategory.TYPE);
        registration.addRecipeCatalyst(new ItemStack(MHItems.EXTRACTOR.get()), ExtractingCategory.TYPE);
        registration.addRecipeCatalyst(new ItemStack(MHItems.BTC_FILLING_MACHINE.get()), FillingCategory.TYPE);
    }

    @Override
    public void registerRecipes(IRecipeRegistration registration) {
        RecipeManager recipeManager = Minecraft.getInstance().level.getRecipeManager();

        List<MixingRecipe> mixingRecipes = recipeManager.getAllRecipesFor(MixingRecipe.Type.INSTANCE);
        registration.addRecipes(MixingCategory.TYPE, mixingRecipes.stream().filter(recipe -> !recipe.big).toList());

        List<FermentingRecipe> fermentingRecipes = recipeManager.getAllRecipesFor(FermentingRecipe.Type.INSTANCE);
        registration.addRecipes(FermentingCategory.TYPE, fermentingRecipes);

        List<ExtractingRecipe> extractingRecipes = recipeManager.getAllRecipesFor(ExtractingRecipe.Type.INSTANCE);
        registration.addRecipes(ExtractingCategory.TYPE, extractingRecipes);

        List<FillingRecipe> fillingRecipes = recipeManager.getAllRecipesFor(FillingRecipe.Type.INSTANCE);
        registration.addRecipes(FillingCategory.TYPE, fillingRecipes);
    }

    @Override
    public void registerGuiHandlers(IGuiHandlerRegistration registration) {
        registration.addRecipeClickArea(DrinkMixerScreen.class, 98, 88, 46, 13, MixingCategory.TYPE);
        registration.addRecipeClickArea(AutoShakingMachineScreen.class, 73, 33, 22, 16, MixingCategory.TYPE);
        registration.addRecipeClickArea(FermentBarrelScreen.class, 77, 33, 22, 15, FermentingCategory.TYPE);
        registration.addRecipeClickArea(ExtractorScreen.class, 77, 33, 22, 15, ExtractingCategory.TYPE);
        registration.addRecipeClickArea(BTCFillingMachineScreen.class, 82, 33, 22, 15, FillingCategory.TYPE);
    }

    @Override
    public @NotNull ResourceLocation getPluginUid() {
        return MHMod.loc("jei_plugin");
    }
}
