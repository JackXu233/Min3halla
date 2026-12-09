package cn.jacksigxu.min3halla.compat.jade;

import cn.jacksigxu.min3halla.block.FermentBarrelBlock;
import cn.jacksigxu.min3halla.block.ShakerBlock;
import cn.jacksigxu.min3halla.block.WasteBinBlock;
import cn.jacksigxu.min3halla.block.entity.FermentBarrelBlockEntity;
import cn.jacksigxu.min3halla.block.entity.ShakerBlockEntity;
import cn.jacksigxu.min3halla.block.entity.WasteBinBlockEntity;
import snownee.jade.api.IWailaClientRegistration;
import snownee.jade.api.IWailaCommonRegistration;
import snownee.jade.api.IWailaPlugin;
import snownee.jade.api.WailaPlugin;

@WailaPlugin
public class MHJadePlugin implements IWailaPlugin {
    @Override
    public void register(IWailaCommonRegistration registration) {
        registration.registerBlockDataProvider(ShakerFluids.INSTANCE, ShakerBlockEntity.class);
        registration.registerBlockDataProvider(WasteBinWaste.INSTANCE, WasteBinBlockEntity.class);
        registration.registerBlockDataProvider(FermentBarrelFluids.INSTANCE, FermentBarrelBlockEntity.class);
    }

    @Override
    public void registerClient(IWailaClientRegistration registration) {
        registration.registerBlockComponent(ShakerFluids.INSTANCE, ShakerBlock.class);
        registration.registerBlockComponent(WasteBinWaste.INSTANCE, WasteBinBlock.class);
        registration.registerBlockComponent(FermentBarrelFluids.INSTANCE, FermentBarrelBlock.class);
    }
}
