package cn.jacksigxu.min3halla.compat.jade;

import cn.jacksigxu.min3halla.MHMod;
import cn.jacksigxu.min3halla.block.entity.WasteBinBlockEntity;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.Tag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import snownee.jade.api.*;
import snownee.jade.api.config.IPluginConfig;
import snownee.jade.api.ui.BoxStyle;
import snownee.jade.api.ui.IElementHelper;

enum WasteBinWaste implements IServerDataProvider<BlockAccessor>, IBlockComponentProvider {
    INSTANCE;

    private static final ResourceLocation UID = MHMod.loc("waste_bin_fluid");
    private static final String AMOUNT_TAG = "WasteBinAmount";

    @Override
    public void appendServerData(CompoundTag data, BlockAccessor accessor) {
        if (accessor.getBlockEntity() instanceof WasteBinBlockEntity bin) {
            data.putInt(AMOUNT_TAG, bin.getWasteAmount());
        }
    }

    @Override
    public void appendTooltip(ITooltip tooltip, BlockAccessor accessor, IPluginConfig config) {
        CompoundTag data = accessor.getServerData();
        if (!data.contains(AMOUNT_TAG, Tag.TAG_INT)) {
            return;
        }
        tooltip.remove(Identifiers.UNIVERSAL_FLUID_STORAGE);
        int amount = data.getInt(AMOUNT_TAG);
        int capacity = WasteBinBlockEntity.CAPACITY;
        var label = Component.translatable("des.min3halla.waste_bin.fluid", amount, capacity);
        IElementHelper elements = tooltip.getElementHelper();
        var style = elements.progressStyle().color(0xFF687C3A);
        tooltip.add(elements.progress((float) amount / capacity, label, style, BoxStyle.DEFAULT, true));
    }

    @Override
    public ResourceLocation getUid() {
        return UID;
    }

    @Override
    public int getDefaultPriority() {
        return 1001;
    }
}
