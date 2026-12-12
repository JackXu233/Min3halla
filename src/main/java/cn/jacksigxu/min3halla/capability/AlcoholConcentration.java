package cn.jacksigxu.min3halla.capability;

import cn.jacksigxu.min3halla.MHMod;
import cn.jacksigxu.min3halla.init.MHEffects;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.Mth;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.Entity;
import net.minecraftforge.common.capabilities.*;
import net.minecraftforge.common.util.LazyOptional;
import net.minecraftforge.event.AttachCapabilitiesEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import org.jetbrains.annotations.Nullable;

@AutoRegisterCapability
@Mod.EventBusSubscriber(modid = MHMod.MOD_ID)
public final class AlcoholConcentration implements ICapabilitySerializable<CompoundTag> {
    public static final Capability<AlcoholConcentration> CAPABILITY = CapabilityManager.get(new CapabilityToken<>() {});

    // 按自然代谢所需的 tick 存储，避免逐 tick 累积浮点误差。
    private static final int TICKS_PER_POINT = 20;
    private static final int PER_PORTION = 5 * TICKS_PER_POINT;
    private static final int THRESHOLD = 100 * TICKS_PER_POINT;
    private static final int LEVEL_STEP = 50 * TICKS_PER_POINT;
    private static final int MAXIMUM = 500 * TICKS_PER_POINT;
    private static final int MAX_LEVEL = 8;

    private LazyOptional<AlcoholConcentration> self = LazyOptional.of(() -> this);
    private int remainingTicks;

    public float getConcentration() {
        return (float) remainingTicks / TICKS_PER_POINT;
    }

    public int getDrunkLevel() {
        if (remainingTicks < THRESHOLD) return 0;
        return Math.min(MAX_LEVEL, 1 + (remainingTicks - THRESHOLD) / LEVEL_STEP);
    }

    public void drink(ServerPlayer player, int portions) {
        if (portions <= 0) return;
        int addedTicks = Math.min(portions, MAXIMUM / PER_PORTION) * PER_PORTION;
        remainingTicks = Math.min(MAXIMUM, remainingTicks + addedTicks);
        applyDrunk(player);
    }

    private void tick(ServerPlayer player) {
        if (remainingTicks == 0) return;
        int previousLevel = getDrunkLevel();
        var sobering = player.getEffect(MHEffects.SOBERING.get());
        int rate = sobering == null ? 1 : 1 + 5 * (sobering.getAmplifier() + 1);
        var dream = player.getEffect(MHEffects.SWEET_DREAM.get());
        if (dream != null) rate += 5 * (dream.getAmplifier() + 1);
        remainingTicks = Math.max(0, remainingTicks - rate);

        if (getDrunkLevel() < previousLevel) {
            // 加速代谢可能提前跨过等级线，旧等级的倒计时还没有结束
            var current = player.getEffect(MHEffects.DRUNK.get());
            if (current != null && current.getAmplifier() == previousLevel - 1
                    && !current.isInfiniteDuration() && current.getDuration() <= LEVEL_STEP) {
                player.removeEffect(MHEffects.DRUNK.get());
            }
            applyDrunk(player);
        } else if (previousLevel > 0 && player.tickCount % 20 == 0 && !player.hasEffect(MHEffects.DRUNK.get())) {
            applyDrunk(player);
        }
    }

    private void applyDrunk(ServerPlayer player) {
        int level = getDrunkLevel();
        if (level == 0) return;
        int duration = remainingTicks - THRESHOLD - (level - 1) * LEVEL_STEP + 1;
        player.addEffect(new MobEffectInstance(MHEffects.DRUNK.get(), duration, level - 1));
    }

    @SubscribeEvent
    public static void attach(AttachCapabilitiesEvent<Entity> event) {
        if (!(event.getObject() instanceof ServerPlayer)) return;
        var alcohol = new AlcoholConcentration();
        event.addCapability(MHMod.loc("alcohol_concentration"), alcohol);
        event.addListener(() -> alcohol.self.invalidate());
    }

    @SubscribeEvent
    public static void onPlayerTick(TickEvent.PlayerTickEvent event) {
        if (event.phase == TickEvent.Phase.END && event.player instanceof ServerPlayer player && player.isAlive()) {
            player.getCapability(CAPABILITY).ifPresent(alcohol -> alcohol.tick(player));
        }
    }

    @SubscribeEvent
    public static void onClone(PlayerEvent.Clone event) {
        if (event.isWasDeath() || !(event.getEntity() instanceof ServerPlayer player)) return;
        var original = event.getOriginal();
        original.reviveCaps();
        try {
            original.getCapability(CAPABILITY).ifPresent(old -> player.getCapability(CAPABILITY)
                    .ifPresent(copy -> copy.remainingTicks = old.remainingTicks));
        } finally {
            original.invalidateCaps();
        }
    }

    @Override
    public <T> LazyOptional<T> getCapability(Capability<T> cap, @Nullable Direction side) {
        if (cap != CAPABILITY) return LazyOptional.empty();
        if (!self.isPresent()) self = LazyOptional.of(() -> this);
        return self.cast();
    }

    @Override
    public CompoundTag serializeNBT() {
        var tag = new CompoundTag();
        tag.putInt("RemainingTicks", remainingTicks);
        return tag;
    }

    @Override
    public void deserializeNBT(CompoundTag tag) {
        remainingTicks = Mth.clamp(tag.getInt("RemainingTicks"), 0, MAXIMUM);
    }
}
