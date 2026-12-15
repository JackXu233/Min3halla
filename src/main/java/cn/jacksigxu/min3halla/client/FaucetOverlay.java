package cn.jacksigxu.min3halla.client;

import cn.jacksigxu.min3halla.MHMod;
import com.mojang.blaze3d.systems.RenderSystem;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.client.gui.overlay.ForgeGui;
import net.minecraftforge.client.gui.overlay.IGuiOverlay;

public final class FaucetOverlay implements IGuiOverlay {
    private static final ResourceLocation BAR = MHMod.loc("textures/gui/faucet_progress.png");
    private static final int[] MARKS = {7, 29, 51, 74, 97, 119};
    private static final int BAR_OFFSET = 84;

    @Override
    public void render(ForgeGui forgeGui, GuiGraphics gui, float partialTick, int screenWidth, int screenHeight) {
        if (Minecraft.getInstance().options.hideGui || !FaucetClient.adjusting()) return;
        int gear = FaucetClient.gear();
        int x = screenWidth / 2 - BAR_OFFSET;
        int y = screenHeight / 2 - 64;
        int mark = MARKS[gear];
        RenderSystem.enableBlend();
        gui.blit(BAR, x, y, 0, 0, 32, 128, 64, 145);
        if (gear > 0) {
            // Each digit extends four pixels below the center of its tick.
            gui.blit(BAR, x, y, 32, 0, 10, mark + 4, 64, 145);
            gui.blit(BAR, x + 14, y, 46, 0, 12, mark, 64, 145);
        }
        gui.blit(BAR, x + 8, y + mark - 4, 8, 131, 24, 8, 64, 145);
        RenderSystem.disableBlend();
    }
}
