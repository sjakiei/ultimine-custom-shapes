package com.ultimineshapes.network;

import com.ultimineshapes.UltimineShapes;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.network.NetworkDirection;
import net.minecraftforge.network.NetworkRegistry;
import net.minecraftforge.network.simple.SimpleChannel;

public final class Network {
    private static final String VERSION = "1";

    public static final SimpleChannel CHANNEL = NetworkRegistry.newSimpleChannel(
            new ResourceLocation(UltimineShapes.MOD_ID, "main"), () -> VERSION, VERSION::equals, VERSION::equals);

    private static boolean registered = false;

    private Network() {
    }

    public static void register() {
        if (registered) {
            return;
        }
        registered = true;
        CHANNEL.messageBuilder(SyncBoxesPacket.class, 0, NetworkDirection.PLAY_TO_SERVER)
                .encoder(SyncBoxesPacket::encode)
                .decoder(SyncBoxesPacket::decode)
                .consumerMainThread(SyncBoxesPacket::handle)
                .add();
    }
}
