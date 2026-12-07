package cn.jacksigxu.min3halla.block.entity;

import cn.jacksigxu.min3halla.init.MHBlockEntityTypes;
import cn.jacksigxu.min3halla.tool.FluidPouring;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.Tag;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraftforge.common.capabilities.ForgeCapabilities;
import net.minecraftforge.fluids.capability.IFluidHandler;

public class IngredientTankBlockEntity extends SingleFluidBlockEntity {
    public static final int CAPACITY = 5000;
    private static final int DEFAULT_DRAW_RATE = 5;
    private static final int DRAW_SOUND_INTERVAL_TICKS = 30;
    private static final String DRAW_RATE_TAG = "DrawRate";

    private int drawRate = DEFAULT_DRAW_RATE;
    private long lastDrawTick = Long.MIN_VALUE;
    private long nextDrawSoundTick;
    private int drawnThisTick;

    public IngredientTankBlockEntity(BlockPos pos, BlockState state) {
        super(MHBlockEntityTypes.INGREDIENT_TANK_BLOCK_ENTITY.get(), pos, state, CAPACITY);
    }

    public int getDrawRate() {
        return drawRate;
    }

    public void setDrawRate(int amountPerTick) {
        drawRate = Math.max(0, amountPerTick);
        setChanged();
    }

    public int drawInto(IFluidHandler destination) {
        if (level == null || level.isClientSide || isRemoved()) {
            return 0;
        }
        long tick = level.getGameTime();
        if (tick != lastDrawTick) {
            lastDrawTick = tick;
            drawnThisTick = 0;
        }
        return getCapability(ForgeCapabilities.FLUID_HANDLER).map(source -> {
            int transferred = FluidPouring.transfer(source, destination, getDrawRate() - drawnThisTick);
            drawnThisTick += transferred;
            if (transferred > 0 && tick >= nextDrawSoundTick) {
                nextDrawSoundTick = tick + DRAW_SOUND_INTERVAL_TICKS;
                level.playSound(null, getBlockPos(), SoundEvents.WATER_AMBIENT, SoundSource.BLOCKS, 0.4F, 1.0F);
            }
            return transferred;
        }).orElse(0);
    }

    @Override
    public void saveAdditional(CompoundTag tag) {
        super.saveAdditional(tag);
        tag.putInt(DRAW_RATE_TAG, drawRate);
    }

    @Override
    public void load(CompoundTag tag) {
        super.load(tag);
        // Fluid-only client updates do not carry this server-side setting.
        if (tag.contains(DRAW_RATE_TAG, Tag.TAG_INT)) {
            drawRate = Math.max(0, tag.getInt(DRAW_RATE_TAG));
        }
    }

    @Override
    public AABB getRenderBoundingBox() {
        return new AABB(getBlockPos()).inflate(2.0 / 16, 1.0 / 16, 2.0 / 16);
    }
}
