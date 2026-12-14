package cn.jacksigxu.min3halla.mixin;

import cn.jacksigxu.min3halla.client.FaucetClient;
import cn.jacksigxu.min3halla.client.ShakerMixingClient;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.minecraft.client.MouseHandler;
import net.minecraft.client.player.LocalPlayer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(MouseHandler.class)
public class MouseHandlerMixin {
    @WrapOperation(method = "turnPlayer", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/player/LocalPlayer;turn(DD)V"))
    private void min3halla$handleShakerMouseTurn(LocalPlayer player, double x, double y, Operation<Void> original) {
        if (!FaucetClient.drag(y) && !ShakerMixingClient.handleMouseTurn(x, y)) {
            original.call(player, x, y);
        }
    }
}
