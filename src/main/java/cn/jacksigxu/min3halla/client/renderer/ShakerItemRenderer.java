package cn.jacksigxu.min3halla.client.renderer;

import cn.jacksigxu.min3halla.item.ShakerItem;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.BlockEntityWithoutLevelRenderer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;

public class ShakerItemRenderer extends BlockEntityWithoutLevelRenderer {
    public ShakerItemRenderer() {
        super(Minecraft.getInstance().getBlockEntityRenderDispatcher(), Minecraft.getInstance().getEntityModels());
    }

    @Override
    public void renderByItem(ItemStack stack, ItemDisplayContext context, PoseStack poseStack, MultiBufferSource buffers,
                             int packedLight, int packedOverlay) {
        boolean held = switch (context) {
            case FIRST_PERSON_LEFT_HAND, FIRST_PERSON_RIGHT_HAND, THIRD_PERSON_LEFT_HAND, THIRD_PERSON_RIGHT_HAND -> true;
            default -> false;
        };
        MHBedrockModels.Variant variant = held && ShakerItem.isOpen(stack)
                ? MHBedrockModels.Variant.OPEN_HAND : MHBedrockModels.Variant.CLOSED;
        poseStack.pushPose();
        poseStack.translate(0.5, 0.5, 0.5);
        MHBedrockModels.render(variant, poseStack, buffers, packedLight, packedOverlay);
        poseStack.popPose();
    }
}
