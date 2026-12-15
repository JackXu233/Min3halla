package cn.jacksigxu.min3halla.mixin;

import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.ChatType;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.PlayerChatMessage;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.network.ServerGamePacketListenerImpl;
import net.minecraft.world.entity.animal.Cat;
import net.minecraft.world.entity.animal.CatVariant;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;

@Mixin(ServerGamePacketListenerImpl.class)
public class ServerGamePacketListenerImplMixin {
    @ModifyArg(method = "broadcastChatMessage", index = 2, at = @At(value = "INVOKE",
            target = "Lnet/minecraft/server/players/PlayerList;broadcastChatMessage(Lnet/minecraft/network/chat/PlayerChatMessage;Lnet/minecraft/server/level/ServerPlayer;Lnet/minecraft/network/chat/ChatType$Bound;)V"))
    private ChatType.Bound min3halla$foreChatName(PlayerChatMessage message, ServerPlayer player, ChatType.Bound chat) {
        var black = BuiltInRegistries.CAT_VARIANT.get(CatVariant.ALL_BLACK);
        var cats = player.level().getEntitiesOfClass(Cat.class, player.getBoundingBox().inflate(3),
                cat -> cat.isAlive() && cat.distanceToSqr(player) <= 9 && cat.getVariant() == black
                        && cat.isOwnedBy(player) && cat.hasCustomName() && "Fore".equals(cat.getCustomName().getString())
        );
        if (cats.isEmpty()) return chat;
        return new ChatType.Bound(chat.chatType(), Component.literal("\"Fore\""), chat.targetName());
    }
}
