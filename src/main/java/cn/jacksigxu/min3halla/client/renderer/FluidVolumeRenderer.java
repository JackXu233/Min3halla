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
        if (fluid.isEmpty()) {
            return;
        }

        IClientFluidTypeExtensions appearance = IClientFluidTypeExtensions.of(fluid.getFluid());
        ResourceLocation texture = appearance.getStillTexture(fluid);
        if (texture == null) {
            return;
        }
        int light = LightTexture.pack(Math.max(LightTexture.block(packedLight), fluid.getFluid().getFluidType().getLightLevel(fluid)),
                LightTexture.sky(packedLight));
        render(texture, appearance.getTintColor(fluid), fluid.getAmount(), volume, poseStack, buffers, light, packedOverlay);
    }

    public static void render(ResourceLocation texture, int tint, int amount, Volume volume, PoseStack poseStack,
                              MultiBufferSource buffers, int packedLight, int packedOverlay) {
        if (amount <= 0) {
            return;
        }
        TextureAtlasSprite sprite = Minecraft.getInstance().getTextureAtlas(InventoryMenu.BLOCK_ATLAS).apply(texture);
        var vertices = new LiquidVertices(poseStack.last(), sprite.wrap(buffers.getBuffer(RENDER_TYPE)), tint, packedLight, packedOverlay);
        renderVolume(vertices, volume, amount);
    }

    private static void renderVolume(LiquidVertices vertices, Volume volume, int amount) {
        float ratio = Mth.clamp(amount / (float) volume.capacity(), 0.0F, 1.0F);
        float top = Mth.lerp(ratio, volume.bottom(), volume.full());
        float min = -volume.halfWidth();
        float max = volume.halfWidth();
        float width = max - min;

        vertices.vertex(Direction.UP, min, top, max, 0, width);
        vertices.vertex(Direction.UP, max, top, max, width, width);
        vertices.vertex(Direction.UP, max, top, min, width, 0);
        vertices.vertex(Direction.UP, min, top, min, 0, 0);

        vertices.side(Direction.NORTH, min, min, max, min, volume, top);
        vertices.side(Direction.EAST, max, min, max, max, volume, top);
        vertices.side(Direction.SOUTH, max, max, min, max, volume, top);
        vertices.side(Direction.WEST, min, max, min, min, volume, top);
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
