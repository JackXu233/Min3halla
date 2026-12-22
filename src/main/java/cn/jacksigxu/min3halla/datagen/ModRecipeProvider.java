package cn.jacksigxu.min3halla.datagen;

import cn.jacksigxu.min3halla.MHMod;
import cn.jacksigxu.min3halla.init.MHFluid;
import cn.jacksigxu.min3halla.init.MHItems;
import cn.jacksigxu.min3halla.init.MHTags;
import cn.jacksigxu.min3halla.recipe.builder.ExtractingRecipeBuilder;
import cn.jacksigxu.min3halla.recipe.builder.FermentingRecipeBuilder;
import cn.jacksigxu.min3halla.recipe.builder.FillingRecipeBuilder;
import cn.jacksigxu.min3halla.recipe.builder.MixingRecipeBuilder;
import net.minecraft.data.PackOutput;
import net.minecraft.data.recipes.FinishedRecipe;
import net.minecraft.data.recipes.RecipeCategory;
import net.minecraft.data.recipes.RecipeProvider;
import net.minecraft.data.recipes.ShapedRecipeBuilder;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.level.material.Fluids;
import net.minecraftforge.common.Tags;
import net.minecraftforge.common.crafting.conditions.IConditionBuilder;

import java.util.function.Consumer;

public class ModRecipeProvider extends RecipeProvider implements IConditionBuilder {

    public ModRecipeProvider(PackOutput pOutput) {
        super(pOutput);
    }

    @Override
    protected void buildRecipes(Consumer<FinishedRecipe> pWriter) {
        mixingRecipes(pWriter);
        craftingRecipes(pWriter);
        fermentingRecipes(pWriter);
        fillingRecipes(pWriter);
        extractingRecipes(pWriter);
    }

