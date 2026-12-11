package cn.jacksigxu.min3halla.recipe.builder;

import cn.jacksigxu.min3halla.recipe.ExtractingRecipe;
import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import net.minecraft.advancements.Advancement;
import net.minecraft.advancements.AdvancementRewards;
import net.minecraft.advancements.CriterionTriggerInstance;
import net.minecraft.advancements.RequirementsStrategy;
import net.minecraft.advancements.critereon.RecipeUnlockedTrigger;
import net.minecraft.core.NonNullList;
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

public class ExtractingRecipeBuilder implements RecipeBuilder {
    private final NonNullList<Ingredient> inputs = NonNullList.create();
    private final FluidStack outputFluid;
    private int ticks = ExtractingRecipe.DEFAULT_TICKS;
    private String group = "";
    private final Advancement.Builder advancement = Advancement.Builder.recipeAdvancement();

    private ExtractingRecipeBuilder(FluidStack outputFluid) {
        this.outputFluid = outputFluid.copy();
    }

    public static ExtractingRecipeBuilder builder(FluidStack outputFluid) {
        return new ExtractingRecipeBuilder(outputFluid);
    }

    public static ExtractingRecipeBuilder builder(Fluid outputFluid, int amount) {
        return builder(new FluidStack(outputFluid, amount));
    }

    public ExtractingRecipeBuilder input(Ingredient ingredient) {
        this.inputs.add(ingredient);
        return this;
    }

    public ExtractingRecipeBuilder input(Item item) {
        return input(Ingredient.of(item));
    }

    public ExtractingRecipeBuilder ticks(int ticks) {
        this.ticks = ticks;
        return this;
    }

    @Override
    public ExtractingRecipeBuilder unlockedBy(String name, CriterionTriggerInstance criterion) {
        this.advancement.addCriterion(name, criterion);
        return this;
    }

    @Override
    public ExtractingRecipeBuilder group(@Nullable String group) {
        this.group = group == null ? "" : group;
        return this;
    }

    @Override
    public Item getResult() {
        return this.outputFluid.getFluid().getBucket();
    }

    @Override
    public void save(Consumer<FinishedRecipe> consumer, ResourceLocation id) {
        new ExtractingRecipe(this.inputs, this.outputFluid, this.ticks, id);
        if (this.advancement.getCriteria().isEmpty()) {
            throw new IllegalStateException("No way of obtaining recipe " + id);
        }
        this.advancement.parent(ROOT_RECIPE_ADVANCEMENT)
                .addCriterion("has_the_recipe", RecipeUnlockedTrigger.unlocked(id))
                .rewards(AdvancementRewards.Builder.recipe(id)).requirements(RequirementsStrategy.OR);
        consumer.accept(new Result(id, this.group, this.inputs, this.outputFluid.copy(),
                this.ticks, this.advancement, id.withPrefix("recipes/")));
    }

    private record Result(ResourceLocation id, String group, NonNullList<Ingredient> inputs, FluidStack outputFluid,
                          int ticks, Advancement.Builder advancement,
                          ResourceLocation advancementId) implements FinishedRecipe {
        @Override
        public void serializeRecipeData(JsonObject json) {
            if (!this.group.isEmpty()) {
                json.addProperty("group", this.group);
            }
            JsonArray array = new JsonArray();
            for (Ingredient ingredient : this.inputs) {
                array.add(ingredient.toJson());
            }
            json.add("inputs", array);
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
            return ExtractingRecipe.Serializer.INSTANCE;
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
