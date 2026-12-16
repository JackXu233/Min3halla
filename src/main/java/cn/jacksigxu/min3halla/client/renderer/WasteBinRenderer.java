package cn.jacksigxu.min3halla.client.renderer;

import cn.jacksigxu.min3halla.block.WasteBinBlock;
import cn.jacksigxu.min3halla.block.entity.WasteBinBlockEntity;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.BlockEntityWithoutLevelRenderer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;

public class WasteBinRenderer extends BlockEntityWithoutLevelRenderer implements BlockEntityRenderer<WasteBinBlockEntity> {
    private static final ResourceLocation WASTE_TEXTURE = new ResourceLocation("minecraft", "block/water_still");
    private static final int WASTE_TINT = 0xFF687C3A;
    private static final FluidVolumeRenderer.Volume WASTE_VOLUME = new FluidVolumeRenderer.Volume(
            WasteBinBlockEntity.CAPACITY, 5.99F / 16, 2.02F / 16, 13.95F / 16);

    public WasteBinRenderer() {
        super(Minecraft.getInstance().getBlockEntityRenderDispatcher(), Minecraft.getInstance().getEntityModels());
    }

    @Override
    public void render(WasteBinBlockEntity bin, float partialTick, PoseStack poseStack, MultiBufferSource buffers,
                       int packedLight, int packedOverlay) {
        renderModel(poseStack, buffers, packedLight, packedOverlay, bin.isOpen(), bin.getWasteAmount());
    }

    @Override
    public void renderByItem(ItemStack stack, ItemDisplayContext context, PoseStack poseStack, MultiBufferSource buffers,
                             int packedLight, int packedOverlay) {
        var state = stack.getTagElement(BlockItem.BLOCK_STATE_TAG);
        boolean open = state == null || WasteBinBlock.OPEN.getValue(state.getString(WasteBinBlock.OPEN.getName())).orElse(true);
        renderModel(poseStack, buffers, packedLight, packedOverlay, open, 0);
    }

    private static void renderModel(PoseStack poseStack, MultiBufferSource buffers, int light, int overlay,
                                    boolean open, int wasteAmount) {
        poseStack.pushPose();
        poseStack.translate(0.5, 0, 0.5);
        MHBedrockModels.renderWasteBin(open, poseStack, buffers, light, overlay);
        if (open) {
            FluidVolumeRenderer.render(WASTE_TEXTURE, WASTE_TINT, wasteAmount, WASTE_VOLUME, poseStack, buffers, light, overlay);
        }
        poseStack.popPose();
    }
}
