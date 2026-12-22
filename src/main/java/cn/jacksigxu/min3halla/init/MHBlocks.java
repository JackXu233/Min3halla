package cn.jacksigxu.min3halla.init;

import cn.jacksigxu.min3halla.MHMod;
import cn.jacksigxu.min3halla.block.*;
import cn.jacksigxu.min3halla.block.drink.ErrorDrinkBlock;
import cn.jacksigxu.min3halla.block.drink.PlacedDrinkBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.LiquidBlock;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

public class MHBlocks {

    public static final DeferredRegister<Block> BLOCKS = DeferredRegister.create(ForgeRegistries.BLOCKS, MHMod.MOD_ID);

    public static final RegistryObject<Block> DRINK_MIXER = BLOCKS.register("drink_mixer", DrinkMixerBlock::new);
    public static final RegistryObject<Block> AUTO_SHAKING_MACHINE = BLOCKS.register("auto_shaking_machine", AutoShakingMachineBlock::new);
    public static final RegistryObject<Block> RECIPE_PROJECTOR = BLOCKS.register("recipe_projector", RecipeProjectorBlock::new);
    public static final RegistryObject<Block> SHAKER = BLOCKS.register("shaker", ShakerBlock::new);
    public static final RegistryObject<Block> WINE_GLASS = BLOCKS.register("wine_glass", WineGlassBlock::new);
    public static final RegistryObject<Block> MEASURING_CUP = BLOCKS.register("measuring_cup", MeasuringCupBlock::new);
    public static final RegistryObject<Block> JIGGER = BLOCKS.register("jigger", JiggerBlock::new);
    public static final RegistryObject<Block> INGREDIENT_TANK = BLOCKS.register("ingredient_tank", IngredientTankBlock::new);
    public static final RegistryObject<Block> FAUCET = BLOCKS.register("faucet", FaucetBlock::new);
    public static final RegistryObject<Block> FAUCET_HANDLE = BLOCKS.register("faucet_handle", FaucetHandleBlock::new);
    public static final RegistryObject<Block> WASTE_BIN = BLOCKS.register("waste_bin", WasteBinBlock::new);
    public static final RegistryObject<Block> ICE_BUCKET = BLOCKS.register("ice_bucket", IceBucketBlock::new);
    public static final RegistryObject<Block> FERMENT_BARREL = BLOCKS.register("ferment_barrel", FermentBarrelBlock::new);
    public static final RegistryObject<Block> EXTRACTOR = BLOCKS.register("extractor", ExtractorBlock::new);
    public static final RegistryObject<Block> BTC_FILLING_MACHINE = BLOCKS.register("btc_filling_machine", BTCFillingMachineBlock::new);

    public static final RegistryObject<Block> BTC_CAN_BLOCK = BLOCKS.register("btc_can", SmallIngredientCanBlock::new);
    public static final RegistryObject<Block> ADELHYDE_BLOCK = BLOCKS.register("adelhyde", SmallIngredientCanBlock::new);
    public static final RegistryObject<Block> BRONSON_EXTRACT_BLOCK = BLOCKS.register("bronson_extract", SmallIngredientCanBlock::new);
    public static final RegistryObject<Block> POWDERED_DELTA_BLOCK = BLOCKS.register("powdered_delta", SmallIngredientCanBlock::new);
    public static final RegistryObject<Block> FLANERGIDE_BLOCK = BLOCKS.register("flanergide", SmallIngredientCanBlock::new);
    public static final RegistryObject<Block> KARMOTRINE_BLOCK = BLOCKS.register("karmotrine", SmallIngredientCanBlock::new);

    public static final RegistryObject<Block> HYPER_ACID_X_BLOCK = BLOCKS.register("hyper_acid_x", IngredientCanBlock::new);
    public static final RegistryObject<Block> GLITCH_LIQUID_BLOCK = BLOCKS.register("glitch_liquid", IngredientCanBlock::new);

    public static final RegistryObject<Block> FRIED_RICE_BLOCK = BLOCKS.register("fried_rice", FriedRiceBlock::new);

    public static final RegistryObject<Block> ERROR_DRINK_BLOCK = BLOCKS.register("error_drink", ErrorDrinkBlock::new);
    public static final RegistryObject<Block> PLACED_DRINK = BLOCKS.register("placed_drink", PlacedDrinkBlock::new);

    public static final RegistryObject<LiquidBlock> ADELHYDE_FLUID_BLOCK = BLOCKS.register("adelhyde_fluid", AdelhydeFluidBlock::new);
    public static final RegistryObject<LiquidBlock> BRONSON_EXTRACT_FLUID_BLOCK = BLOCKS.register("bronson_extract_fluid", BronsonExtractFluidBlock::new);
    public static final RegistryObject<LiquidBlock> POWDERED_DELTA_FLUID_BLOCK = BLOCKS.register("powdered_delta_fluid", PowderedDeltaFluidBlock::new);
    public static final RegistryObject<LiquidBlock> FLANERGIDE_FLUID_BLOCK = BLOCKS.register("flanergide_fluid", FlanergideFluidBlock::new);
    public static final RegistryObject<LiquidBlock> KARMOTRINE_FLUID_BLOCK = BLOCKS.register("karmotrine_fluid", KarmotrineFluidBlock::new);
    public static final RegistryObject<LiquidBlock> HYPER_ACID_X_FLUID_BLOCK = BLOCKS.register("hyper_acid_x_fluid", HyperAcidXFluidBlock::new);
    public static final RegistryObject<LiquidBlock> GLITCH_LIQUID_FLUID_BLOCK = BLOCKS.register("glitch_liquid_fluid", GlitchLiquidFluidBlock::new);
}
