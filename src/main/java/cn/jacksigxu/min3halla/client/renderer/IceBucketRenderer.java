package cn.jacksigxu.min3halla.client.renderer;

import cn.jacksigxu.min3halla.block.IceBucketBlock;
import cn.jacksigxu.min3halla.block.entity.IceBucketBlockEntity;
import cn.jacksigxu.min3halla.item.IceBucketItem;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.BlockEntityWithoutLevelRenderer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;

public class IceBucketRenderer extends BlockEntityWithoutLevelRenderer implements BlockEntityRenderer<IceBucketBlockEntity> {
    public IceBucketRenderer() {
        super(Minecraft.getInstance().getBlockEntityRenderDispatcher(), Minecraft.getInstance().getEntityModels());
    }

    @Override
    public void render(IceBucketBlockEntity bucket, float partialTick, PoseStack poseStack, MultiBufferSource buffers,
                       int light, int overlay) {
        var state = bucket.getBlockState();
        float rotation = 180.0F - state.getValue(IceBucketBlock.FACING).toYRot();
        renderModel(state.getValue(IceBucketBlock.ICE), 0, rotation, poseStack, buffers, light, overlay);
    }

    @Override
    public void renderByItem(ItemStack stack, ItemDisplayContext context, PoseStack poseStack, MultiBufferSource buffers,
                             int light, int overlay) {
        if (stack.getItem() instanceof IceBucketItem bucket) {
            renderModel(bucket.getIce(stack), 0.5, 0, poseStack, buffers, light, overlay);
        }
    }

    private static void renderModel(int ice, double y, float rotation, PoseStack poseStack, MultiBufferSource buffers, int light, int overlay) {
        poseStack.pushPose();
        poseStack.translate(0.5, y, 0.5);
        poseStack.mulPose(Axis.YP.rotationDegrees(rotation));
        MHBedrockModels.renderIceBucket(ice, poseStack, buffers, light, overlay);
        poseStack.popPose();
    }
}
