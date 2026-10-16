package cn.jacksigxu.min3halla.block;

import cn.jacksigxu.min3halla.init.MHFluid;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.level.block.LiquidBlock;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.MapColor;
import net.minecraft.world.level.material.PushReaction;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(bus = Mod.EventBusSubscriber.Bus.FORGE)
public class BronsonExtractFluidBlock extends LiquidBlock {

    public BronsonExtractFluidBlock() {
        super(MHFluid.BRONSON_EXTRACT_FLUID, BlockBehaviour.Properties.of().mapColor(MapColor.WATER).strength(100.0f)
                .noCollission().noLootTable().liquid().pushReaction(PushReaction.DESTROY).replaceable().sound(SoundType.EMPTY));
    }

    @SubscribeEvent
    public static void onPlayerInBronsonExtract(TickEvent.PlayerTickEvent event) {
        if (event.phase == TickEvent.Phase.END) {
            if (event.player.isInFluidType(MHFluid.BRONSON_EXTRACT_FLUID_TYPE.get())) {
                if (event.player.tickCount % 100 == 0 && !event.player.level().isClientSide) {
                    event.player.addEffect(new MobEffectInstance(MobEffects.DAMAGE_RESISTANCE, 200,0));
                }
            }
        }
    }
}
