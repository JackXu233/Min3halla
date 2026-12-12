package cn.jacksigxu.min3halla.recipe;

import cn.jacksigxu.min3halla.init.MHItems;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraftforge.registries.ForgeRegistries;

import java.util.Comparator;
import java.util.List;
import java.util.Locale;

public record ProjectorRecipes(List<Entry> regular, List<Entry> bottles) {
    public record Entry(MixingRecipe recipe, ItemStack output, ResourceLocation id) {
        public String initial() {
            return id.getPath().substring(0, 1).toUpperCase(Locale.ROOT);
        }
    }

    public static List<Item> bottleOrder() {
        return List.of(MHItems.ABSINTHE.get(), MHItems.RUM.get(), MHItems.A_FEDORA.get(), MHItems.MULAN_TEA.get());
    }

    public static ProjectorRecipes read(Level level) {
        var order = bottleOrder();
        var entries = level.getRecipeManager().getAllRecipesFor(MixingRecipe.Type.INSTANCE).stream()
                .filter(recipe -> !recipe.big)
                .map(recipe -> {
                    ItemStack output = recipe.getResultItem(level.registryAccess());
                    return new Entry(recipe, output, ForgeRegistries.ITEMS.getKey(output.getItem()));
                })
                .filter(entry -> !entry.output.isEmpty() && entry.id != null && !entry.output.is(MHItems.FLAMING_MOAI.get()))
                .sorted(Comparator.comparing((Entry entry) -> entry.id.getPath())
                        .thenComparing(entry -> entry.recipe.getId()))
                .toList();
        return new ProjectorRecipes(
                entries.stream().filter(entry -> !order.contains(entry.output.getItem())).toList(),
                order.stream().flatMap(item -> entries.stream().filter(entry -> entry.output.is(item)).limit(1)).toList());
    }

    public List<Entry> list(boolean bottled) {
        return bottled ? bottles : regular;
    }

    public int checkedPage(boolean bottled, int index) {
        return index >= 0 && index < list(bottled).size() ? index : 0;
    }
}
