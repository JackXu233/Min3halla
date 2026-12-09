package cn.jacksigxu.min3halla.init;

import cn.jacksigxu.min3halla.MHMod;
import cn.jacksigxu.min3halla.item.*;
import cn.jacksigxu.min3halla.item.ingredient.*;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.BucketItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

public class MHItems {

    public static final DeferredRegister<Item> ITEMS = DeferredRegister.create(ForgeRegistries.ITEMS, MHMod.MOD_ID);

    public static final RegistryObject<Item> DRINK_MIXER = ITEMS.register("drink_mixer",
            () -> new BlockItem(MHBlocks.DRINK_MIXER.get(), new Item.Properties()));
    public static final RegistryObject<Item> FERMENT_BARREL = ITEMS.register("ferment_barrel",
            () -> new BlockItem(MHBlocks.FERMENT_BARREL.get(), new Item.Properties()));
    public static final RegistryObject<Item> BTC_FILLING_MACHINE = ITEMS.register("btc_filling_machine",
            () -> new BlockItem(MHBlocks.BTC_FILLING_MACHINE.get(), new Item.Properties()));

    public static final RegistryObject<Item> SHAKER_POT = ITEMS.register("shaker_pot", ShakerPot::new);
    public static final RegistryObject<Item> SHAKER = ITEMS.register("shaker",
            () -> new ShakerItem(MHBlocks.SHAKER.get()));
    public static final RegistryObject<Item> MEASURING_CUP = ITEMS.register("measuring_cup",
            () -> new MeasuringCupItem(MHBlocks.MEASURING_CUP.get()));
    public static final RegistryObject<Item> JIGGER = ITEMS.register("jigger", () -> new JiggerItem(MHBlocks.JIGGER.get()));
    public static final RegistryObject<Item> INGREDIENT_TANK = ITEMS.register("ingredient_tank",
            () -> new IngredientTankItem(MHBlocks.INGREDIENT_TANK.get()));
    public static final RegistryObject<Item> WASTE_BIN = ITEMS.register("waste_bin",
            () -> new WasteBinItem(MHBlocks.WASTE_BIN.get()));
    public static final RegistryObject<Item> ICE_SHOVEL = ITEMS.register("ice_shovel", IceShovelItem::new);
    public static final RegistryObject<Item> ICE_BUCKET = ITEMS.register("ice_bucket",
            () -> new IceBucketItem(MHBlocks.ICE_BUCKET.get()));
    public static final RegistryObject<Item> STIRRING_SPOON = ITEMS.register("stirring_spoon", StirringSpoonItem::new);
    public static final RegistryObject<Item> WINE_GLASS = ITEMS.register("wine_glass", () -> new WineGlassItem(MHBlocks.WINE_GLASS.get()));

    public static final RegistryObject<Item> ADELHYDE = ITEMS.register("adelhyde", Adelhyde::new);
    public static final RegistryObject<Item> BRONSON_EXTRACT = ITEMS.register("bronson_extract", BronsonExtract::new);
    public static final RegistryObject<Item> POWDERED_DELTA = ITEMS.register("powdered_delta", PowderedDelta::new);
    public static final RegistryObject<Item> FLANERGIDE = ITEMS.register("flanergide", Flanergide::new);
    public static final RegistryObject<Item> KARMOTRINE = ITEMS.register("karmotrine", Karmotrine::new);
    public static final RegistryObject<Item> BTC_CAN = ITEMS.register("btc_can",
            () -> new PlaceableCanItem(MHBlocks.BTC_CAN_BLOCK.get()));
    public static final RegistryObject<Item> HYPER_ACID_X = ITEMS.register("hyper_acid_x",
            () -> new PlaceableIngredientItem(MHBlocks.HYPER_ACID_X_BLOCK.get(), MHFoodProperties.HYPER_ACID_X));
    public static final RegistryObject<Item> GLITCH_LIQUID = ITEMS.register("glitch_liquid",
            () -> new PlaceableIngredientItem(MHBlocks.GLITCH_LIQUID_BLOCK.get(), MHFoodProperties.GLITCH_LIQUID));

