package cn.jacksigxu.min3halla.client.renderer;

import cn.jacksigxu.min3halla.block.MeasuringCupBlock;
import cn.jacksigxu.min3halla.block.entity.MeasuringCupBlockEntity;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.model.geom.EntityModelSet;
import net.minecraft.client.renderer.BlockEntityWithoutLevelRenderer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderDispatcher;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.fluids.FluidUtil;

public class MeasuringCupRenderer extends BlockEntityWithoutLevelRenderer implements BlockEntityRenderer<MeasuringCupBlockEntity> {
    private static final FluidVolumeRenderer.Volume VOLUME = new FluidVolumeRenderer.Volume(
            MeasuringCupBlockEntity.CAPACITY, 3.0F / 16, 1.0F / 16, 10.5F / 16);

    public MeasuringCupRenderer(BlockEntityRenderDispatcher dispatcher, EntityModelSet modelSet) {
        super(dispatcher, modelSet);
    }

    @Override
    public void render(MeasuringCupBlockEntity cup, float partialTick, PoseStack poseStack, MultiBufferSource buffers,
                       int packedLight, int packedOverlay) {
        poseStack.pushPose();
        poseStack.translate(0.5, 0, 0.5);
        poseStack.mulPose(Axis.YP.rotationDegrees(180.0F - cup.getBlockState().getValue(MeasuringCupBlock.FACING).toYRot()));
        MHBedrockModels.render(MHBedrockModels.Variant.MEASURING_CUP, poseStack, buffers, packedLight, packedOverlay);
        FluidVolumeRenderer.render(cup.getFluid(), VOLUME, poseStack, buffers, packedLight, packedOverlay);
        poseStack.popPose();
    }

    @Override
    public void renderByItem(ItemStack stack, ItemDisplayContext context, PoseStack poseStack, MultiBufferSource buffers,
                             int packedLight, int packedOverlay) {
        poseStack.pushPose();
        poseStack.translate(0.5, 0, 0.5);
        MHBedrockModels.render(MHBedrockModels.Variant.MEASURING_CUP, poseStack, buffers, packedLight, packedOverlay);
        FluidUtil.getFluidHandler(stack).ifPresent(tank ->
                FluidVolumeRenderer.render(tank.getFluidInTank(0), VOLUME, poseStack, buffers, packedLight, packedOverlay));
        poseStack.popPose();
    }
}
