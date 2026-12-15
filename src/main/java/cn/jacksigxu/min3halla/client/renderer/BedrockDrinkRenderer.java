package cn.jacksigxu.min3halla.client.renderer;

import cn.jacksigxu.min3halla.block.drink.PlacedDrinkBlock;
import cn.jacksigxu.min3halla.block.entity.BedrockDrinkBlockEntity;
import cn.jacksigxu.min3halla.client.resource.BedrockDrinkResources;
import com.github.mcmodderanchor.simplebedrockmodel.v1.client.renderer.BedrockModelRenderTypes;
import com.maydaymemory.mae.basic.ArrayPoseBuilder;
import com.maydaymemory.mae.basic.ZYXBoneTransformFactory;
import com.maydaymemory.mae.blend.SimpleEulerAdditiveBlender;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.world.level.Level;

public class BedrockDrinkRenderer implements BlockEntityRenderer<BedrockDrinkBlockEntity> {
    private static final SimpleEulerAdditiveBlender BLENDER = new SimpleEulerAdditiveBlender(
            new ZYXBoneTransformFactory(), ArrayPoseBuilder::new);

    @Override
    public void render(BedrockDrinkBlockEntity drink, float partialTick, PoseStack poseStack, MultiBufferSource buffers,
                       int packedLight, int packedOverlay) {
        var id = drink.getDrinkId();
        if (id == null) {
            return;
        }
        var model = BedrockDrinkResources.INSTANCE.get(id);
        if (model == null) {
            return;
        }

        float rotation = 180.0F - drink.getBlockState().getValue(PlacedDrinkBlock.FACING).toYRot();
        renderDrink(model, drink.getLevel(), partialTick, rotation, false, poseStack, buffers, packedLight, packedOverlay);
    }

    public static void renderDrink(BedrockDrinkResources.DrinkModel model, Level level, float partialTick,
                                    float rotation, boolean item, PoseStack poseStack, MultiBufferSource buffers,
                                    int packedLight, int packedOverlay) {
        var instance = model.instance();
        instance.resetPose();
        var idle = model.idle();
        if (idle != null && level != null && idle.getSpecifiedEndTimeS() > 0) {
            double elapsed = (level.getGameTime() + (double) partialTick) / 20.0;
            float time = (float) (elapsed % idle.getSpecifiedEndTimeS());
            instance.applyPose(BLENDER.blend(instance.getBindPose(), idle.evaluate(time)));
        }

        poseStack.pushPose();
        poseStack.translate(0.5, 0, 0.5);
        poseStack.mulPose(Axis.YP.rotationDegrees(rotation));
        var renderType = item ? RenderType.entityCutoutNoCull(model.texture()) : RenderType.entityCutout(model.texture());
        instance.renderToBuffer(poseStack, buffers, renderType,
                BedrockModelRenderTypes.polyMeshCutout(model.texture()), packedLight, packedOverlay);
        poseStack.popPose();
    }
}
