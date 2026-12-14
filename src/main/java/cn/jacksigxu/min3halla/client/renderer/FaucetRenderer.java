package cn.jacksigxu.min3halla.client.renderer;

import cn.jacksigxu.min3halla.block.FaucetBlock;
import cn.jacksigxu.min3halla.block.entity.FaucetBlockEntity;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.BlockEntityWithoutLevelRenderer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;

public class FaucetRenderer extends BlockEntityWithoutLevelRenderer implements BlockEntityRenderer<FaucetBlockEntity> {
    public FaucetRenderer() {
        super(Minecraft.getInstance().getBlockEntityRenderDispatcher(), Minecraft.getInstance().getEntityModels());
    }

    @Override
    public void render(FaucetBlockEntity faucet, float partial, PoseStack pose, MultiBufferSource buffers, int light, int overlay) {
        pose.pushPose();
        pose.translate(0.5, 0, 0.5);
        pose.mulPose(Axis.YP.rotationDegrees(180 - faucet.getBlockState().getValue(FaucetBlock.FACING).toYRot()));
        MHBedrockModels.renderFaucet(faucet.gear(), pose, buffers, light, overlay);
        pose.translate(0, 0, -6 / 16.0);
        if (!faucet.container().isEmpty()) {
            pose.pushPose();
            pose.translate(0, 0.2, 0);
            pose.mulPose(Axis.YP.rotationDegrees(180));
            pose.scale(0.45F, 0.45F, 0.45F);
            Minecraft.getInstance().getItemRenderer().renderStatic(faucet.container(), ItemDisplayContext.FIXED,
                    light, overlay, pose, buffers, faucet.getLevel(), 0);
            pose.popPose();
        }
        if (!faucet.stream().isEmpty()) {
            var volume = new FluidVolumeRenderer.Volume(1, 0.012F + 0.006F * faucet.gear(),
                    faucet.container().isEmpty() ? 0 : 0.28F, 10 / 16F);
            FluidVolumeRenderer.render(faucet.stream(), volume, pose, buffers, light, overlay);
        }
        pose.popPose();
    }

    @Override
    public void renderByItem(ItemStack stack, ItemDisplayContext context, PoseStack pose, MultiBufferSource buffers,
                             int light, int overlay) {
        pose.pushPose();
        pose.translate(0.5, 0.5, 0.5);
        MHBedrockModels.renderFaucet(0, pose, buffers, light, overlay);
        pose.popPose();
    }
}
