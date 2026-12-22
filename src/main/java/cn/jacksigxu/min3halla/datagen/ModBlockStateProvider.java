package cn.jacksigxu.min3halla.datagen;

import cn.jacksigxu.min3halla.MHMod;
import cn.jacksigxu.min3halla.block.AutoShakingMachineBlock;
import cn.jacksigxu.min3halla.block.FermentBarrelBlock;
import cn.jacksigxu.min3halla.block.IngredientCanBlock;
import cn.jacksigxu.min3halla.init.MHBlocks;
import net.minecraft.data.PackOutput;
import net.minecraft.world.level.block.Block;
import net.minecraftforge.client.model.generators.BlockModelBuilder;
import net.minecraftforge.client.model.generators.BlockStateProvider;
import net.minecraftforge.client.model.generators.ConfiguredModel;
import net.minecraftforge.client.model.generators.ModelFile;
import net.minecraftforge.common.data.ExistingFileHelper;

public class ModBlockStateProvider extends BlockStateProvider {

    public ModBlockStateProvider(PackOutput output, ExistingFileHelper exFileHelper) {
        super(output, MHMod.MOD_ID, exFileHelper);
    }

    @Override
    protected void registerStatesAndModels() {
        horizontalBlock(MHBlocks.DRINK_MIXER.get(), file("block/drink_mixer"));
        ModelFile autoShakingMachine = autoShakingMachineModel("auto_shaking_machine",
                "auto_shaking_machine_north", "auto_shaking_machine_top");
        ModelFile autoShakingMachineBlend = autoShakingMachineModel("auto_shaking_machine_blend",
                "auto_shaking_machine_north_blend", "auto_shaking_machine_top");
        ModelFile autoShakingMachineOff = autoShakingMachineModel("auto_shaking_machine_off",
                "auto_shaking_machine_north", "auto_shaking_machine_top_off");
        ModelFile autoShakingMachineBlendOff = autoShakingMachineModel("auto_shaking_machine_blend_off",
                "auto_shaking_machine_north_blend", "auto_shaking_machine_top_off");
        getVariantBuilder(MHBlocks.AUTO_SHAKING_MACHINE.get()).forAllStates(state -> {
            boolean blend = state.getValue(AutoShakingMachineBlock.BLEND);
            boolean eject = state.getValue(AutoShakingMachineBlock.EJECT);
            ModelFile model = blend
                    ? (eject ? autoShakingMachineBlend : autoShakingMachineBlendOff)
                    : (eject ? autoShakingMachine : autoShakingMachineOff);
            int y = switch (state.getValue(AutoShakingMachineBlock.FACING)) {
                case EAST -> 90;
                case SOUTH -> 180;
                case WEST -> 270;
                default -> 0;
            };
            return ConfiguredModel.builder().modelFile(model).rotationY(y).build();
        });
        simpleBlock(MHBlocks.RECIPE_PROJECTOR.get(), models().getBuilder("recipe_projector_particles")
                .texture("particle", mcLoc("block/purple_concrete")));
        simpleBlock(MHBlocks.WINE_GLASS.get(), models().getBuilder("wine_glass_particles")
                .texture("particle", mcLoc("block/glass")));
        simpleBlock(MHBlocks.SHAKER.get(), models().getBuilder("shaker_particles")
                .texture("particle", mcLoc("block/iron_block")));
        simpleBlock(MHBlocks.MEASURING_CUP.get(), models().getBuilder("measuring_cup_particles")
                .texture("particle", mcLoc("block/glass")));
        simpleBlock(MHBlocks.JIGGER.get(), models().getBuilder("jigger_particles")
                .texture("particle", mcLoc("block/iron_block")));
        simpleBlock(MHBlocks.INGREDIENT_TANK.get(), models().getBuilder("ingredient_tank_particles")
                .texture("particle", mcLoc("block/iron_block")));
        simpleBlock(MHBlocks.FAUCET.get(), models().getBuilder("faucet_particles")
                .texture("particle", mcLoc("block/iron_block")));
        simpleBlock(MHBlocks.FAUCET_HANDLE.get(), models().getBuilder("faucet_particles"));
        simpleBlock(MHBlocks.WASTE_BIN.get(), models().getBuilder("waste_bin_particles")
                .texture("particle", mcLoc("block/iron_block")));
        simpleBlock(MHBlocks.ICE_BUCKET.get(), models().getBuilder("ice_bucket_particles")
                .texture("particle", mcLoc("block/iron_block")));
        ModelFile fermentBarrelModel = models().cubeBottomTop("ferment_barrel",
                MHMod.loc("block/ferment_barrel_side"),
                MHMod.loc("block/ferment_barrel_bottom"),
                MHMod.loc("block/ferment_barrel_top"));
        getVariantBuilder(MHBlocks.FERMENT_BARREL.get()).forAllStates(state ->
                switch (state.getValue(FermentBarrelBlock.FACING)) {
                    case UP -> ConfiguredModel.builder().modelFile(fermentBarrelModel).build();
                    case DOWN -> ConfiguredModel.builder().modelFile(fermentBarrelModel).rotationX(180).build();
                    case NORTH -> ConfiguredModel.builder().modelFile(fermentBarrelModel).rotationX(90).build();
                    case SOUTH -> ConfiguredModel.builder().modelFile(fermentBarrelModel).rotationX(90).rotationY(180).build();
                    case EAST -> ConfiguredModel.builder().modelFile(fermentBarrelModel).rotationX(90).rotationY(90).build();
                    case WEST -> ConfiguredModel.builder().modelFile(fermentBarrelModel).rotationX(90).rotationY(270).build();
                });
        simpleBlockItem(MHBlocks.FERMENT_BARREL.get(), fermentBarrelModel);
        horizontalBlock(MHBlocks.BTC_FILLING_MACHINE.get(), file("block/btc_filling_machine"));
        horizontalBlock(MHBlocks.EXTRACTOR.get(), file("block/extractor"));

        smallIngredientCanBlock(MHBlocks.BTC_CAN_BLOCK.get(), "btc_can");
        smallIngredientCanBlock(MHBlocks.ADELHYDE_BLOCK.get(), "adelhyde");
        smallIngredientCanBlock(MHBlocks.BRONSON_EXTRACT_BLOCK.get(), "bronson_extract");
        smallIngredientCanBlock(MHBlocks.POWDERED_DELTA_BLOCK.get(), "powdered_delta");
        smallIngredientCanBlock(MHBlocks.FLANERGIDE_BLOCK.get(), "flanergide");
        smallIngredientCanBlock(MHBlocks.KARMOTRINE_BLOCK.get(), "karmotrine");

        ingredientCanBlock(MHBlocks.HYPER_ACID_X_BLOCK.get(), "hyper_acid_x");
        ingredientCanBlock(MHBlocks.GLITCH_LIQUID_BLOCK.get(), "glitch_liquid");

        horizontalBlock(MHBlocks.FRIED_RICE_BLOCK.get(), file("block/fried_rice"));
        horizontalBlock(MHBlocks.ERROR_DRINK_BLOCK.get(), file("block/error_drink"));

        simpleBlock(MHBlocks.PLACED_DRINK.get(), models().getBuilder("placed_drink")
                .texture("particle", mcLoc("block/glass")));
    }

