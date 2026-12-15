package cn.jacksigxu.min3halla.client.renderer;

import cn.jacksigxu.min3halla.client.resource.BedrockDrinkResources;
import com.github.mcmodderanchor.simplebedrockmodel.v2.client.renderer.AbstractGeoItemRendererV2;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;

public class DrinkItemRenderer extends AbstractGeoItemRendererV2 {
    public static final DrinkItemRenderer INSTANCE = new DrinkItemRenderer();

    @Override
    public ResourceLocation getSlotTexture(ItemStack stack) {
        return BuiltInRegistries.ITEM.getKey(stack.getItem()).withPath(path -> "textures/item/" + path + ".png");
    }

    @Override
    public boolean hasModel(ItemStack stack) {
        return BedrockDrinkResources.INSTANCE.get(BuiltInRegistries.ITEM.getKey(stack.getItem())) != null;
    }

    // 双手都走原版持物和饮用动画，避免 SBM 接管第一人称手臂。
    @Override
    public boolean canRenderInHand(ItemStack stack, InteractionHand hand) {
        return false;
    }

    @Override
    public boolean blockViewBobbing() {
        return false;
    }

    @Override
    public void renderByItem(ItemStack stack, ItemDisplayContext context, PoseStack pose, MultiBufferSource buffers,
                             int light, int overlay) {
        // SBM 默认跳过第一人称，直接调用 render 让所有视角共用其 GUI / 模型分流。
        render(stack, context, pose, buffers, light, overlay, Minecraft.getInstance().getFrameTime());
    }

    @Override
    protected void beforeRender(PoseStack pose, ItemDisplayContext context, ItemStack stack, float partialTick) {
        // 方块渲染已经按杯底居中，无需 SBM 默认的中心偏移。
    }

    @Override
    protected void renderModel(PoseStack pose, ItemDisplayContext context, ItemStack stack, MultiBufferSource buffers,
                               int light, int overlay, float partialTick) {
        var model = BedrockDrinkResources.INSTANCE.get(BuiltInRegistries.ITEM.getKey(stack.getItem()));
        BedrockDrinkRenderer.renderDrink(model, Minecraft.getInstance().level, partialTick, 180.0F, true,
                pose, buffers, light, overlay);
    }
}
