package cn.jacksigxu.min3halla.client.renderer;

import cn.jacksigxu.min3halla.block.ShakerBlock;
import cn.jacksigxu.min3halla.block.entity.ShakerBlockEntity;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.world.level.block.state.BlockState;

public class ShakerBlockRenderer implements BlockEntityRenderer<ShakerBlockEntity> {
    @Override
    public void render(ShakerBlockEntity shaker, float partialTick, PoseStack poseStack, MultiBufferSource buffers,
                       int packedLight, int packedOverlay) {
        BlockState state = shaker.getBlockState();
        MHBedrockModels.Variant variant = state.getValue(ShakerBlock.OPEN)
                ? MHBedrockModels.Variant.OPEN_BLOCK : MHBedrockModels.Variant.CLOSED;
        poseStack.pushPose();
        poseStack.translate(0.5, 0, 0.5);
        poseStack.mulPose(Axis.YP.rotationDegrees(180.0F - state.getValue(ShakerBlock.FACING).toYRot()));
        MHBedrockModels.render(variant, poseStack, buffers, packedLight, packedOverlay);
        poseStack.popPose();
    }
}