    private static void mixingRecipes(Consumer<FinishedRecipe> pWriter) {
        MixingRecipeBuilder.builder(MHItems.AFTERGLOW.get())
                .ingredients(1, 3, 4, 4, 4)
                .ice()
                .dye(Ingredient.of(Items.MAGENTA_DYE))
                .extra(Ingredient.of(Items.GLOW_BERRIES))
                .unlockedBy(getHasName(MHItems.ADELHYDE.get()), has(MHItems.ADELHYDE.get()))
                .save(pWriter, MHMod.loc("mixing/afterglow"));

        MixingRecipeBuilder.builder(MHItems.ALARM_LAMP.get())
                .ingredients(3, 1, 3, 2, 6)
                .ice()
                .dye(Ingredient.of(Items.BLUE_DYE))
                .extra(Ingredient.of(Items.RED_DYE))
                .unlockedBy(getHasName(MHItems.ADELHYDE.get()), has(MHItems.ADELHYDE.get()))
                .save(pWriter, MHMod.loc("mixing/alarm_lamp"));

        MixingRecipeBuilder.builder(MHItems.BEER.get())
                .ingredients(1, 2, 1, 2, 4)
                .unlockedBy(getHasName(MHItems.ADELHYDE.get()), has(MHItems.ADELHYDE.get()))
                .save(pWriter, MHMod.loc("mixing/beer"));

        MixingRecipeBuilder.builder(MHItems.BEER.get())
                .ingredients(2, 4, 2, 4, 8)
                .big()
                .unlockedBy(getHasName(MHItems.ADELHYDE.get()), has(MHItems.ADELHYDE.get()))
                .save(pWriter, MHMod.loc("mixing/beer_big"));

        MixingRecipeBuilder.builder(MHItems.BLEEDING_JANE.get())
                .ingredients(0, 1, 3, 3, 0)
                .blend()
                .unlockedBy(getHasName(MHItems.BRONSON_EXTRACT.get()), has(MHItems.BRONSON_EXTRACT.get()))
                .save(pWriter, MHMod.loc("mixing/bleeding_jane"));

        MixingRecipeBuilder.builder(MHItems.BLEEDING_JANE.get())
                .ingredients(0, 2, 6, 6, 0)
                .blend()
                .big()
                .unlockedBy(getHasName(MHItems.BRONSON_EXTRACT.get()), has(MHItems.BRONSON_EXTRACT.get()))
                .save(pWriter, MHMod.loc("mixing/bleeding_jane_big"));

        MixingRecipeBuilder.builder(MHItems.BLOOM_LIGHT.get())
                .ingredients(4, 0, 1, 2, 3)
                .ice()
                .age()
                .unlockedBy(getHasName(MHItems.ADELHYDE.get()), has(MHItems.ADELHYDE.get()))
                .save(pWriter, MHMod.loc("mixing/bloom_light"));

        MixingRecipeBuilder.builder(MHItems.BLOOM_LIGHT.get())
                .ingredients(8, 0, 2, 4, 6)
                .ice()
                .age()
                .big()
                .unlockedBy(getHasName(MHItems.ADELHYDE.get()), has(MHItems.ADELHYDE.get()))
                .save(pWriter, MHMod.loc("mixing/bloom_light_big"));

        MixingRecipeBuilder.builder(MHItems.BLUE_FAIRY.get())
                .ingredients(4, 0, 0, 1, -1)
                .age()
                .unlockedBy(getHasName(MHItems.ADELHYDE.get()), has(MHItems.ADELHYDE.get()))
                .save(pWriter, MHMod.loc("mixing/blue_fairy"));

        MixingRecipeBuilder.builder(MHItems.BLUE_FAIRY.get())
                .ingredients(8, 0, 0, 2, -1)
                .age()
                .big()
                .unlockedBy(getHasName(MHItems.ADELHYDE.get()), has(MHItems.ADELHYDE.get()))
                .save(pWriter, MHMod.loc("mixing/blue_fairy_big"));

        MixingRecipeBuilder.builder(MHItems.BRANDTINI.get())
                .ingredients(6, 0, 3, 0, 1)
                .age()
                .unlockedBy(getHasName(MHItems.ADELHYDE.get()), has(MHItems.ADELHYDE.get()))
                .save(pWriter, MHMod.loc("mixing/brandtini"));

        MixingRecipeBuilder.builder(MHItems.BRANDTINI.get())
                .ingredients(12, 0, 6, 0, 2)
                .age()
                .big()
                .unlockedBy(getHasName(MHItems.ADELHYDE.get()), has(MHItems.ADELHYDE.get()))
                .save(pWriter, MHMod.loc("mixing/brandtini_big"));

        MixingRecipeBuilder.builder(MHItems.COBALT_VELVET.get())
                .ingredients(2, 0, 0, 3, 5)
                .ice()
                .unlockedBy(getHasName(MHItems.ADELHYDE.get()), has(MHItems.ADELHYDE.get()))
                .save(pWriter, MHMod.loc("mixing/cobalt_velvet"));

        MixingRecipeBuilder.builder(MHItems.COBALT_VELVET.get())
                .ingredients(4, 0, 0, 6, 10)
                .ice()
                .big()
                .unlockedBy(getHasName(MHItems.ADELHYDE.get()), has(MHItems.ADELHYDE.get()))
                .save(pWriter, MHMod.loc("mixing/cobalt_velvet_big"));

        MixingRecipeBuilder.builder(MHItems.CREVICE_SPIKE.get())
                .ingredients(0, 0, 2, 4, -1)
                .blend()
                .unlockedBy(getHasName(MHItems.POWDERED_DELTA.get()), has(MHItems.POWDERED_DELTA.get()))
                .save(pWriter, MHMod.loc("mixing/crevice_spike"));

        MixingRecipeBuilder.builder(MHItems.CREVICE_SPIKE.get())
                .ingredients(0, 0, 4, 8, -1)
                .blend()
                .big()
                .unlockedBy(getHasName(MHItems.POWDERED_DELTA.get()), has(MHItems.POWDERED_DELTA.get()))
                .save(pWriter, MHMod.loc("mixing/crevice_spike_big"));

        MixingRecipeBuilder.builder(MHItems.FLAMING_MOAI.get())
                .ingredients(1, 1, 2, 3, 5)
                .unlockedBy(getHasName(MHItems.ADELHYDE.get()), has(MHItems.ADELHYDE.get()))
                .save(pWriter, MHMod.loc("mixing/flaming_moai"));

        MixingRecipeBuilder.builder(MHItems.FLUFFY_DREAM.get())
                .ingredients(3, 0, 3, 0, -1)
                .age()
                .unlockedBy(getHasName(MHItems.ADELHYDE.get()), has(MHItems.ADELHYDE.get()))
                .save(pWriter, MHMod.loc("mixing/fluffy_dream"));

        MixingRecipeBuilder.builder(MHItems.FLUFFY_DREAM.get())
                .ingredients(6, 0, 6, 0, -1)
                .age()
                .big()
                .unlockedBy(getHasName(MHItems.ADELHYDE.get()), has(MHItems.ADELHYDE.get()))
                .save(pWriter, MHMod.loc("mixing/fluffy_dream_big"));

        MixingRecipeBuilder.builder(MHItems.FRIED_RICE.get())
                .ingredients(0, 0, 0, 20, 0)
                .blend()
                .dye(Ingredient.of(Items.BLACK_DYE))
                .extra(Ingredient.of(MHItems.ERROR_DRINK.get()))
                .unlockedBy(getHasName(MHItems.FLANERGIDE.get()), has(MHItems.FLANERGIDE.get()))
                .save(pWriter, MHMod.loc("mixing/fried_rice"));

        MixingRecipeBuilder.builder(MHItems.FRINGE_WEAVER.get())
                .ingredients(1, 0, 0, 0, 9)
                .age()
                .unlockedBy(getHasName(MHItems.ADELHYDE.get()), has(MHItems.ADELHYDE.get()))
                .save(pWriter, MHMod.loc("mixing/fringe_weaver"));

        MixingRecipeBuilder.builder(MHItems.FRINGE_WEAVER.get())
                .ingredients(2, 0, 0, 0, 18)
                .age()
                .big()
                .unlockedBy(getHasName(MHItems.ADELHYDE.get()), has(MHItems.ADELHYDE.get()))
                .save(pWriter, MHMod.loc("mixing/fringe_weaver_big"));

        MixingRecipeBuilder.builder(MHItems.FROTHY_WATER.get())
                .ingredients(1, 1, 1, 1, 0)
                .age()
                .unlockedBy(getHasName(MHItems.ADELHYDE.get()), has(MHItems.ADELHYDE.get()))
                .save(pWriter, MHMod.loc("mixing/frothy_water"));

        MixingRecipeBuilder.builder(MHItems.FROTHY_WATER.get())
                .ingredients(2, 2, 2, 2, 0)
                .age()
                .big()
                .unlockedBy(getHasName(MHItems.ADELHYDE.get()), has(MHItems.ADELHYDE.get()))
                .save(pWriter, MHMod.loc("mixing/frothy_water_big"));

        MixingRecipeBuilder.builder(MHItems.GRIZZLY_TEMPLE.get())
                .ingredients(3, 3, 3, 0, 1)
                .blend()
                .unlockedBy(getHasName(MHItems.ADELHYDE.get()), has(MHItems.ADELHYDE.get()))
                .save(pWriter, MHMod.loc("mixing/grizzly_temple"));

        MixingRecipeBuilder.builder(MHItems.GRIZZLY_TEMPLE.get())
                .ingredients(6, 6, 6, 0, 2)
                .blend()
                .big()
                .unlockedBy(getHasName(MHItems.ADELHYDE.get()), has(MHItems.ADELHYDE.get()))
                .save(pWriter, MHMod.loc("mixing/grizzly_temple_big"));

        MixingRecipeBuilder.builder(MHItems.GUT_PUNCH.get())
                .ingredients(0, 5, 0, 1, -1)
                .age()
                .unlockedBy(getHasName(MHItems.BRONSON_EXTRACT.get()), has(MHItems.BRONSON_EXTRACT.get()))
                .save(pWriter, MHMod.loc("mixing/gut_punch"));

        MixingRecipeBuilder.builder(MHItems.GUT_PUNCH.get())
                .ingredients(0, 10, 0, 2, -1)
                .age()
                .big()
                .unlockedBy(getHasName(MHItems.BRONSON_EXTRACT.get()), has(MHItems.BRONSON_EXTRACT.get()))
                .save(pWriter, MHMod.loc("mixing/gut_punch_big"));

        MixingRecipeBuilder.builder(MHItems.ICED_TEA.get())
                .ingredients(5, 3, 0, 2, 10)
                .ice()
                .dye(Ingredient.of(Items.BROWN_DYE))
                .unlockedBy(getHasName(MHItems.ADELHYDE.get()), has(MHItems.ADELHYDE.get()))
                .save(pWriter, MHMod.loc("mixing/iced_tea"));

        MixingRecipeBuilder.builder(MHItems.MARSBLAST.get())
                .ingredients(0, 6, 1, 4, 2)
                .blend()
                .unlockedBy(getHasName(MHItems.BRONSON_EXTRACT.get()), has(MHItems.BRONSON_EXTRACT.get()))
                .save(pWriter, MHMod.loc("mixing/marsblast"));

        MixingRecipeBuilder.builder(MHItems.MERCURYBLAST.get())
                .ingredients(1, 1, 3, 3, 2)
                .ice()
                .blend()
                .unlockedBy(getHasName(MHItems.ADELHYDE.get()), has(MHItems.ADELHYDE.get()))
                .save(pWriter, MHMod.loc("mixing/mercuryblast"));

        MixingRecipeBuilder.builder(MHItems.MERCURYBLAST.get())
                .ingredients(2, 2, 6, 6, 4)
                .ice()
                .blend()
                .big()
                .unlockedBy(getHasName(MHItems.ADELHYDE.get()), has(MHItems.ADELHYDE.get()))
                .save(pWriter, MHMod.loc("mixing/mercuryblast_big"));

        MixingRecipeBuilder.builder(MHItems.MOONBLAST.get())
                .ingredients(6, 0, 1, 1, 2)
                .ice()
                .blend()
                .unlockedBy(getHasName(MHItems.ADELHYDE.get()), has(MHItems.ADELHYDE.get()))
                .save(pWriter, MHMod.loc("mixing/moonblast"));

        MixingRecipeBuilder.builder(MHItems.MOONBLAST.get())
                .ingredients(12, 0, 2, 2, 4)
                .ice()
                .blend()
                .big()
                .unlockedBy(getHasName(MHItems.ADELHYDE.get()), has(MHItems.ADELHYDE.get()))
                .save(pWriter, MHMod.loc("mixing/moonblast_big"));

        MixingRecipeBuilder.builder(MHItems.PIANO_MAN.get())
                .ingredients(2, 3, 5, 5, 3)
                .ice()
                .unlockedBy(getHasName(MHItems.ADELHYDE.get()), has(MHItems.ADELHYDE.get()))
                .save(pWriter, MHMod.loc("mixing/piano_man"));

        MixingRecipeBuilder.builder(MHItems.PIANO_WOMAN.get())
                .ingredients(5, 5, 2, 3, 3)
                .age()
                .unlockedBy(getHasName(MHItems.ADELHYDE.get()), has(MHItems.ADELHYDE.get()))
                .save(pWriter, MHMod.loc("mixing/piano_woman"));

        MixingRecipeBuilder.builder(MHItems.PILE_DRIVER.get())
                .ingredients(0, 3, 0, 3, 4)
                .unlockedBy(getHasName(MHItems.BRONSON_EXTRACT.get()), has(MHItems.BRONSON_EXTRACT.get()))
                .save(pWriter, MHMod.loc("mixing/pile_driver"));

        MixingRecipeBuilder.builder(MHItems.PILE_DRIVER.get())
                .ingredients(0, 6, 0, 6, 8)
                .big()
                .unlockedBy(getHasName(MHItems.BRONSON_EXTRACT.get()), has(MHItems.BRONSON_EXTRACT.get()))
                .save(pWriter, MHMod.loc("mixing/pile_driver_big"));

        MixingRecipeBuilder.builder(MHItems.SEPTWOLVES.get())
                .ingredients(4, 0, 2, 1, 3)
                .ice()
                .dye(Ingredient.of(Items.BLUE_DYE))
                .extra(Ingredient.of(Items.LEAD))
                .unlockedBy(getHasName(MHItems.ADELHYDE.get()), has(MHItems.ADELHYDE.get()))
                .save(pWriter, MHMod.loc("mixing/septwolves"));

        MixingRecipeBuilder.builder(MHItems.SEPTWOLVES.get())
                .ingredients(8, 0, 4, 2, 6)
                .ice()
                .big()
                .dye(Ingredient.of(Items.BLUE_DYE))
                .extra(Ingredient.of(Items.LEAD))
                .unlockedBy(getHasName(MHItems.ADELHYDE.get()), has(MHItems.ADELHYDE.get()))
                .save(pWriter, MHMod.loc("mixing/septwolves_big"));

        MixingRecipeBuilder.builder(MHItems.SPARKLE_STAR.get())
                .ingredients(2, 0, 1, 0, -1)
                .age()
                .unlockedBy(getHasName(MHItems.ADELHYDE.get()), has(MHItems.ADELHYDE.get()))
                .save(pWriter, MHMod.loc("mixing/sparkle_star"));

        MixingRecipeBuilder.builder(MHItems.SPARKLE_STAR.get())
                .ingredients(4, 0, 2, 0, -1)
                .age()
                .big()
                .unlockedBy(getHasName(MHItems.ADELHYDE.get()), has(MHItems.ADELHYDE.get()))
                .save(pWriter, MHMod.loc("mixing/sparkle_star_big"));

        MixingRecipeBuilder.builder(MHItems.SUNSHINE_CLOUD.get())
                .ingredients(2, 2, 0, 0, -1)
                .ice()
                .blend()
                .unlockedBy(getHasName(MHItems.ADELHYDE.get()), has(MHItems.ADELHYDE.get()))
                .save(pWriter, MHMod.loc("mixing/sunshine_cloud"));

        MixingRecipeBuilder.builder(MHItems.SUNSHINE_CLOUD.get())
                .ingredients(4, 4, 0, 0, -1)
                .ice()
                .blend()
                .big()
                .unlockedBy(getHasName(MHItems.ADELHYDE.get()), has(MHItems.ADELHYDE.get()))
                .save(pWriter, MHMod.loc("mixing/sunshine_cloud_big"));

        MixingRecipeBuilder.builder(MHItems.SUPERB_BASKETBALL.get())
                .ingredients(1, 9, 1, 9, 0)
                .ice()
                .age()
                .blend()
                .dye(Ingredient.of(Items.LIME_DYE))
                .extra(Ingredient.of(Items.SNOWBALL))
                .unlockedBy(getHasName(MHItems.ADELHYDE.get()), has(MHItems.ADELHYDE.get()))
                .save(pWriter, MHMod.loc("mixing/superb_basketball"));

        MixingRecipeBuilder.builder(MHItems.SUPLEX.get())
                .ingredients(0, 4, 0, 3, 3)
                .ice()
                .unlockedBy(getHasName(MHItems.BRONSON_EXTRACT.get()), has(MHItems.BRONSON_EXTRACT.get()))
                .save(pWriter, MHMod.loc("mixing/suplex"));

        MixingRecipeBuilder.builder(MHItems.SUPLEX.get())
                .ingredients(0, 8, 0, 6, 6)
                .ice()
                .big()
                .unlockedBy(getHasName(MHItems.BRONSON_EXTRACT.get()), has(MHItems.BRONSON_EXTRACT.get()))
                .save(pWriter, MHMod.loc("mixing/suplex_big"));

        MixingRecipeBuilder.builder(MHItems.ZEN_STAR.get())
                .ingredients(4, 4, 4, 4, 4)
                .ice()
                .unlockedBy(getHasName(MHItems.ADELHYDE.get()), has(MHItems.ADELHYDE.get()))
                .save(pWriter, MHMod.loc("mixing/zen_star"));

        // Drinks
        // Special
        specialMixing(pWriter, MHItems.A_FEDORA.get(), "a_fedora");
        specialMixing(pWriter, MHItems.ABSINTHE.get(), "absinthe");
        specialMixing(pWriter, MHItems.MULAN_TEA.get(), "mulan_tea");
        specialMixing(pWriter, MHItems.RUM.get(), "rum");

        // Vanilla
        MixingRecipeBuilder.builder(MHItems.BAD_TOUCH.get())
                .ingredients(0, 2, 2, 2, 4)
                .ice()
                .unlockedBy(getHasName(MHItems.BRONSON_EXTRACT.get()), has(MHItems.BRONSON_EXTRACT.get()))
                .save(pWriter, mixing("bad_touch"));
        MixingRecipeBuilder.builder(MHItems.BAD_TOUCH.get())
                .ingredients(0, 4, 4, 4, 8)
                .ice()
                .big()
                .unlockedBy(getHasName(MHItems.BRONSON_EXTRACT.get()), has(MHItems.BRONSON_EXTRACT.get()))
                .save(pWriter, mixing("bad_touch", true));

        MixingRecipeBuilder.builder(MHItems.SUGAR_RUSH.get())
                .ingredients(2, 0, 1, 0, -1)
                .unlockedBy(getHasName(MHItems.ADELHYDE.get()), has(MHItems.ADELHYDE.get()))
                .save(pWriter, mixing("sugar_rush"));
        MixingRecipeBuilder.builder(MHItems.SUGAR_RUSH.get())
                .ingredients(4, 0, 2, 0, -1)
                .big()
                .unlockedBy(getHasName(MHItems.ADELHYDE.get()), has(MHItems.ADELHYDE.get()))
                .save(pWriter, mixing("sugar_rush", true));

        // Original
        MixingRecipeBuilder.builder(MHItems.FOX_WINE.get())
                .ingredients(9, 4, 3, 0, 0)
                .ice()
                .age()
                .dye(Ingredient.of(Items.ORANGE_DYE))
                .unlockedBy(getHasName(MHItems.ADELHYDE.get()), has(MHItems.ADELHYDE.get()))
                .save(pWriter, mixing("fox_wine"));
    }

