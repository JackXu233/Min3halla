package cn.jacksigxu.min3halla.client.renderer;

import cn.jacksigxu.min3halla.block.ShakerBlock;
import cn.jacksigxu.min3halla.block.entity.ShakerBlockEntity;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;

public class ShakerBlockRenderer implements BlockEntityRenderer<ShakerBlockEntity> {
    @Override
    public void render(ShakerBlockEntity shaker, float partialTick, PoseStack poseStack, MultiBufferSource buffers,
                       int packedLight, int packedOverlay) {
        ShakerModels.Variant variant = shaker.getBlockState().getValue(ShakerBlock.OPEN)
                ? ShakerModels.Variant.OPEN_BLOCK : ShakerModels.Variant.CLOSED;
        poseStack.pushPose();
        poseStack.translate(0.5, 0, 0.5);
        ShakerModels.render(variant, poseStack, buffers, packedLight, packedOverlay);
        poseStack.popPose();
    }
}
