package cn.jacksigxu.min3halla.client.resource;

import cn.jacksigxu.min3halla.MHMod;
import com.github.mcmodderanchor.simplebedrockmodel.v1.client.renderer.BedrockModelRenderTypes;
import com.github.mcmodderanchor.simplebedrockmodel.v1.common.resource.pojo.BedrockModelPOJO;
import com.github.mcmodderanchor.simplebedrockmodel.v1.resource.RawResourceLoaders;
import com.github.mcmodderanchor.simplebedrockmodel.v2.common.model.baked.BakedBedrockModel;
import com.github.mcmodderanchor.simplebedrockmodel.v2.common.model.baked.BakerOptions;
import com.github.mcmodderanchor.simplebedrockmodel.v2.common.model.runtime.BakedModelInstance;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.logging.LogUtils;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.resources.FileToIdConverter;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.server.packs.resources.SimplePreparableReloadListener;
import net.minecraft.util.profiling.ProfilerFiller;
import org.jetbrains.annotations.Nullable;
import org.slf4j.Logger;

import java.io.IOException;
import java.util.HashMap;
import java.util.Map;

public final class BedrockItemResources extends SimplePreparableReloadListener<Map<ResourceLocation, BedrockItemResources.Source>> {
    public static final BedrockItemResources INSTANCE = new BedrockItemResources();

    private static final Logger LOGGER = LogUtils.getLogger();
    private static final String MODEL_DIRECTORY = "models/bedrock/item";
    private static final String MODEL_EXTENSION = ".geo.json";
    private static final FileToIdConverter MODELS = new FileToIdConverter(MODEL_DIRECTORY, MODEL_EXTENSION);
    private static final FileToIdConverter TEXTURES = new FileToIdConverter("textures/bedrock/item", ".png");

    private Map<ResourceLocation, ItemModel> models = Map.of();

    @Nullable
    public ItemModel get(ResourceLocation modelId) {
        return models.get(modelId);
    }

    public void render(ResourceLocation modelId, PoseStack poseStack, MultiBufferSource buffers, int packedLight, int packedOverlay) {
        ItemModel model = models.get(modelId);
        if (model != null) {
            model.render(poseStack, buffers, packedLight, packedOverlay);
        }
    }

    @Override
    protected Map<ResourceLocation, Source> prepare(ResourceManager resources, ProfilerFiller profiler) {
        Map<ResourceLocation, Source> sources = new HashMap<>();
        resources.listResources(MODEL_DIRECTORY, location -> MHMod.MOD_ID.equals(location.getNamespace())
                && location.getPath().endsWith(MODEL_EXTENSION)).forEach((path, resource) -> {
            ResourceLocation id = MODELS.fileToId(path);
            ResourceLocation texture = findTexture(resources, id);
            if (texture == null) {
                LOGGER.warn("Missing Bedrock item texture for {}", id);
                return;
            }
            try (var stream = resource.open()) {
                BedrockModelPOJO geometry = RawResourceLoaders.CLIENT_ONLY_LOADER.load(stream, BedrockModelPOJO.class);
                sources.put(id, new Source(geometry, texture));
            } catch (IOException | RuntimeException exception) {
                LOGGER.error("Could not load Bedrock item model {}", path, exception);
            }
        });
        return sources;
    }

    @Nullable
    private static ResourceLocation findTexture(ResourceManager resources, ResourceLocation modelId) {
        ResourceLocation exact = TEXTURES.idToFile(modelId);
        if (resources.getResource(exact).isPresent()) {
            return exact;
        }
        String path = modelId.getPath();
        for (int split = path.lastIndexOf('_'); split > 0; split = path.lastIndexOf('_', split - 1)) {
            ResourceLocation base = new ResourceLocation(modelId.getNamespace(), path.substring(0, split));
            ResourceLocation texture = TEXTURES.idToFile(base);
            if (resources.getResource(texture).isPresent()) {
                return texture;
            }
        }
        return null;
    }

    @Override
    protected void apply(Map<ResourceLocation, Source> sources, ResourceManager resources, ProfilerFiller profiler) {
        Map<ResourceLocation, ItemModel> loaded = new HashMap<>();
        sources.forEach((id, source) -> {
            try {
                BakedBedrockModel model = BakedBedrockModel.bake(source.geometry(), BakerOptions.defaults());
                loaded.put(id, new ItemModel(model.createInstance(), source.texture()));
            } catch (RuntimeException exception) {
                LOGGER.error("Could not bake Bedrock item model {}", id, exception);
            }
        });
        models = Map.copyOf(loaded);
    }

    public record Source(BedrockModelPOJO geometry, ResourceLocation texture) {
    }

    public record ItemModel(BakedModelInstance instance, ResourceLocation texture) {
        public void render(PoseStack poseStack, MultiBufferSource buffers, int packedLight, int packedOverlay) {
            instance.renderToBuffer(poseStack, buffers, RenderType.entityCutoutNoCull(texture),
                    BedrockModelRenderTypes.polyMeshCutout(texture), packedLight, packedOverlay,
                    1.0F, 1.0F, 1.0F, 1.0F, true);
        }
    }
}
