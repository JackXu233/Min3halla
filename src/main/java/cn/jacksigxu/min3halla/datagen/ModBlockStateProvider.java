package cn.jacksigxu.min3halla.datagen;

import cn.jacksigxu.min3halla.MHMod;
import cn.jacksigxu.min3halla.init.MHBlocks;
import net.minecraft.data.PackOutput;
import net.minecraftforge.client.model.generators.BlockStateProvider;
import net.minecraftforge.client.model.generators.ModelFile;
import net.minecraftforge.common.data.ExistingFileHelper;

public class ModBlockStateProvider extends BlockStateProvider {

    public ModBlockStateProvider(PackOutput output, ExistingFileHelper exFileHelper) {
        super(output, MHMod.MOD_ID, exFileHelper);
    }

    @Override
    protected void registerStatesAndModels() {
        horizontalBlock(MHBlocks.DRINK_MIXER.get(), new ModelFile.UncheckedModelFile(modLoc("block/drink_mixer")));
        simpleBlockWithItem(MHBlocks.FERMENT_BARREL.get(), models().cubeBottomTop("ferment_barrel", MHMod.loc("block/ferment_barrel_side"),
                MHMod.loc("block/ferment_barrel_bottom"), MHMod.loc("block/ferment_barrel_top")));
        horizontalBlock(MHBlocks.BTC_FILLING_MACHINE.get(), new ModelFile.UncheckedModelFile(modLoc("block/btc_filling_machine")));

        horizontalBlock(MHBlocks.FRIED_RICE_BLOCK.get(), new ModelFile.UncheckedModelFile(modLoc("block/fried_rice")));

        horizontalBlock(MHBlocks.SEPTWOLVES_BLOCK.get(), new ModelFile.UncheckedModelFile(modLoc("block/septwolves")));
        horizontalBlock(MHBlocks.SUPERB_BASKETBALL_BLOCK.get(), new ModelFile.UncheckedModelFile(modLoc("block/superb_basketball")));
    }
}