    private BlockModelBuilder autoShakingMachineModel(String name, String north, String top) {
        return models().withExistingParent("block/" + name, mcLoc("block/cube"))
                .texture("north", MHMod.loc("block/" + north))
                .texture("south", MHMod.loc("block/auto_shaking_machine_side"))
                .texture("east", MHMod.loc("block/auto_shaking_machine_side"))
                .texture("west", MHMod.loc("block/auto_shaking_machine_side"))
                .texture("up", MHMod.loc("block/" + top))
                .texture("down", MHMod.loc("block/auto_shaking_machine_bottom"))
                .texture("particle", MHMod.loc("block/auto_shaking_machine_side"));
    }

    public void ingredientCanBlock(Block block, ModelFile model1, ModelFile model2, ModelFile model3, ModelFile model4) {
        horizontalBlock(block, state -> switch (state.getValue(IngredientCanBlock.COUNT)) {
            case 1 -> model1;
            case 2 -> model2;
            case 3 -> model3;
            default -> model4;
        });
    }

    public void ingredientCanBlock(Block block, String path) {
        horizontalBlock(block, state -> switch (state.getValue(IngredientCanBlock.COUNT)) {
            case 1 -> ingredientBuilder(path, 1);
            case 2 -> ingredientBuilder(path, 2);
            case 3 -> ingredientBuilder(path, 3);
            default -> ingredientBuilder(path, 4);
        });
    }

    public void smallIngredientCanBlock(Block block, String path) {
        horizontalBlock(block, state -> switch (state.getValue(IngredientCanBlock.COUNT)) {
            case 1 -> smallIngredientBuilder(path, 1);
            case 2 -> smallIngredientBuilder(path, 2);
            case 3 -> smallIngredientBuilder(path, 3);
            default -> smallIngredientBuilder(path, 4);
        });
    }

    private BlockModelBuilder ingredientBuilder(String name, int count) {
        return models().withExistingParent("block/" + name + "_" + count, MHMod.loc("block/base/ingredient_block_" + count))
                .texture("0", MHMod.loc("block/" + name))
                .texture("particle", MHMod.loc("item/" + name));
    }

    private BlockModelBuilder smallIngredientBuilder(String name, int count) {
        return models().withExistingParent("block/" + name + "_" + count, MHMod.loc("block/base/small_ingredient_block_" + count))
                .texture("0", MHMod.loc("block/" + name))
                .texture("particle", MHMod.loc("item/" + name));
    }

    public ModelFile file(String path) {
        return new ModelFile.UncheckedModelFile(modLoc(path));
    }
}