    private static void craftingRecipes(Consumer<FinishedRecipe> pWriter) {
        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, MHItems.AUTO_SHAKING_MACHINE.get(), 1)
                .pattern("#P#")
                .pattern("iSi")
                .pattern("#P#")
                .define('#', Items.PURPLE_CONCRETE)
                .define('P', Items.STICKY_PISTON)
                .define('i', Items.IRON_INGOT)
                .define('S', MHItems.SHAKER_POT.get())
                .unlockedBy("has_material", has(Items.PURPLE_CONCRETE))
                .save(pWriter, MHMod.loc("auto_shaking_machine"));

        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, MHItems.BTC_CAN.get(), 32)
                .pattern("n n")
                .pattern("i i")
                .pattern("iii")
                .define('n', Items.IRON_NUGGET)
                .define('i', Items.IRON_INGOT)
                .unlockedBy("has_material", has(Items.IRON_NUGGET))
                .save(pWriter, MHMod.loc("btc_can"));

        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, MHItems.BTC_FILLING_MACHINE.get(), 1)
                .pattern("#T#")
                .pattern("iHi")
                .pattern("#C#")
                .define('#', Items.PURPLE_CONCRETE)
                .define('T', MHItems.INGREDIENT_TANK.get())
                .define('C', MHItems.BTC_CAN.get())
                .define('i', Items.IRON_INGOT)
                .define('H', Items.HOPPER)
                .unlockedBy("has_material", has(Items.PURPLE_CONCRETE))
                .save(pWriter, MHMod.loc("btc_filling_machine"));

        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, MHItems.EXTRACTOR.get(), 1)
                .pattern("#P#")
                .pattern("iHi")
                .pattern("#T#")
                .define('#', Items.PURPLE_CONCRETE)
                .define('P', Items.PISTON)
                .define('T', MHItems.INGREDIENT_TANK.get())
                .define('i', Items.IRON_INGOT)
                .define('H', Items.HOPPER)
                .unlockedBy("has_material", has(Items.PURPLE_CONCRETE))
                .save(pWriter, MHMod.loc("extractor"));

        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, MHItems.DRINK_MIXER.get(), 1)
                .pattern("#S#")
                .pattern("BCB")
                .pattern("#M#")
                .define('#', Items.PURPLE_CONCRETE)
                .define('S', Items.REDSTONE_LAMP)
                .define('B', Items.BREWING_STAND)
                .define('M', Items.BARREL)
                .define('C', Items.OBSERVER)
                .unlockedBy("has_material", has(Items.PURPLE_CONCRETE))
                .save(pWriter, MHMod.loc("drink_mixer"));

        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, MHItems.FERMENT_BARREL.get(), 1)
                .pattern("#T#")
                .pattern("iBi")
                .pattern("#T#")
                .define('i', Items.IRON_INGOT)
                .define('T', MHItems.INGREDIENT_TANK.get())
                .define('B', Items.BARREL)
                .define('#', Items.PURPLE_CONCRETE)
                .unlockedBy("has_material", has(Items.IRON_INGOT))
                .save(pWriter, MHMod.loc("ferment_barrel"));

        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, MHItems.SHAKER_POT.get(), 1)
                .pattern("#")
                .pattern("I")
                .pattern("B")
                .define('#', Items.IRON_NUGGET)
                .define('I', Items.IRON_TRAPDOOR)
                .define('B', Items.BUCKET)
                .unlockedBy("has_material", has(Items.IRON_NUGGET))
                .save(pWriter, MHMod.loc("shaker_pot"));

        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, MHItems.WINE_GLASS.get(), 3)
                .pattern("# #")
                .pattern(" # ")
                .pattern("GGG")
                .define('#', Tags.Items.GLASS_PANES_COLORLESS)
                .define('G', Tags.Items.GLASS_COLORLESS)
                .unlockedBy("has_material", has(Tags.Items.GLASS_PANES_COLORLESS))
                .save(pWriter, MHMod.loc("wine_glass"));

        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, MHItems.MEASURING_CUP.get())
                .pattern("G#G")
                .pattern("GGG")
                .define('#', Items.HOPPER)
                .define('G', Tags.Items.GLASS_COLORLESS)
                .unlockedBy("has_material", has(Tags.Items.GLASS_COLORLESS))
                .save(pWriter, MHMod.loc("measuring_cup"));

        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, MHItems.JIGGER.get())
                .pattern("G")
                .pattern("A")
                .pattern("G")
                .define('G', Items.HOPPER)
                .define('A', Items.IRON_INGOT)
                .unlockedBy("has_material", has(Items.HOPPER))
                .save(pWriter, MHMod.loc("jigger"));

        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, MHItems.INGREDIENT_TANK.get())
                .pattern("GGG")
                .pattern("G#G")
                .pattern("AAA")
                .define('#', Items.HOPPER)
                .define('A', ItemTags.PLANKS)
                .define('G', Tags.Items.GLASS_COLORLESS)
                .unlockedBy("has_material", has(Tags.Items.GLASS_COLORLESS))
                .save(pWriter, MHMod.loc("ingredient_tank"));

        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, MHItems.WASTE_BIN.get())
                .pattern("BCB")
                .pattern("BAB")
                .pattern("BBB")
                .define('B', Items.BLUE_CONCRETE)
                .define('A', Items.BUCKET)
                .define('C', ItemTags.TRAPDOORS)
                .unlockedBy("has_material", has(Items.BLUE_CONCRETE))
                .save(pWriter, MHMod.loc("waste_bin"));

        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, MHItems.STIRRING_SPOON.get())
                .pattern("A")
                .pattern("B")
                .pattern("C")
                .define('A', Items.IRON_NUGGET)
                .define('B', Items.STICK)
                .define('C', Items.IRON_INGOT)
                .unlockedBy("has_material", has(Items.IRON_INGOT))
                .save(pWriter, MHMod.loc("stirring_spoon"));

        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, MHItems.ICE_SHOVEL.get())
                .pattern(" B ")
                .pattern("ABA")
                .pattern(" C ")
                .define('A', Items.IRON_NUGGET)
                .define('B', Items.STICK)
                .define('C', Items.IRON_INGOT)
                .unlockedBy("has_material", has(Items.IRON_INGOT))
                .save(pWriter, MHMod.loc("ice_shovel"));

        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, MHItems.ICE_BUCKET.get())
                .pattern("CBC")
                .pattern("AAA")
                .define('A', Items.IRON_INGOT)
                .define('B', Items.BUCKET)
                .define('C', Items.IRON_NUGGET)
                .unlockedBy("has_material", has(Items.IRON_INGOT))
                .save(pWriter, MHMod.loc("ice_bucket"));

        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, MHItems.RECIPE_PROJECTOR.get())
                .pattern("A#G")
                .pattern("ARG")
                .define('#', Items.OBSERVER)
                .define('R', Items.REDSTONE_LAMP)
                .define('A', Items.BLACK_CONCRETE)
                .define('G', Items.PURPLE_CONCRETE)
                .unlockedBy("has_material", has(Items.OBSERVER))
                .save(pWriter, MHMod.loc("recipe_projector"));
    }

    private static void fermentingRecipes(Consumer<FinishedRecipe> pWriter) {
        FermentingRecipeBuilder.builder(MHFluid.GLITCH_LIQUID_FLUID.get(), 500)
                .ingredient(Ingredient.of(MHTags.Items.FERMENT_ALCOHOL))
                .inputFluid(Fluids.WATER, 500)
                .ticks(300)
                .unlockedBy("has_material", has(MHTags.Items.FERMENT_ALCOHOL))
                .save(pWriter, MHMod.loc("fermenting/glitch_liquid_from_alcohol"));

        FermentingRecipeBuilder.builder(MHFluid.GLITCH_LIQUID_FLUID.get(), 250)
                .ingredient(Ingredient.of(Items.SUGAR))
                .inputFluid(Fluids.WATER, 250)
                .ticks(300)
                .unlockedBy("has_material", has(Items.SUGAR))
                .save(pWriter, MHMod.loc("fermenting/glitch_liquid_from_sugar"));

        FermentingRecipeBuilder.builder(MHFluid.HYPER_ACID_X_FLUID.get(), 1000)
                .ingredient(Ingredient.of(Items.BLAZE_ROD))
                .inputFluid(MHFluid.GLITCH_LIQUID_FLUID.get(), 1000)
                .ticks(300)
                .unlockedBy("has_material", has(MHItems.GLITCH_LIQUID_BUCKET.get()))
                .save(pWriter, MHMod.loc("fermenting/hyper_acid_x_from_glitch_liquid"));

        FermentingRecipeBuilder.builder(MHFluid.POWDERED_DELTA_FLUID.get(), 250)
                .ingredient(Ingredient.of(Items.GLOWSTONE_DUST))
                .inputFluid(MHFluid.HYPER_ACID_X_FLUID.get(), 250)
                .ticks(300)
                .unlockedBy("has_material", has(MHItems.HYPER_ACID_X_BUCKET.get()))
                .save(pWriter, MHMod.loc("fermenting/powdered_delta_in_fermenting_machine"));

        FermentingRecipeBuilder.builder(MHFluid.KARMOTRINE_FLUID.get(), 250)
                .ingredient(Ingredient.of(Items.BLAZE_POWDER))
                .inputFluid(MHFluid.GLITCH_LIQUID_FLUID.get(), 250)
                .ticks(300)
                .unlockedBy("has_material", has(MHItems.GLITCH_LIQUID_BUCKET.get()))
                .save(pWriter, MHMod.loc("fermenting/karmotrine_in_fermenting_machine"));

    }

    private static void fillingRecipes(Consumer<FinishedRecipe> pWriter) {
        fillingRecipe(pWriter, MHFluid.ADELHYDE_FLUID.get(), MHItems.ADELHYDE.get(), "adelhyde");
        fillingRecipe(pWriter, MHFluid.BRONSON_EXTRACT_FLUID.get(), MHItems.BRONSON_EXTRACT.get(), "bronson_extract");
        fillingRecipe(pWriter, MHFluid.POWDERED_DELTA_FLUID.get(), MHItems.POWDERED_DELTA.get(), "powdered_delta");
        fillingRecipe(pWriter, MHFluid.FLANERGIDE_FLUID.get(), MHItems.FLANERGIDE.get(), "flanergide");
        fillingRecipe(pWriter, MHFluid.KARMOTRINE_FLUID.get(), MHItems.KARMOTRINE.get(), "karmotrine");
        fillingRecipe(pWriter, MHFluid.HYPER_ACID_X_FLUID.get(), MHItems.HYPER_ACID_X.get(), "hyper_acid_x");
        fillingRecipe(pWriter, MHFluid.GLITCH_LIQUID_FLUID.get(), MHItems.GLITCH_LIQUID.get(), "glitch_liquid");
    }

    private static void fillingRecipe(Consumer<FinishedRecipe> pWriter, Fluid fluid, Item item, String name) {
        FillingRecipeBuilder.builder(new ItemStack(item))
                .ingredient(Ingredient.of(MHItems.BTC_CAN.get()))
                .inputFluid(fluid, 125)
                .ticks(100)
                .unlockedBy("has_material", has(MHItems.BTC_CAN.get()))
                .save(pWriter, MHMod.loc("filling/" + name));
    }

    private static void extractingRecipes(Consumer<FinishedRecipe> pWriter) {
        ExtractingRecipeBuilder.builder(MHFluid.ADELHYDE_FLUID.get(), 250)
                .input(Items.SUGAR)
                .input(Items.BEETROOT)
                .ticks(100)
                .unlockedBy("has_material", has(Items.SUGAR))
                .save(pWriter, MHMod.loc("extracting/adelhyde"));

        ExtractingRecipeBuilder.builder(MHFluid.BRONSON_EXTRACT_FLUID.get(), 1000)
                .input(Items.WARPED_WART_BLOCK)
                .input(Items.ENDER_PEARL)
                .ticks(100)
                .unlockedBy("has_material", has(Items.WARPED_WART_BLOCK))
                .save(pWriter, MHMod.loc("extracting/bronson_extract"));

        ExtractingRecipeBuilder.builder(MHFluid.POWDERED_DELTA_FLUID.get(), 250)
                .input(MHItems.HYPER_ACID_X.get())
                .input(Items.GLOWSTONE_DUST)
                .ticks(100)
                .unlockedBy("has_material", has(MHItems.HYPER_ACID_X.get()))
                .save(pWriter, MHMod.loc("extracting/powdered_delta"));

        ExtractingRecipeBuilder.builder(MHFluid.FLANERGIDE_FLUID.get(), 250)
                .input(Items.NETHER_WART_BLOCK)
                .input(Items.WEEPING_VINES)
                .ticks(100)
                .unlockedBy("has_material", has(Items.NETHER_WART_BLOCK))
                .save(pWriter, MHMod.loc("extracting/flanergide"));

        ExtractingRecipeBuilder.builder(MHFluid.KARMOTRINE_FLUID.get(), 250)
                .input(MHItems.GLITCH_LIQUID.get())
                .input(Items.BLAZE_POWDER)
                .ticks(100)
                .unlockedBy("has_material", has(MHItems.GLITCH_LIQUID.get()))
                .save(pWriter, MHMod.loc("extracting/karmotrine"));
    }

    public static void specialMixing(Consumer<FinishedRecipe> pWriter, ItemLike item, String name) {
        MixingRecipeBuilder.builder(item)
                .extra(Ingredient.of(item))
                .unlockedBy(getHasName(item), has(item))
                .save(pWriter, mixing(name));
    }

    public static ResourceLocation mixing(String name) {
        return mixing(name, false);
    }

    public static ResourceLocation mixing(String name, boolean big) {
        return MHMod.loc("mixing/" + name + (big ? "_big" : ""));
    }
}
