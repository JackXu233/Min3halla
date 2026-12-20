package cn.jacksigxu.min3halla.client.renderer;

import cn.jacksigxu.min3halla.MHMod;
import cn.jacksigxu.min3halla.block.RecipeProjectorBlock;
import cn.jacksigxu.min3halla.block.entity.RecipeProjectorBlockEntity;
import cn.jacksigxu.min3halla.gui.screen.ProjectorPage;
import cn.jacksigxu.min3halla.recipe.ProjectorRecipes;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.renderer.BlockEntityWithoutLevelRenderer;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.resources.language.I18n;
import net.minecraft.core.Direction;
import net.minecraft.locale.Language;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.RecipeManager;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.RecipesUpdatedEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import org.joml.Matrix4f;

import java.util.HashMap;
import java.util.Map;

@Mod.EventBusSubscriber(modid = MHMod.MOD_ID, value = Dist.CLIENT)
public class RecipeProjectorRenderer extends BlockEntityWithoutLevelRenderer implements BlockEntityRenderer<RecipeProjectorBlockEntity> {
    private static final RenderType PANEL = RenderType.text(MHMod.loc("textures/gui/recipe_projector.png"));
    private static int revision;
    private int loadedRevision;
    private RecipeManager manager;
    private Language language;
    private ProjectorRecipes catalog;
    private final Map<ProjectorRecipes.Entry, ProjectorPage> layouts = new HashMap<>();

    public RecipeProjectorRenderer() {
        super(Minecraft.getInstance().getBlockEntityRenderDispatcher(), Minecraft.getInstance().getEntityModels());
    }

    @Override
    public void renderByItem(ItemStack stack, ItemDisplayContext context, PoseStack pose, MultiBufferSource buffers,
                             int light, int overlay) {
        renderBody(Direction.NORTH, true, pose, buffers, light, overlay);
    }

    private static void renderBody(Direction facing, boolean active, PoseStack pose, MultiBufferSource buffers,
                                   int light, int overlay) {
        pose.pushPose();
        pose.translate(0.5, 0, 0.5);
        pose.mulPose(Axis.YP.rotationDegrees(180 - facing.toYRot()));
        MHBedrockModels.renderProjector(active, pose, buffers, light, overlay);
        pose.popPose();
    }

    @SubscribeEvent
    public static void recipesUpdated(RecipesUpdatedEvent event) {
        revision++;
    }

