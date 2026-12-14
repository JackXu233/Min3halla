package cn.jacksigxu.min3halla.client;

import cn.jacksigxu.min3halla.MHMod;
import cn.jacksigxu.min3halla.item.ShakerItem;
import com.mojang.blaze3d.systems.RenderSystem;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraftforge.client.gui.overlay.ForgeGui;
import net.minecraftforge.client.gui.overlay.IGuiOverlay;

public final class ShakerMixingOverlay implements IGuiOverlay {
    private static final ResourceLocation MIXING_PROGRESS = MHMod.loc("textures/gui/mixing_progress.png");
    private static final int BAR_HEIGHT = 128;
    private static final int TEXTURE_WIDTH = 32;
    private static final int TEXTURE_HEIGHT = 145;
    private static final int BAR_OFFSET = 84;
    private static final int LABEL_BOTTOM_OFFSET = 72;

    @Override
    public void render(ForgeGui gui, GuiGraphics graphics, float partialTick, int screenWidth, int screenHeight) {
        Minecraft client = Minecraft.getInstance();
        var player = client.player;
        if (client.options.hideGui || player == null || !ShakerMixingClient.isShaking(client)) {
            return;
        }

        int progress = ShakerItem.getShakeProgress(player.getItemInHand(player.getUsedItemHand()));
        int filled = Mth.clamp(progress, 0, ShakerItem.MAX_PROGRESS);
        int center = screenWidth / 2;
        int middle = screenHeight / 2;
        int left = ShakerMixingClient.shakerArm(player) == HumanoidArm.LEFT
                ? center + BAR_OFFSET - TEXTURE_WIDTH : center - BAR_OFFSET;
        int top = middle - BAR_HEIGHT / 2;
        int pointerY = top + progressY(filled);

        RenderSystem.enableBlend();
        graphics.blit(MIXING_PROGRESS, left, top, 0, 0, TEXTURE_WIDTH, BAR_HEIGHT, TEXTURE_WIDTH, TEXTURE_HEIGHT);
        graphics.blit(MIXING_PROGRESS, left + 25, pointerY - 4, 20, 132, 12, 9, TEXTURE_WIDTH, TEXTURE_HEIGHT);
        RenderSystem.disableBlend();

        int boundary = ShakerItem.MIX_PROGRESS + ShakerItem.PERFECT_RANGE;
        String label = filled > boundary ? "hud.min3halla.shaker.blend" : "hud.min3halla.shaker.mix";
        graphics.drawCenteredString(client.font, Component.translatable(label, progress + "%"),
                center, screenHeight - LABEL_BOTTOM_OFFSET, 0xFFFFFF);
    }

    // The track runs from row 119 to 8, with painted marks at rows 74 and 30.
    private static int progressY(int progress) {
        if (progress <= ShakerItem.MIX_PROGRESS) {
            return Math.round(Mth.lerp((float) progress / ShakerItem.MIX_PROGRESS, 119f, 74f));
        }
        if (progress <= ShakerItem.BLEND_PROGRESS) {
            float fraction = (float) (progress - ShakerItem.MIX_PROGRESS) / (ShakerItem.BLEND_PROGRESS - ShakerItem.MIX_PROGRESS);
            return Math.round(Mth.lerp(fraction, 74f, 30f));
        }
        float fraction = (float) (progress - ShakerItem.BLEND_PROGRESS) / (ShakerItem.MAX_PROGRESS - ShakerItem.BLEND_PROGRESS);
        return Math.round(Mth.lerp(fraction, 30f, 8f));
    }
}
