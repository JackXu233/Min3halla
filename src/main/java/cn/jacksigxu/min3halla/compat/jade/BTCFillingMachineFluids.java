package cn.jacksigxu.min3halla.compat.jade;

import cn.jacksigxu.min3halla.MHMod;
import cn.jacksigxu.min3halla.block.entity.BTCFillingMachineBlockEntity;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.fluids.FluidStack;
import snownee.jade.api.BlockAccessor;
import snownee.jade.api.IBlockComponentProvider;
import snownee.jade.api.IServerDataProvider;
import snownee.jade.api.ITooltip;
import snownee.jade.api.Identifiers;
import snownee.jade.api.config.IPluginConfig;
import snownee.jade.api.fluid.JadeFluidObject;
import snownee.jade.api.ui.BoxStyle;
import snownee.jade.api.ui.IElementHelper;

enum BTCFillingMachineFluids implements IServerDataProvider<BlockAccessor>, IBlockComponentProvider {
    INSTANCE;

    private static final ResourceLocation UID = MHMod.loc("btc_filling_machine_fluids");
    private static final String INPUT_TAG = "InputFluid";

    @Override
    public void appendServerData(CompoundTag data, BlockAccessor accessor) {
        if (accessor.getBlockEntity() instanceof BTCFillingMachineBlockEntity machine) {
            FluidStack input = machine.inputTank.getFluid();
            if (!input.isEmpty()) {
                data.put(INPUT_TAG, input.writeToNBT(new CompoundTag()));
            }
        }
    }

    @Override
    public void appendTooltip(ITooltip tooltip, BlockAccessor accessor, IPluginConfig config) {
        CompoundTag data = accessor.getServerData();
        tooltip.remove(Identifiers.UNIVERSAL_FLUID_STORAGE);

        IElementHelper elements = tooltip.getElementHelper();
        int capacity = BTCFillingMachineBlockEntity.TANK_CAPACITY;
        FluidStack fluid = data.contains(INPUT_TAG, CompoundTag.TAG_COMPOUND)
                ? FluidStack.loadFluidStackFromNBT(data.getCompound(INPUT_TAG))
                : FluidStack.EMPTY;

        if (fluid.isEmpty()) {
            tooltip.add(Component.translatable("des.min3halla.filling.input_fluid",
                    Component.translatable("des.min3halla.ferment.empty")));
            return;
        }

        JadeFluidObject jadeFluid = JadeFluidObject.of(fluid.getFluid(), fluid.getAmount(), fluid.getTag());
        Component label = Component.translatable("des.min3halla.filling.input_fluid", fluid.getDisplayName())
                .append(Component.literal(" " + fluid.getAmount() + " / " + capacity + " mB"));
        tooltip.add(elements.progress((float) fluid.getAmount() / capacity, label,
                elements.progressStyle().overlay(elements.fluid(jadeFluid)), BoxStyle.DEFAULT, true));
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
