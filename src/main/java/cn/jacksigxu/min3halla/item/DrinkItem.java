package cn.jacksigxu.min3halla.item;

import cn.jacksigxu.min3halla.init.MHBlocks;
import cn.jacksigxu.min3halla.init.MHItems;
import cn.jacksigxu.min3halla.init.MHTags;
import cn.jacksigxu.min3halla.tool.TooltipTool;
import com.mojang.datafixers.util.Pair;
import net.minecraft.ChatFormatting;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.nbt.Tag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.UseAnim;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class DrinkItem extends PlaceableFoodItem {

    public static final String SCORE_TAG = "Score";
    public static final String STANDARD_TAG = "Standard";

    // 效果提示行的格式：<效果名 + 等级> (<时长>) <概率>
    public static final String EFFECT_TOOLTIP_KEY = "des.min3halla.drink_effect";

    // 默认为0，设置为-1表示这是任意酒精度的饮品
    protected int alcohol;

    // TODO 删掉带有默认block的方法
    public DrinkItem(FoodProperties foodProperties) {
        this(MHBlocks.FRIED_RICE_BLOCK.get(), foodProperties, 0);
    }

    public DrinkItem(Block block, FoodProperties foodProperties) {
        this(block, foodProperties, 0);
    }

    public DrinkItem(FoodProperties foodProperties, int alcohol) {
        this(MHBlocks.FRIED_RICE_BLOCK.get(), foodProperties, alcohol);
    }

    public DrinkItem(Block block, FoodProperties foodProperties, int alcohol) {
        super(block, new Properties().food(foodProperties).stacksTo(16));
        this.alcohol = alcohol;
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
        if (isBig(stack)) {
            var food = super.getFoodProperties(stack, entity);
            var properties = new FoodProperties.Builder();
            if (food != null) {
                properties.nutrition(food.getNutrition() * 2).saturationMod(food.getSaturationModifier());
                if (food.canAlwaysEat()) {
                    properties.alwaysEat();
                }
                if (food.isMeat()) {
                    properties.meat();
                }
                for (var effect : food.getEffects()) {
                    properties.effect(effect::getFirst, Math.min(1, effect.getSecond() * 2));
                }
                return properties.build();
            }
        }

        return super.getFoodProperties(stack, entity);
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

    public static MutableComponent getQuality(ItemStack stack) {
        var tag = stack.getTag();
        if (tag == null || tag.getBoolean(STANDARD_TAG) || !tag.contains(SCORE_TAG, Tag.TAG_SHORT)) {
            return Component.translatable("des.min3halla.quality.standard").withStyle(ChatFormatting.AQUA);
        }
        short score = tag.getShort(SCORE_TAG);
        String quality = "superb";
        var color = ChatFormatting.RED;
        if (score < 0) {
            quality = "poor";
            color = ChatFormatting.WHITE;
        } else if (score <= 3) {
            quality = "normal";
            color = ChatFormatting.AQUA;
        } else if (score <= 7) {
            quality = "fine";
            color = ChatFormatting.LIGHT_PURPLE;
        } else if (score <= 10) {
            quality = "premium";
            color = ChatFormatting.GOLD;
        }
        return Component.translatable("des.min3halla.quality." + quality).withStyle(color);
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

    @Override
    public ItemStack finishUsingItem(ItemStack pStack, Level pLevel, LivingEntity pLivingEntity) {
        // 酒精含量不固定的饮品，才根据加入的酒精量进行效果的处理，固定饮品则在FoodProperties中进行处理
        if (this.alcohol == -1) {
            int alcohol = pStack.getOrCreateTag().getInt("Alcohol");

            if (!pLevel.isClientSide) {
                if (pLevel.random.nextDouble() < alcohol * 0.1) {
                    pLivingEntity.addEffect(new MobEffectInstance(MobEffects.CONFUSION, 300, 0));
                }
            }
        }

        ItemStack itemstack = super.finishUsingItem(pStack, pLevel, pLivingEntity);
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
