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
import net.minecraft.world.level.block.state.BlockState;

public class BedrockDrinkRenderer implements BlockEntityRenderer<BedrockDrinkBlockEntity> {
    private static final SimpleEulerAdditiveBlender BLENDER = new SimpleEulerAdditiveBlender(
            new ZYXBoneTransformFactory(), ArrayPoseBuilder::new);

    @Override
    public void render(BedrockDrinkBlockEntity drink, float partialTick, PoseStack poseStack, MultiBufferSource buffers,
                       int packedLight, int packedOverlay) {
        BlockState state = drink.getBlockState();
        var id = drink.getDrinkId();
        if (id == null) {
            return;
        }
        var model = BedrockDrinkResources.INSTANCE.get(id);
        if (model == null) {
            return;
        }

        var instance = model.instance();
        instance.resetPose();
        var idle = model.idle();
        if (idle != null && drink.getLevel() != null && idle.getSpecifiedEndTimeS() > 0) {
            double elapsed = (drink.getLevel().getGameTime() + (double) partialTick) / 20.0;
            float time = (float) (elapsed % idle.getSpecifiedEndTimeS());
            instance.applyPose(BLENDER.blend(instance.getBindPose(), idle.evaluate(time)));
        }

        poseStack.pushPose();
        poseStack.translate(0.5, 0, 0.5);
        poseStack.mulPose(Axis.YP.rotationDegrees(180.0F - state.getValue(PlacedDrinkBlock.FACING).toYRot()));
        model.instance().renderToBuffer(poseStack, buffers, RenderType.entityCutout(model.texture()),
                BedrockModelRenderTypes.polyMeshCutout(model.texture()), packedLight, packedOverlay);
        poseStack.popPose();
    }
}
