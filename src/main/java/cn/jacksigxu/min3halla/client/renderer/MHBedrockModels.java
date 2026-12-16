package cn.jacksigxu.min3halla.client.renderer;

import cn.jacksigxu.min3halla.MHMod;
import cn.jacksigxu.min3halla.block.IceBucketBlock;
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

public final class MHBedrockModels {
    private static final RenderType WASTE_BIN_CLOSED = RenderType.entityCutoutNoCull(
            MHMod.loc("textures/bedrock/block/waste_bin_close.png"));
    private static final RenderType PROJECTOR_OFF = RenderType.entityCutoutNoCull(
            MHMod.loc("textures/bedrock/block/recipe_projector_off.png"));
    private static Map<Variant, BedrockModel> models = Map.of();

    public static void reload(ResourceManager resources) {
        Map<Variant, BedrockModel> loaded = new EnumMap<>(Variant.class);
        for (Variant variant : Variant.values()) {
            try (InputStream stream = resources.open(variant.location)) {
                BedrockModelPOJO geometry = RawResourceLoaders.CLIENT_ONLY_LOADER.load(stream, BedrockModelPOJO.class);
                loaded.put(variant, new BedrockModel(geometry));
            } catch (IOException | RuntimeException exception) {
                throw new IllegalStateException("Failed to load Bedrock model " + variant.location, exception);
            }
        }
        models = loaded;
    }

    public static void render(Variant variant, PoseStack poseStack, MultiBufferSource buffers, int packedLight, int packedOverlay) {
        render(variant, variant.renderType, poseStack, buffers, packedLight, packedOverlay);
    }

    public static void renderWasteBin(boolean open, PoseStack pose, MultiBufferSource buffers, int light, int overlay) {
        render(Variant.WASTE_BIN, open ? Variant.WASTE_BIN.renderType : WASTE_BIN_CLOSED, pose, buffers, light, overlay);
    }

    public static void renderProjector(boolean active, PoseStack pose, MultiBufferSource buffers, int light, int overlay) {
        render(Variant.RECIPE_PROJECTOR, active ? Variant.RECIPE_PROJECTOR.renderType : PROJECTOR_OFF,
                pose, buffers, light, overlay);
    }

    private static void render(Variant variant, RenderType type, PoseStack poseStack, MultiBufferSource buffers,
                               int packedLight, int packedOverlay) {
        BedrockModel model = models.get(variant);
        if (model != null) {
            model.renderToBuffer(poseStack, buffers.getBuffer(type), packedLight, packedOverlay);
        }
    }

    public static void renderFaucet(int gear, PoseStack poseStack, MultiBufferSource buffers, int light, int overlay) {
        var model = models.get(Variant.FAUCET);
        if (model == null) return;
        var pump = model.getBone("pump");
        if (pump != null) pump.rotation.rotationX((float) Math.toRadians(-12 * gear));
        render(Variant.FAUCET, poseStack, buffers, light, overlay);
    }

    public static void renderIceBucket(int ice, PoseStack poseStack, MultiBufferSource buffers, int light, int overlay) {
        BedrockModel model = models.get(Variant.ICE_BUCKET);
        if (model == null) {
            return;
        }
        for (int index = 1; index <= IceBucketBlock.CAPACITY; index++) {
            var bone = model.getBone("ice" + index);
            if (bone != null) {
                bone.visible = index > IceBucketBlock.CAPACITY - ice;
            }
        }
        render(Variant.ICE_BUCKET, poseStack, buffers, light, overlay);
    }

    public enum Variant {
        CLOSED("shaker_pot_default", "shaker_pot"),
        OPEN_BLOCK("shaker_pot_open", "shaker_pot"),
        OPEN_HAND("shaker_pot_open_hand", "shaker_pot"),
        POUR("shaker_pot_pour", "shaker_pot"),
        MEASURING_CUP("measuring_cup", "measuring_cup"),
        JIGGER("jigger", "jigger"),
        INGREDIENT_TANK("ingredient_tank", "ingredient_tank"),
        FAUCET("faucet", "faucet"),
        RECIPE_PROJECTOR("recipe_projector", "recipe_projector"),
        WASTE_BIN("waste_bin", "waste_bin"),
        ICE_BUCKET("ice_bucket", "ice_bucket");

        private final ResourceLocation location;
        private final RenderType renderType;

        Variant(String model, String texture) {
            location = MHMod.loc("models/bedrock/block/" + model + ".geo.json");
            renderType = RenderType.entityCutoutNoCull(MHMod.loc("textures/bedrock/block/" + texture + ".png"));
        }
    }
}
