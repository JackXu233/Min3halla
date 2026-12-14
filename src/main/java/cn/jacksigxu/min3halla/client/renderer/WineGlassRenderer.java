package cn.jacksigxu.min3halla.client.renderer;

import cn.jacksigxu.min3halla.block.entity.WineGlassBlockEntity;
import cn.jacksigxu.min3halla.client.resource.BedrockDrinkResources;
import cn.jacksigxu.min3halla.init.MHItems;
import com.github.mcmodderanchor.simplebedrockmodel.v1.client.renderer.BedrockModelRenderTypes;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.model.geom.EntityModelSet;
import net.minecraft.client.renderer.BlockEntityWithoutLevelRenderer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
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
        renderGlass(poseStack, buffers, light, overlay, false);
    }

    @Override
    public void renderByItem(ItemStack stack, ItemDisplayContext context, PoseStack poseStack,
                             MultiBufferSource buffers, int light, int overlay) {
        boolean held = context.firstPerson() || context == ItemDisplayContext.THIRD_PERSON_LEFT_HAND
                || context == ItemDisplayContext.THIRD_PERSON_RIGHT_HAND;
        renderGlass(poseStack, buffers, light, overlay, held);
    }

    private static void renderGlass(PoseStack poseStack, MultiBufferSource buffers, int light, int overlay, boolean held) {
        var model = BedrockDrinkResources.INSTANCE.get(MHItems.WINE_GLASS.getId());
        if (model == null) {
            return;
        }
        model.instance().resetPose();
        poseStack.pushPose();
        poseStack.translate(0.5, 0, 0.5);
        var texture = model.texture();
        var renderType = held ? RenderType.entityCutoutNoCull(texture) : RenderType.entityCutout(texture);
        model.instance().renderToBuffer(poseStack, buffers, renderType,
                BedrockModelRenderTypes.polyMeshCutout(texture), light, overlay);
        poseStack.popPose();
    }
}
