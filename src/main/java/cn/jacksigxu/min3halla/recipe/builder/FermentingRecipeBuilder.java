package cn.jacksigxu.min3halla.recipe.builder;

import cn.jacksigxu.min3halla.recipe.FermentingRecipe;
import com.google.gson.JsonObject;
import net.minecraft.advancements.Advancement;
import net.minecraft.advancements.AdvancementRewards;
import net.minecraft.advancements.CriterionTriggerInstance;
import net.minecraft.advancements.RequirementsStrategy;
import net.minecraft.advancements.critereon.RecipeUnlockedTrigger;
import net.minecraft.data.recipes.FinishedRecipe;
import net.minecraft.data.recipes.RecipeBuilder;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.level.material.Fluid;
import net.minecraftforge.fluids.FluidStack;
import net.minecraftforge.registries.ForgeRegistries;
import org.jetbrains.annotations.Nullable;

import java.util.function.Consumer;

public class FermentingRecipeBuilder implements RecipeBuilder {
    private Ingredient ingredient = Ingredient.EMPTY;
    private FluidStack inputFluid = FluidStack.EMPTY;
    private final FluidStack outputFluid;
    private int ticks = FermentingRecipe.DEFAULT_TICKS;
    private String group = "";
    private final Advancement.Builder advancement = Advancement.Builder.recipeAdvancement();

    private FermentingRecipeBuilder(FluidStack outputFluid) {
        this.outputFluid = outputFluid.copy();
    }

    public static FermentingRecipeBuilder builder(FluidStack outputFluid) {
        return new FermentingRecipeBuilder(outputFluid);
    }

    public static FermentingRecipeBuilder builder(Fluid outputFluid, int amount) {
        return builder(new FluidStack(outputFluid, amount));
    }

    public FermentingRecipeBuilder ingredient(Ingredient ingredient) {
        this.ingredient = ingredient;
        return this;
    }

    public FermentingRecipeBuilder inputFluid(FluidStack inputFluid) {
        this.inputFluid = inputFluid.copy();
        return this;
    }

    public FermentingRecipeBuilder inputFluid(Fluid inputFluid, int amount) {
        return inputFluid(new FluidStack(inputFluid, amount));
    }

    public FermentingRecipeBuilder ticks(int ticks) {
        this.ticks = ticks;
        return this;
    }

    @Override
    public FermentingRecipeBuilder unlockedBy(String name, CriterionTriggerInstance criterion) {
        this.advancement.addCriterion(name, criterion);
        return this;
    }

    @Override
    public FermentingRecipeBuilder group(@Nullable String group) {
        this.group = group == null ? "" : group;
        return this;
    }

    @Override
    public Item getResult() {
        return this.outputFluid.getFluid().getBucket();
    }

    @Override
    public void save(Consumer<FinishedRecipe> consumer, ResourceLocation id) {
        // Keep datagen validation consistent with the runtime recipe.
        new FermentingRecipe(this.ingredient, this.inputFluid, this.outputFluid, this.ticks, id);
        if (this.advancement.getCriteria().isEmpty()) {
            throw new IllegalStateException("No way of obtaining recipe " + id);
        }
        this.advancement.parent(ROOT_RECIPE_ADVANCEMENT)
                .addCriterion("has_the_recipe", RecipeUnlockedTrigger.unlocked(id))
                .rewards(AdvancementRewards.Builder.recipe(id)).requirements(RequirementsStrategy.OR);
        consumer.accept(new Result(id, this.group, this.ingredient, this.inputFluid.copy(),
                this.outputFluid.copy(), this.ticks, this.advancement, id.withPrefix("recipes/")));
    }

    private record Result(ResourceLocation id, String group, Ingredient ingredient, FluidStack inputFluid,
                          FluidStack outputFluid, int ticks, Advancement.Builder advancement,
                          ResourceLocation advancementId) implements FinishedRecipe {
        @Override
        public void serializeRecipeData(JsonObject json) {
            if (!this.group.isEmpty()) {
                json.addProperty("group", this.group);
            }
            if (!this.ingredient.isEmpty()) {
                json.add("ingredient", this.ingredient.toJson());
            }
            if (!this.inputFluid.isEmpty()) {
                json.add("input_fluid", fluidJson(this.inputFluid));
            }
            json.add("output_fluid", fluidJson(this.outputFluid));
            json.addProperty("tick", this.ticks);
        }

        private static JsonObject fluidJson(FluidStack stack) {
            JsonObject json = new JsonObject();
            json.addProperty("fluid", ForgeRegistries.FLUIDS.getKey(stack.getFluid()).toString());
            json.addProperty("amount", stack.getAmount());
            return json;
        }

        @Override
        public ResourceLocation getId() {
            return this.id;
        }

        @Override
        public RecipeSerializer<?> getType() {
            return FermentingRecipe.Serializer.INSTANCE;
        }

        @Override
        public JsonObject serializeAdvancement() {
            return this.advancement.serializeToJson();
        }

        @Override
        public ResourceLocation getAdvancementId() {
            return this.advancementId;
        }
    }
}
