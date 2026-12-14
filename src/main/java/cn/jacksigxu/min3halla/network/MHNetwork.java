package cn.jacksigxu.min3halla.network;

import cn.jacksigxu.min3halla.MHMod;
import cn.jacksigxu.min3halla.network.message.*;
import net.minecraftforge.network.NetworkDirection;
import net.minecraftforge.network.NetworkRegistry;
import net.minecraftforge.network.simple.SimpleChannel;

import java.util.Optional;

public class MHNetwork {

    public static final String NETWORK_VERSION = "1.4";
    public static final SimpleChannel CHANNEL = NetworkRegistry.newSimpleChannel(MHMod.loc("network"),
            () -> NETWORK_VERSION, NETWORK_VERSION::equals, NETWORK_VERSION::equals);

    public static void init() {
        CHANNEL.registerMessage(9, FaucetMessage.class, FaucetMessage::encode, FaucetMessage::decode,
                FaucetMessage::handler, Optional.of(NetworkDirection.PLAY_TO_SERVER));
        CHANNEL.registerMessage(0, MixMessage.class, MixMessage::encode, MixMessage::decode, MixMessage::handler);
        CHANNEL.registerMessage(1, ResetMessage.class, ResetMessage::encode, ResetMessage::decode, ResetMessage::handler);
        CHANNEL.registerMessage(2, IngredientAdjustMessage.class, IngredientAdjustMessage::encode, IngredientAdjustMessage::decode, IngredientAdjustMessage::handler);
        CHANNEL.registerMessage(3, IngredientSelectMessage.class, IngredientSelectMessage::encode, IngredientSelectMessage::decode, IngredientSelectMessage::handler);
        CHANNEL.registerMessage(4, ShakerStrokeMessage.class, ShakerStrokeMessage::encode, ShakerStrokeMessage::decode,
                ShakerStrokeMessage::handler, Optional.of(NetworkDirection.PLAY_TO_SERVER));
        CHANNEL.registerMessage(5, FermentBarrelSyncPacket.class, FermentBarrelSyncPacket::encode, FermentBarrelSyncPacket::decode,
                FermentBarrelSyncPacket::handler, Optional.of(NetworkDirection.PLAY_TO_CLIENT));
        CHANNEL.registerMessage(6, ToggleJiggerMessage.class, ToggleJiggerMessage::encode, ToggleJiggerMessage::decode,
                ToggleJiggerMessage::handler, Optional.of(NetworkDirection.PLAY_TO_SERVER));
        CHANNEL.registerMessage(7, WakeInputMessage.class, WakeInputMessage::encode, WakeInputMessage::decode,
                WakeInputMessage::handler, Optional.of(NetworkDirection.PLAY_TO_SERVER));
        CHANNEL.registerMessage(8, ProjectorPageMessage.class, ProjectorPageMessage::encode, ProjectorPageMessage::decode,
                ProjectorPageMessage::handler, Optional.of(NetworkDirection.PLAY_TO_SERVER));
    }
}
