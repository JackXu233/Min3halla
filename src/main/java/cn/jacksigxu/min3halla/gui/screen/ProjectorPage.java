package cn.jacksigxu.min3halla.gui.screen;

import cn.jacksigxu.min3halla.init.MHTags.Items;
import cn.jacksigxu.min3halla.recipe.MixingRecipe;
import cn.jacksigxu.min3halla.recipe.ProjectorRecipes.Entry;
import net.minecraft.client.gui.Font;
import net.minecraft.client.resources.language.I18n;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.tags.TagKey;
import net.minecraft.util.FormattedCharSequence;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.crafting.Ingredient;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

public final class ProjectorPage {
    private static final String PREFIX = "gui.min3halla.projector.";
    static final List<TagKey<Item>> FLAVORS = List.of(Items.FLAVOR_SWEET, Items.FLAVOR_BITTER,
            Items.FLAVOR_SOUR, Items.FLAVOR_SPICY, Items.FLAVOR_BUBBLY);
    static final List<TagKey<Item>> TYPES = List.of(Items.TYPE_GIRLY, Items.TYPE_MANLY,
            Items.TYPE_CLASSIC, Items.TYPE_CLASSY, Items.TYPE_PROMO);
    static final List<TagKey<Item>> SECONDARY = List.of(Items.SECONDARY_BLAND, Items.SECONDARY_BURNING,
            Items.SECONDARY_HAPPY, Items.SECONDARY_SOBERING, Items.SECONDARY_SOFT,
            Items.SECONDARY_STRONG, Items.SECONDARY_VINTAGE);
    private static final int[] COLORS = {0xff3658, 0xffdc21, 0x65ec59, 0xa893ff, 0x21dbe5};

    public record Line(FormattedCharSequence text, int x, int y, float scale) {}

    private final Font font;
    private final List<Line> lines = new ArrayList<>();

    public List<Line> lines() { return lines; }

    static Component description(Entry entry) {
        String key = "des." + entry.id().getNamespace() + "." + entry.id().getPath();
        return I18n.exists(key) ? Component.translatable(key) : Component.empty();
    }

    public ProjectorPage(Font font, Entry entry) {
        this.font = font;
        MixingRecipe r = entry.recipe();
        Component title = entry.output().getHoverName().copy().withStyle(net.minecraft.ChatFormatting.BOLD);
        lines.add(new Line(title.getVisualOrderText(), 34, 43, Math.min(1.5F, 282F / Math.max(1, font.width(title)))));
        List<Component> parts = new ArrayList<>();
        int[] amounts = {r.ade, r.bex, r.pwd, r.fla, r.kar};
        var ingredients = r.getIngredients();
        for (int i = 0; i < amounts.length; i++) {
            if (amounts[i] == 0) continue;
            Component amount = amounts[i] == -1 ? tr("optional") : Component.literal(Integer.toString(amounts[i]));
            int color = COLORS[i];
            parts.add(amount.copy().append(" ").append(ingredients.get(i).getItems()[0].getHoverName())
                    .withStyle(style -> style.withColor(color)));
        }
        addIngredient(parts, r.dye);
        addIngredient(parts, r.extra);
        if (r.ice) parts.add(Component.translatable("des.min3halla.shaker.ice"));
        if (r.age) parts.add(Component.translatable("des.min3halla.shaker.aged"));
        Component method = Component.translatable("des.min3halla.shaker_pot." + (r.blend ? "blend" : "mix"));
        int y = paragraph(tr("instructions", join(parts), method), 34, 68, 284, 42);
        y = paragraph(description(entry), 34, y + 10, 284, 36);
        List<Component> traits = new ArrayList<>();
        for (var group : List.of(FLAVORS, TYPES, SECONDARY)) {
            for (var tag : group) if (entry.output().is(tag)) traits.add(tagName(tag));
        }
        if (!traits.isEmpty()) paragraph(join(traits), 34, y + 8, 284, 16);
    }

    private static void addIngredient(List<Component> parts, Ingredient ingredient) {
        if (ingredient.isEmpty()) return;
        var options = Arrays.stream(ingredient.getItems()).map(stack -> stack.getHoverName().getString()).toList();
        parts.add(Component.literal(options.isEmpty() ? "?" : String.join(" / ", options)));
    }

    private static Component join(List<Component> parts) {
        MutableComponent text = Component.empty();
        for (int i = 0; i < parts.size(); i++) {
            if (i > 0) text.append(tr("separator"));
            text.append(parts.get(i));
        }
        return text;
    }

    static Component tagName(TagKey<Item> tag) {
        return Component.translatable("des.min3halla." + tag.location().getPath().replace('/', '.'));
    }

    static MutableComponent tr(String key, Object... args) {
        return Component.translatable(PREFIX + key, args);
    }

    private int paragraph(Component text, int x, int y, int maxWidth, int maxHeight) {
        float fit = 1;
        var wrapped = font.split(text, maxWidth);
        while (wrapped.size() * 12 * fit > maxHeight) {
            fit *= 0.9F;
            wrapped = font.split(text, (int) (maxWidth / fit));
        }
        for (int i = 0; i < wrapped.size(); i++) {
            lines.add(new Line(wrapped.get(i), x, y + Math.round(i * 12 * fit), fit));
        }
        return y + (int) Math.ceil(wrapped.size() * 12 * fit);
    }
}
