package cn.jacksigxu.min3halla.gui.screen;

import cn.jacksigxu.min3halla.MHMod;
import cn.jacksigxu.min3halla.block.entity.FermentBarrelBlockEntity;
import cn.jacksigxu.min3halla.gui.menu.FermentBarrelMenu;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.*;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.client.renderer.texture.MissingTextureAtlasSprite;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.InventoryMenu;
import net.minecraft.world.level.material.Fluid;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import net.minecraftforge.client.extensions.common.IClientFluidTypeExtensions;
import net.minecraftforge.fluids.FluidStack;

import java.util.List;
import java.util.Optional;

@OnlyIn(Dist.CLIENT)
public class FermentBarrelScreen extends AbstractContainerScreen<FermentBarrelMenu> {

    private static final ResourceLocation TEXTURE = MHMod.loc("textures/gui/ferment_barrel.png");

    private static final int INPUT_TANK_X = 45;
    private static final int OUTPUT_TANK_X = 115;
    private static final int TANK_Y = 18;
    private static final int TANK_WIDTH = 16;
    private static final int TANK_HEIGHT = 47;
    private static final int ARROW_WIDTH = 22;
    private static final int LABEL_COLOR = 0xE3DAF1;

    public FermentBarrelScreen(FermentBarrelMenu pMenu, Inventory pPlayerInventory, Component pTitle) {
        super(pMenu, pPlayerInventory, pTitle);
        imageWidth = 176;
        imageHeight = 165;
    }

    @Override
    protected void renderBg(GuiGraphics pGuiGraphics, float pPartialTick, int pMouseX, int pMouseY) {
        pGuiGraphics.blit(TEXTURE, leftPos, topPos, 0, 0, imageWidth, imageHeight);

        int progress = Mth.clamp(menu.getProgress(), 0, FermentBarrelBlockEntity.PROGRESS_SCALE);
        int arrowFill = progress * ARROW_WIDTH / FermentBarrelBlockEntity.PROGRESS_SCALE;
        if (arrowFill > 0) {
            pGuiGraphics.blit(TEXTURE, leftPos + 77, topPos + 34, 177, 0, arrowFill, 15);
        }

        FermentBarrelBlockEntity blockEntity = menu.blockEntity;
        renderTank(pGuiGraphics, blockEntity.clientInputFluid, INPUT_TANK_X);
        renderTank(pGuiGraphics, blockEntity.clientOutputFluid, OUTPUT_TANK_X);
    }

    private void renderTank(GuiGraphics graphics, FluidStack fluid, int tankX) {
        if (fluid.isEmpty()) {
            return;
        }
        renderFluid(graphics, fluid, FermentBarrelBlockEntity.TANK_CAPACITY, leftPos + tankX, topPos + TANK_Y);
        // Restore the scale marks from the background above the liquid.
        for (int mark = 0; mark < 15; mark++) {
            int y = TANK_Y + 2 + mark * 3;
            int width = mark % 5 == 0 ? 6 : 3;
            graphics.blit(TEXTURE, leftPos + tankX, topPos + y, tankX, y, width, 1);
        }
    }

