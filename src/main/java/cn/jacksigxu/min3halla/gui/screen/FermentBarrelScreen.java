package cn.jacksigxu.min3halla.gui.screen;

import cn.jacksigxu.min3halla.MHMod;
import cn.jacksigxu.min3halla.block.entity.FermentBarrelBlockEntity;
import cn.jacksigxu.min3halla.gui.menu.FermentBarrelMenu;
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

    private static final int INPUT_TANK_X = 40;
    private static final int INPUT_TANK_Y = 22;
    private static final int OUTPUT_TANK_X = 116;
    private static final int OUTPUT_TANK_Y = 22;
    private static final int TANK_WIDTH = 16;
    private static final int TANK_HEIGHT = 38;

    private static final int SLOT_TEXTURE_U = 39;
    private static final int SLOT_TEXTURE_V = 32;

    public FermentBarrelScreen(FermentBarrelMenu pMenu, Inventory pPlayerInventory, Component pTitle) {
        super(pMenu, pPlayerInventory, pTitle);
        imageWidth = 176;
        imageHeight = 165;
    }

    @Override
    protected void renderBg(GuiGraphics pGuiGraphics, float pPartialTick, int pMouseX, int pMouseY) {
        int i = (this.width - this.imageWidth) / 2;
        int j = (this.height - this.imageHeight) / 2;

        pGuiGraphics.blit(TEXTURE, i, j, 0, 0, this.imageWidth, this.imageHeight);

        // 追加的槽位框：物品输入、A、B、C、D
        blitSlot(pGuiGraphics, i + 79, j + 12);
        blitSlot(pGuiGraphics, i + 17, j + 22);
        blitSlot(pGuiGraphics, i + 17, j + 44);
        blitSlot(pGuiGraphics, i + 139, j + 22);
        blitSlot(pGuiGraphics, i + 139, j + 44);

        // 进度箭头（位置保持原样）
        float progress = (float) this.menu.getProgress() / FermentBarrelBlockEntity.MAX_PROGRESS;
        pGuiGraphics.blit(TEXTURE, i + 77, j + 33, 177, 0, (int) (progress * 22f), 16);

        FermentBarrelBlockEntity blockEntity = this.menu.blockEntity;
        renderFluid(pGuiGraphics, blockEntity.clientInputFluid, FermentBarrelBlockEntity.TANK_CAPACITY,
                i + INPUT_TANK_X, j + INPUT_TANK_Y);
        renderFluid(pGuiGraphics, blockEntity.clientOutputFluid, FermentBarrelBlockEntity.TANK_CAPACITY,
                i + OUTPUT_TANK_X, j + OUTPUT_TANK_Y);
    }

    private void blitSlot(GuiGraphics pGuiGraphics, int pX, int pY) {
        pGuiGraphics.blit(TEXTURE, pX, pY, SLOT_TEXTURE_U, SLOT_TEXTURE_V, 18, 18);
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

        int i = (this.width - this.imageWidth) / 2;
        int j = (this.height - this.imageHeight) / 2;

        if (isHoveringRegion(pX - i, pY - j, INPUT_TANK_X, INPUT_TANK_Y)) {
            renderFluidTooltip(pGuiGraphics, this.menu.blockEntity.clientInputFluid, pX, pY);
        } else if (isHoveringRegion(pX - i, pY - j, OUTPUT_TANK_X, OUTPUT_TANK_Y)) {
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

    private static boolean isHoveringRegion(int pRelativeX, int pRelativeY, int pX, int pY) {
        return pRelativeX >= pX - 1 && pRelativeX <= pX + TANK_WIDTH
                && pRelativeY >= pY - 1 && pRelativeY <= pY + TANK_HEIGHT;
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
