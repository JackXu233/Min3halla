package cn.jacksigxu.min3halla.client.renderer;

import cn.jacksigxu.min3halla.MHMod;
import cn.jacksigxu.min3halla.client.resource.BedrockItemResources;
import cn.jacksigxu.min3halla.item.IceShovelItem;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.BlockEntityWithoutLevelRenderer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;

public class IceShovelItemRenderer extends BlockEntityWithoutLevelRenderer {
    private static final ResourceLocation FILLED_MODEL = MHMod.loc("ice_shovel");
    private static final ResourceLocation EMPTY_MODEL = MHMod.loc("ice_shovel_empty");

    public IceShovelItemRenderer() {
        super(Minecraft.getInstance().getBlockEntityRenderDispatcher(), Minecraft.getInstance().getEntityModels());
    }

    @Override
    public void renderByItem(ItemStack stack, ItemDisplayContext context, PoseStack poseStack, MultiBufferSource buffers,
                             int packedLight, int packedOverlay) {
        poseStack.pushPose();
        poseStack.translate(0.5, 0.5, 0.5);
        BedrockItemResources.INSTANCE.render(IceShovelItem.isFilled(stack) ? FILLED_MODEL : EMPTY_MODEL,
                poseStack, buffers, packedLight, packedOverlay);
        poseStack.popPose();
    }
}
