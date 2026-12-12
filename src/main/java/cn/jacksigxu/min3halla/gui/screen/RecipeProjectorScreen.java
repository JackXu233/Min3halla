package cn.jacksigxu.min3halla.gui.screen;

import cn.jacksigxu.min3halla.MHMod;
import cn.jacksigxu.min3halla.init.MHItems;
import cn.jacksigxu.min3halla.init.MHTags.Items;
import cn.jacksigxu.min3halla.recipe.MixingRecipe;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.resources.language.I18n;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraftforge.registries.ForgeRegistries;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;
import java.util.List;
import java.util.function.Predicate;

public final class RecipeProjectorScreen extends Screen {
    private static final ResourceLocation TEXTURE = MHMod.loc("textures/gui/recipe_projector.png");
    private static final String PREFIX = "gui.min3halla.projector.";
    private static final List<TagKey<Item>> FLAVORS = List.of(Items.FLAVOR_SWEET, Items.FLAVOR_BITTER,
            Items.FLAVOR_SOUR, Items.FLAVOR_SPICY, Items.FLAVOR_BUBBLY);
    private static final List<TagKey<Item>> TYPES = List.of(Items.TYPE_GIRLY, Items.TYPE_MANLY,
            Items.TYPE_CLASSIC, Items.TYPE_CLASSY, Items.TYPE_PROMO);
    private static final List<TagKey<Item>> SECONDARY = List.of(Items.SECONDARY_BLAND, Items.SECONDARY_BURNING,
            Items.SECONDARY_HAPPY, Items.SECONDARY_SOBERING, Items.SECONDARY_SOFT,
            Items.SECONDARY_STRONG, Items.SECONDARY_VINTAGE);
    private static final int[] COLORS = {0xff3658, 0xffdc21, 0x65ec59, 0xa893ff, 0x21dbe5};
    private static final int ROWS = 5;
    private enum Tab { NAME, FLAVOR, TYPE, BOTTLED }

    private record Entry(MixingRecipe recipe, ItemStack output, ResourceLocation id) {
        String initial() {
            return id.getPath().substring(0, 1).toUpperCase(java.util.Locale.ROOT);
        }

        Component description() {
            String key = "des." + id.getNamespace() + "." + id.getPath();
            return I18n.exists(key) ? Component.translatable(key) : Component.empty();
        }
    }

    private record Hit(int x, int y, int w, int h, Runnable action) {
        boolean contains(double mx, double my) {
            return mx >= x && mx < x + w && my >= y && my < y + h;
        }
    }

    private final Component playerName;
    private final List<Entry> recipes;
    private final List<Item> bottleOrder = List.of(MHItems.ABSINTHE.get(), MHItems.RUM.get(),
            MHItems.A_FEDORA.get(), MHItems.MULAN_TEA.get());
    private final List<Entry> bottles;
    private final List<String> initials;
    private final List<Hit> hits = new ArrayList<>();
    private List<Entry> results = List.of();
    private Tab tab;
    private int selection = -1, detail = -1, page, pressed;
    private float scale;
    private double mx, my;

    public static void open(Player player) {
        Minecraft.getInstance().setScreen(new RecipeProjectorScreen(player));
    }

    private RecipeProjectorScreen(Player player) {
        super(Component.translatable("block.min3halla.recipe_projector"));
        playerName = player.getName();
        var level = player.level();
        var entries = level.getRecipeManager().getAllRecipesFor(MixingRecipe.Type.INSTANCE).stream()
                .filter(recipe -> !recipe.big)
                .map(recipe -> {
                    ItemStack output = recipe.getResultItem(level.registryAccess());
                    return new Entry(recipe, output, ForgeRegistries.ITEMS.getKey(output.getItem()));
                })
                .filter(entry -> !entry.output.isEmpty() && entry.id != null)
                .filter(entry -> !entry.output.is(MHItems.FLAMING_MOAI.get()))
                .sorted(Comparator.comparing((Entry entry) -> entry.id.getPath())
                        .thenComparing(entry -> entry.recipe.getId()))
                .toList();
        recipes = entries.stream().filter(entry -> !bottleOrder.contains(entry.output.getItem())).toList();
        bottles = bottleOrder.stream()
                .flatMap(item -> entries.stream().filter(entry -> entry.output.is(item)).limit(1))
                .toList();
        initials = recipes.stream().map(Entry::initial).distinct().toList();
    }

