package cn.jacksigxu.min3halla;

import cn.jacksigxu.min3halla.config.ServerConfig;
import cn.jacksigxu.min3halla.init.*;
import cn.jacksigxu.min3halla.network.MHNetwork;
import com.mojang.logging.LogUtils;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.ModLoadingContext;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.config.ModConfig;
import net.minecraftforge.fml.event.lifecycle.FMLLoadCompleteEvent;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import org.slf4j.Logger;

@Mod(MHMod.MOD_ID)
public class MHMod {

    public static final String MOD_ID = "min3halla";

    private static final Logger LOGGER = LogUtils.getLogger();

    public MHMod() {
        IEventBus modEventBus = FMLJavaModLoadingContext.get().getModEventBus();

        ModLoadingContext.get().registerConfig(ModConfig.Type.SERVER, ServerConfig.SPEC);
        MHItems.register(modEventBus);
        MHEffects.EFFECTS.register(modEventBus);
        MHTabs.register(modEventBus);
        MHBlocks.BLOCKS.register(modEventBus);
        MHBlockEntityTypes.BLOCK_ENTITY_TYPES.register(modEventBus);
        MHFluid.register(modEventBus);
        MHMenuTypes.MENU_TYPES.register(modEventBus);
        MHRecipes.RECIPE_SERIALIZERS.register(modEventBus);
        MHStats.STATS.register(modEventBus);

        modEventBus.addListener(this::onLoadComplete);
        MHNetwork.init();

        MinecraftForge.EVENT_BUS.register(this);
    }

    private void onLoadComplete(final FMLLoadCompleteEvent event) {
        event.enqueueWork(MHFluid::initInteractions);
    }

    public static ResourceLocation loc(String path) {
        return new ResourceLocation(MOD_ID, path);
    }
}
