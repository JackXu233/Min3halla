package cn.jacksigxu.min3halla.compat.jade;

import cn.jacksigxu.min3halla.MHMod;
import cn.jacksigxu.min3halla.block.ShakerBlock;
import cn.jacksigxu.min3halla.block.entity.ShakerBlockEntity;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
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

@WailaPlugin
public class MHJadePlugin implements IWailaPlugin {
    @Override
    public void register(IWailaCommonRegistration registration) {
        registration.registerBlockDataProvider(ShakerFluids.INSTANCE, ShakerBlockEntity.class);
    }

    @Override
    public void registerClient(IWailaClientRegistration registration) {
        registration.registerBlockComponent(ShakerFluids.INSTANCE, ShakerBlock.class);
    }

    private enum ShakerFluids implements IServerDataProvider<BlockAccessor>, IBlockComponentProvider {
        INSTANCE;

        private static final ResourceLocation UID = MHMod.loc("shaker_fluids");
        private static final String FLUIDS_TAG = "ShakerFluids";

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
                    tooltip.add(Component.translatable("tooltip.min3halla.shaker.fluid", fluid.getDisplayName(), fluid.getAmount()));
                }
            }
            int capacity = ShakerBlockEntity.FLUID_CAPACITY;
            var label = Component.translatable("tooltip.min3halla.shaker.fluid_total", total, capacity);
            var style = elements.progressStyle().overlay(new FluidSegments(segments, total));
            tooltip.add(elements.progress((float) total / capacity, label, style, BoxStyle.DEFAULT, true));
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