    // Drinks
    public static final RegistryObject<Item> BAD_TOUCH = ITEMS.register("bad_touch",
            () -> new DrinkItem(MHBlocks.BAD_TOUCH_BLOCK.get(), MHFoodProperties.BAD_TOUCH, 4));
    public static final RegistryObject<Item> BEER = ITEMS.register("beer",
            () -> new DrinkItem(MHBlocks.BEER_BLOCK.get(), MHFoodProperties.BEER, 4));
    public static final RegistryObject<Item> BLEEDING_JANE = ITEMS.register("bleeding_jane",
            () -> new DrinkItem(MHBlocks.BLEEDING_JANE_BLOCK.get(), MHFoodProperties.BLEEDING_JANE));
    public static final RegistryObject<Item> BLOOM_LIGHT = ITEMS.register("bloom_light",
            () -> new DrinkItem(MHBlocks.BLOOM_LIGHT_BLOCK.get(), MHFoodProperties.BLOOM_LIGHT, 3));
    public static final RegistryObject<Item> BLUE_FAIRY = ITEMS.register("blue_fairy",
            () -> new DrinkItem(MHBlocks.BLUE_FAIRY_BLOCK.get(), MHFoodProperties.BLUE_FAIRY, -1));
    public static final RegistryObject<Item> BRANDTINI = ITEMS.register("brandtini",
            () -> new DrinkItem(MHBlocks.BRANDTINI_BLOCK.get(), MHFoodProperties.BRANDTINI, 1));
    public static final RegistryObject<Item> COBALT_VELVET = ITEMS.register("cobalt_velvet",
            () -> new DrinkItem(MHBlocks.COBALT_VELVET_BLOCK.get(), MHFoodProperties.COBALT_VELVET, 5));
    public static final RegistryObject<Item> CREVICE_SPIKE = ITEMS.register("crevice_spike",
            () -> new DrinkItem(MHBlocks.CREVICE_SPIKE_BLOCK.get(), MHFoodProperties.CREVICE_SPIKE, -1));
    public static final RegistryObject<Item> FLAMING_MOAI = ITEMS.register("flaming_moai",
            () -> new BigDrinkItem(MHBlocks.FLAMING_MOAI_BLOCK.get(), MHFoodProperties.FLAMING_MOAI, 5));
    public static final RegistryObject<Item> FLUFFY_DREAM = ITEMS.register("fluffy_dream",
            () -> new DrinkItem(MHBlocks.FLUFFY_DREAM_BLOCK.get(), MHFoodProperties.FLUFFY_DREAM, -1));
    public static final RegistryObject<Item> FRINGE_WEAVER = ITEMS.register("fringe_weaver",
            () -> new DrinkItem(MHBlocks.FRINGE_WEAVER_BLOCK.get(), MHFoodProperties.FRINGE_WEAVER, 9));
    public static final RegistryObject<Item> FROTHY_WATER = ITEMS.register("frothy_water",
            () -> new DrinkItem(MHBlocks.FROTHY_WATER_BLOCK.get(), MHFoodProperties.FROTHY_WATER));
    public static final RegistryObject<Item> GRIZZLY_TEMPLE = ITEMS.register("grizzly_temple",
            () -> new DrinkItem(MHBlocks.GRIZZLY_TEMPLE_BLOCK.get(), MHFoodProperties.GRIZZLY_TEMPLE, 1));
    public static final RegistryObject<Item> GUT_PUNCH = ITEMS.register("gut_punch",
            () -> new DrinkItem(MHBlocks.GUT_PUNCH_BLOCK.get(), MHFoodProperties.GUT_PUNCH, -1));
    public static final RegistryObject<Item> MARSBLAST = ITEMS.register("marsblast",
            () -> new BigDrinkItem(MHBlocks.MARSBLAST_BLOCK.get(), MHFoodProperties.MARSBLAST, 2));
    public static final RegistryObject<Item> MERCURYBLAST = ITEMS.register("mercuryblast",
            () -> new DrinkItem(MHBlocks.MERCURYBLAST_BLOCK.get(), MHFoodProperties.MERCURYBLAST, 2));
    public static final RegistryObject<Item> MOONBLAST = ITEMS.register("moonblast",
            () -> new DrinkItem(MHBlocks.MOONBLAST_BLOCK.get(), MHFoodProperties.MOONBLAST, 2));
    public static final RegistryObject<Item> PIANO_MAN = ITEMS.register("piano_man",
            () -> new BigDrinkItem(MHBlocks.PIANO_MAN_BLOCK.get(), MHFoodProperties.PIANO_MAN, 3));
    public static final RegistryObject<Item> PIANO_WOMAN = ITEMS.register("piano_woman",
            () -> new BigDrinkItem(MHBlocks.PIANO_WOMAN_BLOCK.get(), MHFoodProperties.PIANO_WOMAN, 3));
    public static final RegistryObject<Item> PILE_DRIVER = ITEMS.register("pile_driver",
            () -> new DrinkItem(MHBlocks.PILE_DRIVER_BLOCK.get(), MHFoodProperties.PILE_DRIVER, 4));
    public static final RegistryObject<Item> SPARKLE_STAR = ITEMS.register("sparkle_star",
            () -> new DrinkItem(MHBlocks.SPARKLE_STAR_BLOCK.get(), MHFoodProperties.SPARKLE_STAR, -1));
    public static final RegistryObject<Item> SUGAR_RUSH = ITEMS.register("sugar_rush",
            () -> new DrinkItem(MHBlocks.SUGAR_RUSH_BLOCK.get(), MHFoodProperties.SUGAR_RUSH, -1));
    public static final RegistryObject<Item> SUNSHINE_CLOUD = ITEMS.register("sunshine_cloud",
            () -> new DrinkItem(MHBlocks.SUNSHINE_CLOUD_BLOCK.get(), MHFoodProperties.SUNSHINE_CLOUD, -1));
    public static final RegistryObject<Item> SUPLEX = ITEMS.register("suplex",
            () -> new DrinkItem(MHBlocks.SUPLEX_BLOCK.get(), MHFoodProperties.SUPLEX, 3));
    public static final RegistryObject<Item> ZEN_STAR = ITEMS.register("zen_star",
            () -> new BigDrinkItem(MHBlocks.ZEN_STAR_BLOCK.get(), MHFoodProperties.ZEN_STAR, 4));
    public static final RegistryObject<Item> MULAN_TEA = ITEMS.register("mulan_tea",
            () -> new BottleDrinkItem(MHBlocks.MULAN_TEA_BLOCK.get(), MHFoodProperties.MULAN_TEA));
    public static final RegistryObject<Item> A_FEDORA = ITEMS.register("a_fedora",
            () -> new BottleDrinkItem(MHBlocks.A_FEDORA_BLOCK.get(), MHFoodProperties.A_FEDORA));
    public static final RegistryObject<Item> RUM = ITEMS.register("rum",
            () -> new BottleDrinkItem(MHBlocks.RUM_BLOCK.get(), MHFoodProperties.RUM));
    public static final RegistryObject<Item> ABSINTHE = ITEMS.register("absinthe",
            () -> new BottleDrinkItem(MHBlocks.ABSINTHE_BLOCK.get(), MHFoodProperties.ABSINTHE));

