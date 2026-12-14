package cn.jacksigxu.min3halla.config;

import net.minecraftforge.common.ForgeConfigSpec;

public final class ServerConfig {
    public static final ForgeConfigSpec SPEC;
    public static final ForgeConfigSpec.BooleanValue FAUCET_AUTO_STOP;

    static {
        var builder = new ForgeConfigSpec.Builder();
        builder.push("faucet");
        FAUCET_AUTO_STOP = builder
                .comment("Pause extraction when the container is missing, full or incompatible. When disabled, uncollected fluid is discarded.")
                .comment("在水龙头下方没有容器，或者容器为满的情况下暂停出水。此项设置为 false 时，没有收集的流体会直接消失。")
                .define("autoStop", false);
        builder.pop();
        SPEC = builder.build();
    }
}
