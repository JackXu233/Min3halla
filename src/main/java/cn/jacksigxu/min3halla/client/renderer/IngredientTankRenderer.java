package cn.jacksigxu.min3halla.client.renderer;

import cn.jacksigxu.min3halla.block.IngredientTankBlock;
import cn.jacksigxu.min3halla.block.entity.IngredientTankBlockEntity;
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

public class IngredientTankRenderer extends BlockEntityWithoutLevelRenderer implements BlockEntityRenderer<IngredientTankBlockEntity> {
    // The 12 px tank body has a one-pixel frame and starts just above the base at Y=1.
    private static final FluidVolumeRenderer.Volume VOLUME = new FluidVolumeRenderer.Volume(
            IngredientTankBlockEntity.CAPACITY, 5.0F / 16, 1.1F / 16, 15.75F / 16);

    public IngredientTankRenderer(BlockEntityRenderDispatcher dispatcher, EntityModelSet modelSet) {
        super(dispatcher, modelSet);
    }

    @Override
    public void render(IngredientTankBlockEntity tank, float partialTick, PoseStack poseStack, MultiBufferSource buffers,
                       int packedLight, int packedOverlay) {
        poseStack.pushPose();
        poseStack.translate(0.5, 0, 0.5);
        poseStack.mulPose(Axis.YP.rotationDegrees(180.0F - tank.getBlockState().getValue(IngredientTankBlock.FACING).toYRot()));
        MHBedrockModels.render(MHBedrockModels.Variant.INGREDIENT_TANK, poseStack, buffers, packedLight, packedOverlay);
        FluidVolumeRenderer.render(tank.getFluid(), VOLUME, poseStack, buffers, packedLight, packedOverlay);
        poseStack.popPose();
    }

    @Override
    public void renderByItem(ItemStack stack, ItemDisplayContext context, PoseStack poseStack, MultiBufferSource buffers,
                             int packedLight, int packedOverlay) {
        poseStack.pushPose();
        poseStack.translate(0.5, 0.5, 0.5);
        MHBedrockModels.render(MHBedrockModels.Variant.INGREDIENT_TANK, poseStack, buffers, packedLight, packedOverlay);
        FluidUtil.getFluidHandler(stack).ifPresent(tank ->
                FluidVolumeRenderer.render(tank.getFluidInTank(0), VOLUME, poseStack, buffers, packedLight, packedOverlay));
        poseStack.popPose();
    }
}