    public static final RegistryObject<Item> ERROR_DRINK = ITEMS.register("error_drink", ErrorDrink::new);

    // Original Drinks
    public static final RegistryObject<Item> SUPERB_BASKETBALL = ITEMS.register("superb_basketball",
            () -> new BigDrinkItem(MHBlocks.SUPERB_BASKETBALL_BLOCK.get(), MHFoodProperties.SUPERB_BASKETBALL, 0));
    public static final RegistryObject<Item> ICED_TEA = ITEMS.register("iced_tea", () -> new BigDrinkItem(MHFoodProperties.ICED_TEA, 10));
    public static final RegistryObject<Item> SEPTWOLVES = ITEMS.register("septwolves",
            () -> new DrinkItem(MHBlocks.SEPTWOLVES_BLOCK.get(), MHFoodProperties.SEPTWOLVES, 3));
    public static final RegistryObject<Item> ALARM_LAMP = ITEMS.register("alarm_lamp",
            () -> new BigDrinkItem(MHBlocks.ALARM_LAMP_BLOCK.get(), MHFoodProperties.ALARM_LAMP, 6));
    public static final RegistryObject<Item> AFTERGLOW = ITEMS.register("afterglow", () -> new BigDrinkItem(MHFoodProperties.AFTERGLOW, 4));
    public static final RegistryObject<Item> FOX_WINE = ITEMS.register("fox_wine",
            () -> new BigDrinkItem(MHBlocks.FOX_WINE_BLOCK.get(), MHFoodProperties.FOX_WINE, 0));

    public static final RegistryObject<Item> FRIED_RICE = ITEMS.register("fried_rice", FriedRice::new);

    public static final RegistryObject<Item> ADELHYDE_BUCKET = ITEMS.register("adelhyde_bucket", () -> new BucketItem(MHFluid.ADELHYDE_FLUID.get(), new Item.Properties().stacksTo(1).craftRemainder(Items.BUCKET)));
    public static final RegistryObject<Item> BRONSON_EXTRACT_BUCKET = ITEMS.register("bronson_extract_bucket", () -> new BucketItem(MHFluid.BRONSON_EXTRACT_FLUID.get(), new Item.Properties().stacksTo(1).craftRemainder(Items.BUCKET)));
    public static final RegistryObject<Item> POWDERED_DELTA_BUCKET = ITEMS.register("powdered_delta_bucket", () -> new BucketItem(MHFluid.POWDERED_DELTA_FLUID.get(), new Item.Properties().stacksTo(1).craftRemainder(Items.BUCKET)));
    public static final RegistryObject<Item> FLANERGIDE_BUCKET = ITEMS.register("flanergide_bucket", () -> new BucketItem(MHFluid.FLANERGIDE_FLUID.get(), new Item.Properties().stacksTo(1).craftRemainder(Items.BUCKET)));
    public static final RegistryObject<Item> KARMOTRINE_BUCKET = ITEMS.register("karmotrine_bucket", () -> new BucketItem(MHFluid.KARMOTRINE_FLUID.get(), new Item.Properties().stacksTo(1).craftRemainder(Items.BUCKET)));
    public static final RegistryObject<Item> HYPER_ACID_X_BUCKET = ITEMS.register("hyper_acid_x_bucket", () -> new BucketItem(MHFluid.HYPER_ACID_X_FLUID.get(), new Item.Properties().stacksTo(1).craftRemainder(Items.BUCKET)));
    public static final RegistryObject<Item> GLITCH_LIQUID_BUCKET = ITEMS.register("glitch_liquid_bucket", () -> new BucketItem(MHFluid.GLITCH_LIQUID_FLUID.get(), new Item.Properties().stacksTo(1).craftRemainder(Items.BUCKET)));

    public static void register(IEventBus bus) {
        ITEMS.register(bus);
    }

}
