package com.ultimineshapes.network;

import com.ultimineshapes.BoxSettings;
import com.ultimineshapes.ServerBoxes;
import com.ultimineshapes.UltimineShapes;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.network.NetworkEvent;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Supplier;

/** Client -> server: all of this player's Custom Box slots. Sent on login and whenever the editor closes. */
public record SyncBoxesPacket(List<BoxSettings> boxes) {
    private static final int MAX_SLOTS = 16;

    public void encode(FriendlyByteBuf buf) {
        buf.writeVarInt(boxes.size());
        boxes.forEach(b -> b.encode(buf));
    }

    public static SyncBoxesPacket decode(FriendlyByteBuf buf) {
        int n = buf.readVarInt();
        if (n < 0 || n > MAX_SLOTS) {
            throw new IllegalArgumentException("Too many boxes: " + n);
        }
        List<BoxSettings> list = new ArrayList<>(n);
        for (int i = 0; i < n; i++) {
            list.add(BoxSettings.decode(buf));
        }
        return new SyncBoxesPacket(list);
    }

    public void handle(Supplier<NetworkEvent.Context> ctx) {
        ServerPlayer player = ctx.get().getSender();
        if (player != null) {
            int n = Math.min(boxes.size(), UltimineShapes.slotCount());
            ServerBoxes.set(player, boxes.subList(0, n));
        }
    }
}
