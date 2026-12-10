package cn.jacksigxu.min3halla.item;

import cn.jacksigxu.min3halla.client.renderer.JiggerRenderer;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.BlockEntityWithoutLevelRenderer;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.phys.HitResult;
import net.minecraftforge.client.extensions.common.IClientItemExtensions;
import net.minecraftforge.common.capabilities.ICapabilityProvider;
import net.minecraftforge.fluids.FluidStack;
import net.minecraftforge.fluids.FluidUtil;
import net.minecraftforge.fluids.capability.templates.FluidHandlerItemStack;
import org.jetbrains.annotations.Nullable;

import java.util.List;
import java.util.function.Consumer;

public class JiggerItem extends FluidMeasureItem {
    public static final int LARGE_CAPACITY = 125;
    public static final int SMALL_CAPACITY = 50;
    public static final String SMALL_END_TAG = "SmallEnd";

    public JiggerItem(Block block) {
        super(block);
    }

    public static boolean isSmallEnd(ItemStack stack) {
        CompoundTag tag = stack.getTag();
        return tag != null && tag.getBoolean(SMALL_END_TAG);
    }

    public static int capacity(boolean smallEnd) {
        return smallEnd ? SMALL_CAPACITY : LARGE_CAPACITY;
    }

    @Override
    public ICapabilityProvider initCapabilities(ItemStack stack, @Nullable CompoundTag tag) {
        return new FluidHandlerItemStack(stack, LARGE_CAPACITY) {
            @Override
            public int getTankCapacity(int tank) {
                return capacity(isSmallEnd(container));
            }

            @Override
            public int fill(FluidStack resource, FluidAction action) {
                int room = getTankCapacity(0) - getFluid().getAmount();
                if (room <= 0) {
                    return 0;
                }
                return super.fill(resource.getAmount() <= room ? resource : new FluidStack(resource, room), action);
            }
        };
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (!player.isShiftKeyDown() || getPlayerPOVHitResult(level, player, ClipContext.Fluid.NONE).getType() != HitResult.Type.MISS) {
            return InteractionResultHolder.pass(stack);
        }
        if (FluidUtil.getFluidContained(stack).isPresent()) {
            return InteractionResultHolder.fail(stack);
        }
        if (!level.isClientSide) {
            stack.getOrCreateTag().putBoolean(SMALL_END_TAG, !isSmallEnd(stack));
        }
        return InteractionResultHolder.sidedSuccess(stack, level.isClientSide);
    }

    @Override
    public void appendHoverText(ItemStack stack, @Nullable Level level, List<Component> tooltip, TooltipFlag flag) {
        boolean smallEnd = isSmallEnd(stack);
        tooltip.add(Component.translatable("des.min3halla.jigger").withStyle(ChatFormatting.AQUA));
        tooltip.add(Component.translatable(smallEnd ? "des.min3halla.jigger.small_end" : "des.min3halla.jigger.large_end",
                capacity(smallEnd)).withStyle(ChatFormatting.GRAY));
        super.appendHoverText(stack, level, tooltip, flag);
        tooltip.add(Component.translatable("des.min3halla.shift_place").withStyle(ChatFormatting.DARK_GRAY));
    }

    @Override
    public void initializeClient(Consumer<IClientItemExtensions> consumer) {
        consumer.accept(new IClientItemExtensions() {
            private JiggerRenderer renderer;

            @Override
            public BlockEntityWithoutLevelRenderer getCustomRenderer() {
                if (renderer == null) {
                    Minecraft client = Minecraft.getInstance();
                    renderer = new JiggerRenderer(client.getBlockEntityRenderDispatcher(), client.getEntityModels());
                }
                return renderer;
            }
        });
    }
}
