package cn.jacksigxu.min3halla.compat.kubejs;

import cn.jacksigxu.min3halla.MHMod;
import cn.jacksigxu.min3halla.compat.kubejs.recipe.MixingRecipeSchema;
import cn.jacksigxu.min3halla.init.MHRecipes;
import dev.latvian.mods.kubejs.KubeJSPlugin;
import dev.latvian.mods.kubejs.recipe.schema.RegisterRecipeSchemasEvent;

public class MHKubeJSPlugin extends KubeJSPlugin {

    @Override
    public void registerRecipeSchemas(RegisterRecipeSchemasEvent event) {
        event.namespace(MHMod.MOD_ID).register(MHRecipes.MIXING_SERIALIZER.getId().getPath(), MixingRecipeSchema.SCHEMA);
    }
}
