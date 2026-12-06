package cn.jacksigxu.min3halla.client.renderer;

import cn.jacksigxu.min3halla.block.entity.MeasuringCupBlockEntity;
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

public final class MeasuringCupFluidRenderer {
    private static final RenderType RENDER_TYPE = RenderType.entityTranslucentCull(InventoryMenu.BLOCK_ATLAS);

    private static final float HALF_WIDTH = 3.0F / 16;
    private static final float LOWER_EDGE = -HALF_WIDTH;
    private static final float UPPER_EDGE = HALF_WIDTH;
    private static final float WIDTH = 2 * HALF_WIDTH;
    private static final float BOTTOM = 1.0F / 16;
    private static final float FULL = 10.5F / 16;

    public static void render(FluidStack fluid, PoseStack poseStack, MultiBufferSource buffers, int packedLight, int packedOverlay) {
        if (fluid.isEmpty()) {
            return;
        }

        IClientFluidTypeExtensions appearance = IClientFluidTypeExtensions.of(fluid.getFluid());
        ResourceLocation texture = appearance.getStillTexture(fluid);
        if (texture == null) {
            return;
        }
        TextureAtlasSprite sprite = Minecraft.getInstance().getTextureAtlas(InventoryMenu.BLOCK_ATLAS).apply(texture);
        int light = LightTexture.pack(Math.max(LightTexture.block(packedLight), fluid.getFluid().getFluidType().getLightLevel(fluid)),
                LightTexture.sky(packedLight));
        var vertices = new LiquidVertices(poseStack.last(), sprite.wrap(buffers.getBuffer(RENDER_TYPE)),
                appearance.getTintColor(fluid), light, packedOverlay);
        renderVolume(vertices, fluid.getAmount());
    }

    private static void renderVolume(LiquidVertices vertices, int amount) {
        float ratio = Mth.clamp(amount / (float) MeasuringCupBlockEntity.CAPACITY, 0.0F, 1.0F);
        float top = Mth.lerp(ratio, BOTTOM, FULL);

        vertices.vertex(Direction.UP, LOWER_EDGE, top, UPPER_EDGE, 0, WIDTH);
        vertices.vertex(Direction.UP, UPPER_EDGE, top, UPPER_EDGE, WIDTH, WIDTH);
        vertices.vertex(Direction.UP, UPPER_EDGE, top, LOWER_EDGE, WIDTH, 0);
        vertices.vertex(Direction.UP, LOWER_EDGE, top, LOWER_EDGE, 0, 0);

        vertices.side(Direction.NORTH, LOWER_EDGE, LOWER_EDGE, UPPER_EDGE, LOWER_EDGE, top);
        vertices.side(Direction.EAST, UPPER_EDGE, LOWER_EDGE, UPPER_EDGE, UPPER_EDGE, top);
        vertices.side(Direction.SOUTH, UPPER_EDGE, UPPER_EDGE, LOWER_EDGE, UPPER_EDGE, top);
        vertices.side(Direction.WEST, LOWER_EDGE, UPPER_EDGE, LOWER_EDGE, LOWER_EDGE, top);
    }

    private record LiquidVertices(PoseStack.Pose pose, VertexConsumer consumer, int tint, int light, int overlay) {
        private void side(Direction direction, float x0, float z0, float x1, float z1, float top) {
            // Crop the side texture as the level changes so a small amount does not squash a full sprite.
            float bottomV = FULL - BOTTOM;
            float topV = FULL - top;
            vertex(direction, x0, BOTTOM, z0, 0, bottomV);
            vertex(direction, x0, top, z0, 0, topV);
            vertex(direction, x1, top, z1, WIDTH, topV);
            vertex(direction, x1, BOTTOM, z1, WIDTH, bottomV);
        }

        private void vertex(Direction direction, float x, float y, float z, float u, float v) {
            consumer.vertex(pose.pose(), x, y, z).color(tint).uv(u, v).overlayCoords(overlay).uv2(light)
                    .normal(pose.normal(), direction.getStepX(), direction.getStepY(), direction.getStepZ()).endVertex();
        }
    }
}
