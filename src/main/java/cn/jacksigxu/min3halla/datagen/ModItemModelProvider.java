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
        evenSimplerBlockItem(MHBlocks.RECIPE_PROJECTOR);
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

        simpleItem(MHItems.BAD_TOUCH);
        simpleItem(MHItems.BEER);
        simpleItem(MHItems.BLEEDING_JANE);
        simpleItem(MHItems.BLOOM_LIGHT);
        simpleItem(MHItems.BLUE_FAIRY);
        simpleItem(MHItems.BRANDTINI);
        simpleItem(MHItems.COBALT_VELVET);
        simpleItem(MHItems.CREVICE_SPIKE);
        simpleItem(MHItems.FLAMING_MOAI);
        simpleItem(MHItems.FLUFFY_DREAM);
        simpleItem(MHItems.FRINGE_WEAVER);
        simpleItem(MHItems.FROTHY_WATER);
        simpleItem(MHItems.GRIZZLY_TEMPLE);
        simpleItem(MHItems.GUT_PUNCH);
        simpleItem(MHItems.MARSBLAST);
        simpleItem(MHItems.MERCURYBLAST);
        simpleItem(MHItems.MOONBLAST);
        simpleItem(MHItems.PIANO_MAN);
        simpleItem(MHItems.PIANO_WOMAN);
        simpleItem(MHItems.PILE_DRIVER);
        simpleItem(MHItems.SPARKLE_STAR);
        simpleItem(MHItems.SUGAR_RUSH);
        simpleItem(MHItems.SUNSHINE_CLOUD);
        simpleItem(MHItems.SUPLEX);
        simpleItem(MHItems.ZEN_STAR);
        simpleItem(MHItems.MULAN_TEA);
        simpleItem(MHItems.A_FEDORA);
        simpleItem(MHItems.RUM);
        simpleItem(MHItems.ABSINTHE);

        simpleItem(MHItems.ERROR_DRINK);

        simpleItem(MHItems.SUPERB_BASKETBALL);
        simpleItem(MHItems.ICED_TEA);
        simpleItem(MHItems.SEPTWOLVES);
        simpleItem(MHItems.ALARM_LAMP);
        simpleItem(MHItems.AFTERGLOW);
        simpleItem(MHItems.FOX_WINE);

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
