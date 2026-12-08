package cn.jacksigxu.min3halla.compat.jade;

import cn.jacksigxu.min3halla.MHMod;
import cn.jacksigxu.min3halla.block.entity.ShakerBlockEntity;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.Vec2;
import net.minecraftforge.common.capabilities.ForgeCapabilities;
import net.minecraftforge.fluids.FluidStack;
import snownee.jade.api.*;
import snownee.jade.api.config.IPluginConfig;
import snownee.jade.api.fluid.JadeFluidObject;
import snownee.jade.api.ui.BoxStyle;
import snownee.jade.api.ui.Element;
import snownee.jade.api.ui.IElement;
import snownee.jade.api.ui.IElementHelper;

import java.util.ArrayList;
import java.util.List;

enum ShakerFluids implements IServerDataProvider<BlockAccessor>, IBlockComponentProvider {
    INSTANCE;

    private static final ResourceLocation UID = MHMod.loc("shaker_fluids");
    private static final String FLUIDS_TAG = "ShakerFluids";
    private static final String ADDITIONS_TAG = "ShakerAdditions";
    private static final String ICE_TAG = "HasIce";
    private static final String AGED_TAG = "Aged";
    private static final String DYE_TAG = "Dye";
    private static final String EXTRA_TAG = "Extra";

    @Override
    public void appendServerData(CompoundTag data, BlockAccessor accessor) {
        if (accessor.getBlockEntity() instanceof ShakerBlockEntity shaker) {
            shaker.getCapability(ForgeCapabilities.FLUID_HANDLER).ifPresent(handler -> {
                ListTag fluids = new ListTag();
                for (int tank = 0; tank < handler.getTanks(); tank++) {
                    FluidStack fluid = handler.getFluidInTank(tank);
                    if (!fluid.isEmpty()) {
                        fluids.add(fluid.writeToNBT(new CompoundTag()));
                    }
                }
                data.put(FLUIDS_TAG, fluids);
            });
            CompoundTag additions = new CompoundTag();
            additions.putBoolean(ICE_TAG, shaker.hasIce());
            additions.putBoolean(AGED_TAG, shaker.isAged());
            additions.put(DYE_TAG, shaker.getDye().save(new CompoundTag()));
            additions.put(EXTRA_TAG, shaker.getExtraIngredient().save(new CompoundTag()));
            data.put(ADDITIONS_TAG, additions);
        }
    }

    @Override
    public void appendTooltip(ITooltip tooltip, BlockAccessor accessor, IPluginConfig config) {
        CompoundTag data = accessor.getServerData();
        if (!data.contains(FLUIDS_TAG, Tag.TAG_LIST)) {
            return;
        }
        tooltip.remove(Identifiers.UNIVERSAL_FLUID_STORAGE);
        IElementHelper elements = tooltip.getElementHelper();
        ListTag fluids = data.getList(FLUIDS_TAG, Tag.TAG_COMPOUND);
        List<FluidSegment> segments = new ArrayList<>(fluids.size());
        int total = 0;
        for (int index = 0; index < fluids.size(); index++) {
            FluidStack fluid = FluidStack.loadFluidStackFromNBT(fluids.getCompound(index));
            if (!fluid.isEmpty()) {
                total += fluid.getAmount();
                var jadeFluid = JadeFluidObject.of(fluid.getFluid(), fluid.getAmount(), fluid.getTag());
                segments.add(new FluidSegment(elements.fluid(jadeFluid), fluid.getAmount()));
                tooltip.add(Component.translatable("des.min3halla.shaker.fluid", fluid.getDisplayName(), fluid.getAmount()));
            }
        }
        int capacity = ShakerBlockEntity.FLUID_CAPACITY;
        var label = Component.translatable("des.min3halla.shaker.fluid_total", total, capacity);
        var style = elements.progressStyle().overlay(new FluidSegments(segments, total));
        tooltip.add(elements.progress((float) total / capacity, label, style, BoxStyle.DEFAULT, true));

        if (data.contains(ADDITIONS_TAG, Tag.TAG_COMPOUND)) {
            CompoundTag additions = data.getCompound(ADDITIONS_TAG);
            if (additions.getBoolean(ICE_TAG)) {
                tooltip.add(Component.translatable("des.min3halla.shaker.ice"));
            }
            if (additions.getBoolean(AGED_TAG)) {
                tooltip.add(Component.translatable("des.min3halla.shaker.aged"));
            }
            tooltip.add(Component.translatable("des.min3halla.shaker.dye", ingredientName(additions, DYE_TAG)));
            tooltip.add(Component.translatable("des.min3halla.shaker.extra", ingredientName(additions, EXTRA_TAG)));
        }
    }

    private static Component ingredientName(CompoundTag additions, String slot) {
        ItemStack stack = ItemStack.of(additions.getCompound(slot));
        return stack.isEmpty() ? Component.translatable("des.min3halla.shaker.empty_slot") : stack.getHoverName();
    }

    @Override
    public ResourceLocation getUid() {
        return UID;
    }

    @Override
    public int getDefaultPriority() {
        // Jade's generic fluid provider runs at 1000.
        return 1001;
    }

    private record FluidSegment(IElement texture, int amount) {}

    private static class FluidSegments extends Element {
        private final List<FluidSegment> segments;
        private final int total;

        private FluidSegments(List<FluidSegment> segments, int total) {
            this.segments = segments;
            this.total = total;
        }

        @Override
        public Vec2 getSize() {
            return Vec2.ZERO;
        }

        @Override
        public void render(GuiGraphics graphics, float x, float y, float width, float height) {
            // Jade passes the width that is already filled, so split it by each fluid's share of the total.
            int drawn = 0;
            float left = x;
            for (FluidSegment segment : segments) {
                drawn += segment.amount();
                float right = x + width * drawn / total;
                float segmentWidth = right - left;
                segment.texture().size(new Vec2(segmentWidth, height)).render(graphics, left, y, segmentWidth, height);
                left = right;
            }
        }
    }
}
