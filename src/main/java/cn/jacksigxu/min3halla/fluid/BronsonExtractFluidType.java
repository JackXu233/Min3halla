package cn.jacksigxu.min3halla.fluid;

import cn.jacksigxu.min3halla.MHMod;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvents;
import net.minecraftforge.client.extensions.common.IClientFluidTypeExtensions;
import net.minecraftforge.common.SoundActions;
import net.minecraftforge.fluids.FluidType;

import java.util.function.Consumer;

public class BronsonExtractFluidType extends FluidType {
    public BronsonExtractFluidType() {
        super(FluidType.Properties.create().fallDistanceModifier(0F).canExtinguish(true)
                .supportsBoating(true).canHydrate(false).motionScale(0.007D).canPushEntity(true)
                .canSwim(true).canConvertToSource(false).canDrown(true)
                .sound(SoundActions.BUCKET_FILL, SoundEvents.BUCKET_FILL)
                .sound(SoundActions.BUCKET_EMPTY, SoundEvents.BUCKET_EMPTY)
                .sound(SoundActions.FLUID_VAPORIZE, SoundEvents.FIRE_EXTINGUISH));
    }

    @Override
    public void initializeClient(Consumer<IClientFluidTypeExtensions> consumer) {
        consumer.accept(new IClientFluidTypeExtensions() {
            @Override
            public int getTintColor() {
                return IClientFluidTypeExtensions.super.getTintColor();
            }

            @Override
            public ResourceLocation getStillTexture() {
                return MHMod.loc("block/bronson_extract_fluid_still");
            }

            @Override
            public ResourceLocation getFlowingTexture() {
                return MHMod.loc("block/bronson_extract_fluid_flowing");
            }
        });
    }
}
