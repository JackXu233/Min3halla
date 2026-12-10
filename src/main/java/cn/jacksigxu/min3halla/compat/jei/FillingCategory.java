package cn.jacksigxu.min3halla.compat.jei;

import cn.jacksigxu.min3halla.MHMod;
import cn.jacksigxu.min3halla.init.MHItems;
import cn.jacksigxu.min3halla.recipe.FillingRecipe;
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
public class FillingCategory implements IRecipeCategory<FillingRecipe> {

    public static final ResourceLocation TEXTURE = MHMod.loc("textures/gui/btc_filling_machine.png");

    public static final RecipeType<FillingRecipe> TYPE = new RecipeType<>(MHMod.loc("filling"), FillingRecipe.class);

    private static final int BG_X = 48;
    private static final int BG_Y = 10;
    private static final int BG_WIDTH = 100;
    private static final int BG_HEIGHT = 62;

    private final IDrawable background;
    private final IDrawable icon;
    private final IDrawableAnimated arrow;

    public FillingCategory(IGuiHelper helper) {
        this.background = helper.drawableBuilder(TEXTURE, BG_X, BG_Y, BG_WIDTH, BG_HEIGHT)
                .setTextureSize(256, 256)
                .build();

        this.icon = helper.createDrawableIngredient(VanillaTypes.ITEM_STACK, new ItemStack(MHItems.BTC_FILLING_MACHINE.get()));

        this.arrow = helper.drawableBuilder(TEXTURE, 177, 0, 22, 16)
                .setTextureSize(256, 256)
                .buildAnimated(100, IDrawableAnimated.StartDirection.LEFT, false);
    }

    @Override
    @ParametersAreNonnullByDefault
    public void draw(FillingRecipe recipe, IRecipeSlotsView recipeSlotsView, GuiGraphics guiGraphics, double mouseX, double mouseY) {
        this.arrow.draw(guiGraphics, 82 - BG_X, 33 - BG_Y);
    }

    @Override
    public @NotNull RecipeType<FillingRecipe> getRecipeType() {
        return TYPE;
    }

    @Override
    public @NotNull Component getTitle() {
        return Component.translatable("block.min3halla.btc_filling_machine");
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
    public void setRecipe(IRecipeLayoutBuilder builder, FillingRecipe recipe, IFocusGroup group) {
        addFluidSlot(builder, RecipeIngredientRole.INPUT, 51 - BG_X, 18 - BG_Y, recipe.getInputFluid());
        builder.addSlot(RecipeIngredientRole.INPUT, 124 - BG_X, 15 - BG_Y)
                .addItemStack(new ItemStack(MHItems.BTC_CAN.get()));
        builder.addSlot(RecipeIngredientRole.OUTPUT, 124 - BG_X, 48 - BG_Y)
                .addItemStack(recipe.getResultItem(null));
    }

    private static void addFluidSlot(IRecipeLayoutBuilder builder, RecipeIngredientRole role, int x, int y, FluidStack fluid) {
        builder.addSlot(role, x, y)
                .setFluidRenderer(fluid.getAmount(), false, 16, 47)
                .addFluidStack(fluid.getFluid(), fluid.getAmount(), fluid.getTag());
    }
}
