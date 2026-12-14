package cn.jacksigxu.min3halla.client;

import cn.jacksigxu.min3halla.client.renderer.*;
import cn.jacksigxu.min3halla.client.resource.BedrockDrinkResources;
import cn.jacksigxu.min3halla.client.resource.BedrockItemResources;
import cn.jacksigxu.min3halla.client.tooltip.ClientImageTooltip;
import cn.jacksigxu.min3halla.client.tooltip.ImageTooltip;
import cn.jacksigxu.min3halla.init.MHBlockEntityTypes;
import cn.jacksigxu.min3halla.init.MHFluid;
import net.minecraft.client.renderer.ItemBlockRenderTypes;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.server.packs.resources.ResourceManagerReloadListener;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.EntityRenderersEvent;
import net.minecraftforge.client.event.RegisterClientReloadListenersEvent;
import net.minecraftforge.client.event.RegisterClientTooltipComponentFactoriesEvent;
import net.minecraftforge.client.event.RegisterGuiOverlaysEvent;
import net.minecraftforge.client.gui.overlay.VanillaGuiOverlay;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.event.lifecycle.FMLClientSetupEvent;

@Mod.EventBusSubscriber(bus = Mod.EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)
public class ClientRenderHandler {

    @SubscribeEvent
    public static void registerOverlays(RegisterGuiOverlaysEvent event) {
        event.registerAbove(VanillaGuiOverlay.HOTBAR.id(), "mixing_progress", new ShakerMixingOverlay());
        event.registerAbove(VanillaGuiOverlay.HOTBAR.id(), "faucet_progress", new FaucetOverlay());
    }

    @SubscribeEvent
    public static void clientSetup(FMLClientSetupEvent event) {
        event.enqueueWork(ShakerArmPose::init);
        ItemBlockRenderTypes.setRenderLayer(MHFluid.HYPER_ACID_X_FLUID.get(), RenderType.translucent());
        ItemBlockRenderTypes.setRenderLayer(MHFluid.FLOWING_HYPER_ACID_X_FLUID.get(), RenderType.translucent());
        ItemBlockRenderTypes.setRenderLayer(MHFluid.GLITCH_LIQUID_FLUID.get(), RenderType.translucent());
        ItemBlockRenderTypes.setRenderLayer(MHFluid.FLOWING_GLITCH_LIQUID_FLUID.get(), RenderType.translucent());
    }

    @SubscribeEvent
    public static void registerRenderers(EntityRenderersEvent.RegisterRenderers event) {
        event.registerBlockEntityRenderer(MHBlockEntityTypes.RECIPE_PROJECTOR.get(), context -> new RecipeProjectorRenderer());
        event.registerBlockEntityRenderer(MHBlockEntityTypes.WINE_GLASS_BLOCK_ENTITY.get(),
                context -> new WineGlassRenderer(context.getBlockEntityRenderDispatcher(), context.getModelSet()));
        event.registerBlockEntityRenderer(MHBlockEntityTypes.SHAKER_BLOCK_ENTITY.get(), context -> new ShakerBlockRenderer());
        event.registerBlockEntityRenderer(MHBlockEntityTypes.MEASURING_CUP_BLOCK_ENTITY.get(),
                context -> new MeasuringCupRenderer(context.getBlockEntityRenderDispatcher(), context.getModelSet()));
        event.registerBlockEntityRenderer(MHBlockEntityTypes.JIGGER_BLOCK_ENTITY.get(),
                context -> new JiggerRenderer(context.getBlockEntityRenderDispatcher(), context.getModelSet()));
        event.registerBlockEntityRenderer(MHBlockEntityTypes.INGREDIENT_TANK_BLOCK_ENTITY.get(),
                context -> new IngredientTankRenderer(context.getBlockEntityRenderDispatcher(), context.getModelSet()));
        event.registerBlockEntityRenderer(MHBlockEntityTypes.BEDROCK_DRINK_BLOCK_ENTITY.get(), context -> new BedrockDrinkRenderer());
        event.registerBlockEntityRenderer(MHBlockEntityTypes.FAUCET_BLOCK_ENTITY.get(), context -> new FaucetRenderer());
        event.registerBlockEntityRenderer(MHBlockEntityTypes.WASTE_BIN_BLOCK_ENTITY.get(), context -> new WasteBinRenderer());
        event.registerBlockEntityRenderer(MHBlockEntityTypes.ICE_BUCKET_BLOCK_ENTITY.get(), context -> new IceBucketRenderer());
    }

    @SubscribeEvent
    public static void registerReloadListeners(RegisterClientReloadListenersEvent event) {
        ResourceManagerReloadListener bedrockModels = MHBedrockModels::reload;
        event.registerReloadListener(bedrockModels);
        event.registerReloadListener(BedrockDrinkResources.INSTANCE);
        event.registerReloadListener(BedrockItemResources.INSTANCE);
    }

    @SubscribeEvent
    public static void registerTooltip(RegisterClientTooltipComponentFactoriesEvent event) {
        event.register(ImageTooltip.class, ClientImageTooltip::new);
    }
}