    @Override
    public void render(RecipeProjectorBlockEntity projector, float partialTick, PoseStack pose,
                       MultiBufferSource buffers, int light, int overlay) {
        var level = projector.getLevel();
        if (level == null || projector.isRemoved()) return;
        var facing = projector.getBlockState().getValue(RecipeProjectorBlock.FACING);
        boolean active = projector.active();
        renderBody(facing, active, pose, buffers, light, overlay);
        if (!active || !projector.getBlockPos().closerToCenterThan(
                Minecraft.getInstance().gameRenderer.getMainCamera().getPosition(), 24)) return;
        var client = Minecraft.getInstance();
        if (manager != level.getRecipeManager() || loadedRevision != revision || language != Language.getInstance()) {
            manager = level.getRecipeManager();
            language = Language.getInstance();
            loadedRevision = revision;
            catalog = ProjectorRecipes.read(level);
            layouts.clear();
        }
        var entries = catalog.list(projector.bottled());
        int index = catalog.checkedPage(projector.bottled(), projector.page());
        Font font = client.font;
        float time = (level.getGameTime() % 24000 + partialTick);
        float lift = 58 + 2 * (float) Math.sin(time * Math.PI / 40);
        pose.pushPose();
        pose.translate(0.5, 7.0 / 16, 0.5);
        // Draw only the visible face of the fixed plane so translucent layers never overlap.
        var eye = client.gameRenderer.getMainCamera().getPosition().subtract(projector.getBlockPos().getCenter());
        if (eye.x * facing.getStepX() + eye.z * facing.getStepZ() < 0) facing = facing.getOpposite();
        pose.mulPose(Axis.YP.rotationDegrees(-facing.toYRot()));
        pose.scale(1F / 128, -1F / 128, 1F / 128);
        pose.translate(-176, -232 - lift, 0);
        VertexConsumer panel = buffers.getBuffer(PANEL);
        Matrix4f matrix = pose.last().pose();
        // Sample the white divider in the GUI atlas for the translucent light cone.
        vertex(panel, matrix, 12, 232, 76.5F, 150, 0x1069dcff);
        vertex(panel, matrix, 163, 232 + lift, 76.5F, 150, 0x9669dcff);
        vertex(panel, matrix, 189, 232 + lift, 76.5F, 150, 0x9669dcff);
        vertex(panel, matrix, 340, 232, 76.5F, 150, 0x1069dcff);
        sprite(panel, matrix, 0, 0, 352, 232, 0, 0, 176, 116, 0xdbe0faff);
        boolean detail = projector.hasPage() && !entries.isEmpty();
        pose.translate(0, 0, 1);
        if (detail) {
            sprite(panel, matrix, 41, 189, 13, 14, 0, 128, 13, 14, 0xffffffff);
            sprite(panel, matrix, 299, 189, 13, 14, 14, 128, 13, 14, 0xffffffff);
        } else {
            sprite(panel, matrix, 43, 46, 154, 148, 0, 147, 77, 74, 0xffffffff);
        }
        int x = 26;
        for (String key : new String[]{"name", "flavor", "type", "bottled"}) {
            text(font, buffers, pose, I18n.get("gui.min3halla.projector." + key), x, 16, 0xff161127);
            x += 72;
        }
        if (detail) {
            var page = layouts.computeIfAbsent(entries.get(index), entry -> new ProjectorPage(font, entry));
            for (var line : page.lines()) {
                pose.pushPose();
                pose.translate(line.x(), line.y(), 0);
                pose.scale(line.scale(), line.scale(), 1);
                font.drawInBatch(line.text(), 0, 0, 0xffe5fcff, false, pose.last().pose(), buffers,
                        Font.DisplayMode.NORMAL, 0, LightTexture.FULL_BRIGHT);
                pose.popPose();
            }
            String number = (index + 1) + "/" + entries.size();
            text(font, buffers, pose, number, 176 - font.width(number) / 2, 192, 0xffffffff);
        } else if (client.player != null) {
            String owner = projector.owner().isEmpty() ? client.player.getName().getString() : projector.owner();
            String welcome = I18n.get("gui.min3halla.projector.welcome", owner);
            pose.pushPose();
            pose.translate(218, 93, 0);
            float fit = Math.min(1F, 105F / Math.max(1, font.width(welcome)));
            pose.scale(fit, fit, 1);
            text(font, buffers, pose, welcome, 0, 0, 0xffffffff);
            pose.popPose();
            int y = 121;
            for (var line : font.split(net.minecraft.network.chat.Component.translatable("gui.min3halla.projector.hint"), 105)) {
                font.drawInBatch(line, 218, y, 0xffe5fcff, false, pose.last().pose(), buffers,
                        Font.DisplayMode.NORMAL, 0, LightTexture.FULL_BRIGHT);
                y += 12;
            }
        }
        pose.popPose();
    }

    private static void text(Font font, MultiBufferSource buffers, PoseStack pose, String text, int x, int y, int color) {
        font.drawInBatch(text, x, y, color, false, pose.last().pose(), buffers, Font.DisplayMode.NORMAL, 0, LightTexture.FULL_BRIGHT);
    }

    private static void sprite(VertexConsumer out, Matrix4f matrix, int x, int y, int w, int h,
                               int u, int v, int tw, int th, int color) {
        vertex(out, matrix, x, y, u, v, color);
        vertex(out, matrix, x, y + h, u, v + th, color);
        vertex(out, matrix, x + w, y + h, u + tw, v + th, color);
        vertex(out, matrix, x + w, y, u + tw, v, color);
    }

    private static void vertex(VertexConsumer out, Matrix4f matrix, float x, float y, float u, float v, int color) {
        out.vertex(matrix, x, y, 0).color(color).uv(u / 256, v / 256).uv2(LightTexture.FULL_BRIGHT).endVertex();
    }
}
