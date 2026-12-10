package cn.jacksigxu.min3halla.client.renderer;

import cn.jacksigxu.min3halla.block.entity.WineGlassBlockEntity;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.model.geom.EntityModelSet;
import net.minecraft.client.renderer.BlockEntityWithoutLevelRenderer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderDispatcher;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;

public class WineGlassRenderer extends BlockEntityWithoutLevelRenderer implements BlockEntityRenderer<WineGlassBlockEntity> {
    public WineGlassRenderer(BlockEntityRenderDispatcher dispatcher, EntityModelSet models) {
        super(dispatcher, models);
    }

    @Override
    public void render(WineGlassBlockEntity glass, float partialTick, PoseStack poseStack, MultiBufferSource buffers,
                       int light, int overlay) {
        renderGlass(poseStack, buffers, light, overlay);
    }

    @Override
    public void renderByItem(ItemStack stack, ItemDisplayContext context, PoseStack poseStack,
                             MultiBufferSource buffers, int light, int overlay) {
        renderGlass(poseStack, buffers, light, overlay);
    }

    private static void renderGlass(PoseStack poseStack, MultiBufferSource buffers, int light, int overlay) {
        poseStack.pushPose();
        poseStack.translate(0.5, 0, 0.5);
        MHBedrockModels.render(MHBedrockModels.Variant.WINE_GLASS, poseStack, buffers, light, overlay);
        poseStack.popPose();
    }
}
