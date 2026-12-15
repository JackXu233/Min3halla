package cn.jacksigxu.min3halla.gui.screen;

import cn.jacksigxu.min3halla.init.MHTags.Items;
import cn.jacksigxu.min3halla.recipe.MixingRecipe;
import cn.jacksigxu.min3halla.recipe.ProjectorRecipes.Entry;
import net.minecraft.ChatFormatting;
import net.minecraft.client.gui.Font;
import net.minecraft.client.resources.language.I18n;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.network.chat.Style;
import net.minecraft.tags.TagKey;
import net.minecraft.util.FormattedCharSequence;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.crafting.Ingredient;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;
import java.util.function.IntFunction;
import java.util.regex.Pattern;

public final class ProjectorPage {
    private static final String PREFIX = "gui.min3halla.projector.";
    private static final Pattern RECIPE_BREAK = Pattern.compile("[、，。,.] *|^和$| and | with ");
    static final List<TagKey<Item>> FLAVORS = List.of(Items.FLAVOR_SWEET, Items.FLAVOR_BITTER,
            Items.FLAVOR_SOUR, Items.FLAVOR_SPICY, Items.FLAVOR_BUBBLY);
    static final List<TagKey<Item>> TYPES = List.of(Items.TYPE_GIRLY, Items.TYPE_MANLY,
            Items.TYPE_CLASSIC, Items.TYPE_CLASSY, Items.TYPE_PROMO);
    static final List<TagKey<Item>> SECONDARY = List.of(Items.SECONDARY_BLAND, Items.SECONDARY_BURNING,
            Items.SECONDARY_HAPPY, Items.SECONDARY_SOBERING, Items.SECONDARY_SOFT,
            Items.SECONDARY_STRONG, Items.SECONDARY_VINTAGE);
    private static final int[] COLORS = {0xff0229, 0xffdf21, 0x87b3ff, 0xacdf69, 0x3ce2e2};

    public record Line(FormattedCharSequence text, int x, int y, float scale) {
    }

    private final Font font;
    private final List<Line> lines = new ArrayList<>();

    public List<Line> lines() {
        return lines;
    }

    static Component description(Entry entry) {
        String key = "des." + entry.id().getNamespace() + "." + entry.id().getPath();
        return I18n.exists(key) ? Component.translatable(key) : Component.empty();
    }

    public ProjectorPage(Font font, Entry entry) {
        this.font = font;
        Component title = entry.output().getHoverName().copy().withStyle(ChatFormatting.BOLD);
        lines.add(new Line(title.getVisualOrderText(), 34, 43, Math.min(1.5F, 282F / Math.max(1, font.width(title)))));
        var chunks = recipeChunks(instructions(entry));
        int widest = chunks.stream().mapToInt(font::width).max().orElse(0);
        int y = paragraph(width -> wrapRecipe(chunks, width), 34, 68, 284, 42, widest);
        boolean blend = entry.recipe().blend;
        if (blend) y = paragraph(tr("blend_hint"), 34, y + 6, 284, 12);
        y = paragraph(description(entry), 34, y + 8, 284, blend ? 30 : 36);
        List<Component> traits = new ArrayList<>();
        for (var group : List.of(FLAVORS, TYPES, SECONDARY)) {
            for (var tag : group) if (entry.output().is(tag)) traits.add(tagName(tag));
        }
        if (!traits.isEmpty()) paragraph(tr("traits", join(traits, "separator")), 34, y + 6, 284, 12);
    }

    private static List<Component> baseIngredients(MixingRecipe r) {
        int[] amounts = {r.ade, r.bex, r.pwd, r.fla, r.kar};
        if (r.ade > 0 && Arrays.stream(amounts).allMatch(amount -> amount == r.ade)) {
            return List.of(tr("each_ingredient", r.ade));
        }
        List<Component> required = new ArrayList<>();
        List<Component> optional = new ArrayList<>();
        var ingredients = r.getIngredients();
        for (int i = 0; i < amounts.length; i++) {
            if (amounts[i] == 0) continue;
            Component name = ingredients.get(i).getItems()[0].getHoverName();
            int color = COLORS[i];
            if (amounts[i] == -1) {
                optional.add(tr("optional", name).withStyle(style -> style.withColor(color)));
            } else {
                required.add(Component.literal(amounts[i] + " ").append(name).withStyle(style -> style.withColor(color)));
            }
        }
        if (optional.isEmpty()) return required;
        if (required.isEmpty()) return optional;
        return List.of(tr("with_optional", join(required, "before_optional"), join(optional, "and")));
    }

