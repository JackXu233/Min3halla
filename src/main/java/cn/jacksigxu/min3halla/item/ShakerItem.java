package cn.jacksigxu.min3halla.item;

import cn.jacksigxu.min3halla.block.ShakerBlock;
import cn.jacksigxu.min3halla.block.entity.ShakerBlockEntity;
import cn.jacksigxu.min3halla.client.renderer.ShakerArmPose;
import cn.jacksigxu.min3halla.client.renderer.ShakerItemRenderer;
import cn.jacksigxu.min3halla.client.tooltip.ImageTooltip;
import cn.jacksigxu.min3halla.init.MHBlocks;
import cn.jacksigxu.min3halla.init.MHItems;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.renderer.BlockEntityWithoutLevelRenderer;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.tooltip.TooltipComponent;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import net.minecraftforge.client.extensions.common.IClientItemExtensions;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.level.BlockEvent;
import org.jetbrains.annotations.Nullable;

import java.util.*;
import java.util.function.Consumer;

public class ShakerItem extends BlockItem {
    public static final int MIX_PROGRESS = 100;
    public static final int BLEND_PROGRESS = 200;
    public static final int PERFECT_RANGE = 25;
    public static final int MAX_PROGRESS = 250;
    public static final int NO_MIX_PROGRESS = 50;
    public static final int MIN_STROKE_DISTANCE = 18;
    public static final int STRONG_STROKE_DISTANCE = 36;

    private static final int MIN_PROGRESS_PER_REVERSAL = 2;
    private static final int MAX_PROGRESS_PER_REVERSAL = 5;
    private static final String PROGRESS_TAG = "ShakeProgress";
    private static final String RESULT_TAG = "Result";
    private static final String MACHINE_BATCH_TAG = "MachineBatch";
    private static final String BLEND_TAG = "Blend";
    private static final String METHOD_TAG = "ShakeMethod";
    private static final String POUR_OPEN_TAG = "PourOpen";
    private static final Map<Player, ShakeSession> SESSIONS = new WeakHashMap<>();

    public ShakerItem(Block block) {
        super(block, new Properties().stacksTo(1));
    }

    @Override
    public String getDescriptionId() {
        return "item.min3halla.shaker_pot";
    }

    public static boolean canLoadIntoMixer(ItemStack stack) {
        return stack.is(MHItems.SHAKER_POT.get()) && !isFinished(stack) && !hasIngredients(stack);
    }

    public static boolean hasMachineBatch(ItemStack stack) {
        return stack.getTagElement(MACHINE_BATCH_TAG) != null;
    }

    public static boolean hasIngredients(ItemStack stack) {
        return hasMachineBatch(stack) || ShakerBlockEntity.hasContents(stack);
    }

    public static ItemStack getResult(ItemStack stack) {
        CompoundTag result = stack.getTagElement(RESULT_TAG);
        return result == null ? ItemStack.EMPTY : ItemStack.of(result);
    }

