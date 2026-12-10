package cn.jacksigxu.min3halla.recipe;

import cn.jacksigxu.min3halla.MHMod;
import com.google.gson.JsonObject;
import com.google.gson.JsonSyntaxException;
import net.minecraft.core.NonNullList;
import net.minecraft.core.RegistryAccess;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.GsonHelper;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.material.Fluid;
import net.minecraftforge.fluids.FluidStack;
import net.minecraftforge.registries.ForgeRegistries;
import org.jetbrains.annotations.Nullable;

public class FermentingRecipe implements Recipe<SimpleContainer> {

    public static final int DEFAULT_TICKS = 600;

    private final Ingredient ingredient;
    private final FluidStack inputFluid;
    private final FluidStack outputFluid;
    private final int ticks;
    private final ResourceLocation id;

    public FermentingRecipe(Ingredient ingredient, FluidStack inputFluid, FluidStack outputFluid, int ticks, ResourceLocation id) {
        if (ingredient.isEmpty() && inputFluid.isEmpty()) {
            throw new IllegalArgumentException("Fermenting recipe requires ingredient or input_fluid");
        }
        if (outputFluid.isEmpty() || ticks <= 0) {
            throw new IllegalArgumentException("Fermenting recipe requires a non-empty output_fluid and positive tick");
        }
        this.ingredient = ingredient;
        this.inputFluid = inputFluid;
        this.outputFluid = outputFluid;
        this.ticks = ticks;
        this.id = id;
    }

    public boolean matches(ItemStack itemStack, FluidStack fluidStack) {
        if (this.ingredient.isEmpty()) {
            if (!itemStack.isEmpty()) {
                return false;
            }
        } else if (!this.ingredient.test(itemStack)) {
            return false;
        }

        if (this.inputFluid.isEmpty()) {
            return true;
        }
        return !fluidStack.isEmpty()
                && fluidStack.getFluid() == this.inputFluid.getFluid()
                && fluidStack.getAmount() >= this.inputFluid.getAmount();
    }

    @Override
    public boolean matches(SimpleContainer pContainer, Level pLevel) {
        if (pLevel.isClientSide()) {
            return false;
        }
        return matches(pContainer.getItem(0), FluidStack.EMPTY);
    }

    @Override
    public ItemStack assemble(SimpleContainer pContainer, RegistryAccess pRegistryAccess) {
        return ItemStack.EMPTY;
    }

    @Override
    public boolean canCraftInDimensions(int pWidth, int pHeight) {
        return true;
    }

    @Override
    public ItemStack getResultItem(@Nullable RegistryAccess pRegistryAccess) {
        return ItemStack.EMPTY;
    }

    @Override
    public NonNullList<Ingredient> getIngredients() {
        NonNullList<Ingredient> list = NonNullList.create();
        if (!this.ingredient.isEmpty()) {
            list.add(this.ingredient);
        }
        return list;
    }

    @Override
    public ResourceLocation getId() {
        return id;
    }

    @Override
    public RecipeSerializer<?> getSerializer() {
        return Serializer.INSTANCE;
    }

    @Override
    public RecipeType<?> getType() {
        return Type.INSTANCE;
    }

    public Ingredient getIngredient() {
        return ingredient;
    }

    public boolean hasItemInput() {
        return !this.ingredient.isEmpty();
    }

    public int getTicks() {
        return ticks;
    }

    public FluidStack getInputFluid() {
        return inputFluid;
    }

    public FluidStack getOutputFluid() {
        return outputFluid;
    }

    public static class Type implements RecipeType<FermentingRecipe> {
        public static final Type INSTANCE = new Type();
        public static final String ID = "fermenting";
    }

    public static class Serializer implements RecipeSerializer<FermentingRecipe> {
        public static final Serializer INSTANCE = new Serializer();
        public static final ResourceLocation ID = MHMod.loc("fermenting");

        @Override
        public FermentingRecipe fromJson(ResourceLocation recipeLoc, JsonObject recipeJson) {
            var ingredientJson = recipeJson.get("ingredient");
            Ingredient ingredient = ingredientJson == null || ingredientJson.isJsonNull()
                    || (ingredientJson.isJsonArray() && ingredientJson.getAsJsonArray().isEmpty())
                    ? Ingredient.EMPTY : Ingredient.fromJson(ingredientJson);
            var inputJson = recipeJson.get("input_fluid");
            FluidStack inputFluid = inputJson == null || inputJson.isJsonNull()
                    ? FluidStack.EMPTY : readFluid(recipeJson, "input_fluid");
            FluidStack outputFluid = readFluid(recipeJson, "output_fluid");
            int ticks = GsonHelper.getAsInt(recipeJson, "tick", DEFAULT_TICKS);
            try {
                return new FermentingRecipe(ingredient, inputFluid, outputFluid, ticks, recipeLoc);
            } catch (IllegalArgumentException e) {
                throw new JsonSyntaxException(e.getMessage(), e);
            }
        }

        private static FluidStack readFluid(JsonObject recipeJson, String key) {
            JsonObject fluidJson = GsonHelper.getAsJsonObject(recipeJson, key);
            ResourceLocation fluidId = new ResourceLocation(GsonHelper.getAsString(fluidJson, "fluid"));
            int amount = GsonHelper.getAsInt(fluidJson, "amount", 1000);
            Fluid fluid = ForgeRegistries.FLUIDS.getValue(fluidId);
            if (fluid == null) {
                throw new JsonSyntaxException("Unknown fluid '" + fluidId + "' in " + key);
            }
            FluidStack stack = new FluidStack(fluid, amount);
            if (stack.isEmpty()) {
                throw new JsonSyntaxException(key + " must specify a non-empty fluid and positive amount");
            }
            return stack;
        }

        @Override
        public FermentingRecipe fromNetwork(ResourceLocation pRecipeId, FriendlyByteBuf pBuffer) {
            Ingredient ingredient = Ingredient.fromNetwork(pBuffer);
            FluidStack inputFluid = FluidStack.readFromPacket(pBuffer);
            FluidStack outputFluid = FluidStack.readFromPacket(pBuffer);
            return new FermentingRecipe(ingredient, inputFluid, outputFluid, pBuffer.readVarInt(), pRecipeId);
        }

        @Override
        public void toNetwork(FriendlyByteBuf pBuffer, FermentingRecipe pRecipe) {
            pRecipe.ingredient.toNetwork(pBuffer);
            pRecipe.inputFluid.writeToPacket(pBuffer);
            pRecipe.outputFluid.writeToPacket(pBuffer);
            pBuffer.writeVarInt(pRecipe.ticks);
        }
    }
}
