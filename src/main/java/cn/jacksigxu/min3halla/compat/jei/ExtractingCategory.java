package cn.jacksigxu.min3halla.compat.jei;

import cn.jacksigxu.min3halla.MHMod;
import cn.jacksigxu.min3halla.init.MHItems;
import cn.jacksigxu.min3halla.recipe.ExtractingRecipe;
import mezz.jei.api.constants.VanillaTypes;
import mezz.jei.api.gui.builder.IRecipeLayoutBuilder;
import mezz.jei.api.gui.drawable.IDrawable;
import mezz.jei.api.gui.drawable.IDrawableAnimated;
import mezz.jei.api.gui.ingredient.IRecipeSlotsView;
import mezz.jei.api.helpers.IGuiHelper;
import mezz.jei.api.recipe.IFocusGroup;
import mezz.jei.api.recipe.RecipeIngredientRole;
import mezz.jei.api.recipe.RecipeType;
import mezz.jei.api.recipe.category.IRecipeCategory;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.fluids.FluidStack;
import org.jetbrains.annotations.NotNull;

import javax.annotation.ParametersAreNonnullByDefault;

@SuppressWarnings("removal")
public class ExtractingCategory implements IRecipeCategory<ExtractingRecipe> {

    public static final ResourceLocation TEXTURE = MHMod.loc("textures/gui/extractor.png");

    public static final RecipeType<ExtractingRecipe> TYPE = new RecipeType<>(MHMod.loc("extracting"), ExtractingRecipe.class);

    private static final int BG_X = 15;
    private static final int BG_Y = 15;
    private static final int BG_WIDTH = 118;
    private static final int BG_HEIGHT = 53;

    private final IDrawable background;
    private final IDrawable icon;
    private final IDrawableAnimated arrow;

    public ExtractingCategory(IGuiHelper helper) {
        this.background = helper.drawableBuilder(TEXTURE, BG_X, BG_Y, BG_WIDTH, BG_HEIGHT)
                .setTextureSize(256, 256)
                .build();

        this.icon = helper.createDrawableIngredient(VanillaTypes.ITEM_STACK, new ItemStack(MHItems.EXTRACTOR.get()));

        this.arrow = helper.drawableBuilder(TEXTURE, 177, 0, 22, 16)
                .setTextureSize(256, 256)
                .buildAnimated(100, IDrawableAnimated.StartDirection.LEFT, false);
    }

    @Override
    @ParametersAreNonnullByDefault
    public void draw(ExtractingRecipe recipe, IRecipeSlotsView recipeSlotsView, GuiGraphics guiGraphics, double mouseX, double mouseY) {
        this.arrow.draw(guiGraphics, 77 - BG_X, 33 - BG_Y);
    }

    @Override
    public @NotNull RecipeType<ExtractingRecipe> getRecipeType() {
        return TYPE;
    }

    @Override
    public @NotNull Component getTitle() {
        return Component.translatable("block.min3halla.extractor");
    }

    @Override
    public @NotNull IDrawable getBackground() {
        return background;
    }

    @Override
    public @NotNull IDrawable getIcon() {
        return icon;
    }

    @Override
    @ParametersAreNonnullByDefault
    public void setRecipe(IRecipeLayoutBuilder builder, ExtractingRecipe recipe, IFocusGroup group) {
        var ingredients = recipe.getIngredients();
        builder.addSlot(RecipeIngredientRole.INPUT, 18 - BG_X, 33 - BG_Y)
                .addIngredients(ingredients.get(0));
        builder.addSlot(RecipeIngredientRole.INPUT, 46 - BG_X, 33 - BG_Y)
                .addIngredients(ingredients.get(1));
        addFluidSlot(builder, RecipeIngredientRole.OUTPUT, 114 - BG_X, 18 - BG_Y, recipe.getOutputFluid());
    }

    private static void addFluidSlot(IRecipeLayoutBuilder builder, RecipeIngredientRole role, int x, int y, FluidStack fluid) {
        builder.addSlot(role, x, y)
                .setFluidRenderer(fluid.getAmount(), false, 16, 47)
                .addFluidStack(fluid.getFluid(), fluid.getAmount(), fluid.getTag());
    }
}