    private static void renderFluid(GuiGraphics pGuiGraphics, FluidStack pFluid, int pCapacity, int pX, int pY) {
        if (pFluid.isEmpty() || pFluid.getAmount() <= 0) {
            return;
        }

        Fluid fluid = pFluid.getFluid();
        IClientFluidTypeExtensions extensions = IClientFluidTypeExtensions.of(fluid.getFluidType());

        TextureAtlasSprite sprite = Minecraft.getInstance().getTextureAtlas(InventoryMenu.BLOCK_ATLAS)
                .apply(extensions.getStillTexture());
        if (sprite == null) {
            sprite = Minecraft.getInstance().getTextureAtlas(InventoryMenu.BLOCK_ATLAS)
                    .apply(MissingTextureAtlasSprite.getLocation());
        }

        int renderAmount = (int) Math.max(Math.min(TANK_HEIGHT, pFluid.getAmount() * TANK_HEIGHT / (float) pCapacity), 1);
        int posY = pY + TANK_HEIGHT - renderAmount;
        int color = extensions.getTintColor(pFluid);

        pGuiGraphics.pose().pushPose();
        RenderSystem.setShader(GameRenderer::getPositionTexShader);
        RenderSystem.setShaderColor((color >> 16 & 0xFF) / 255F, (color >> 8 & 0xFF) / 255F, (color & 0xFF) / 255F, 1.0F);
        RenderSystem.setShaderTexture(0, InventoryMenu.BLOCK_ATLAS);
        RenderSystem.disableBlend();

        for (int i = 0; i < TANK_WIDTH; i += 16) {
            for (int j = 0; j < renderAmount; j += 16) {
                int w = Math.min(TANK_WIDTH - i, 16);
                int h = Math.min(renderAmount - j, 16);
                int drawX = pX + i;
                int drawY = posY + j;

                float minU = sprite.getU0();
                float minV = sprite.getV0();
                float maxU = sprite.getU1();
                float maxV = sprite.getV1();

                var matrix = pGuiGraphics.pose().last().pose();
                BufferBuilder builder = Tesselator.getInstance().getBuilder();
                builder.begin(VertexFormat.Mode.QUADS, DefaultVertexFormat.POSITION_TEX);
                builder.vertex(matrix, drawX, drawY + h, 0).uv(minU, minV + (maxV - minV) * (float) h / 16F).endVertex();
                builder.vertex(matrix, drawX + w, drawY + h, 0).uv(minU + (maxU - minU) * (float) w / 16F, minV + (maxV - minV) * h / 16F).endVertex();
                builder.vertex(matrix, drawX + w, drawY, 0).uv(minU + (maxU - minU) * w / 16F, minV).endVertex();
                builder.vertex(matrix, drawX, drawY, 0).uv(minU, minV).endVertex();
                BufferUploader.drawWithShader(builder.end());
            }
        }

        RenderSystem.setShaderColor(1.0F, 1.0F, 1.0F, 1.0F);
        pGuiGraphics.pose().popPose();
    }

    @Override
    protected void renderTooltip(GuiGraphics pGuiGraphics, int pX, int pY) {
        super.renderTooltip(pGuiGraphics, pX, pY);

        if (isHovering(INPUT_TANK_X, TANK_Y, TANK_WIDTH, TANK_HEIGHT, pX, pY)) {
            renderFluidTooltip(pGuiGraphics, this.menu.blockEntity.clientInputFluid, pX, pY);
        } else if (isHovering(OUTPUT_TANK_X, TANK_Y, TANK_WIDTH, TANK_HEIGHT, pX, pY)) {
            renderFluidTooltip(pGuiGraphics, this.menu.blockEntity.clientOutputFluid, pX, pY);
        }
    }

    private void renderFluidTooltip(GuiGraphics pGuiGraphics, FluidStack pFluid, int pX, int pY) {
        if (pFluid.isEmpty()) {
            pGuiGraphics.renderTooltip(this.font,
                    List.of(Component.translatable("des.min3halla.ferment.empty")),
                    Optional.empty(), pX, pY);
            return;
        }
        pGuiGraphics.renderTooltip(this.font,
                List.of(
                        pFluid.getDisplayName(),
                        Component.literal(pFluid.getAmount() + " / " + FermentBarrelBlockEntity.TANK_CAPACITY + " mB")
                                .withStyle(ChatFormatting.GRAY)),
                Optional.empty(), pX, pY);
    }

    @Override
    public void render(GuiGraphics pGuiGraphics, int pMouseX, int pMouseY, float pPartialTick) {
        this.renderBackground(pGuiGraphics);
        super.render(pGuiGraphics, pMouseX, pMouseY, pPartialTick);
        this.renderTooltip(pGuiGraphics, pMouseX, pMouseY);
    }

    @Override
    protected void renderLabels(GuiGraphics graphics, int mouseX, int mouseY) {
        graphics.drawString(font, title, 8, 3, LABEL_COLOR, false);
        graphics.drawString(font, playerInventoryTitle, 8, 72, LABEL_COLOR, false);
    }
}