    @Override
    protected void init() {
        scale = Math.min(1F, Math.min(width / 352F, height / 232F));
        hits.clear();
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }

    private void select(int index, Predicate<Entry> filter) {
        selection = index;
        page = 0;
        results = recipes.stream().filter(filter).toList();
    }

    private void switchTab(Tab next) {
        tab = next;
        detail = -1;
        selection = -1;
        page = 0;
        results = List.of();
    }

    private List<Entry> detailRecipes() {
        return tab == Tab.BOTTLED ? bottles : recipes;
    }

    @Override
    public void render(GuiGraphics g, int mouseX, int mouseY, float partialTick) {
        renderBackground(g);
        hits.clear();
        float left = (width - 352 * scale) / 2;
        float top = (height - 232 * scale) / 2;
        mx = (mouseX - left) / scale;
        my = (mouseY - top) / scale;
        g.pose().pushPose();
        g.pose().translate(left, top, 0);
        g.pose().scale(scale, scale, 1);
        sprite(g, 0, 0, 0, 0, 176, 116);
        int x = 22;
        for (Tab next : Tab.values()) {
            int w = next == Tab.BOTTLED ? 92 : 72;
            boolean hover = hit(x, 12, w, 16, () -> switchTab(next));
            boolean active = hover || tab == next && detail < 0;
            if (active) sprite(g, x, 12, 0, 117, w / 2, 8);
            label(g, tr(next.name().toLowerCase(java.util.Locale.ROOT)), x + 4, 16, w - 8, active ? 0xffffff : 0);
            x += w;
        }
        if (detail >= 0) renderDetail(g, detailRecipes().get(detail));
        else if (tab == null) {
            sprite(g, 43, 46, 0, 147, 77, 74);
            label(g, tr("welcome", playerName), 218, 93, 105, 0xffffff);
            paragraph(g, tr("hint"), 218, 121, 105, 55);
        } else if (tab == Tab.BOTTLED) renderBottles(g);
        else renderSearch(g);
        g.pose().popPose();
    }

    private void renderSearch(GuiGraphics g) {
        label(g, tr("search", tr(tab.name().toLowerCase(java.util.Locale.ROOT))), 36, 48, 130, 0xffffff);
        List<TagKey<Item>> tags = tab == Tab.FLAVOR ? FLAVORS : TYPES;
        boolean names = tab == Tab.NAME;
        int count = names ? initials.size() : tags.size();
        int columns = names ? Math.max(2, (count + 4) / 5) : 1;
        int cell = 120 / columns;
        for (int i = 0; i < count; i++) {
            int index = i;
            int x = 48 + i % columns * cell;
            int y = 80 + i / columns * 24;
            Component text = names ? Component.literal(initials.get(i)) : tr("category", tagName(tags.get(i)));
            boolean hover = hit(x - 3, y - 5, cell, 20, () -> select(index, entry -> names
                    ? entry.initial().equals(initials.get(index)) : entry.output.is(tags.get(index))));
            label(g, text, x, y, cell - 4, hover || selection == i ? 0xffffff : 0x888888);
        }
        if (selection < 0) return;
        if (results.isEmpty()) label(g, tr("empty"), 180, 56, 136, 0x888888);
        for (int i = 0; i < ROWS && page * ROWS + i < results.size(); i++) {
            Entry entry = results.get(page * ROWS + i);
            int y = 56 + i * 28;
            boolean hover = hit(177, y - 5, 148, 22, () -> detail = recipes.indexOf(entry));
            label(g, entry.output.getHoverName(), 180, y, 142, hover ? 0xffffff : 0x888888);
        }
        if (results.size() > ROWS) pager(g, page, (results.size() + ROWS - 1) / ROWS);
    }

    private void renderBottles(GuiGraphics g) {
        if (bottles.isEmpty()) label(g, tr("empty"), 42, 52, 250, 0x888888);
        for (Entry entry : bottles) {
            int i = bottleOrder.indexOf(entry.output.getItem());
            int x = 33 + i % 2 * 148;
            int y = 43 + i / 2 * 70;
            boolean hover = hit(x, y, 138, 60, () -> detail = bottles.indexOf(entry));
            g.renderOutline(x, y, 138, 60, hover ? 0xfff6bc52 : 0xffffffff);
            g.pose().pushPose();
            g.pose().translate(x + 4, y + 14, 0);
            g.pose().scale(2, 2, 1);
            g.renderItem(entry.output, 0, 0);
            g.pose().popPose();
            label(g, entry.output.getHoverName(), x + 39, y + 9, 94, 0xffffff);
            paragraph(g, entry.description(), x + 39, y + 22, 94, 36);
        }
    }

