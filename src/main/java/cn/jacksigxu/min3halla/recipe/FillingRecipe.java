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
import net.minecraft.world.item.crafting.ShapedRecipe;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.material.Fluid;
import net.minecraftforge.fluids.FluidStack;
import net.minecraftforge.registries.ForgeRegistries;
import org.jetbrains.annotations.Nullable;

public class FillingRecipe implements Recipe<SimpleContainer> {

    public static final int DEFAULT_TICKS = 100;

    private final Ingredient ingredient;
    private final FluidStack inputFluid;
    private final ItemStack output;
    private final int ticks;
    private final ResourceLocation id;

    public FillingRecipe(Ingredient ingredient, FluidStack inputFluid, ItemStack output, int ticks, ResourceLocation id) {
        if (inputFluid.isEmpty() || ticks <= 0) {
            throw new IllegalArgumentException("Filling recipe requires a non-empty input_fluid and positive tick");
        }
        this.ingredient = ingredient;
        this.inputFluid = inputFluid.copy();
        this.output = output.copy();
        this.ticks = ticks;
        this.id = id;
    }

    public boolean matches(ItemStack itemStack, FluidStack fluidStack) {
        if (!this.ingredient.test(itemStack)) {
            return false;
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
        return this.ingredient.test(pContainer.getItem(0));
    }

    @Override
    public NonNullList<Ingredient> getIngredients() {
        NonNullList<Ingredient> list = NonNullList.create();
        list.add(this.ingredient);
        return list;
    }

    @Override
    public ItemStack assemble(SimpleContainer pContainer, RegistryAccess pRegistryAccess) {
        return this.output.copy();
    }

    @Override
    public boolean canCraftInDimensions(int pWidth, int pHeight) {
        return true;
    }

    @Override
    public ItemStack getResultItem(@Nullable RegistryAccess pRegistryAccess) {
        return this.output.copy();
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

    public Ingredient getIngredient() {
        return this.ingredient;
    }

    public FluidStack getInputFluid() {
        return this.inputFluid;
    }

    public int getTicks() {
        return this.ticks;
    }

    public static class Type implements RecipeType<FillingRecipe> {
        public static final Type INSTANCE = new Type();
        public static final String ID = "filling";
    }

    public static class Serializer implements RecipeSerializer<FillingRecipe> {
        public static final Serializer INSTANCE = new Serializer();
        public static final ResourceLocation ID = MHMod.loc("filling");

        @Override
        public FillingRecipe fromJson(ResourceLocation recipeLoc, JsonObject recipeJson) {
            Ingredient ingredient = Ingredient.fromJson(GsonHelper.getAsJsonObject(recipeJson, "ingredient"));
            FluidStack inputFluid = readFluid(recipeJson, "input_fluid");
            ItemStack output = ShapedRecipe.itemStackFromJson(GsonHelper.getAsJsonObject(recipeJson, "output"));
            int ticks = GsonHelper.getAsInt(recipeJson, "tick", DEFAULT_TICKS);
            return new FillingRecipe(ingredient, inputFluid, output, ticks, recipeLoc);
        }

        private static FluidStack readFluid(JsonObject recipeJson, String key) {
            JsonObject fluidJson = GsonHelper.getAsJsonObject(recipeJson, key);
            ResourceLocation fluidId = new ResourceLocation(GsonHelper.getAsString(fluidJson, "fluid"));
            int amount = GsonHelper.getAsInt(fluidJson, "amount", 1000);
            Fluid fluid = ForgeRegistries.FLUIDS.getValue(fluidId);
            if (fluid == null) {
                throw new JsonSyntaxException("Unknown fluid '" + fluidId + "' in " + key);
            }
            return new FluidStack(fluid, amount);
        }

        @Override
        public @Nullable FillingRecipe fromNetwork(ResourceLocation pRecipeId, FriendlyByteBuf pBuffer) {
            Ingredient ingredient = Ingredient.fromNetwork(pBuffer);
            FluidStack inputFluid = FluidStack.readFromPacket(pBuffer);
            ItemStack output = pBuffer.readItem();
            int ticks = pBuffer.readVarInt();
            return new FillingRecipe(ingredient, inputFluid, output, ticks, pRecipeId);
        }

        @Override
        public void toNetwork(FriendlyByteBuf pBuffer, FillingRecipe pRecipe) {
            pRecipe.ingredient.toNetwork(pBuffer);
            pRecipe.inputFluid.writeToPacket(pBuffer);
            pBuffer.writeItemStack(pRecipe.output, false);
            pBuffer.writeVarInt(pRecipe.ticks);
        }
    }
}
