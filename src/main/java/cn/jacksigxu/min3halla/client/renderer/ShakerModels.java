package cn.jacksigxu.min3halla.client.renderer;

import cn.jacksigxu.min3halla.MHMod;
import com.github.mcmodderanchor.simplebedrockmodel.v1.common.model.BedrockModel;
import com.github.mcmodderanchor.simplebedrockmodel.v1.common.resource.pojo.BedrockModelPOJO;
import com.github.mcmodderanchor.simplebedrockmodel.v1.resource.RawResourceLoaders;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.ResourceManager;

import java.io.IOException;
import java.io.InputStream;
import java.util.EnumMap;
import java.util.Map;

public final class ShakerModels {
    private static final RenderType RENDER_TYPE = RenderType.entityCutoutNoCull(MHMod.loc("textures/bedrock/block/shaker_pot.png"));
    private static Map<Variant, BedrockModel> models = Map.of();

    private ShakerModels() {
    }

    public static void reload(ResourceManager resources) {
        Map<Variant, BedrockModel> loaded = new EnumMap<>(Variant.class);
        for (Variant variant : Variant.values()) {
            try (InputStream stream = resources.open(variant.location)) {
                BedrockModelPOJO geometry = RawResourceLoaders.CLIENT_ONLY_LOADER.load(stream, BedrockModelPOJO.class);
                loaded.put(variant, new BedrockModel(geometry));
            } catch (IOException | RuntimeException exception) {
                throw new IllegalStateException("Failed to load shaker model " + variant.location, exception);
            }
        }
        models = loaded;
    }

    public static void render(Variant variant, PoseStack poseStack, MultiBufferSource buffers, int packedLight, int packedOverlay) {
        BedrockModel model = models.get(variant);
        if (model != null) {
            model.renderToBuffer(poseStack, buffers.getBuffer(RENDER_TYPE), packedLight, packedOverlay);
        }
    }

    public enum Variant {
        CLOSED("default"),
        OPEN_BLOCK("open"),
        OPEN_HAND("open_hand");

        private final ResourceLocation location;

        Variant(String name) {
            location = MHMod.loc("models/bedrock/block/shaker_pot_" + name + ".geo.json");
        }
    }
}
