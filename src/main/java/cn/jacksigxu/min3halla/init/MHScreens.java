package cn.jacksigxu.min3halla.init;

import cn.jacksigxu.min3halla.gui.screen.AutoShakingMachineScreen;
import cn.jacksigxu.min3halla.gui.screen.BTCFillingMachineScreen;
import cn.jacksigxu.min3halla.gui.screen.DrinkMixerScreen;
import cn.jacksigxu.min3halla.gui.screen.ExtractorScreen;
import cn.jacksigxu.min3halla.gui.screen.FermentBarrelScreen;
import net.minecraft.client.gui.screens.MenuScreens;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.event.lifecycle.FMLClientSetupEvent;

@Mod.EventBusSubscriber(bus = Mod.EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)
public class MHScreens {

    @SubscribeEvent
    public static void onClientSetUpEvent(FMLClientSetupEvent event) {
        event.enqueueWork(() -> {
            MenuScreens.register(MHMenuTypes.DRINK_MIXER_MENU.get(), DrinkMixerScreen::new);
            MenuScreens.register(MHMenuTypes.AUTO_SHAKING_MACHINE_MENU.get(), AutoShakingMachineScreen::new);
            MenuScreens.register(MHMenuTypes.FERMENT_BARREL_MENU.get(), FermentBarrelScreen::new);
            MenuScreens.register(MHMenuTypes.EXTRACTOR_MENU.get(), ExtractorScreen::new);
            MenuScreens.register(MHMenuTypes.BTC_FILLING_MACHINE_MENU.get(), BTCFillingMachineScreen::new);
        });
    }
}
