package cn.jacksigxu.min3halla.init;

import cn.jacksigxu.min3halla.MHMod;
import net.minecraft.client.renderer.ItemBlockRenderTypes;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.item.ItemProperties;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.event.lifecycle.FMLClientSetupEvent;

@Mod.EventBusSubscriber(bus = Mod.EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)
public class MHProperties {

    @SubscribeEvent
    public static void propertyOverrideRegistry(FMLClientSetupEvent event) {
        event.enqueueWork(() -> ItemProperties.register(MHItems.SHAKER_POT.get(), MHMod.loc("type"),
                (stack, world, entity, seed) -> {
                    if (stack.getTag() == null) {
                        return 0.0F;
                    }
                    if (stack.getTag().contains("Finished") && stack.getTag().getBoolean("Finished")) {
                        return 2.0F;
                    }
                    if (stack.getTag().contains("Result")) {
                        return 1.0F;
                    }

                    return 0.0F;
                }));
    }

    @SubscribeEvent
    public static void fluidRenderLayers(FMLClientSetupEvent event) {
        // 自定义流体默认落在 solid 渲染层，贴图 alpha 会被丢弃；切到 translucent 后
        // 超酸-X / 断路口服液 才会按贴图自带的 0.58 alpha 呈现半透明（tint 保持 0xFFFFFFFF，与水一致）。
        // 必须在客户端加载期直接调用（ItemBlockRenderTypes 要求 loading 状态），不能放进 enqueueWork。
        ItemBlockRenderTypes.setRenderLayer(MHFluid.HYPER_ACID_X_FLUID.get(), RenderType.translucent());
        ItemBlockRenderTypes.setRenderLayer(MHFluid.FLOWING_HYPER_ACID_X_FLUID.get(), RenderType.translucent());
        ItemBlockRenderTypes.setRenderLayer(MHFluid.GLITCH_LIQUID_FLUID.get(), RenderType.translucent());
        ItemBlockRenderTypes.setRenderLayer(MHFluid.FLOWING_GLITCH_LIQUID_FLUID.get(), RenderType.translucent());
    }
}