    public static void prepareMachineBatch(ItemStack shaker, ItemStack drink, boolean blend,
                                           ShakerBlockEntity.ItemContents contents) {
        drink.getOrCreateTag().remove(DrinkItem.SCORE_TAG);
        drink.getOrCreateTag().putBoolean(DrinkItem.STANDARD_TAG, true);
        resetAfterPour(shaker);
        CompoundTag batch = shaker.getOrCreateTagElement(MACHINE_BATCH_TAG);
        batch.put(RESULT_TAG, drink.save(new CompoundTag()));
        batch.putBoolean(BLEND_TAG, blend);
        batch.put(ShakerBlockEntity.CONTENTS_TAG, contents.save());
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
    public InteractionResult onItemUseFirst(ItemStack stack, UseOnContext context) {
        if (!canPourIntoGlass(context)) {
            return InteractionResult.PASS;
        }
        ItemStack result = ItemStack.of(stack.getTagElement(RESULT_TAG));
        // Item drops must run outside Forge's block-placement snapshot transaction.
        return !result.isEmpty() && !hasDrinkBlock(result)
                ? pourIntoGlass(context, result) : InteractionResult.PASS;
    }

    @Override
    public InteractionResult useOn(UseOnContext context) {
        if (canPourIntoGlass(context)) {
            ItemStack result = ItemStack.of(context.getItemInHand().getTagElement(RESULT_TAG));
            return hasDrinkBlock(result) ? pourIntoGlass(context, result) : InteractionResult.FAIL;
        }
        Player player = context.getPlayer();
        return player != null && player.isShiftKeyDown() && !isFinished(context.getItemInHand())
                && !hasMachineBatch(context.getItemInHand())
                ? super.useOn(context) : InteractionResult.PASS;
    }

    private static boolean hasDrinkBlock(ItemStack result) {
        return result.getItem() instanceof DrinkItem;
    }

    private static boolean canPourIntoGlass(UseOnContext context) {
        return isPourOpen(context.getItemInHand())
                && context.getLevel().getBlockState(context.getClickedPos()).is(MHBlocks.WINE_GLASS.get());
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (isFinished(stack)) {
            if (!level.isClientSide && !isPourOpen(stack)) {
                stack.getOrCreateTag().putBoolean(POUR_OPEN_TAG, true);
            }
            return InteractionResultHolder.sidedSuccess(stack, level.isClientSide);
        }
        if (player.isShiftKeyDown()) {
            if (hasMachineBatch(stack)) {
                return InteractionResultHolder.pass(stack);
            }
            if (getPlayerPOVHitResult(level, player, ClipContext.Fluid.NONE).getType() != HitResult.Type.MISS) {
                return InteractionResultHolder.pass(stack);
            }
            if (!level.isClientSide) {
                boolean opening = !isOpen(stack);
                stack.getOrCreateTagElement(BLOCK_STATE_TAG).putString(ShakerBlock.OPEN.getName(), Boolean.toString(opening));
            }
            return InteractionResultHolder.consume(stack);
        }
        if (isOpen(stack) || !hasIngredients(stack)) {
            return InteractionResultHolder.pass(stack);
        }
        player.startUsingItem(hand);
        if (!level.isClientSide && player.isUsingItem()) {
            stack.removeTagKey(PROGRESS_TAG);
            SESSIONS.put(player, new ShakeSession(stack));
        }
        return InteractionResultHolder.consume(stack);
    }

    private InteractionResult pourIntoGlass(UseOnContext context, ItemStack result) {
        ItemStack shaker = context.getItemInHand();
        Player player = context.getPlayer();
        if (player == null) {
            return InteractionResult.FAIL;
        }
        if (!(context.getLevel() instanceof ServerLevel level)) {
            return InteractionResult.SUCCESS;
        }

        var pos = context.getClickedPos();
        if (result.getItem() instanceof DrinkItem drinkItem) {
            var hit = new BlockHitResult(context.getClickLocation(), context.getClickedFace(), pos, context.isInside());
            var placement = new BlockPlaceContext(level, player, context.getHand(), result, hit) {
                @Override
                public BlockPos getClickedPos() {
                    return pos;
                }
            };
            Block block = drinkItem.getBlock();
            var state = block.getStateForPlacement(placement);
            if (state == null || !state.canSurvive(level, pos) || !level.setBlockAndUpdate(pos, state)) {
                return InteractionResult.FAIL;
            }
            block.setPlacedBy(level, pos, state, player, result);
            resetAfterPour(shaker);
            level.gameEvent(GameEvent.BLOCK_PLACE, pos, GameEvent.Context.of(player, state));
        } else if (!dropPouredItem(level, pos, player, shaker, result)) {
            return InteractionResult.FAIL;
        }

        level.playSound(null, pos, SoundEvents.EVOKER_CAST_SPELL, SoundSource.BLOCKS, 0.65F, 1.35F);
        level.playSound(null, pos, SoundEvents.AMETHYST_BLOCK_CHIME, SoundSource.BLOCKS, 0.75F, 1.55F);
        double x = pos.getX() + 0.5;
        double y = pos.getY() + 0.6;
        double z = pos.getZ() + 0.5;
        level.sendParticles(ParticleTypes.POOF, x, y, z, 8, 0.18, 0.12, 0.18, 0.03);
        level.sendParticles(ParticleTypes.END_ROD, x, y, z, 18, 0.22, 0.16, 0.22, 0.045);
        return InteractionResult.CONSUME;
    }

    private static boolean dropPouredItem(ServerLevel level, BlockPos pos, Player player, ItemStack shaker, ItemStack result) {
        var glass = level.getBlockState(pos);
        if (MinecraftForge.EVENT_BUS.post(new BlockEvent.BreakEvent(level, pos, glass, player))
                || !level.removeBlock(pos, false)) {
            return false;
        }

        var item = new ItemEntity(level, pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5, result, 0, 0, 0);
        item.setDefaultPickUpDelay();
        if (!level.addFreshEntity(item)) {
            level.setBlockAndUpdate(pos, glass);
            return false;
        }

        resetAfterPour(shaker);
        level.gameEvent(GameEvent.BLOCK_DESTROY, pos, GameEvent.Context.of(player, glass));
        return true;
    }

    public static void resetAfterPour(ItemStack shaker) {
        shaker.removeTagKey(RESULT_TAG);
        shaker.removeTagKey(MACHINE_BATCH_TAG);
        shaker.removeTagKey(METHOD_TAG);
        shaker.removeTagKey(POUR_OPEN_TAG);
        shaker.removeTagKey(PROGRESS_TAG);
        CompoundTag state = shaker.getTagElement(BLOCK_STATE_TAG);
        if (state != null) {
            state.remove(ShakerBlock.OPEN.getName());
            if (state.isEmpty()) {
                shaker.removeTagKey(BLOCK_STATE_TAG);
            }
        }
        clearIngredients(shaker);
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
        finishShake(stack, level, player, session.progress);
    }

    public static void finishShake(ItemStack stack, Level level, @Nullable Player player, int progress) {
        ShakeOutcome outcome = ShakeOutcome.of(progress);
        if (outcome == ShakeOutcome.NONE || !hasIngredients(stack)) {
            return;
        }
        CompoundTag batch = stack.getTagElement(MACHINE_BATCH_TAG);
        ItemStack drink = ItemStack.EMPTY;
        if (outcome.isValid()) {
            if (batch == null) {
                drink = ShakerBlockEntity.mixItem(stack, level, outcome.isBlended(), progress);
            } else if (batch.getBoolean(BLEND_TAG) == outcome.isBlended()) {
                drink = ItemStack.of(batch.getCompound(RESULT_TAG));
            }
        }
        if (drink.isEmpty()) {
            drink = new ItemStack(MHItems.ERROR_DRINK.get());
            if (batch != null) {
                outcome = ShakeOutcome.RUINED;
            }
        }
        if (drink.is(MHItems.ERROR_DRINK.get()) && !drink.getOrCreateTag().getBoolean(DrinkItem.STANDARD_TAG)) {
            drink.getOrCreateTag().putShort(DrinkItem.SCORE_TAG, (short) -11);
        }
        clearIngredients(stack);
        stack.removeTagKey(MACHINE_BATCH_TAG);
        stack.getOrCreateTag().put(RESULT_TAG, drink.save(new CompoundTag()));
        stack.getOrCreateTag().putString(METHOD_TAG, outcome.name());
        if (player != null) player.displayClientMessage(Component.translatable("des.min3halla.shaker.pour"), true);
    }

    private static void clearIngredients(ItemStack shaker) {
        CompoundTag data = BlockItem.getBlockEntityData(shaker);
        if (data != null) {
            data.remove(ShakerBlockEntity.CONTENTS_TAG);
        }
    }

    @OnlyIn(Dist.CLIENT)
    @Override
    public Optional<TooltipComponent> getTooltipImage(ItemStack stack) {
        if (isFinished(stack)) {
            ItemStack drink = ItemStack.of(stack.getTagElement(RESULT_TAG));
            if (drink.isEmpty()) {
                return Optional.empty();
            }
            Component method = switch (stack.getTag().getString(METHOD_TAG)) {
                case "MIX" -> Component.translatable("des.min3halla.shaker_pot.mix").withStyle(ChatFormatting.YELLOW);
                case "BLEND" -> Component.translatable("des.min3halla.shaker_pot.blend").withStyle(ChatFormatting.GOLD);
                case "RUINED" -> Component.translatable("des.min3halla.shaker.ruined").withStyle(ChatFormatting.RED);
                default -> Component.translatable("des.min3halla.shaker_pot.finished").withStyle(ChatFormatting.GREEN);
            };
            return imageTooltip(drink, List.of(drink.getHoverName(), method));
        }

        CompoundTag batch = stack.getTagElement(MACHINE_BATCH_TAG);
        var contents = batch == null ? ShakerBlockEntity.getItemContents(stack)
                : ShakerBlockEntity.loadItemContents(batch.getCompound(ShakerBlockEntity.CONTENTS_TAG));
        if (contents.isEmpty()) {
            return Optional.empty();
        }
        List<Component> lines = new ArrayList<>();
        lines.add(Component.translatable("des.min3halla.shaker.contents"));
        for (int tank = 0; tank < contents.tankCount(); tank++) {
            lines.add(Component.translatable("des.min3halla.shaker.portions",
                            contents.getFluid(tank).getFluidType().getDescription(), contents.portions(tank), contents.amount(tank))
                    .withStyle(contents.amount(tank) > 0 ? ChatFormatting.WHITE : ChatFormatting.GRAY));
        }
        lines.add(Component.translatable("des.min3halla.shaker.dye", ingredientName(contents.dye())));
        lines.add(Component.translatable("des.min3halla.shaker.extra", ingredientName(contents.extra())));
        lines.add(Component.translatable("des.min3halla.shaker.flags",
                Component.translatable(contents.hasIce() ? "gui.yes" : "gui.no"),
                Component.translatable(contents.aged() ? "gui.yes" : "gui.no")));
        return imageTooltip(stack, lines);
    }

    private static Component ingredientName(ItemStack stack) {
        return stack.isEmpty() ? Component.translatable("des.min3halla.shaker.empty_slot") : stack.getHoverName();
    }

    @OnlyIn(Dist.CLIENT)
    private static Optional<TooltipComponent> imageTooltip(ItemStack icon, List<Component> lines) {
        var font = Minecraft.getInstance().font;
        int width = 24 + lines.stream().mapToInt(font::width).max().orElse(0);
        return Optional.of(new ImageTooltip(width, Math.max(20, lines.size() * 10), icon, lines));
    }

    @Override
    public void onStopUsing(ItemStack stack, LivingEntity entity, int remainingTicks) {
        if (!entity.level().isClientSide && entity instanceof Player player) {
            ShakeSession session = SESSIONS.remove(player);
            // A hand swap moves the stack before stopping use and skips releaseUsing.
            InteractionHand otherHand = player.getUsedItemHand() == InteractionHand.MAIN_HAND
                    ? InteractionHand.OFF_HAND : InteractionHand.MAIN_HAND;
            if (session != null && session.stack == stack && player.getItemInHand(otherHand) == stack) {
                finishShake(stack, player.level(), player, session.progress);
            }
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

    @Override
    public void appendHoverText(ItemStack stack, @Nullable Level level, List<Component> tooltip, TooltipFlag flag) {
        if (!isFinished(stack) && !hasMachineBatch(stack)) {
            tooltip.add(Component.translatable("des.min3halla.shift_place").withStyle(ChatFormatting.DARK_GRAY));
        }
    }
}
