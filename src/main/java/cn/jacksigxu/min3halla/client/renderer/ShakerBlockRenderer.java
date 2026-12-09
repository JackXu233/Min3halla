package cn.jacksigxu.min3halla.client.renderer;

import cn.jacksigxu.min3halla.block.ShakerBlock;
import cn.jacksigxu.min3halla.block.entity.ShakerBlockEntity;
import cn.jacksigxu.min3halla.init.MHFluid;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.ParticleStatus;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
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
    private static final float INGREDIENT_RADIUS = 1.10F / 16;
    private static final float INGREDIENT_SCALE = 1.35F / 16;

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
            Level level = shaker.getLevel();
            float time = level == null ? 0 : level.getGameTime() % 2400 + partialTick;
            float surface = renderContents(shaker.getVisualContents(), time, poseStack, buffers, packedLight, packedOverlay);
            // Positive model X is the viewer's left when facing the front. Stagger the items away from the ice.
            float angle = shaker.getIngredientSwapAngle(partialTick) - 0.3F;
            renderIngredient(shaker.getDye(), angle, surface, time, level, poseStack, buffers, packedLight, packedOverlay);
            renderIngredient(shaker.getExtraIngredient(), angle + Mth.PI, surface, time, level, poseStack, buffers,
                    packedLight, packedOverlay);
        }
        poseStack.popPose();
    }

    static float renderContents(ShakerBlockEntity.VisualContents contents, float time, PoseStack poseStack,
                                MultiBufferSource buffers, int light, int overlay) {
        int total = 0;
        int red = 0;
        int green = 0;
        int blue = 0;
        for (int tank = 0; tank < contents.tankCount(); tank++) {
            int amount = contents.fluidAmounts()[tank];
            if (amount > 0) {
                int color = INGREDIENT_COLORS.getOrDefault(ForgeRegistries.FLUIDS.getKey(contents.getFluid(tank)), 0xFFFFFF);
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
        float surface = liquidSurface(total);
        if (contents.hasIce()) {
            renderIceCube(poseStack, buffers, light, overlay, -0.90F, -0.46F, 1.16F, 23, surface, time, 0);
            renderIceCube(poseStack, buffers, light, overlay, 0.86F, 0.58F, 0.98F, -31, surface, time, 2.4F);
        }
        return surface;
    }

    private static float liquidSurface(int amount) {
        return Mth.lerp(Mth.clamp((float) amount / VOLUME.capacity(), 0, 1), VOLUME.bottom(), VOLUME.full());
    }

    private static void renderIngredient(ItemStack stack, float angle, float surface, float time, Level level,
                                         PoseStack poseStack, MultiBufferSource buffers, int light, int overlay) {
        if (stack.isEmpty()) {
            return;
        }

        float bob = Mth.sin(time * Mth.TWO_PI / 48 + angle) * 0.14F;
        poseStack.pushPose();
        poseStack.translate(Mth.cos(angle) * INGREDIENT_RADIUS, surface + (0.55F + bob) / 16,
                Mth.sin(angle) * INGREDIENT_RADIUS);
        poseStack.mulPose(Axis.XP.rotationDegrees(70));
        poseStack.scale(INGREDIENT_SCALE, INGREDIENT_SCALE, INGREDIENT_SCALE);
        Minecraft.getInstance().getItemRenderer().renderStatic(stack, ItemDisplayContext.FIXED, light, overlay,
                poseStack, buffers, level, 0);
        poseStack.popPose();
    }

    private static void renderIceCube(PoseStack poseStack, MultiBufferSource buffers, int light, int overlay,
                                      float x, float z, float size, float rotation, float surface, float time, float phase) {
        float bob = Mth.sin(time * Mth.TWO_PI / 48 + phase) * 0.15F / 16;
        float center = Math.max(surface + bob, VOLUME.bottom() + size * 0.5F / 16);
        poseStack.pushPose();
        poseStack.translate(x / 16, center, z / 16);
        poseStack.mulPose(Axis.YP.rotationDegrees(rotation));
        poseStack.scale(size / 16, size / 16, size / 16);
        poseStack.translate(-0.5, -0.5, -0.5);
        Minecraft.getInstance().getBlockRenderer()
                .renderSingleBlock(Blocks.ICE.defaultBlockState(), poseStack, buffers, light, overlay);
        poseStack.popPose();
    }

    public static void addAgingBubble(BlockPos pos, RandomSource random, int amount) {
        Minecraft client = Minecraft.getInstance();
        ParticleStatus status = client.options.particles().get();
        if (status == ParticleStatus.MINIMAL || (status == ParticleStatus.DECREASED && random.nextInt(3) == 0)) {
            return;
        }
        double x = pos.getX() + 0.5 + (random.nextFloat() - 0.5F) * 0.12F;
        double y = pos.getY() + liquidSurface(amount) + 0.02;
        double z = pos.getZ() + 0.5 + (random.nextFloat() - 0.5F) * 0.12F;
        if (client.gameRenderer.getMainCamera().getPosition().distanceToSqr(x, y, z) <= 32 * 32) {
            var bubble = client.particleEngine.createParticle(ParticleTypes.BUBBLE_POP, x, y, z, 0, 0.023, 0);
            if (bubble != null) {
                bubble.scale(0.45F);
            }
        }
    }
}
