package cn.jacksigxu.min3halla.compat.jade;

import cn.jacksigxu.min3halla.MHMod;
import cn.jacksigxu.min3halla.block.entity.FermentBarrelBlockEntity;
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

/**
 * 发酵桶的 Jade 提示：同时显示输入罐与输出罐。
 * <p>
 * Jade 自带的流体组件只看一个 IFluidHandler（还会按面取），所以这里像 ShakerFluids 一样
 * 自己带数据、自己画两条进度条，并把内置的那条移除掉。
 */
enum FermentBarrelFluids implements IServerDataProvider<BlockAccessor>, IBlockComponentProvider {
    INSTANCE;

    private static final ResourceLocation UID = MHMod.loc("ferment_barrel_fluids");
    private static final String INPUT_TAG = "InputFluid";
    private static final String OUTPUT_TAG = "OutputFluid";

    @Override
    public void appendServerData(CompoundTag data, BlockAccessor accessor) {
        if (accessor.getBlockEntity() instanceof FermentBarrelBlockEntity barrel) {
            FluidStack input = barrel.inputTank.getFluid();
            if (!input.isEmpty()) {
                data.put(INPUT_TAG, input.writeToNBT(new CompoundTag()));
            }
            FluidStack output = barrel.outputTank.getFluid();
            if (!output.isEmpty()) {
                data.put(OUTPUT_TAG, output.writeToNBT(new CompoundTag()));
            }
        }
    }

    @Override
    public void appendTooltip(ITooltip tooltip, BlockAccessor accessor, IPluginConfig config) {
        CompoundTag data = accessor.getServerData();
        tooltip.remove(Identifiers.UNIVERSAL_FLUID_STORAGE);

        IElementHelper elements = tooltip.getElementHelper();
        addTank(tooltip, elements, data, INPUT_TAG, "des.min3halla.ferment.input_fluid");
        addTank(tooltip, elements, data, OUTPUT_TAG, "des.min3halla.ferment.output_fluid");
    }

    private static void addTank(ITooltip tooltip, IElementHelper elements, CompoundTag data, String tag, String labelKey) {
        int capacity = FermentBarrelBlockEntity.TANK_CAPACITY;
        FluidStack fluid = data.contains(tag, CompoundTag.TAG_COMPOUND)
                ? FluidStack.loadFluidStackFromNBT(data.getCompound(tag))
                : FluidStack.EMPTY;

        if (fluid.isEmpty()) {
            tooltip.add(Component.translatable(labelKey,
                    Component.translatable("des.min3halla.ferment.empty")));
            return;
        }

        JadeFluidObject jadeFluid = JadeFluidObject.of(fluid.getFluid(), fluid.getAmount(), fluid.getTag());
        Component label = Component.translatable(labelKey, fluid.getDisplayName())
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
        // 覆盖 Jade 自带的通用流体组件（它跑在 1000）
        return 1001;
    }
}
