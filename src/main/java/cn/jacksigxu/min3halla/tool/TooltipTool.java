package cn.jacksigxu.min3halla.tool;

import net.minecraft.ChatFormatting;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraftforge.fluids.FluidStack;

import java.util.Collections;
import java.util.List;

public final class TooltipTool {
    private static final int FLUID_BAR_LENGTH = 50;

    public static Component fluidTooltip(FluidStack fluid, int capacity) {
        int amount = fluid.getAmount();
        int filled = capacity > 0 ? (int) (Math.min(amount, capacity) * (long) FLUID_BAR_LENGTH / capacity) : 0;
        return Component.empty()
                .append(Component.literal("[").append(fluid.getDisplayName().copy().withStyle(ChatFormatting.YELLOW))
                        .append("]").withStyle(ChatFormatting.YELLOW))
                .append(" ")
                .append(Component.literal("|".repeat(filled)).withStyle(ChatFormatting.WHITE))
                .append(Component.literal("|".repeat(FLUID_BAR_LENGTH - filled)).withStyle(ChatFormatting.GRAY))
                .append(Component.literal(" (" + amount + "/" + capacity + " mB)").withStyle(ChatFormatting.GRAY));
    }

    public static void appendHiddenTooltip(List<Component> tooltip, Component... components) {
        if (Screen.hasShiftDown()) {
            Collections.addAll(tooltip, components);
        }
    }

    public static void appendHiddenTooltip(List<Component> tooltip, List<Component> components) {
        if (Screen.hasShiftDown()) {
            tooltip.addAll(components);
        }
    }

    public static void appendReversedHiddenTooltip(List<Component> tooltip, Component... components) {
        if (!Screen.hasShiftDown()) {
            Collections.addAll(tooltip, components);
        }
    }
}
