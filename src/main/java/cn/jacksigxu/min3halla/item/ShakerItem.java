package cn.jacksigxu.min3halla.item;

import cn.jacksigxu.min3halla.block.ShakerBlock;
import cn.jacksigxu.min3halla.block.entity.ShakerBlockEntity;
import cn.jacksigxu.min3halla.client.renderer.ShakerArmPose;
import cn.jacksigxu.min3halla.client.renderer.ShakerItemRenderer;
import cn.jacksigxu.min3halla.init.MHItems;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.renderer.BlockEntityWithoutLevelRenderer;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.phys.HitResult;
import net.minecraftforge.client.extensions.common.IClientItemExtensions;

import java.util.Map;
import java.util.WeakHashMap;
import java.util.function.Consumer;

public class ShakerItem extends BlockItem {
    public static final int MIX_PROGRESS = 100;
    public static final int BLEND_PROGRESS = 200;
    public static final int PERFECT_RANGE = 25;
    public static final int MAX_PROGRESS = 300;
    public static final int NO_MIX_PROGRESS = 50;
    public static final int MIN_STROKE_DISTANCE = 18;
    public static final int STRONG_STROKE_DISTANCE = 36;

    private static final int MIN_PROGRESS_PER_REVERSAL = 2;
    private static final int MAX_PROGRESS_PER_REVERSAL = 5;
    private static final String PROGRESS_TAG = "ShakeProgress";
    private static final String RESULT_TAG = "Result";
    private static final String POUR_OPEN_TAG = "PourOpen";
    private static final Map<Player, ShakeSession> SESSIONS = new WeakHashMap<>();

    public ShakerItem(Block block) {
        super(block, new Properties().stacksTo(1));
    }

    public static boolean isOpen(ItemStack stack) {
        CompoundTag state = stack.getTagElement(BLOCK_STATE_TAG);
        return state != null && Boolean.parseBoolean(state.getString(ShakerBlock.OPEN.getName()));
    }

    public static boolean isFinished(ItemStack stack) {
        return stack.getTagElement(RESULT_TAG) != null;
    }

    public static boolean isPourOpen(ItemStack stack) {
        CompoundTag tag = stack.getTag();
        return tag != null && isFinished(stack) && tag.getBoolean(POUR_OPEN_TAG);
    }

    public static int getShakeProgress(ItemStack stack) {
        CompoundTag tag = stack.getTag();
        return tag == null ? 0 : tag.getInt(PROGRESS_TAG);
    }

    @Override
    public InteractionResult useOn(UseOnContext context) {
        Player player = context.getPlayer();
        return player != null && player.isShiftKeyDown() && !isFinished(context.getItemInHand())
                ? super.useOn(context) : InteractionResult.PASS;
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (isFinished(stack)) {
            if (!level.isClientSide && !isPourOpen(stack)) {
                stack.getOrCreateTag().putBoolean(POUR_OPEN_TAG, true);
            }
            // TODO: Pour the prepared drink from the open spout into a serving glass.
            return InteractionResultHolder.sidedSuccess(stack, level.isClientSide);
        }
        if (player.isShiftKeyDown()) {
            if (getPlayerPOVHitResult(level, player, ClipContext.Fluid.NONE).getType() != HitResult.Type.MISS) {
                return InteractionResultHolder.pass(stack);
            }
            if (!level.isClientSide) {
                boolean opening = !isOpen(stack);
                stack.getOrCreateTagElement(BLOCK_STATE_TAG).putString(ShakerBlock.OPEN.getName(), Boolean.toString(opening));
            }
            return InteractionResultHolder.consume(stack);
        }
        if (isOpen(stack) || !ShakerBlockEntity.hasContents(stack)) {
            return InteractionResultHolder.pass(stack);
        }
        player.startUsingItem(hand);
        if (!level.isClientSide && player.isUsingItem()) {
            stack.removeTagKey(PROGRESS_TAG);
            SESSIONS.put(player, new ShakeSession(stack));
        }
        return InteractionResultHolder.consume(stack);
    }

    public static void recordShake(Player player, int direction, int strength) {
        if (player.level().isClientSide || !player.isUsingItem() || direction == 0 || direction < -2 || direction > 2) {
            return;
        }
        ItemStack stack = player.getItemInHand(player.getUsedItemHand());
        ShakeSession session = SESSIONS.get(player);
        if (session == null || session.stack != stack || player.getUseItem() != stack || isOpen(stack) || isFinished(stack)) {
            return;
        }
        long tick = player.level().getGameTime();
        if (session.direction == direction || tick < session.lastTick + 2) {
            return;
        }
        if (session.direction == -direction && session.progress < MAX_PROGRESS) {
            session.progress = Math.min(MAX_PROGRESS, session.progress + progressStep(strength));
            stack.getOrCreateTag().putInt(PROGRESS_TAG, session.progress);
        }
        session.direction = direction;
        session.lastTick = tick;
    }

