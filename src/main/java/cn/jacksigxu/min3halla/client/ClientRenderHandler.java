package cn.jacksigxu.min3halla.client;

import cn.jacksigxu.min3halla.client.renderer.ShakerBlockRenderer;
import cn.jacksigxu.min3halla.client.renderer.ShakerModels;
import cn.jacksigxu.min3halla.client.tooltip.ClientImageTooltip;
import cn.jacksigxu.min3halla.client.tooltip.ImageTooltip;
import cn.jacksigxu.min3halla.init.MHBlockEntityTypes;
import net.minecraft.server.packs.resources.ResourceManagerReloadListener;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.EntityRenderersEvent;
import net.minecraftforge.client.event.RegisterClientReloadListenersEvent;
import net.minecraftforge.client.event.RegisterClientTooltipComponentFactoriesEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(bus = Mod.EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)
public class ClientRenderHandler {

    @SubscribeEvent
    public static void registerRenderers(EntityRenderersEvent.RegisterRenderers event) {
        event.registerBlockEntityRenderer(MHBlockEntityTypes.SHAKER_BLOCK_ENTITY.get(), context -> new ShakerBlockRenderer());
    }

    @SubscribeEvent
    public static void registerReloadListeners(RegisterClientReloadListenersEvent event) {
        ResourceManagerReloadListener shakerModels = ShakerModels::reload;
        event.registerReloadListener(shakerModels);
    }

    @SubscribeEvent
    public static void registerTooltip(RegisterClientTooltipComponentFactoriesEvent event) {
        event.register(ImageTooltip.class, ClientImageTooltip::new);
    }
}
