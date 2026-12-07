package cn.jacksigxu.min3halla.client.renderer;

import cn.jacksigxu.min3halla.block.entity.WasteBinBlockEntity;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.BlockEntityWithoutLevelRenderer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;

public class WasteBinRenderer extends BlockEntityWithoutLevelRenderer implements BlockEntityRenderer<WasteBinBlockEntity> {
    private static final ResourceLocation WASTE_TEXTURE = new ResourceLocation("minecraft", "block/water_still");
    private static final int WASTE_TINT = 0xFF687C3A;
    // The 10 px interior runs from the base at Y=1 to the underside of the rim at Y=15.
    private static final FluidVolumeRenderer.Volume WASTE_VOLUME = new FluidVolumeRenderer.Volume(
            WasteBinBlockEntity.CAPACITY, 4.99F / 16, 1.02F / 16, 14.95F / 16);

    public WasteBinRenderer() {
        super(Minecraft.getInstance().getBlockEntityRenderDispatcher(), Minecraft.getInstance().getEntityModels());
    }

    @Override
    public void render(WasteBinBlockEntity bin, float partialTick, PoseStack poseStack, MultiBufferSource buffers,
                       int packedLight, int packedOverlay) {
        renderModel(poseStack, buffers, packedLight, packedOverlay, 0, bin.getWasteAmount());
    }

    @Override
    public void renderByItem(ItemStack stack, ItemDisplayContext context, PoseStack poseStack, MultiBufferSource buffers,
                             int packedLight, int packedOverlay) {
        renderModel(poseStack, buffers, packedLight, packedOverlay, 0.5, 0);
    }

    private static void renderModel(PoseStack poseStack, MultiBufferSource buffers, int light, int overlay, double y,
                                    int wasteAmount) {
        poseStack.pushPose();
        poseStack.translate(0.5, y, 0.5);
        MHBedrockModels.render(MHBedrockModels.Variant.WASTE_BIN, poseStack, buffers, light, overlay);
        FluidVolumeRenderer.render(WASTE_TEXTURE, WASTE_TINT, wasteAmount, WASTE_VOLUME, poseStack, buffers, light, overlay);
        poseStack.popPose();
    }
}
