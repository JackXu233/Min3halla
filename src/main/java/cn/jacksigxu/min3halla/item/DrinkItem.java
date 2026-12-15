package cn.jacksigxu.min3halla.item;

import cn.jacksigxu.min3halla.block.drink.PlacedDrinkBlock;
import cn.jacksigxu.min3halla.capability.AlcoholConcentration;
import cn.jacksigxu.min3halla.client.renderer.DrinkItemRenderer;
import cn.jacksigxu.min3halla.init.MHBlocks;
import cn.jacksigxu.min3halla.init.MHFoodProperties;
import cn.jacksigxu.min3halla.init.MHItems;
import cn.jacksigxu.min3halla.init.MHTags;
import cn.jacksigxu.min3halla.tool.TooltipTool;
import com.mojang.datafixers.util.Pair;
import net.minecraft.ChatFormatting;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.renderer.BlockEntityWithoutLevelRenderer;
import net.minecraft.nbt.Tag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.UseAnim;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraftforge.client.extensions.common.IClientItemExtensions;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.function.Consumer;

public class DrinkItem extends PlaceableFoodItem {

    public static final String SCORE_TAG = "Score";
    public static final String STANDARD_TAG = "Standard";

    // 效果提示行的格式：<效果名 + 等级> (<时长>) <概率>
    public static final String EFFECT_TOOLTIP_KEY = "des.min3halla.drink_effect";

    // 默认为0，设置为-1表示这是任意酒精度的饮品
    protected int alcohol;

    public DrinkItem(FoodProperties foodProperties) {
        this(foodProperties, 0);
    }

    public DrinkItem(FoodProperties foodProperties, int alcohol) {
        this(MHBlocks.PLACED_DRINK.get(), foodProperties, alcohol);
    }

    protected DrinkItem(Block block, FoodProperties foodProperties, int alcohol) {
        super(block, new Properties().food(foodProperties).stacksTo(16));
        this.alcohol = alcohol;
    }

    @Override
    public void initializeClient(Consumer<IClientItemExtensions> consumer) {
        consumer.accept(new IClientItemExtensions() {
            @Override
            public BlockEntityWithoutLevelRenderer getCustomRenderer() {
                return DrinkItemRenderer.INSTANCE;
            }
        });
    }

    @Override
    public void registerBlocks(Map<Block, Item> blockItems, Item item) {
        // Shared drinks resolve their item from the block entity.
        if (getBlock() != MHBlocks.PLACED_DRINK.get()) {
            super.registerBlocks(blockItems, item);
        }
    }

    @Override
    protected @Nullable BlockState getPlacementState(BlockPlaceContext context) {
        if (getBlock() != MHBlocks.PLACED_DRINK.get()) {
            return super.getPlacementState(context);
        }
        BlockState state = getBlock().getStateForPlacement(context);
        if (state == null || !state.canSurvive(context.getLevel(), context.getClickedPos())) {
            return null;
        }
        var pos = context.getClickedPos();
        var level = context.getLevel();
        var shape = PlacedDrinkBlock.getDrinkShape(this, state);
        return level.isUnobstructed(null, shape.move(pos.getX(), pos.getY(), pos.getZ())) ? state : null;
    }

    @Override
    public ItemStack getCraftingRemainingItem(ItemStack itemStack) {
        return new ItemStack(MHItems.WINE_GLASS.get());
    }

    @Override
    public boolean hasCraftingRemainingItem(ItemStack stack) {
        return true;
    }

    @Override
    public int getUseDuration(ItemStack pStack) {
        return isBig(pStack) ? 64 : 32;
    }

    @Override
    public @Nullable FoodProperties getFoodProperties(ItemStack stack, @Nullable LivingEntity entity) {
        FoodProperties base = super.getFoodProperties(stack, entity);
        if (base == null) {
            return null;
        }

        QualityTier tier = getQualityTier(stack);
        boolean big = isBig(stack);
        if (!big && tier == QualityTier.NORMAL) {
            return base;
        }
        return applyQuality(base, tier, big);
    }

