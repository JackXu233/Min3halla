package cn.jacksigxu.min3halla.client.renderer;

import cn.jacksigxu.min3halla.MHMod;
import cn.jacksigxu.min3halla.block.entity.ShakerBlockEntity;
import cn.jacksigxu.min3halla.client.ShakerMixingClient;
import cn.jacksigxu.min3halla.item.ShakerItem;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.BlockEntityWithoutLevelRenderer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.client.resources.model.ModelResourceLocation;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.ModelEvent;
import net.minecraftforge.client.model.BakedModelWrapper;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid = MHMod.MOD_ID, bus = Mod.EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)
public class ShakerItemRenderer extends BlockEntityWithoutLevelRenderer {
    private static final ResourceLocation GUI_MODEL = MHMod.loc("item/shaker_pot_gui");
    private static final ModelResourceLocation ITEM_MODEL =
            new ModelResourceLocation(MHMod.loc("shaker_pot"), "inventory");

    @SubscribeEvent
    public static void registerGuiModel(ModelEvent.RegisterAdditional event) {
        event.register(GUI_MODEL);
    }

    @SubscribeEvent
    public static void selectContextModel(ModelEvent.ModifyBakingResult event) {
        BakedModel worldModel = event.getModels().get(ITEM_MODEL);
        BakedModel guiModel = event.getModels().get(GUI_MODEL);
        if (worldModel == null || guiModel == null) {
            return;
        }
        event.getModels().put(ITEM_MODEL, new BakedModelWrapper<>(worldModel) {
            @Override
            public BakedModel applyTransform(ItemDisplayContext context, PoseStack poseStack, boolean leftHand) {
                BakedModel model = context == ItemDisplayContext.GUI ? guiModel : worldModel;
                return model.applyTransform(context, poseStack, leftHand);
            }
        });
    }

    public ShakerItemRenderer() {
        super(Minecraft.getInstance().getBlockEntityRenderDispatcher(), Minecraft.getInstance().getEntityModels());
    }

    @Override
    public void renderByItem(ItemStack stack, ItemDisplayContext context, PoseStack poseStack, MultiBufferSource buffers,
                             int packedLight, int packedOverlay) {
        boolean held = switch (context) {
            case FIRST_PERSON_LEFT_HAND, FIRST_PERSON_RIGHT_HAND, THIRD_PERSON_LEFT_HAND, THIRD_PERSON_RIGHT_HAND -> true;
            default -> false;
        };
        boolean open = held && ShakerItem.isOpen(stack);
        MHBedrockModels.Variant variant = ShakerItem.isPourOpen(stack) ? MHBedrockModels.Variant.POUR
                : open ? MHBedrockModels.Variant.OPEN_HAND : MHBedrockModels.Variant.CLOSED;
        poseStack.pushPose();
        ShakerMixingClient.transformHeldShaker(context, poseStack);
        poseStack.translate(0.5, 0.5, 0.5);
        MHBedrockModels.render(variant, poseStack, buffers, packedLight, packedOverlay);
        if (open) {
            Minecraft client = Minecraft.getInstance();
            float time = client.level == null ? 0 : client.level.getGameTime() % 2400 + client.getFrameTime();
            ShakerBlockRenderer.renderContents(ShakerBlockEntity.getItemVisualContents(stack), time,
                    poseStack, buffers, packedLight, packedOverlay);
        }
        poseStack.popPose();
    }
}
