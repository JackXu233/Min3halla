package cn.jacksigxu.min3halla.client.renderer;

import cn.jacksigxu.min3halla.block.ShakerBlock;
import cn.jacksigxu.min3halla.block.entity.ShakerBlockEntity;
import cn.jacksigxu.min3halla.init.MHFluid;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.ChatFormatting;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraftforge.common.capabilities.ForgeCapabilities;
import net.minecraftforge.fluids.FluidStack;
import net.minecraftforge.fluids.capability.IFluidHandler;
import net.minecraftforge.registries.ForgeRegistries;

import java.util.Map;

public class ShakerBlockRenderer implements BlockEntityRenderer<ShakerBlockEntity> {
    private static final ResourceLocation MIXTURE_TEXTURE = new ResourceLocation("minecraft", "block/water_still");
    private static final Map<ResourceLocation, Integer> INGREDIENT_COLORS = Map.of(
            MHFluid.ADELHYDE_FLUID.getId(), ChatFormatting.RED.getColor(),
            MHFluid.BRONSON_EXTRACT_FLUID.getId(), ChatFormatting.GOLD.getColor(),
            MHFluid.POWDERED_DELTA_FLUID.getId(), ChatFormatting.BLUE.getColor(),
            MHFluid.FLANERGIDE_FLUID.getId(), ChatFormatting.GREEN.getColor(),
            MHFluid.KARMOTRINE_FLUID.getId(), ChatFormatting.AQUA.getColor());
    // The model's 4 px interior runs from Y=6 to Y=12. Inset the liquid from the walls and rim.
    private static final FluidVolumeRenderer.Volume VOLUME = new FluidVolumeRenderer.Volume(
            ShakerBlockEntity.FLUID_CAPACITY, 1.99F / 16, 6.02F / 16, 11.9F / 16);

    @Override
    public void render(ShakerBlockEntity shaker, float partialTick, PoseStack poseStack, MultiBufferSource buffers,
                       int packedLight, int packedOverlay) {
        BlockState state = shaker.getBlockState();
        boolean open = state.getValue(ShakerBlock.OPEN);
        MHBedrockModels.Variant variant = open ? MHBedrockModels.Variant.OPEN_BLOCK : MHBedrockModels.Variant.CLOSED;
        poseStack.pushPose();
        poseStack.translate(0.5, 0, 0.5);
        poseStack.mulPose(Axis.YP.rotationDegrees(180.0F - state.getValue(ShakerBlock.FACING).toYRot()));
        MHBedrockModels.render(variant, poseStack, buffers, packedLight, packedOverlay);
        if (open) {
            shaker.getCapability(ForgeCapabilities.FLUID_HANDLER)
                    .ifPresent(fluids -> renderMixture(fluids, poseStack, buffers, packedLight, packedOverlay));
        }
        poseStack.popPose();
    }

    private static void renderMixture(IFluidHandler fluids, PoseStack poseStack, MultiBufferSource buffers, int light, int overlay) {
        int total = 0;
        int red = 0;
        int green = 0;
        int blue = 0;
        for (int tank = 0; tank < fluids.getTanks(); tank++) {
            FluidStack fluid = fluids.getFluidInTank(tank);
            if (!fluid.isEmpty()) {
                int amount = fluid.getAmount();
                int color = INGREDIENT_COLORS.getOrDefault(ForgeRegistries.FLUIDS.getKey(fluid.getFluid()), 0xFFFFFF);
                total += amount;
                red += ((color >> 16) & 0xFF) * amount;
                green += ((color >> 8) & 0xFF) * amount;
                blue += (color & 0xFF) * amount;
            }
        }
        if (total > 0) {
            int tint = 0xFF000000 | ((red / total) << 16) | ((green / total) << 8) | (blue / total);
            FluidVolumeRenderer.render(MIXTURE_TEXTURE, tint, total, VOLUME, poseStack, buffers, light, overlay);
        }
    }
}