    /**
     * 按评级（和大杯倍率）重建食物属性：正面效果调整时长/等级/概率，营养与饱和度按评级缩放（大杯只翻倍营养），劣质额外附加饥饿。
     */
    public static FoodProperties applyQuality(FoodProperties base, QualityTier tier, boolean big) {
        // 大杯翻倍营养与概率，评级再按倍率叠加；大杯不影响饱和度和效果时长
        float sizeMultiplier = big ? 2.0F : 1.0F;
        float tierMultiplier = tier.multiplier();
        float nutritionMultiplier = sizeMultiplier * tierMultiplier;

        var properties = new FoodProperties.Builder();
        properties.nutrition(Math.max(0, Math.round(base.getNutrition() * nutritionMultiplier)));
        properties.saturationMod(base.getSaturationModifier() * tierMultiplier / 2);
        if (base.canAlwaysEat()) {
            properties.alwaysEat();
        }
        if (base.isMeat()) {
            properties.meat();
        }
        if (base.isFastFood()) {
            properties.fast();
        }

        boolean hasHunger = false;
        for (Pair<MobEffectInstance, Float> entry : base.getEffects()) {
            MobEffectInstance instance = entry.getFirst();
            MobEffect effect = instance.getEffect();
            boolean beneficial = effect.getCategory() == MobEffectCategory.BENEFICIAL;

            int duration = instance.getDuration();
            int amplifier = instance.getAmplifier();
            float chance = entry.getSecond() * sizeMultiplier;
            if (beneficial) {
                duration = Math.round(duration * tierMultiplier);
                amplifier = Math.max(0, amplifier + tier.amplifierBonus());
                chance = entry.getSecond() * sizeMultiplier * tierMultiplier;
            }
            chance = Math.min(1.0F, chance);

            int adjustedDuration = duration;
            int adjustedAmplifier = amplifier;
            properties.effect(() -> new MobEffectInstance(effect, adjustedDuration, adjustedAmplifier,
                    instance.isAmbient(), instance.isVisible(), instance.showIcon()), chance);
            if (effect == MobEffects.HUNGER) {
                hasHunger = true;
            }
        }

        // 劣质饮品额外附加饥饿效果，且不重复添加
        if (tier == QualityTier.POOR && !hasHunger) {
            properties.effect(() -> new MobEffectInstance(MobEffects.HUNGER, MHFoodProperties.DEFAULT_HARMFUL_TICK, 0), 1.0F);
        }

        return properties.build();
    }

    @Override
    public void appendHoverText(ItemStack pStack, @Nullable Level pLevel, List<Component> pTooltipComponents, TooltipFlag pIsAdvanced) {
        pTooltipComponents.add(getDescriptionTooltip(pStack));

        // 大杯标记、评级、标签、酒精度：按住Shift才显示
        List<Component> hiddenInfo = new ArrayList<>();
        if (showsBigLabel() && isBig(pStack)) {
            hiddenInfo.add(Component.translatable("des.min3halla.big").withStyle(ChatFormatting.WHITE));
        }
        appendQualityTooltip(pStack, hiddenInfo);
        if (showsTags()) {
            makeTagTooltip(pStack, hiddenInfo);
        }
        if (showsAlcohol() && this.alcohol == -1) {
            var tag = pStack.getTag();
            if (tag != null && tag.contains("Alcohol") && tag.getInt("Alcohol") > 0) {
                hiddenInfo.add(Component.translatable("des.min3halla.alcohol", tag.getInt("Alcohol")).withStyle(ChatFormatting.AQUA));
            }
        }
        TooltipTool.appendHiddenTooltip(pTooltipComponents, hiddenInfo);

        // 状态效果：按住Shift才显示
        List<Component> effectInfo = new ArrayList<>();
        appendEffectTooltips(pStack, effectInfo);
        TooltipTool.appendHiddenTooltip(pTooltipComponents, effectInfo);

        // 未按住Shift时的提示
        TooltipTool.appendReversedHiddenTooltip(pTooltipComponents,
                Component.translatable("des.min3halla.shift_info").withStyle(ChatFormatting.DARK_GRAY));

        // 潜行放置提示：无论是否展开都放在最下面
        pTooltipComponents.add(Component.translatable("des.min3halla.shift_place").withStyle(ChatFormatting.DARK_GRAY));
    }

    public Component getDescriptionTooltip(ItemStack stack) {
        return Component.translatable("des." + stack.getDescriptionId().split("item.")[1])
                .withStyle(ChatFormatting.GRAY).withStyle(ChatFormatting.ITALIC);
    }

    public boolean showsBigLabel() {
        return true;
    }

    public boolean showsTags() {
        return true;
    }

    public boolean showsAlcohol() {
        return true;
    }

    public static boolean isBig(ItemStack stack) {
        return stack.getTag() != null && stack.getTag().contains("Big") && stack.getTag().getBoolean("Big");
    }

