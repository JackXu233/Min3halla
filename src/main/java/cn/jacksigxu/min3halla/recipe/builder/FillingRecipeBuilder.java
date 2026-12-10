package cn.jacksigxu.min3halla.recipe.builder;

import cn.jacksigxu.min3halla.recipe.FillingRecipe;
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
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.level.material.Fluid;
import net.minecraftforge.fluids.FluidStack;
import net.minecraftforge.registries.ForgeRegistries;
import org.jetbrains.annotations.Nullable;

import java.util.function.Consumer;

public class FillingRecipeBuilder implements RecipeBuilder {
    private Ingredient ingredient = Ingredient.EMPTY;
    private FluidStack inputFluid = FluidStack.EMPTY;
    private final ItemStack output;
    private int ticks = FillingRecipe.DEFAULT_TICKS;
    private String group = "";
    private final Advancement.Builder advancement = Advancement.Builder.recipeAdvancement();

    private FillingRecipeBuilder(ItemStack output) {
        this.output = output.copy();
    }

    public static FillingRecipeBuilder builder(ItemStack output) {
        return new FillingRecipeBuilder(output);
    }

    public static FillingRecipeBuilder builder(Item output) {
        return builder(new ItemStack(output));
    }

    public FillingRecipeBuilder ingredient(Ingredient ingredient) {
        this.ingredient = ingredient;
        return this;
    }

    public FillingRecipeBuilder inputFluid(FluidStack inputFluid) {
        this.inputFluid = inputFluid.copy();
        return this;
    }

    public FillingRecipeBuilder inputFluid(Fluid inputFluid, int amount) {
        return inputFluid(new FluidStack(inputFluid, amount));
    }

    public FillingRecipeBuilder ticks(int ticks) {
        this.ticks = ticks;
        return this;
    }

    @Override
    public FillingRecipeBuilder unlockedBy(String name, CriterionTriggerInstance criterion) {
        this.advancement.addCriterion(name, criterion);
        return this;
    }

    @Override
    public FillingRecipeBuilder group(@Nullable String group) {
        this.group = group == null ? "" : group;
        return this;
    }

    @Override
    public Item getResult() {
        return this.output.getItem();
    }

    @Override
    public void save(Consumer<FinishedRecipe> consumer, ResourceLocation id) {
        new FillingRecipe(this.ingredient, this.inputFluid, this.output, this.ticks, id);
        if (this.advancement.getCriteria().isEmpty()) {
            throw new IllegalStateException("No way of obtaining recipe " + id);
        }
        this.advancement.parent(ROOT_RECIPE_ADVANCEMENT)
                .addCriterion("has_the_recipe", RecipeUnlockedTrigger.unlocked(id))
                .rewards(AdvancementRewards.Builder.recipe(id)).requirements(RequirementsStrategy.OR);
        consumer.accept(new Result(id, this.group, this.ingredient, this.inputFluid.copy(),
                this.output.copy(), this.ticks, this.advancement, id.withPrefix("recipes/")));
    }

    private record Result(ResourceLocation id, String group, Ingredient ingredient, FluidStack inputFluid,
                          ItemStack output, int ticks, Advancement.Builder advancement,
                          ResourceLocation advancementId) implements FinishedRecipe {
        @Override
        public void serializeRecipeData(JsonObject json) {
            if (!this.group.isEmpty()) {
                json.addProperty("group", this.group);
            }
            json.add("ingredient", this.ingredient.toJson());
            json.add("input_fluid", fluidJson(this.inputFluid));
            json.add("output", itemJson(this.output));
            json.addProperty("tick", this.ticks);
        }

        private static JsonObject fluidJson(FluidStack stack) {
            JsonObject json = new JsonObject();
            json.addProperty("fluid", ForgeRegistries.FLUIDS.getKey(stack.getFluid()).toString());
            json.addProperty("amount", stack.getAmount());
            return json;
        }

        private static JsonObject itemJson(ItemStack stack) {
            JsonObject json = new JsonObject();
            json.addProperty("item", ForgeRegistries.ITEMS.getKey(stack.getItem()).toString());
            if (stack.getCount() > 1) {
                json.addProperty("count", stack.getCount());
            }
            return json;
        }

        @Override
        public ResourceLocation getId() {
            return this.id;
        }

        @Override
        public RecipeSerializer<?> getType() {
            return FillingRecipe.Serializer.INSTANCE;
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
