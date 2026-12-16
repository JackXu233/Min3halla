package cn.jacksigxu.min3halla.gui.screen;

import cn.jacksigxu.min3halla.MHMod;
import cn.jacksigxu.min3halla.block.entity.RecipeProjectorBlockEntity;
import cn.jacksigxu.min3halla.init.MHItems;
import cn.jacksigxu.min3halla.network.MHNetwork;
import cn.jacksigxu.min3halla.network.message.ProjectorPageMessage;
import cn.jacksigxu.min3halla.recipe.ProjectorRecipes;
import cn.jacksigxu.min3halla.recipe.ProjectorRecipes.Entry;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Player;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.function.Predicate;

import static cn.jacksigxu.min3halla.gui.screen.ProjectorPage.*;

public final class RecipeProjectorScreen extends Screen {
    private static final ResourceLocation TEXTURE = MHMod.loc("textures/gui/recipe_projector.png");
    private static final int ROWS = 6;
    // 显式列出原作饮品，避免依赖运行时的物品数字 ID 或注册顺序。
    private static final Set<ResourceLocation> ORIGINAL_DRINKS = Set.of(
            MHItems.BAD_TOUCH.getId(), MHItems.BEER.getId(), MHItems.BLEEDING_JANE.getId(),
            MHItems.BLOOM_LIGHT.getId(), MHItems.BLUE_FAIRY.getId(), MHItems.BRANDTINI.getId(),
            MHItems.COBALT_VELVET.getId(), MHItems.CREVICE_SPIKE.getId(), MHItems.FLAMING_MOAI.getId(),
            MHItems.FLUFFY_DREAM.getId(), MHItems.FRINGE_WEAVER.getId(), MHItems.FROTHY_WATER.getId(),
            MHItems.GRIZZLY_TEMPLE.getId(), MHItems.GUT_PUNCH.getId(), MHItems.MARSBLAST.getId(),
            MHItems.MERCURYBLAST.getId(), MHItems.MOONBLAST.getId(), MHItems.PIANO_MAN.getId(),
            MHItems.PIANO_WOMAN.getId(), MHItems.PILE_DRIVER.getId(), MHItems.SPARKLE_STAR.getId(),
            MHItems.SUGAR_RUSH.getId(), MHItems.SUNSHINE_CLOUD.getId(), MHItems.SUPLEX.getId(),
            MHItems.ZEN_STAR.getId(), MHItems.MULAN_TEA.getId(), MHItems.A_FEDORA.getId(),
            MHItems.RUM.getId(), MHItems.ABSINTHE.getId());
    private enum Tab { NAME, FLAVOR, TYPE, BOTTLED }

    private record Hit(int x, int y, int w, int h, Runnable action) {
        boolean contains(double mx, double my) {
            return mx >= x && mx < x + w && my >= y && my < y + h;
        }
    }

    private final Component playerName;
    private final List<Entry> recipes;
    private final RecipeProjectorBlockEntity projector;
    private final List<Entry> bottles;
    private final List<String> initials;
    private final List<Hit> hits = new ArrayList<>();
    private List<Entry> results = List.of();
    private Tab tab;
    private int selection = -1, detail = -1, page, pressed;
    private float scale;
    private double mx, my;

    public static void open(Player player, RecipeProjectorBlockEntity projector) {
        Minecraft.getInstance().setScreen(new RecipeProjectorScreen(player, projector));
    }

    private RecipeProjectorScreen(Player player, RecipeProjectorBlockEntity projector) {
        super(Component.translatable("block.min3halla.recipe_projector"));
        this.projector = projector;
        playerName = projector.owner().isEmpty() ? player.getName() : Component.literal(projector.owner());
        var catalog = ProjectorRecipes.read(player.level());
        recipes = catalog.regular();
        bottles = catalog.bottles();
        initials = recipes.stream().map(Entry::initial).distinct().toList();
        if (projector.hasPage() && !catalog.list(projector.bottled()).isEmpty()) {
            tab = projector.bottled() ? Tab.BOTTLED : Tab.NAME;
            detail = catalog.checkedPage(projector.bottled(), projector.page());
        }
    }

