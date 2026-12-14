package cn.jacksigxu.min3halla.client.resource;

import cn.jacksigxu.min3halla.MHMod;
import cn.jacksigxu.min3halla.item.DrinkItem;
import cn.jacksigxu.min3halla.item.WineGlassItem;
import com.github.mcmodderanchor.simplebedrockmodel.v1.common.animation.BedrockAnimation;
import com.github.mcmodderanchor.simplebedrockmodel.v1.common.resource.pojo.BedrockAnimationFile;
import com.github.mcmodderanchor.simplebedrockmodel.v1.common.resource.pojo.BedrockModelPOJO;
import com.github.mcmodderanchor.simplebedrockmodel.v1.resource.RawResourceLoaders;
import com.github.mcmodderanchor.simplebedrockmodel.v2.common.model.baked.BakedBedrockModel;
import com.github.mcmodderanchor.simplebedrockmodel.v2.common.model.baked.BakerOptions;
import com.github.mcmodderanchor.simplebedrockmodel.v2.common.model.runtime.BakedModelInstance;
import com.mojang.logging.LogUtils;
import net.minecraft.resources.FileToIdConverter;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.server.packs.resources.SimplePreparableReloadListener;
import net.minecraft.util.profiling.ProfilerFiller;
import net.minecraftforge.registries.ForgeRegistries;
import org.jetbrains.annotations.Nullable;
import org.slf4j.Logger;

import java.io.IOException;
import java.util.HashMap;
import java.util.Map;

public final class BedrockDrinkResources extends SimplePreparableReloadListener<Map<ResourceLocation, BedrockDrinkResources.Source>> {
    public static final BedrockDrinkResources INSTANCE = new BedrockDrinkResources();

    private static final Logger LOGGER = LogUtils.getLogger();
    private static final String MODEL_DIRECTORY = "models/bedrock/block";
    private static final String MODEL_EXTENSION = ".geo.json";
    private static final FileToIdConverter MODELS = new FileToIdConverter(MODEL_DIRECTORY, MODEL_EXTENSION);
    private static final FileToIdConverter ANIMATIONS = new FileToIdConverter("animations/bedrock/block", ".animation.json");
    private static final FileToIdConverter TEXTURES = new FileToIdConverter("textures/bedrock/block", ".png");

    private static final FileToIdConverter BLOCK_TEXTURES = new FileToIdConverter("textures/block", ".png");

    private Map<ResourceLocation, DrinkModel> drinks = Map.of();

    @Nullable
    public DrinkModel get(ResourceLocation drinkId) {
        return drinks.get(drinkId);
    }

    @Override
    protected Map<ResourceLocation, Source> prepare(ResourceManager resources, ProfilerFiller profiler) {
        Map<ResourceLocation, Source> sources = new HashMap<>();
        resources.listResources(MODEL_DIRECTORY, location -> MHMod.MOD_ID.equals(location.getNamespace())
                && location.getPath().endsWith(MODEL_EXTENSION)).forEach((path, resource) -> {
            ResourceLocation id = MODELS.fileToId(path);
            var item = ForgeRegistries.ITEMS.getValue(id);
            if (!(item instanceof DrinkItem || item instanceof WineGlassItem)) {
                return;
            }
            ResourceLocation texture = TEXTURES.idToFile(id);
            if (resources.getResource(texture).isEmpty()) {
                texture = BLOCK_TEXTURES.idToFile(id);
            }
            if (resources.getResource(texture).isEmpty()) {
                LOGGER.warn("Missing Bedrock drink texture {}", texture);
                return;
            }
            try (var stream = resource.open()) {
                BedrockModelPOJO geometry = RawResourceLoaders.CLIENT_ONLY_LOADER.load(stream, BedrockModelPOJO.class);
                sources.put(id, new Source(geometry, loadAnimation(resources, ANIMATIONS.idToFile(id)), texture));
            } catch (IOException | RuntimeException exception) {
                LOGGER.error("Could not load Bedrock drink model {}", path, exception);
            }
        });
        return sources;
    }

    @Nullable
    private static BedrockAnimationFile loadAnimation(ResourceManager resources, ResourceLocation path) {
        var resource = resources.getResource(path);
        if (resource.isEmpty()) {
            return null;
        }
        try (var stream = resource.get().open()) {
            return RawResourceLoaders.CLIENT_ONLY_LOADER.load(stream, BedrockAnimationFile.class);
        } catch (IOException | RuntimeException exception) {
            LOGGER.error("Could not load Bedrock drink animation {}", path, exception);
            return null;
        }
    }

    @Override
    protected void apply(Map<ResourceLocation, Source> sources, ResourceManager resources, ProfilerFiller profiler) {
        Map<ResourceLocation, DrinkModel> loaded = new HashMap<>();
        sources.forEach((id, source) -> {
            try {
                String idleName = "animation." + id.getPath().replace('/', '.') + ".idle";
                var idle = source.animations() == null ? null : source.animations().getAnimations().get(idleName);
                BakerOptions options = idle == null ? BakerOptions.defaults() : BakerOptions.ofAnimationFile(source.animations());
                BakedBedrockModel model = BakedBedrockModel.bake(source.geometry(), options);
                BedrockAnimation animation = idle == null ? null : BedrockAnimation.createAnimation(idleName, idle, model);
                loaded.put(id, new DrinkModel(model.createInstance(), animation, source.texture()));
            } catch (RuntimeException exception) {
                LOGGER.error("Could not bake Bedrock drink {}", id, exception);
            }
        });
        drinks = Map.copyOf(loaded);
    }

    public record Source(BedrockModelPOJO geometry, @Nullable BedrockAnimationFile animations, ResourceLocation texture) {
    }

    public record DrinkModel(BakedModelInstance instance, @Nullable BedrockAnimation idle, ResourceLocation texture) {
    }
}
