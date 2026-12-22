package cn.jacksigxu.min3halla.datagen;

import cn.jacksigxu.min3halla.MHMod;
import cn.jacksigxu.min3halla.init.MHBlocks;
import cn.jacksigxu.min3halla.init.MHItems;
import net.minecraft.data.PackOutput;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.minecraftforge.client.model.generators.ItemModelBuilder;
import net.minecraftforge.client.model.generators.ItemModelProvider;
import net.minecraftforge.common.data.ExistingFileHelper;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

@SuppressWarnings({"ConstantConditions", "UnusedReturnValue", "SameParameterValue", "unused"})
public class ModItemModelProvider extends ItemModelProvider {

    public ModItemModelProvider(PackOutput output, ExistingFileHelper existingFileHelper) {
        super(output, MHMod.MOD_ID, existingFileHelper);
    }

    @Override
    protected void registerModels() {
        evenSimplerBlockItem(MHBlocks.DRINK_MIXER);
        evenSimplerBlockItem(MHBlocks.AUTO_SHAKING_MACHINE);
        withExistingParent(MHItems.RECIPE_PROJECTOR.getId().getPath(), modLoc("displaysettings/recipe_projector"));
        evenSimplerBlockItem(MHBlocks.EXTRACTOR);
        evenSimplerBlockItem(MHBlocks.BTC_FILLING_MACHINE);
        withExistingParent(MHItems.MEASURING_CUP.getId().getPath(), modLoc("displaysettings/measuring_cup"));
        withExistingParent(MHItems.JIGGER.getId().getPath(), modLoc("displaysettings/jigger"));
        withExistingParent(MHItems.INGREDIENT_TANK.getId().getPath(), modLoc("displaysettings/ingredient_tank"));
        withExistingParent(MHItems.FAUCET.getId().getPath(), modLoc("displaysettings/faucet"));
        withExistingParent(MHItems.WASTE_BIN.getId().getPath(), modLoc("displaysettings/waste_bin"));
        withExistingParent(MHItems.ICE_SHOVEL.getId().getPath(), modLoc("displaysettings/ice_shovel"));
        withExistingParent(MHItems.ICE_BUCKET.getId().getPath(), modLoc("displaysettings/ice_bucket"));
        withExistingParent(MHItems.STIRRING_SPOON.getId().getPath(), modLoc("displaysettings/stirring_spoon"));

        simpleItem(MHItems.ADELHYDE);
        simpleItem(MHItems.BRONSON_EXTRACT);
        simpleItem(MHItems.POWDERED_DELTA);
        simpleItem(MHItems.FLANERGIDE);
        simpleItem(MHItems.KARMOTRINE);
        simpleItem(MHItems.BTC_CAN);
        withExistingParent(MHItems.WINE_GLASS.getId().getPath(), modLoc("displaysettings/wine_glass"));
        simpleItem(MHItems.HYPER_ACID_X);
        simpleItem(MHItems.GLITCH_LIQUID);

        drinkItem(MHItems.BAD_TOUCH);
        drinkItem(MHItems.BEER);
        drinkItem(MHItems.BLEEDING_JANE);
        drinkItem(MHItems.BLOOM_LIGHT);
        drinkItem(MHItems.BLUE_FAIRY);
        drinkItem(MHItems.BRANDTINI);
        drinkItem(MHItems.COBALT_VELVET);
        drinkItem(MHItems.CREVICE_SPIKE);
        drinkItem(MHItems.FLAMING_MOAI);
        drinkItem(MHItems.FLUFFY_DREAM);
        drinkItem(MHItems.FRINGE_WEAVER);
        drinkItem(MHItems.FROTHY_WATER);
        drinkItem(MHItems.GRIZZLY_TEMPLE);
        drinkItem(MHItems.GUT_PUNCH);
        drinkItem(MHItems.MARSBLAST);
        drinkItem(MHItems.MERCURYBLAST);
        drinkItem(MHItems.MOONBLAST);
        drinkItem(MHItems.PIANO_MAN);
        drinkItem(MHItems.PIANO_WOMAN);
        drinkItem(MHItems.PILE_DRIVER);
        drinkItem(MHItems.SPARKLE_STAR);
        drinkItem(MHItems.SUGAR_RUSH);
        drinkItem(MHItems.SUNSHINE_CLOUD);
        drinkItem(MHItems.SUPLEX);
        drinkItem(MHItems.ZEN_STAR);
        drinkItem(MHItems.MULAN_TEA);
        drinkItem(MHItems.A_FEDORA);
        drinkItem(MHItems.RUM);
        drinkItem(MHItems.ABSINTHE);

        simpleItem(MHItems.ERROR_DRINK);

        drinkItem(MHItems.SUPERB_BASKETBALL);
        drinkItem(MHItems.ICED_TEA);
        drinkItem(MHItems.SEPTWOLVES);
        drinkItem(MHItems.ALARM_LAMP);
        drinkItem(MHItems.AFTERGLOW);
        drinkItem(MHItems.FOX_WINE);

        simpleItem(MHItems.FRIED_RICE);

        // Fluid buckets
        simpleItem(MHItems.ADELHYDE_BUCKET);
        simpleItem(MHItems.BRONSON_EXTRACT_BUCKET);
        simpleItem(MHItems.POWDERED_DELTA_BUCKET);
        simpleItem(MHItems.FLANERGIDE_BUCKET);
        simpleItem(MHItems.KARMOTRINE_BUCKET);
        simpleItem(MHItems.HYPER_ACID_X_BUCKET);
        simpleItem(MHItems.GLITCH_LIQUID_BUCKET);
    }

    private void drinkItem(RegistryObject<Item> item) {
        String name = item.getId().getPath();
        withExistingParent(name, modLoc("displaysettings/drink")).texture("particle", modLoc("item/" + name));
    }

    private ItemModelBuilder simpleItem(RegistryObject<Item> item) {
        return withExistingParent(item.getId().getPath(), new ResourceLocation("item/generated"))
                .texture("layer0", MHMod.loc("item/" + item.getId().getPath()));
    }

    private ItemModelBuilder simpleItem(RegistryObject<Item> item, String renderType) {
        return simpleItem(item).renderType(renderType);
    }

    private ItemModelBuilder simpleItem(ResourceLocation item) {
        return withExistingParent(item.getPath(), new ResourceLocation("item/generated"))
                .texture("layer0", MHMod.loc("item/" + item.getPath()));
    }

    public void evenSimplerBlockItem(RegistryObject<Block> block) {
        this.withExistingParent(MHMod.MOD_ID + ":" + ForgeRegistries.BLOCKS.getKey(block.get()).getPath(),
                modLoc("block/" + ForgeRegistries.BLOCKS.getKey(block.get()).getPath()));
    }

    private ItemModelBuilder handheldItem(RegistryObject<Item> item) {
        return withExistingParent(item.getId().getPath(), new ResourceLocation("item/handheld"))
                .texture("layer0", MHMod.loc("item/" + item.getId().getPath()));
    }

}