    public static void appendEffectTooltips(ItemStack stack, List<Component> tooltips) {
        appendEffectTooltips(stack.getItem().getFoodProperties(stack, null), tooltips);
    }

    public static void appendEffectTooltips(@Nullable FoodProperties foodProperties, List<Component> tooltips) {
        if (foodProperties == null) {
            return;
        }

        for (Pair<MobEffectInstance, Float> entry : foodProperties.getEffects()) {
            MobEffectInstance effect = entry.getFirst();
            MutableComponent effectName = effect.getEffect().getDisplayName().copy();
            if (effect.getAmplifier() > 0) {
                effectName = effectName.append(" ")
                        .append(Component.translatable("potion.potency." + effect.getAmplifier()));
            }

            MutableComponent line = Component.translatable(EFFECT_TOOLTIP_KEY, effectName,
                    formatEffectDuration(effect.getDuration()), formatEffectChance(entry.getSecond()));
            tooltips.add(line.withStyle(getEffectFormatting(effect.getEffect())));
        }
    }

    private static String formatEffectDuration(int ticks) {
        int seconds = Math.max(0, ticks / 20);
        return String.format(Locale.ROOT, "%d:%02d", seconds / 60, seconds % 60);
    }

    private static String formatEffectChance(float chance) {
        return Math.round(Math.min(1.0F, Math.max(0.0F, chance)) * 100.0F) + "%";
    }

    private static ChatFormatting getEffectFormatting(MobEffect effect) {
        return effect.getCategory() == MobEffectCategory.HARMFUL ? ChatFormatting.RED : ChatFormatting.BLUE;
    }

    public static void appendQualityTooltip(ItemStack stack, List<Component> tooltip) {
        tooltip.add(Component.translatable("des.min3halla.quality", getQuality(stack)).withStyle(ChatFormatting.GOLD));
    }

    public static String getQualityName(ItemStack stack) {
        var tag = stack.getTag();
        if (tag == null || tag.getBoolean(STANDARD_TAG) || !tag.contains(SCORE_TAG, Tag.TAG_SHORT)) {
            return "standard";
        }
        short score = tag.getShort(SCORE_TAG);
        if (score < 0) {
            return "poor";
        } else if (score <= 3) {
            return "normal";
        } else if (score <= 7) {
            return "fine";
        } else if (score <= 10) {
            return "premium";
        }
        return "superb";
    }

    public static QualityTier getQualityTier(ItemStack stack) {
        return switch (getQualityName(stack)) {
            case "poor" -> QualityTier.POOR;
            case "fine" -> QualityTier.FINE;
            case "premium" -> QualityTier.PREMIUM;
            case "superb" -> QualityTier.SUPERB;
            default -> QualityTier.NORMAL;
        };
    }

    public static MutableComponent getQuality(ItemStack stack) {
        String quality = getQualityName(stack);
        ChatFormatting color = switch (quality) {
            case "poor" -> ChatFormatting.WHITE;
            case "fine" -> ChatFormatting.LIGHT_PURPLE;
            case "premium" -> ChatFormatting.GOLD;
            case "superb" -> ChatFormatting.RED;
            default -> ChatFormatting.AQUA;
        };
        return Component.translatable("des.min3halla.quality." + quality).withStyle(color);
    }

    /**
     * 评级对应的属性倍率：multiplier 作用于正面效果的时长/概率以及营养饱和度，amplifierBonus 作用于正面效果等级。
     */
    public enum QualityTier {
        POOR(0.5F, -1),
        NORMAL(1.0F, 0),
        FINE(1.5F, 0),
        PREMIUM(2.0F, 1),
        SUPERB(3.5F, 2);

        private final float multiplier;
        private final int amplifierBonus;

        QualityTier(float multiplier, int amplifierBonus) {
            this.multiplier = multiplier;
            this.amplifierBonus = amplifierBonus;
        }

        public float multiplier() {
            return this.multiplier;
        }

        public int amplifierBonus() {
            return this.amplifierBonus;
        }
    }

