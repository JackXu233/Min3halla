package cn.jacksigxu.min3halla.client.renderer;

import cn.jacksigxu.min3halla.block.drink.SizedDrinkBlock;
import cn.jacksigxu.min3halla.block.entity.BedrockDrinkBlockEntity;
import cn.jacksigxu.min3halla.client.resource.BedrockDrinkResources;
import com.github.mcmodderanchor.simplebedrockmodel.v1.client.renderer.BedrockModelRenderTypes;
import com.maydaymemory.mae.basic.ArrayPoseBuilder;
import com.maydaymemory.mae.basic.ZYXBoneTransformFactory;
import com.maydaymemory.mae.blend.SimpleEulerAdditiveBlender;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.Sheets;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraftforge.client.model.data.ModelData;

public class BedrockDrinkRenderer implements BlockEntityRenderer<BedrockDrinkBlockEntity> {
    private static final SimpleEulerAdditiveBlender BLENDER = new SimpleEulerAdditiveBlender(
            new ZYXBoneTransformFactory(), ArrayPoseBuilder::new);

    @Override
    public void render(BedrockDrinkBlockEntity drink, float partialTick, PoseStack poseStack, MultiBufferSource buffers,
                       int packedLight, int packedOverlay) {
        BlockState state = drink.getBlockState();
        var model = BedrockDrinkResources.INSTANCE.get(drink.getDrinkId());
        if (model == null) {
            var renderer = Minecraft.getInstance().getBlockRenderer();
            renderer.getModelRenderer().renderModel(poseStack.last(), buffers.getBuffer(Sheets.cutoutBlockSheet()),
                    state, renderer.getBlockModel(state), 1, 1, 1, packedLight, packedOverlay, ModelData.EMPTY, null);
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
        poseStack.mulPose(Axis.YP.rotationDegrees(180.0F - state.getValue(SizedDrinkBlock.FACING).toYRot()));
        if (state.getValue(SizedDrinkBlock.DOUBLE_INGREDIENTS)) {
            poseStack.scale(1.5F, 1.5F, 1.5F);
        }
        instance.renderToBuffer(poseStack, buffers, RenderType.entityCutout(model.texture()),
                BedrockModelRenderTypes.polyMeshCutout(model.texture()), packedLight, packedOverlay);
        poseStack.popPose();
    }
}
