package cn.jacksigxu.min3halla.recipe;

import cn.jacksigxu.min3halla.MHMod;
import com.google.gson.JsonArray;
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

public class ExtractingRecipe implements Recipe<SimpleContainer> {

    public static final int DEFAULT_TICKS = 100;

    private final NonNullList<Ingredient> inputs;
    private final FluidStack outputFluid;
    private final int ticks;
    private final ResourceLocation id;

    public ExtractingRecipe(NonNullList<Ingredient> inputs, FluidStack outputFluid, int ticks, ResourceLocation id) {
        if (inputs.size() != 2 || outputFluid.isEmpty() || ticks <= 0) {
            throw new IllegalArgumentException("Extracting recipe requires exactly 2 inputs, a non-empty output_fluid and positive tick");
        }
        this.inputs = inputs;
        this.outputFluid = outputFluid.copy();
        this.ticks = ticks;
        this.id = id;
    }

    public boolean matches(ItemStack first, ItemStack second) {
        Ingredient a = this.inputs.get(0);
        Ingredient b = this.inputs.get(1);
        return (a.test(first) && b.test(second)) || (a.test(second) && b.test(first));
    }

    @Override
    public boolean matches(SimpleContainer pContainer, Level pLevel) {
        if (pLevel.isClientSide()) {
            return false;
        }
        return matches(pContainer.getItem(0), pContainer.getItem(1));
    }

    @Override
    public NonNullList<Ingredient> getIngredients() {
        return this.inputs;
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
    public ResourceLocation getId() {
        return this.id;
    }

    @Override
    public RecipeSerializer<?> getSerializer() {
        return Serializer.INSTANCE;
    }

    @Override
    public RecipeType<?> getType() {
        return Type.INSTANCE;
    }

    public FluidStack getOutputFluid() {
        return this.outputFluid;
    }

    public int getTicks() {
        return this.ticks;
    }

    public static class Type implements RecipeType<ExtractingRecipe> {
        public static final Type INSTANCE = new Type();
        public static final String ID = "extracting";
    }

    public static class Serializer implements RecipeSerializer<ExtractingRecipe> {
        public static final Serializer INSTANCE = new Serializer();
        public static final ResourceLocation ID = MHMod.loc("extracting");

        @Override
        public ExtractingRecipe fromJson(ResourceLocation recipeLoc, JsonObject recipeJson) {
            JsonArray array = GsonHelper.getAsJsonArray(recipeJson, "inputs");
            NonNullList<Ingredient> inputs = NonNullList.create();
            for (int i = 0; i < array.size(); i++) {
                inputs.add(Ingredient.fromJson(array.get(i).getAsJsonObject()));
            }
            FluidStack outputFluid = readFluid(recipeJson);
            int ticks = GsonHelper.getAsInt(recipeJson, "tick", DEFAULT_TICKS);
            return new ExtractingRecipe(inputs, outputFluid, ticks, recipeLoc);
        }

        private static FluidStack readFluid(JsonObject recipeJson) {
            JsonObject fluidJson = GsonHelper.getAsJsonObject(recipeJson, "output_fluid");
            ResourceLocation fluidId = new ResourceLocation(GsonHelper.getAsString(fluidJson, "fluid"));
            int amount = GsonHelper.getAsInt(fluidJson, "amount", 1000);
            Fluid fluid = ForgeRegistries.FLUIDS.getValue(fluidId);
            if (fluid == null) {
                throw new JsonSyntaxException("Unknown fluid '" + fluidId + "' in output_fluid");
            }
            return new FluidStack(fluid, amount);
        }

        @Override
        public @Nullable ExtractingRecipe fromNetwork(ResourceLocation pRecipeId, FriendlyByteBuf pBuffer) {
            int size = pBuffer.readVarInt();
            NonNullList<Ingredient> inputs = NonNullList.withSize(size, Ingredient.EMPTY);
            for (int i = 0; i < size; i++) {
                inputs.set(i, Ingredient.fromNetwork(pBuffer));
            }
            FluidStack outputFluid = FluidStack.readFromPacket(pBuffer);
            int ticks = pBuffer.readVarInt();
            return new ExtractingRecipe(inputs, outputFluid, ticks, pRecipeId);
        }

        @Override
        public void toNetwork(FriendlyByteBuf pBuffer, ExtractingRecipe pRecipe) {
            pBuffer.writeVarInt(pRecipe.inputs.size());
            for (Ingredient ingredient : pRecipe.inputs) {
                ingredient.toNetwork(pBuffer);
            }
            pRecipe.outputFluid.writeToPacket(pBuffer);
            pBuffer.writeVarInt(pRecipe.ticks);
        }
    }
}