    private static Component instructions(Entry entry) {
        MixingRecipe r = entry.recipe();
        var parts = baseIngredients(r);
        MutableComponent steps = Component.empty();
        if (r.age) steps.append(tr(r.ice ? "aged_before_ice" : "aged"));
        if (r.ice) steps.append(tr("ice"));

        Component additions = Component.empty();
        if (!r.dye.isEmpty() && !r.extra.isEmpty()) {
            additions = tr("dye_and_extra", options(r.dye), options(r.extra));
        } else if (!r.dye.isEmpty()) {
            additions = tr("dye", options(r.dye));
        } else if (!r.extra.isEmpty()) {
            additions = tr("extra", options(r.extra));
        }
        return tr(parts.isEmpty() ? "no_base" : "instructions", entry.output().getHoverName(), join(parts, "and"), steps,
                additions, tr(r.blend ? "blended" : "mixed"));
    }

    private static Component options(Ingredient ingredient) {
        var options = Arrays.stream(ingredient.getItems()).map(stack -> stack.getHoverName().getString()).toList();
        return Component.literal(options.isEmpty() ? "?" : String.join(" / ", options));
    }

    private static Component join(List<Component> parts, String lastSeparator) {
        MutableComponent text = Component.empty();
        for (int i = 0; i < parts.size(); i++) {
            if (i > 0) text.append(tr(i == parts.size() - 1 ? lastSeparator : "separator"));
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

    // 分隔符留在前一项末尾。按样式片段遍历，保留原料颜色和名称中的空格。
    private static List<MutableComponent> recipeChunks(Component text) {
        List<MutableComponent> chunks = new ArrayList<>();
        chunks.add(Component.empty());
        text.visit((style, value) -> {
            var matcher = RECIPE_BREAK.matcher(value);
            int start = 0;
            while (matcher.find()) {
                chunks.get(chunks.size() - 1).append(Component.literal(value.substring(start, matcher.end())).setStyle(style));
                chunks.add(Component.empty());
                start = matcher.end();
            }
            if (start < value.length()) {
                chunks.get(chunks.size() - 1).append(Component.literal(value.substring(start)).setStyle(style));
            }
            return Optional.empty();
        }, Style.EMPTY);
        if (chunks.get(chunks.size() - 1).getSiblings().isEmpty()) chunks.remove(chunks.size() - 1);
        return chunks;
    }

    private List<FormattedCharSequence> wrapRecipe(List<MutableComponent> chunks, int width) {
        List<FormattedCharSequence> result = new ArrayList<>();
        MutableComponent line = Component.empty();
        int used = 0;
        for (var chunk : chunks) {
            int size = font.width(chunk);
            if (used > 0 && used + size > width) {
                result.add(line.getVisualOrderText());
                line = Component.empty();
                used = 0;
            }
            line.append(chunk);
            used += size;
        }
        if (used > 0) result.add(line.getVisualOrderText());
        return result;
    }

    private int paragraph(Component text, int x, int y, int maxWidth, int maxHeight) {
        return paragraph(width -> font.split(text, width), x, y, maxWidth, maxHeight, 0);
    }

    private int paragraph(IntFunction<List<FormattedCharSequence>> wrap, int x, int y, int maxWidth, int maxHeight,
                          int minLineWidth) {
        int width = Math.max(maxWidth, minLineWidth);
        float fit = (float) maxWidth / width;
        var wrapped = wrap.apply(width);
        while (wrapped.size() * 12 * fit > maxHeight) {
            fit *= 0.9F;
            wrapped = wrap.apply((int) (maxWidth / fit));
        }
        for (int i = 0; i < wrapped.size(); i++) {
            lines.add(new Line(wrapped.get(i), x, y + Math.round(i * 12 * fit), fit));
        }
        return y + (int) Math.ceil(wrapped.size() * 12 * fit);
    }
}
