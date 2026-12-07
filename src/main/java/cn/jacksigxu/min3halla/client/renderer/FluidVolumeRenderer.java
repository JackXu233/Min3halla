package cn.jacksigxu.min3halla.client.renderer;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.core.Direction;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.inventory.InventoryMenu;
import net.minecraftforge.client.extensions.common.IClientFluidTypeExtensions;
import net.minecraftforge.fluids.FluidStack;

public final class FluidVolumeRenderer {
    private static final RenderType RENDER_TYPE = RenderType.entityTranslucentCull(InventoryMenu.BLOCK_ATLAS);

    public static void render(FluidStack fluid, Volume volume, PoseStack poseStack, MultiBufferSource buffers, int packedLight, int packedOverlay) {
        LiquidVertices vertices = fluidVertices(fluid, poseStack, buffers, packedLight, packedOverlay);
        if (vertices != null) {
            renderVolume(vertices, volume, fluid.getAmount());
        }
    }

    public static void renderSurface(FluidStack fluid, float halfWidth, float height, PoseStack poseStack,
                                     MultiBufferSource buffers, int packedLight, int packedOverlay) {
        LiquidVertices vertices = fluidVertices(fluid, poseStack, buffers, packedLight, packedOverlay);
        if (vertices != null) {
            renderTop(vertices, halfWidth, height);
        }
    }

    private static LiquidVertices fluidVertices(FluidStack fluid, PoseStack poseStack, MultiBufferSource buffers,
                                               int packedLight, int packedOverlay) {
        if (fluid.isEmpty()) {
            return null;
        }

        IClientFluidTypeExtensions appearance = IClientFluidTypeExtensions.of(fluid.getFluid());
        ResourceLocation texture = appearance.getStillTexture(fluid);
        if (texture == null) {
            return null;
        }
        int light = LightTexture.pack(Math.max(LightTexture.block(packedLight), fluid.getFluid().getFluidType().getLightLevel(fluid)),
                LightTexture.sky(packedLight));
        return liquidVertices(texture, appearance.getTintColor(fluid), poseStack, buffers, light, packedOverlay);
    }

    public static void render(ResourceLocation texture, int tint, int amount, Volume volume, PoseStack poseStack,
                              MultiBufferSource buffers, int packedLight, int packedOverlay) {
        if (amount <= 0) {
            return;
        }
        renderVolume(liquidVertices(texture, tint, poseStack, buffers, packedLight, packedOverlay), volume, amount);
    }

    private static LiquidVertices liquidVertices(ResourceLocation texture, int tint, PoseStack poseStack,
                                                 MultiBufferSource buffers, int packedLight, int packedOverlay) {
        TextureAtlasSprite sprite = Minecraft.getInstance().getTextureAtlas(InventoryMenu.BLOCK_ATLAS).apply(texture);
        return new LiquidVertices(poseStack.last(), sprite.wrap(buffers.getBuffer(RENDER_TYPE)), tint, packedLight, packedOverlay);
    }

    private static void renderVolume(LiquidVertices vertices, Volume volume, int amount) {
        float ratio = Mth.clamp(amount / (float) volume.capacity(), 0.0F, 1.0F);
        float top = Mth.lerp(ratio, volume.bottom(), volume.full());
        float min = -volume.halfWidth();
        float max = volume.halfWidth();
        renderTop(vertices, max, top);

        vertices.side(Direction.NORTH, min, min, max, min, volume, top);
        vertices.side(Direction.EAST, max, min, max, max, volume, top);
        vertices.side(Direction.SOUTH, max, max, min, max, volume, top);
        vertices.side(Direction.WEST, min, max, min, min, volume, top);
    }

    private static void renderTop(LiquidVertices vertices, float halfWidth, float height) {
        float width = 2 * halfWidth;
        vertices.vertex(Direction.UP, -halfWidth, height, halfWidth, 0, width);
        vertices.vertex(Direction.UP, halfWidth, height, halfWidth, width, width);
        vertices.vertex(Direction.UP, halfWidth, height, -halfWidth, width, 0);
        vertices.vertex(Direction.UP, -halfWidth, height, -halfWidth, 0, 0);
    }

    public record Volume(int capacity, float halfWidth, float bottom, float full) {
    }

    private record LiquidVertices(PoseStack.Pose pose, VertexConsumer consumer, int tint, int light, int overlay) {
        private void side(Direction direction, float x0, float z0, float x1, float z1, Volume volume, float top) {
            // Crop the side texture as the level changes so a small amount does not squash a full sprite.
            float bottom = volume.bottom();
            float width = 2 * volume.halfWidth();
            float bottomV = volume.full() - bottom;
            float topV = volume.full() - top;
            vertex(direction, x0, bottom, z0, 0, bottomV);
            vertex(direction, x0, top, z0, 0, topV);
            vertex(direction, x1, top, z1, width, topV);
            vertex(direction, x1, bottom, z1, width, bottomV);
        }

        private void vertex(Direction direction, float x, float y, float z, float u, float v) {
            consumer.vertex(pose.pose(), x, y, z).color(tint).uv(u, v).overlayCoords(overlay).uv2(light)
                    .normal(pose.normal(), direction.getStepX(), direction.getStepY(), direction.getStepZ()).endVertex();
        }
    }
}
