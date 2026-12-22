package cn.jacksigxu.min3halla.init;

import cn.jacksigxu.min3halla.MHMod;
import cn.jacksigxu.min3halla.block.entity.BTCFillingMachineBlockEntity;
import cn.jacksigxu.min3halla.block.entity.AutoShakingMachineBlockEntity;
import cn.jacksigxu.min3halla.block.entity.DrinkMixerBlockEntity;
import cn.jacksigxu.min3halla.block.entity.ExtractorBlockEntity;
import cn.jacksigxu.min3halla.block.entity.FermentBarrelBlockEntity;
import cn.jacksigxu.min3halla.gui.menu.BTCFillingMachineMenu;
import cn.jacksigxu.min3halla.gui.menu.AutoShakingMachineMenu;
import cn.jacksigxu.min3halla.gui.menu.DrinkMixerMenu;
import cn.jacksigxu.min3halla.gui.menu.ExtractorMenu;
import cn.jacksigxu.min3halla.gui.menu.FermentBarrelMenu;
import net.minecraft.core.BlockPos;
import net.minecraft.world.inventory.ContainerLevelAccess;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraftforge.common.extensions.IForgeMenuType;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

public class MHMenuTypes {

    public static final DeferredRegister<MenuType<?>> MENU_TYPES = DeferredRegister.create(ForgeRegistries.MENU_TYPES, MHMod.MOD_ID);

    public static final RegistryObject<MenuType<DrinkMixerMenu>> DRINK_MIXER_MENU =
            MENU_TYPES.register("drink_mixer_menu",
                    () -> IForgeMenuType.create((windowId, inv, data) -> {
                        BlockPos pos = data.readBlockPos();
                        BlockEntity blockEntity = inv.player.getCommandSenderWorld().getBlockEntity(pos);
                        if (blockEntity instanceof DrinkMixerBlockEntity mixer) {
                            return new DrinkMixerMenu(windowId, inv, mixer, mixer.getDataAccess(),
                                    ContainerLevelAccess.create(inv.player.getCommandSenderWorld(), pos));
                        }
                        throw new IllegalStateException("Missing drink mixer at " + pos);
                    }));
    public static final RegistryObject<MenuType<AutoShakingMachineMenu>> AUTO_SHAKING_MACHINE_MENU =
            MENU_TYPES.register("auto_shaking_machine_menu",
                    () -> IForgeMenuType.create((windowId, inv, data) -> {
                        BlockPos pos = data.readBlockPos();
                        BlockEntity blockEntity = inv.player.getCommandSenderWorld().getBlockEntity(pos);
                        if (blockEntity instanceof AutoShakingMachineBlockEntity machine) {
                            return new AutoShakingMachineMenu(windowId, inv, machine, machine.getDataAccess());
                        }
                        throw new IllegalStateException("Missing auto shaking machine at " + pos);
                    }));
    public static final RegistryObject<MenuType<FermentBarrelMenu>> FERMENT_BARREL_MENU =
            MENU_TYPES.register("ferment_barrel_menu",
                    () -> IForgeMenuType.create((windowId, inv, data) -> {
                        BlockPos pos = data.readBlockPos();
                        BlockEntity blockEntity = inv.player.getCommandSenderWorld().getBlockEntity(pos);
                        if (blockEntity instanceof FermentBarrelBlockEntity fermentBarrel) {
                            return new FermentBarrelMenu(windowId, inv, fermentBarrel, fermentBarrel.getDataAccess());
                        }
                        throw new IllegalStateException("Missing ferment barrel block entity at " + pos);
                    }));
    public static final RegistryObject<MenuType<ExtractorMenu>> EXTRACTOR_MENU =
            MENU_TYPES.register("extractor_menu",
                    () -> IForgeMenuType.create((windowId, inv, data) -> {
                        BlockPos pos = data.readBlockPos();
                        BlockEntity blockEntity = inv.player.getCommandSenderWorld().getBlockEntity(pos);
                        if (blockEntity instanceof ExtractorBlockEntity extractor) {
                            return new ExtractorMenu(windowId, inv, extractor, extractor.getDataAccess());
                        }
                        throw new IllegalStateException("Missing extractor block entity at " + pos);
                    }));
    public static final RegistryObject<MenuType<BTCFillingMachineMenu>> BTC_FILLING_MACHINE_MENU =
            MENU_TYPES.register("btc_filling_machine_menu",
                    () -> IForgeMenuType.create((windowId, inv, data) -> {
                        BlockPos pos = data.readBlockPos();
                        BlockEntity blockEntity = inv.player.getCommandSenderWorld().getBlockEntity(pos);
                        if (blockEntity instanceof BTCFillingMachineBlockEntity machine) {
                            return new BTCFillingMachineMenu(windowId, inv, machine, machine.getDataAccess());
                        }
                        throw new IllegalStateException("Missing filling machine block entity at " + pos);
                    }));
}