    protected void makeTagTooltip(ItemStack stack, List<Component> tooltips) {
        if (!Screen.hasShiftDown()) {
            return;
        }

        List<MutableComponent> temp = new ArrayList<>();
        // Flavor
        MutableComponent flavor = null;
        if (stack.is(MHTags.Items.FLAVOR_SWEET)) {
            flavor = Component.translatable("des.min3halla.flavor.sweet");
        } else if (stack.is(MHTags.Items.FLAVOR_SPICY)) {
            flavor = Component.translatable("des.min3halla.flavor.spicy");
        } else if (stack.is(MHTags.Items.FLAVOR_SOUR)) {
            flavor = Component.translatable("des.min3halla.flavor.sour");
        } else if (stack.is(MHTags.Items.FLAVOR_BITTER)) {
            flavor = Component.translatable("des.min3halla.flavor.bitter");
        } else if (stack.is(MHTags.Items.FLAVOR_BUBBLY)) {
            flavor = Component.translatable("des.min3halla.flavor.bubbly");
        }
        if (flavor != null) {
            temp.add(flavor);
        }

        // Type
        MutableComponent type = null;
        if (stack.is(MHTags.Items.TYPE_CLASSIC)) {
            type = Component.translatable("des.min3halla.type.classic");
        } else if (stack.is(MHTags.Items.TYPE_CLASSY)) {
            type = Component.translatable("des.min3halla.type.classy");
        } else if (stack.is(MHTags.Items.TYPE_GIRLY)) {
            type = Component.translatable("des.min3halla.type.girly");
        } else if (stack.is(MHTags.Items.TYPE_MANLY)) {
            type = Component.translatable("des.min3halla.type.manly");
        } else if (stack.is(MHTags.Items.TYPE_PROMO)) {
            type = Component.translatable("des.min3halla.type.promo");
        }
        if (type != null) {
            temp.add(type);
        }

        // Secondary Type
        MutableComponent secondaryType = null;
        if (stack.is(MHTags.Items.SECONDARY_BLAND)) {
            secondaryType = Component.translatable("des.min3halla.secondary.bland");
        } else if (stack.is(MHTags.Items.SECONDARY_BURNING)) {
            secondaryType = Component.translatable("des.min3halla.secondary.burning");
        } else if (stack.is(MHTags.Items.SECONDARY_HAPPY)) {
            secondaryType = Component.translatable("des.min3halla.secondary.happy");
        } else if (stack.is(MHTags.Items.SECONDARY_SOBERING)) {
            secondaryType = Component.translatable("des.min3halla.secondary.sobering");
        } else if (stack.is(MHTags.Items.SECONDARY_SOFT)) {
            secondaryType = Component.translatable("des.min3halla.secondary.soft");
        } else if (stack.is(MHTags.Items.SECONDARY_STRONG)) {
            secondaryType = Component.translatable("des.min3halla.secondary.strong");
        } else if (stack.is(MHTags.Items.SECONDARY_VINTAGE)) {
            secondaryType = Component.translatable("des.min3halla.secondary.vintage");
        }
        if (secondaryType != null) {
            temp.add(secondaryType);
        }

        if (temp.isEmpty()) return;
        MutableComponent result = temp.get(0);
        for (int i = 1; i < temp.size(); i++) {
            result.append(", ").append(temp.get(i));
        }

        tooltips.add(result.withStyle(ChatFormatting.YELLOW));
    }

    private int karmotrinePortions(ItemStack stack) {
        // 自选酒精的 NBT 已记录整杯的实际投料量。
        if (alcohol == -1) {
            var tag = stack.getTag();
            return tag == null ? 0 : Math.max(0, tag.getInt("Alcohol"));
        }
        return isBig(stack) ? alcohol * 2 : alcohol;
    }

    @Override
    public ItemStack finishUsingItem(ItemStack pStack, Level pLevel, LivingEntity pLivingEntity) {
        int portions = karmotrinePortions(pStack);
        if (alcohol == -1 && !pLevel.isClientSide && pLevel.random.nextDouble() < portions * 0.1) {
            pLivingEntity.addEffect(new MobEffectInstance(MobEffects.CONFUSION, 300, 0));
        }
        ItemStack itemstack = super.finishUsingItem(pStack, pLevel, pLivingEntity);
        if (portions > 0 && pLivingEntity instanceof ServerPlayer player) {
            player.getCapability(AlcoholConcentration.CAPABILITY).ifPresent(value -> value.drink(player, portions));
        }
        ItemStack result = new ItemStack(MHItems.WINE_GLASS.get());

        if (itemstack.isEmpty()) {
            return result;
        } else {
            if (pLivingEntity instanceof Player player) {
                if (!player.getAbilities().instabuild && !player.getInventory().add(result)) {
                    player.drop(result, false);
                }
            }
            return itemstack;
        }
    }

    @Override
    public SoundEvent getEatingSound() {
        return SoundEvents.GENERIC_DRINK;
    }

    @Override
    public UseAnim getUseAnimation(ItemStack pStack) {
        return UseAnim.DRINK;
    }
}
