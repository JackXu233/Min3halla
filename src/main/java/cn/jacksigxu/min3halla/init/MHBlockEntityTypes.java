package cn.jacksigxu.min3halla.init;

import cn.jacksigxu.min3halla.MHMod;
import cn.jacksigxu.min3halla.block.entity.*;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

public class MHBlockEntityTypes {

    public static final DeferredRegister<BlockEntityType<?>> BLOCK_ENTITY_TYPES = DeferredRegister.create(ForgeRegistries.BLOCK_ENTITY_TYPES, MHMod.MOD_ID);

    public static final RegistryObject<BlockEntityType<RecipeProjectorBlockEntity>> RECIPE_PROJECTOR =
            BLOCK_ENTITY_TYPES.register("recipe_projector",
                    () -> BlockEntityType.Builder.of(RecipeProjectorBlockEntity::new, MHBlocks.RECIPE_PROJECTOR.get()).build(null));
    public static final RegistryObject<BlockEntityType<DrinkMixerBlockEntity>> DRINK_MIXER_BLOCK_ENTITY =
            BLOCK_ENTITY_TYPES.register("drink_mixer_block_entity",
                    () -> BlockEntityType.Builder.of(DrinkMixerBlockEntity::new, MHBlocks.DRINK_MIXER.get()).build(null));
    public static final RegistryObject<BlockEntityType<AutoShakingMachineBlockEntity>> AUTO_SHAKING_MACHINE_BLOCK_ENTITY =
            BLOCK_ENTITY_TYPES.register("auto_shaking_machine_block_entity",
                    () -> BlockEntityType.Builder.of(AutoShakingMachineBlockEntity::new, MHBlocks.AUTO_SHAKING_MACHINE.get()).build(null));
    public static final RegistryObject<BlockEntityType<ShakerBlockEntity>> SHAKER_BLOCK_ENTITY =
            BLOCK_ENTITY_TYPES.register("shaker_block_entity",
                    () -> BlockEntityType.Builder.of(ShakerBlockEntity::new, MHBlocks.SHAKER.get()).build(null));
    public static final RegistryObject<BlockEntityType<WineGlassBlockEntity>> WINE_GLASS_BLOCK_ENTITY =
            BLOCK_ENTITY_TYPES.register("wine_glass_block_entity",
                    () -> BlockEntityType.Builder.of(WineGlassBlockEntity::new, MHBlocks.WINE_GLASS.get()).build(null));
    public static final RegistryObject<BlockEntityType<MeasuringCupBlockEntity>> MEASURING_CUP_BLOCK_ENTITY =
            BLOCK_ENTITY_TYPES.register("measuring_cup_block_entity",
                    () -> BlockEntityType.Builder.of(MeasuringCupBlockEntity::new, MHBlocks.MEASURING_CUP.get()).build(null));
    public static final RegistryObject<BlockEntityType<JiggerBlockEntity>> JIGGER_BLOCK_ENTITY =
            BLOCK_ENTITY_TYPES.register("jigger_block_entity",
                    () -> BlockEntityType.Builder.of(JiggerBlockEntity::new, MHBlocks.JIGGER.get()).build(null));
    public static final RegistryObject<BlockEntityType<IngredientTankBlockEntity>> INGREDIENT_TANK_BLOCK_ENTITY =
            BLOCK_ENTITY_TYPES.register("ingredient_tank_block_entity",
                    () -> BlockEntityType.Builder.of(IngredientTankBlockEntity::new, MHBlocks.INGREDIENT_TANK.get()).build(null));
    public static final RegistryObject<BlockEntityType<FaucetBlockEntity>> FAUCET_BLOCK_ENTITY =
            BLOCK_ENTITY_TYPES.register("faucet_block_entity",
                    () -> BlockEntityType.Builder.of(FaucetBlockEntity::new, MHBlocks.FAUCET.get()).build(null));
    public static final RegistryObject<BlockEntityType<WasteBinBlockEntity>> WASTE_BIN_BLOCK_ENTITY =
            BLOCK_ENTITY_TYPES.register("waste_bin_block_entity",
                    () -> BlockEntityType.Builder.of(WasteBinBlockEntity::new, MHBlocks.WASTE_BIN.get()).build(null));
    public static final RegistryObject<BlockEntityType<IceBucketBlockEntity>> ICE_BUCKET_BLOCK_ENTITY =
            BLOCK_ENTITY_TYPES.register("ice_bucket_block_entity",
                    () -> BlockEntityType.Builder.of(IceBucketBlockEntity::new, MHBlocks.ICE_BUCKET.get()).build(null));
    public static final RegistryObject<BlockEntityType<BedrockDrinkBlockEntity>> BEDROCK_DRINK_BLOCK_ENTITY =
            BLOCK_ENTITY_TYPES.register("bedrock_drink_block_entity",
                    () -> BlockEntityType.Builder.of(BedrockDrinkBlockEntity::new, MHBlocks.PLACED_DRINK.get()).build(null));
    public static final RegistryObject<BlockEntityType<FermentBarrelBlockEntity>> FERMENT_BARREL_BLOCK_ENTITY =
            BLOCK_ENTITY_TYPES.register("ferment_barrel_block_entity",
                    () -> BlockEntityType.Builder.of(FermentBarrelBlockEntity::new, MHBlocks.FERMENT_BARREL.get()).build(null));
    public static final RegistryObject<BlockEntityType<BTCFillingMachineBlockEntity>> BTC_FILLING_MACHINE_BLOCK_ENTITY =
            BLOCK_ENTITY_TYPES.register("btc_filling_machine_block_entity",
                    () -> BlockEntityType.Builder.of(BTCFillingMachineBlockEntity::new, MHBlocks.BTC_FILLING_MACHINE.get()).build(null));
    public static final RegistryObject<BlockEntityType<ExtractorBlockEntity>> EXTRACTOR_BLOCK_ENTITY =
            BLOCK_ENTITY_TYPES.register("extractor_block_entity",
                    () -> BlockEntityType.Builder.of(ExtractorBlockEntity::new, MHBlocks.EXTRACTOR.get()).build(null));

}