    private static int progressStep(int strength) {
        float factor = Mth.clamp((strength - MIN_STROKE_DISTANCE)
                / (float) (STRONG_STROKE_DISTANCE - MIN_STROKE_DISTANCE), 0.0F, 1.0F);
        return MIN_PROGRESS_PER_REVERSAL
                + Math.round(factor * (MAX_PROGRESS_PER_REVERSAL - MIN_PROGRESS_PER_REVERSAL));
    }

    @Override
    public void releaseUsing(ItemStack stack, Level level, LivingEntity entity, int remainingTicks) {
        if (level.isClientSide || !(entity instanceof Player player)) {
            return;
        }
        ShakeSession session = SESSIONS.get(player);
        if (session == null || session.stack != stack || player.getItemInHand(player.getUsedItemHand()) != stack) {
            return;
        }
        ShakeOutcome outcome = ShakeOutcome.of(session.progress);
        if (outcome == ShakeOutcome.NONE || !ShakerBlockEntity.hasContents(stack)) {
            return;
        }
        ItemStack drink;
        if (outcome.isValid()) {
            // TODO 品阶：现在只判断调制 / 调和是否成立。后续评级要以 MIX_PROGRESS / BLEND_PROGRESS 为完美值，
            //  偏差越大评级越低，所以评级所需的进度偏差要在这里（进度被丢弃前）写进产物。
            drink = ShakerBlockEntity.mixItem(stack, level, outcome.isBlended());
        } else {
            drink = ItemStack.EMPTY;
        }
        if (drink.isEmpty()) {
            drink = new ItemStack(MHItems.ERROR_DRINK.get());
        }
        CompoundTag data = BlockItem.getBlockEntityData(stack);
        if (data != null) {
            data.remove(ShakerBlockEntity.CONTENTS_TAG);
        }
        stack.getOrCreateTag().put(RESULT_TAG, drink.save(new CompoundTag()));
    }

    @Override
    public void onStopUsing(ItemStack stack, LivingEntity entity, int remainingTicks) {
        if (!entity.level().isClientSide && entity instanceof Player player) {
            SESSIONS.remove(player);
            stack.removeTagKey(PROGRESS_TAG);
        }
    }

    @Override
    public boolean shouldCauseReequipAnimation(ItemStack oldStack, ItemStack newStack, boolean slotChanged) {
        return slotChanged || !ItemStack.isSameItem(oldStack, newStack)
                || isOpen(oldStack) != isOpen(newStack) || isPourOpen(oldStack) != isPourOpen(newStack);
    }

    @Override
    public int getUseDuration(ItemStack stack) {
        return 72000;
    }

    public enum ShakeOutcome {
        NONE,
        MIX,
        BLEND,
        RUINED;

        public static ShakeOutcome of(int progress) {
            if (progress <= NO_MIX_PROGRESS) {
                return NONE;
            }
            if (Math.abs(progress - MIX_PROGRESS) <= PERFECT_RANGE) {
                return MIX;
            }
            if (Math.abs(progress - BLEND_PROGRESS) <= PERFECT_RANGE) {
                return BLEND;
            }
            return RUINED;
        }

        public boolean isValid() {
            return this == MIX || this == BLEND;
        }

        public boolean isBlended() {
            return this == BLEND;
        }
    }

    private static class ShakeSession {
        private final ItemStack stack;
        private int progress;
        private int direction;
        private long lastTick = Long.MIN_VALUE;

        private ShakeSession(ItemStack stack) {
            this.stack = stack;
        }
    }

    @Override
    public void initializeClient(Consumer<IClientItemExtensions> consumer) {
        consumer.accept(new IClientItemExtensions() {
            private ShakerItemRenderer renderer;

            @Override
            public BlockEntityWithoutLevelRenderer getCustomRenderer() {
                if (renderer == null) {
                    renderer = new ShakerItemRenderer();
                }
                return renderer;
            }

            @Override
            public HumanoidModel.ArmPose getArmPose(LivingEntity entity, InteractionHand hand, ItemStack stack) {
                return entity.isUsingItem() && entity.getUsedItemHand() == hand && !isOpen(stack) && !isFinished(stack)
                        ? ShakerArmPose.SHAKING : null;
            }
        });
    }
}