    private void renderDetail(GuiGraphics g, Entry entry) {
        MixingRecipe r = entry.recipe;
        g.pose().pushPose();
        g.pose().translate(34, 43, 0);
        g.pose().scale(1.5F, 1.5F, 1);
        label(g, entry.output.getHoverName().copy().withStyle(net.minecraft.ChatFormatting.BOLD), 0, 0, 188, 0xffffff);
        g.pose().popPose();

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
        int y = paragraph(g, tr("instructions", join(parts), method), 34, 68, 284, 42);
        y = paragraph(g, entry.description(), 34, y + 10, 284, 36);
        List<Component> traits = new ArrayList<>();
        for (var group : List.of(FLAVORS, TYPES, SECONDARY)) {
            for (var tag : group) if (entry.output.is(tag)) traits.add(tagName(tag));
        }
        if (!traits.isEmpty()) paragraph(g, join(traits), 34, y + 8, 284, 16);
        pager(g, detail, detailRecipes().size());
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

    private static Component tagName(TagKey<Item> tag) {
        return Component.translatable("des.min3halla." + tag.location().getPath().replace('/', '.'));
    }

    private static MutableComponent tr(String key, Object... args) {
        return Component.translatable(PREFIX + key, args);
    }

    private void pager(GuiGraphics g, int index, int total) {
        boolean inResults = detail < 0 && tab != Tab.BOTTLED;
        int center = inResults ? 251 : 176;
        int offset = inResults ? 58 : 129;
        String number = (index + 1) + "/" + total;
        g.drawString(font, number, center - font.width(number) / 2, 192, 0xffffff, false);
        for (int direction : new int[]{-1, 1}) {
            int x = center + direction * offset;
            hit(x - 10, 186, 21, 20, () -> {
                pressed = direction;
                int next = Math.floorMod(index + direction, total);
                if (detail >= 0) detail = next;
                else page = next;
            });
            g.blit(TEXTURE, x - 6, 189 + (pressed == direction ? 1 : 0), direction < 0 ? 0 : 14, 128, 13, 14);
        }
    }

    private boolean hit(int x, int y, int w, int h, Runnable action) {
        Hit hit = new Hit(x, y, w, h, action);
        hits.add(hit);
        return hit.contains(mx, my);
    }

    @Override
    public boolean mouseClicked(double x, double y, int button) {
        if (button != 0) return false;
        for (Hit hit : hits) {
            if (hit.contains((x - width / 2.0) / scale + 176, (y - height / 2.0) / scale + 116)) {
                hit.action.run();
                hits.clear();
                return true;
            }
        }
        return false;
    }

    @Override
    public boolean mouseReleased(double x, double y, int button) {
        if (button == 0) pressed = 0;
        return super.mouseReleased(x, y, button);
    }

    private static void sprite(GuiGraphics g, int x, int y, int u, int v, int w, int h) {
        g.blit(TEXTURE, x, y, w * 2, h * 2, u, v, w, h, 256, 256);
    }

    private void label(GuiGraphics g, Component text, int x, int y, int maxWidth, int color) {
        float fit = Math.min(1F, (float) maxWidth / Math.max(1, font.width(text)));
        g.pose().pushPose();
        g.pose().translate(x, y, 0);
        g.pose().scale(fit, fit, 1);
        g.drawString(font, text, 0, 0, color, false);
        g.pose().popPose();
    }

    private int paragraph(GuiGraphics g, Component text, int x, int y, int maxWidth, int maxHeight) {
        float fit = 1;
        var lines = font.split(text, maxWidth);
        while (lines.size() * 12 * fit > maxHeight) {
            fit *= 0.9F;
            lines = font.split(text, (int) (maxWidth / fit));
        }
        g.pose().pushPose();
        g.pose().translate(x, y, 0);
        g.pose().scale(fit, fit, 1);
        for (int i = 0; i < lines.size(); i++) {
            g.drawString(font, lines.get(i), 0, i * 12, 0xffffff, false);
        }
        g.pose().popPose();
        return y + (int) Math.ceil(lines.size() * 12 * fit);
    }
}
