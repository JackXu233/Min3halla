package cn.jacksigxu.min3halla.init;

import cn.jacksigxu.min3halla.MHMod;
import cn.jacksigxu.min3halla.block.BTCFillingMachineBlock;
import cn.jacksigxu.min3halla.block.DrinkMixerBlock;
import cn.jacksigxu.min3halla.block.FermentBarrelBlock;
import cn.jacksigxu.min3halla.block.FriedRiceBlock;
import cn.jacksigxu.min3halla.block.drink.BasicDrinkBlock;
import cn.jacksigxu.min3halla.block.drink.MutableAlcoholDrinkBlock;
import cn.jacksigxu.min3halla.block.drink.SizedDrinkBlock;
import net.minecraft.world.level.block.Block;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

public class MHBlocks {

    public static final DeferredRegister<Block> BLOCKS = DeferredRegister.create(ForgeRegistries.BLOCKS, MHMod.MOD_ID);

    public static final RegistryObject<Block> DRINK_MIXER = BLOCKS.register("drink_mixer", DrinkMixerBlock::new);
    public static final RegistryObject<Block> FERMENT_BARREL = BLOCKS.register("ferment_barrel", FermentBarrelBlock::new);
    public static final RegistryObject<Block> BTC_FILLING_MACHINE = BLOCKS.register("btc_filling_machine", BTCFillingMachineBlock::new);

    public static final RegistryObject<Block> FRIED_RICE_BLOCK = BLOCKS.register("fried_rice", FriedRiceBlock::new);

    public static final RegistryObject<Block> SUGAR_RUSH_BLOCK = BLOCKS.register("sugar_rush",
            () -> new MutableAlcoholDrinkBlock(Block.box(3, 0, 3, 13, 11, 13)));

    public static final RegistryObject<Block> SEPTWOLVES_BLOCK = BLOCKS.register("septwolves",
            () -> new SizedDrinkBlock(Block.box(5, 0, 5, 11, 14, 11), Block.box(3.5, 0, 3.5, 12.5, 21, 12.5)));
    public static final RegistryObject<Block> SUPERB_BASKETBALL_BLOCK = BLOCKS.register("superb_basketball",
            () -> new BasicDrinkBlock(Block.box(3, 0, 3, 13, 11, 13)));
}
