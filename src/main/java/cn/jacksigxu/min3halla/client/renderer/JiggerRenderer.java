package cn.jacksigxu.min3halla.client.renderer;

import cn.jacksigxu.min3halla.block.JiggerBlock;
import cn.jacksigxu.min3halla.block.entity.JiggerBlockEntity;
import cn.jacksigxu.min3halla.item.JiggerItem;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.model.geom.EntityModelSet;
import net.minecraft.client.renderer.BlockEntityWithoutLevelRenderer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderDispatcher;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.util.Mth;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.fluids.FluidStack;
import net.minecraftforge.fluids.FluidUtil;

import java.util.List;

public class JiggerRenderer extends BlockEntityWithoutLevelRenderer implements BlockEntityRenderer<JiggerBlockEntity> {
    private static final float MODEL_HEIGHT = 8.45F / 16;
    // Each step holds approximately its share of the modeled cavity's volume.
    private static final List<FluidVolumeRenderer.Volume> LARGE_END = List.of(
            new FluidVolumeRenderer.Volume(52, 0.98F / 16, 3.71F / 16, 5.45F / 16),
            new FluidVolumeRenderer.Volume(198, 1.48F / 16, 5.46F / 16, 8.39F / 16));
    private static final List<FluidVolumeRenderer.Volume> SMALL_END = List.of(
            new FluidVolumeRenderer.Volume(20, 0.98F / 16, 6.26F / 16, 7.0F / 16),
            new FluidVolumeRenderer.Volume(55, 1.48F / 16, 7.01F / 16, 7.95F / 16),
            new FluidVolumeRenderer.Volume(50, 1.98F / 16, 7.96F / 16, 8.39F / 16));

    public JiggerRenderer(BlockEntityRenderDispatcher dispatcher, EntityModelSet modelSet) {
        super(dispatcher, modelSet);
    }

    @Override
    public void render(JiggerBlockEntity jigger, float partialTick, PoseStack poseStack, MultiBufferSource buffers,
                       int packedLight, int packedOverlay) {
        var state = jigger.getBlockState();
        boolean smallEnd = state.getValue(JiggerBlock.SMALL_END);
        poseStack.pushPose();
        poseStack.translate(0.5, 0, 0.5);
        poseStack.mulPose(Axis.YP.rotationDegrees(180.0F - state.getValue(JiggerBlock.FACING).toYRot()));
        renderJigger(smallEnd, jigger.getFluid(), poseStack, buffers, packedLight, packedOverlay);
        poseStack.popPose();
    }

    @Override
    public void renderByItem(ItemStack stack, ItemDisplayContext context, PoseStack poseStack, MultiBufferSource buffers,
                             int packedLight, int packedOverlay) {
        poseStack.pushPose();
        poseStack.translate(0.5, 0, 0.5);
        renderJigger(JiggerItem.isSmallEnd(stack), FluidUtil.getFluidContained(stack).orElse(FluidStack.EMPTY),
                poseStack, buffers, packedLight, packedOverlay);
        poseStack.popPose();
    }

    private static void renderJigger(boolean smallEnd, FluidStack fluid, PoseStack poseStack, MultiBufferSource buffers,
                                     int packedLight, int packedOverlay) {
        poseStack.pushPose();
        if (smallEnd) {
            poseStack.translate(0, MODEL_HEIGHT, 0);
            poseStack.mulPose(Axis.XP.rotationDegrees(180.0F));
        }
        MHBedrockModels.render(MHBedrockModels.Variant.JIGGER, poseStack, buffers, packedLight, packedOverlay);
        poseStack.popPose();
        if (!fluid.isEmpty()) {
            int amount = Math.min(fluid.getAmount(), JiggerItem.capacity(smallEnd));
            for (var step : smallEnd ? SMALL_END : LARGE_END) {
                if (amount <= step.capacity()) {
                    float height = Mth.lerp((float) amount / step.capacity(), step.bottom(), step.full());
                    FluidVolumeRenderer.renderSurface(fluid, step.halfWidth(), height, poseStack, buffers, packedLight, packedOverlay);
                    break;
                }
                amount -= step.capacity();
            }
        }
    }
}
