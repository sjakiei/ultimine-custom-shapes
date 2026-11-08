package com.ultimineshapes;

import dev.ftb.mods.ftbultimine.FTBUltimine;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.minecraftforge.event.entity.player.PlayerEvent;

import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

/** Server-side copy of each online player's boxes, as last sent by their client. */
public final class ServerBoxes {
    private static final Map<UUID, List<BoxSettings>> BOXES = new ConcurrentHashMap<>();

    private ServerBoxes() {
    }

    public static BoxSettings get(Player player, int slot) {
        List<BoxSettings> list = BOXES.get(player.getUUID());
        return list != null && slot < list.size() ? list.get(slot) : BoxSettings.defaults(slot);
    }

    public static void set(ServerPlayer player, List<BoxSettings> boxes) {
        BOXES.put(player.getUUID(), List.copyOf(boxes));
        // Drop Ultimine's cached selection so the outline refreshes right away.
        if (FTBUltimine.instance != null) {
            FTBUltimine.instance.getOrCreatePlayerData(player).clearCache();
        }
    }

    static void onLogout(PlayerEvent.PlayerLoggedOutEvent event) {
        BOXES.remove(event.getEntity().getUUID());
    }
}