    @Override
    public void tick() {
        if (!projector.active() || minecraft.player == null
                || !projector.getBlockPos().closerToCenterThan(minecraft.player.position(), 8)) onClose();
    }

    private void showDetail(int index) {
        detail = index;
        MHNetwork.CHANNEL.sendToServer(new ProjectorPageMessage(projector.getBlockPos(), tab == Tab.BOTTLED, index));
    }

    @Override
    protected void init() {
        scale = Math.min(1F, Math.min(width / 352F, height / 232F));
        hits.clear();
    }

    @Override
    public boolean keyPressed(int keyCode, int scanCode, int modifiers) {
        if (minecraft.options.keyInventory.matches(keyCode, scanCode)) {
            onClose();
            return true;
        }
        return super.keyPressed(keyCode, scanCode, modifiers);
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
        var tags = tab == Tab.FLAVOR ? FLAVORS : TYPES;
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
                    ? entry.initial().equals(initials.get(index)) : entry.output().is(tags.get(index))));
            label(g, text, x, y, cell - 4, hover || selection == i ? 0xffffff : 0x888888);
        }
        if (selection < 0) return;
        boolean showIds = names && !"en_us".equals(minecraft.getLanguageManager().getSelected());
        if (results.isEmpty()) label(g, tr("empty"), 180, 56, 136, 0x888888);
        for (int i = 0; i < ROWS && page * ROWS + i < results.size(); i++) {
            Entry entry = results.get(page * ROWS + i);
            int y = 48 + i * 23;
            boolean hover = hit(177, y - 5, 148, 22, () -> showDetail(recipes.indexOf(entry)));
            boolean annotated = showIds && !ORIGINAL_DRINKS.contains(entry.id());
            label(g, entry.output().getHoverName(), 180, annotated ? y - 4 : y, 142, hover ? 0xffffff : 0x888888);
            if (annotated) {
                label(g, Component.literal("(" + entry.id().getPath() + ")"), 180, y + 6, 142,
                        hover ? 0xcccccc : 0x777777);
            }
        }
        if (results.size() > ROWS) pager(g, page, (results.size() + ROWS - 1) / ROWS);
    }

    private void renderBottles(GuiGraphics g) {
        if (bottles.isEmpty()) label(g, tr("empty"), 42, 52, 250, 0x888888);
        for (Entry entry : bottles) {
            int i = ProjectorRecipes.bottleOrder().indexOf(entry.output().getItem());
            int x = 33 + i % 2 * 148;
            int y = 43 + i / 2 * 70;
            boolean hover = hit(x, y, 138, 60, () -> showDetail(bottles.indexOf(entry)));
            g.renderOutline(x, y, 138, 60, hover ? 0xfff6bc52 : 0xffffffff);
            g.pose().pushPose();
            g.pose().translate(x + 4, y + 14, 0);
            g.pose().scale(2, 2, 1);
            g.renderItem(entry.output(), 0, 0);
            g.pose().popPose();
            label(g, entry.output().getHoverName(), x + 39, y + 9, 94, 0xffffff);
            paragraph(g, description(entry), x + 39, y + 22, 94, 36);
        }
    }

    private void renderDetail(GuiGraphics g, Entry entry) {
        for (var line : new ProjectorPage(font, entry).lines()) {
            g.pose().pushPose();
            g.pose().translate(line.x(), line.y(), 0);
            g.pose().scale(line.scale(), line.scale(), 1);
            g.drawString(font, line.text(), 0, 0, 0xffffff, false);
            g.pose().popPose();
        }
        pager(g, detail, detailRecipes().size());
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
                if (detail >= 0) showDetail(next);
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
