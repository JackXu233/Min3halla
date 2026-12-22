package cn.jacksigxu.min3halla.gui.screen;

import cn.jacksigxu.min3halla.MHMod;
import cn.jacksigxu.min3halla.gui.menu.AutoShakingMachineMenu;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.AbstractButton;
import net.minecraft.client.gui.narration.NarrationElementOutput;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.player.Inventory;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

@OnlyIn(Dist.CLIENT)
public class AutoShakingMachineScreen extends AbstractContainerScreen<AutoShakingMachineMenu> {

    private static final ResourceLocation TEXTURE = MHMod.loc("textures/gui/auto_shaking_machine.png");

    private static final int ARROW_X = 73;
    private static final int ARROW_Y = 33;
    private static final int ARROW_WIDTH = 22;
    private static final int ARROW_HEIGHT = 15;

    private static final int EJECT_X = 43;
    private static final int EJECT_Y = 17;
    private static final int MODE_X = 43;
    private static final int MODE_Y = 56;
    private static final int BUTTON_SIZE = 10;

    private EjectButton ejectButton;
    private ModeButton modeButton;

    public AutoShakingMachineScreen(AutoShakingMachineMenu pMenu, Inventory pPlayerInventory, Component pTitle) {
        super(pMenu, pPlayerInventory, pTitle);
        imageWidth = 176;
        imageHeight = 165;
    }

    @Override
    protected void init() {
        super.init();
        this.titleLabelX = 8;
        this.titleLabelY = 6;
        this.inventoryLabelX = 8;
        this.inventoryLabelY = 72;

        int i = (this.width - this.imageWidth) / 2;
        int j = (this.height - this.imageHeight) / 2;
        this.ejectButton = new EjectButton(i + EJECT_X, j + EJECT_Y);
        this.addRenderableWidget(this.ejectButton);
        this.modeButton = new ModeButton(i + MODE_X, j + MODE_Y);
        this.addRenderableWidget(this.modeButton);
    }

    @Override
    protected void renderBg(GuiGraphics pGuiGraphics, float pPartialTick, int pMouseX, int pMouseY) {
        pGuiGraphics.blit(TEXTURE, leftPos, topPos, 0, 0, imageWidth, imageHeight);

        int progress = Mth.clamp(menu.getProgress(), 0, menu.getMaxProgress());
        int arrowFill = progress * ARROW_WIDTH / Math.max(1, menu.getMaxProgress());
        if (arrowFill > 0) {
            pGuiGraphics.blit(TEXTURE, leftPos + ARROW_X, topPos + ARROW_Y, 177, 0, arrowFill, ARROW_HEIGHT);
        }
    }

    @Override
    public void render(GuiGraphics pGuiGraphics, int pMouseX, int pMouseY, float pPartialTick) {
        this.renderBackground(pGuiGraphics);
        super.render(pGuiGraphics, pMouseX, pMouseY, pPartialTick);
        this.renderTooltip(pGuiGraphics, pMouseX, pMouseY);
        if (this.ejectButton != null && this.ejectButton.visible && this.ejectButton.isHovered()) {
            Component tooltip = Component.translatable(this.menu.isEjectEnabled()
                    ? "des.min3halla.auto_shaking_machine.eject_enabled"
                    : "des.min3halla.auto_shaking_machine.eject_disabled");
            pGuiGraphics.renderTooltip(this.font, tooltip, pMouseX, pMouseY);
        }
        if (this.modeButton != null && this.modeButton.visible && this.modeButton.isHovered()) {
            Component tooltip = Component.translatable(this.menu.isBlendMode()
                    ? "des.min3halla.auto_shaking_machine.blend"
                    : "des.min3halla.auto_shaking_machine.mix");
            pGuiGraphics.renderTooltip(this.font, tooltip, pMouseX, pMouseY);
        }
    }

    @OnlyIn(Dist.CLIENT)
    class EjectButton extends AbstractButton {

        public EjectButton(int pX, int pY) {
            super(pX, pY, BUTTON_SIZE, BUTTON_SIZE, Component.empty());
        }

        @Override
        protected void renderWidget(GuiGraphics pGuiGraphics, int pMouseX, int pMouseY, float pPartialTick) {
            boolean eject = AutoShakingMachineScreen.this.menu.isEjectEnabled();
            pGuiGraphics.fill(this.getX() + 1, this.getY() + 1, this.getX() + 9, this.getY() + 9, 0xFF1F1A2D);
            pGuiGraphics.blit(TEXTURE, this.getX() + 1, this.getY() + 1,
                    eject ? 186 : 44, eject ? 17 : 18, 8, 8);
            if (this.isHovered()) {
                pGuiGraphics.blit(TEXTURE, this.getX(), this.getY(), 177, 28, 10, 10);
            }
        }

        @Override
        public void onPress() {
            if (AutoShakingMachineScreen.this.minecraft != null
                    && AutoShakingMachineScreen.this.minecraft.gameMode != null) {
                AutoShakingMachineScreen.this.minecraft.gameMode.handleInventoryButtonClick(
                        AutoShakingMachineScreen.this.menu.containerId, AutoShakingMachineMenu.BUTTON_EJECT);
            }
        }

        @Override
        protected void updateWidgetNarration(NarrationElementOutput pNarrationElementOutput) {

        }
    }

    @OnlyIn(Dist.CLIENT)
    class ModeButton extends AbstractButton {

        public ModeButton(int pX, int pY) {
            super(pX, pY, BUTTON_SIZE, BUTTON_SIZE, Component.empty());
        }

        @Override
        protected void renderWidget(GuiGraphics pGuiGraphics, int pMouseX, int pMouseY, float pPartialTick) {
            boolean blend = AutoShakingMachineScreen.this.menu.isBlendMode();
            pGuiGraphics.fill(this.getX() + 1, this.getY() + 1, this.getX() + 9, this.getY() + 9, 0xFF1F1A2D);
            pGuiGraphics.blit(TEXTURE, this.getX() + 1, this.getY() + 1,
                    blend ? 177 : 44, blend ? 17 : 57, 8, 8);
            if (this.isHovered()) {
                pGuiGraphics.blit(TEXTURE, this.getX(), this.getY(), 177, 28, 10, 10);
            }
        }

        @Override
        public void onPress() {
            if (AutoShakingMachineScreen.this.minecraft != null
                    && AutoShakingMachineScreen.this.minecraft.gameMode != null) {
                AutoShakingMachineScreen.this.minecraft.gameMode.handleInventoryButtonClick(
                        AutoShakingMachineScreen.this.menu.containerId, AutoShakingMachineMenu.BUTTON_MODE);
            }
        }

        @Override
        protected void updateWidgetNarration(NarrationElementOutput pNarrationElementOutput) {

        }
    }
}
