package cn.jacksigxu.min3halla.gui.screen;

import cn.jacksigxu.min3halla.MHMod;
import cn.jacksigxu.min3halla.block.entity.BTCFillingMachineBlockEntity;
import cn.jacksigxu.min3halla.gui.menu.BTCFillingMachineMenu;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.BufferBuilder;
import com.mojang.blaze3d.vertex.BufferUploader;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.Tesselator;
import com.mojang.blaze3d.vertex.VertexFormat;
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
import net.minecraftforge.client.extensions.common.IClientFluidTypeExtensions;
import net.minecraftforge.fluids.FluidStack;

import java.util.List;
import java.util.Optional;

public class BTCFillingMachineScreen extends AbstractContainerScreen<BTCFillingMachineMenu> {

    private static final ResourceLocation TEXTURE = MHMod.loc("textures/gui/btc_filling_machine.png");

    private static final int TANK_X = 51;
    private static final int TANK_Y = 18;
    private static final int TANK_WIDTH = 16;
    private static final int TANK_HEIGHT = 47;

    private static final int ARROW_X = 82;
    private static final int ARROW_Y = 33;
    private static final int ARROW_WIDTH = 22;
    private static final int ARROW_HEIGHT = 15;

    public BTCFillingMachineScreen(BTCFillingMachineMenu pMenu, Inventory pPlayerInventory, Component pTitle) {
        super(pMenu, pPlayerInventory, pTitle);
        imageWidth = 176;
        imageHeight = 165;
    }

    @Override
    protected void renderBg(GuiGraphics pGuiGraphics, float pPartialTick, int pMouseX, int pMouseY) {
        pGuiGraphics.blit(TEXTURE, leftPos, topPos, 0, 0, imageWidth, imageHeight);

        int progress = Mth.clamp(menu.getProgress(), 0, menu.getMaxProgress());
        int arrowFill = progress * ARROW_WIDTH / Math.max(1, menu.getMaxProgress());
        if (arrowFill > 0) {
            pGuiGraphics.blit(TEXTURE, leftPos + ARROW_X, topPos + ARROW_Y, 177, 0, arrowFill, ARROW_HEIGHT);
        }

        renderTank(pGuiGraphics, menu.blockEntity.inputTank.getFluid());
    }

    private void renderTank(GuiGraphics graphics, FluidStack fluid) {
        renderFluid(graphics, fluid, BTCFillingMachineBlockEntity.TANK_CAPACITY,
                leftPos + TANK_X, topPos + TANK_Y);
    }

    @Override
    protected void renderTooltip(GuiGraphics pGuiGraphics, int pX, int pY) {
        super.renderTooltip(pGuiGraphics, pX, pY);

        if (!isHovering(TANK_X - 1, TANK_Y - 1, TANK_WIDTH + 2, TANK_HEIGHT + 2, pX, pY)) {
            return;
        }

        FluidStack fluid = menu.blockEntity.inputTank.getFluid();
        if (fluid.isEmpty()) {
            pGuiGraphics.renderTooltip(this.font,
                    List.of(Component.translatable("des.min3halla.ferment.empty")),
                    Optional.empty(), pX, pY);
            return;
        }

        pGuiGraphics.renderTooltip(this.font,
                List.of(
                        fluid.getDisplayName(),
                        Component.literal(fluid.getAmount() + " / " + BTCFillingMachineBlockEntity.TANK_CAPACITY + " mB")
                                .withStyle(ChatFormatting.GRAY)),
                Optional.empty(), pX, pY);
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
    public void render(GuiGraphics pGuiGraphics, int pMouseX, int pMouseY, float pPartialTick) {
        this.renderBackground(pGuiGraphics);
        super.render(pGuiGraphics, pMouseX, pMouseY, pPartialTick);
        this.renderTooltip(pGuiGraphics, pMouseX, pMouseY);
    }

    @Override
    protected void init() {
        super.init();
        this.titleLabelX = 8;
        this.titleLabelY = 4;
        this.inventoryLabelX = 8;
        this.inventoryLabelY = 72;
    }
}
